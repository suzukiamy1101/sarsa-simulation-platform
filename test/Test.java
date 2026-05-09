package com.example.sarsasimulationplatform.test;

import com.example.sarsasimulationplatform.entity.Individual;
import com.example.sarsasimulationplatform.entity.Seat;
import com.example.sarsasimulationplatform.entity.SpatialPDGame;
import com.example.sarsasimulationplatform.entity.SpatialPDGame.SampleCheck;
import com.example.sarsasimulationplatform.rule.*;
import com.example.sarsasimulationplatform.utils.ArrayUtils;
import com.example.sarsasimulationplatform.utils.FileUtils;
import com.example.sarsasimulationplatform.entity.World;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Test {

   
    public static final int noChangeThreshold = 100; // don't change
    
    public static final int LENGTH = 20;             // lattice side length

    public static final int MAX_TURN_NUM = 100000;     // time-step

    public static final float STEP_LENGTH = 0.1f;
    
    public static final int lastPartTurns = 100;//final cooperation level is average of last part
   
    public static final int MODE = 0;  //0：synchronous   1：asynchronous

    public static int stateMode =6;  //0:nc  1:nd  2；n0  3：nc+nd   4:nc+nd+0   5：nc+nd+no

    // Q-learning 参数
//    public static  float ALPHA = 0.1f;  // 学习率
//    public static  float GAMMA = 0.9f;  // 折扣因子

    public static  float ALPHA = 0.1f;  // 学习率
    public static  float GAMMA = 0.9f;  // 折扣因子

    public static void main(String args[]) {
        long start = System.currentTimeMillis();

        // 1. 设置结果保存路径
        String basePath = "C:\\Users\\lenovo\\Desktop\\graduate\\coutingg";

        // 2. 参数设置
        float d0 = 1.0f;
        int currentMode = 1; // 0=同步(Synchronous), 1=异步(Asynchronous) -> 毕设要求都要跑
        stateMode = 6;       // 你定义的6状态

        // 【关键】模仿比例 q (即 pi)
        // 你需要分别测试 pi=0 (纯SARSA) 和 pi=0.1, pi=0.5 等情况
        float pi = 0.1f;

        // 3. 【核心循环】自动遍历 r 从 0.0 到 1.0
        // 每次增加 0.05，这样你会得到约 21 个数据点来画曲线
        for (float r = 0.0f; r <= 1.01f; r += 0.05f) {

            System.out.println("正在运行: r=" + r + ", pi=" + pi);

            // 生成独立的文件夹名，避免覆盖
            // String.format("%.2f", r) 保证文件名是 r=0.05 而不是 r=0.0500001
            String folderName = String.format("%s\\Mode%d_Pi%.1f\\r_%.2f", basePath, currentMode, pi, r);

            // 运行实验
            // 如果想结果更准确，可以搞个内层循环让 i<5，取5次平均值，目前先跑1次
            for(int i=0; i<1; i++) {
                runOneTestSingle(d0, folderName + "\\run_" + i, r, pi);
            }
        }

        long end = System.currentTimeMillis();
        System.out.println("所有实验完成，耗时: " + (end - start) + "ms");
    }
    // 这个方法是给 main 函数里的旧代码调用的
    public static List<Double> runOneTestSingle(float d0, String outputFilePath, float r, float pi) {
        // 内部自动补齐默认参数：网络规模 100，模型 1
        return runOneTestSingle(100, 1, d0, outputFilePath, r, pi);
    }
   
    /**
     * 用于运行连续r和pi
     */
    public static void runMultiTest1(String outputFilePath,float d0) {
    	
    	LearningPattern learningPattern = LearningPattern.MAXPAYOFF;    //模仿方式
//    	MigrationPattern migratePattern = MigrationPattern.BestPositionMove; //移动方式
    	MigrationPattern migratePattern = MigrationPattern.RANDOM;
    	StrategyPattern strategyPattern = StrategyPattern.TWO;        //策略模式：2策略
    	NeighbourCoverage neighberPattern = NeighbourCoverage.Von;    //上下左右4邻居
    
        SpatialPDGame spdg = new SpatialPDGame(false);
        
        float stepLength1 = 0.01f;
        float stepLength2 = 0.1f;
        int L1=3;
        int L2=7;
        double[][] cl = new double[L1][L2];
        for (int i = 0; i < L1; i++) {
            cl[i] = new double[L2];
        }
         
//       String[][] lastType = new String [L1][L2] ;
      
        int i=0, j=0;
        float[] pis = {0.01f,0.03f,0.05f,0.1f,0.3f,0.5f,0.75f};
        float r=0;
       
        DecimalFormat df1 = new DecimalFormat("0.000");
        
        for (i=0,r=0.00f;r<=1.0f;r+=stepLength1,i++){
//        	j=0;
//        	for (float pi:pis){
            float pi=0.1f;
        	       spdg.initSpatialPDGame(LENGTH, d0, r, pi,
          		   learningPattern, migratePattern, strategyPattern,neighberPattern,MODE, 0);

                    spdg.run(MAX_TURN_NUM);
                    spdg.done(lastPartTurns);
                   
//                    FileUtils.outputToFile(
//                            spdg.dataPrinter.constructDetailReportFileName(outputFilePath+"\\(i="+i+",j="+j+") imitateNoise="+df1.format(imitateNoise)+",migrateNoise="+df1.format(migrateNoise)),
//                            spdg.dataPrinter.getDetailReport());
//
//                    lastType[i][j] = spdg.getlastType();

                    cl[i][j] = spdg.getlastPartTurnsCooperationLevel();
                    //System.out.println("i="+i+",r="+df1.format(r));
//           }
//             j = 0; // 内层循环结束
//           }
        }
          FileUtils.outputToFile(
                spdg.dataPrinter.constructFilePath(outputFilePath)
                        + "\\CoopertationLevel.txt",
                getCoopertationLevelsReport2(cl, "����1", "����2", 0.0f, 0.0f, 1,  1, L1, L2,stepLength2,stepLength2));
        //  FileUtils.outputToFile(
                  //spdg.dataPrinter.constructFilePath(outputFilePath)
                //          + "\\finalType.txt",
              //    getCoopertationLevelsReport3(lastType));
         
        }
    
   
    /**   d0 为群体密度； r为博弈强度
       */
    public static List<Double> runOneTestSingle(int L, int model, float d0, String outputFilePath, float r, float pi) {
        List<Double> cooperationHistory = new ArrayList<>();
        Test.stateMode = model;

        SpatialPDGame spdg = new SpatialPDGame(true);
        // 1. 先进行初始化（此时 spdg 内部创建了自己的 world）
        spdg.initSpatialPDGame(L, d0, r, pi, LearningPattern.MAXPAYOFF, MigrationPattern.RANDOM, StrategyPattern.TWO, NeighbourCoverage.Von, 1, 0);

        // 2. 【关键修复】：获取 spdg 内部那个真正活生生的世界对象
        // 注意：如果 world 属性是 private，请尝试 spdg.getWorld()
        World realWorld = spdg.getWorld();

        for (int step = 0; step < 1000; step++) {
            spdg.run(1); // 让活世界演化 1 步

            if (step % 10 == 0) {
                // 3. 【关键修复】：观测那个正在变动的 realWorld
                double rate = realWorld.calculateCooRate();
                cooperationHistory.add(rate);

                // (可选) 在控制台打印一下，看看数值是不是在变
                System.out.println("Step: " + step + ", CooRate: " + rate);
            }
        }
        // === 新增：极度平滑处理，窗口为50 ===
        return cooperationHistory;
    }


         //记录个体q值变化并输出CSV
    public static void runOneSingleRecorder( float d0,String outputFilePath,float r,float pi) {

        //此程序以下参数没有使用 LearningPattern 以及 EvolutionPattern
        //策略模仿方式没有任何影响，没有用到
        LearningPattern learningPattern = LearningPattern.MAXPAYOFF;    //模仿方式
//    	MigrationPattern migratePattern = MigrationPattern.BestPositionMove; //移动方式
        MigrationPattern migratePattern = MigrationPattern.RANDOM;
        StrategyPattern strategyPattern = StrategyPattern.TWO;        //策略模式：2策略
        NeighbourCoverage neighberPattern = NeighbourCoverage.Von;    //上下左右4邻居

        // 使用 final 数组包装写入器
        final BufferedWriter[] writerHolder = new BufferedWriter[1];

        try {
            // 构建完整的文件路径
            String qValueFilePath = outputFilePath + "_q_values.txt";
            File qValueFile = new File(qValueFilePath);

            // 关键修复：创建父目录（如果不存在）
            File parentDir = qValueFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs(); // 递归创建所有必要目录
            }
            // 写入CSV标题行
            writerHolder[0] = new BufferedWriter(new FileWriter(qValueFile));
//            writerHolder[0].write("turn,id,state,q00,q01,q02,q03,q10,q11,q12,q13,q20,q21,q22,q23,q30,q31,q32,q33\\n");
            writerHolder[0].flush();

            SpatialPDGame spdg = new SpatialPDGame(true);//true生成图像

            spdg.initSpatialPDGame(LENGTH, d0, r, pi,
                    learningPattern, migratePattern, strategyPattern, neighberPattern,MODE, 0);

            spdg.run(MAX_TURN_NUM, new SampleCheck() {
                int[] specialTurns =
                        {0,5,10,20,50,100,300,500,1000,2000,5000,10000,20000,30000,40000,50000,
                          60000,70000,80000,90000,100000};
                		//                {300, 500, 800, 1000, 2500, 5000, 7500, 10000,
//                                15000, 20000,23000, 25000,26000,28000, 30000, 35000, 40000, 45000, 50000, 55000, 60000, 65000,
//                                70000, 75000, 80000, 85000, 90000, 95000, 100000, 200000, 300000, 500000, 600000, 700000, 1000000};

                @Override
                public boolean isWorldDetailHistorySampleTurn(int turn) {
                    boolean sample = (turn % 100 == 0) || (Arrays.binarySearch(specialTurns, turn) >= 0);
                    if (sample) {
                        try {
                            // 通过World的individualList获取所有个体
                            for (Individual individual : spdg.getWorld().getIndividualList()) { // 使用getIndividualList()
                                String line = constructQValueLine(turn, individual);
                                writerHolder[0].write(line);
                            }
                            writerHolder[0].flush(); // 每次采样后立即flush
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                return sample;
                }

                @Override
                public boolean isSnapshootSampleTurn(int turn) {
                    // TODO Auto-generated method stub
                    int keyturn = -1;
                    for (int i = 1; (keyturn = (int) Math.pow(10, i)) < turn; i++) ;
                    return keyturn == turn || Arrays.binarySearch(specialTurns, turn) >= 0;
                }
            });

            spdg.done(lastPartTurns);//最终合作水平为最终lastPartTurns步均值
            spdg.done();

            //    spdg.dataPrinter.printPicture();
            FileUtils.outputToFile(
                    spdg.dataPrinter.constructDetailReportFileName(outputFilePath),
                    spdg.dataPrinter.getDetailReport());
            // FileUtils.outputImageToFile();
            FileUtils.outputSnapshootToFile(
                    spdg.dataPrinter.constructImageFilePath(outputFilePath),
                    spdg.getSnapshootMap());

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writerHolder[0] != null) {
                try {
                    writerHolder[0].close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    // 构建q值行的辅助方法（使用Individual类）
    private static String constructQValueLine(int turn, Individual individual) {
        StringBuilder sb = new StringBuilder();
        sb.append(turn).append(',')
                .append(individual.id).append(',')        // 直接访问id字段（或通过getId()方法）
                .append(individual.getCurrentState()).append(','); // 使用getCurrentState()

        double[][] qTable = individual.getQTable();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                sb.append(String.format("%.4f", qTable[i][j])).append(',');
            }
        }
        // 移除末尾多余的逗号并换行
        if (sb.charAt(sb.length() - 1) == ',') {
            sb.setLength(sb.length() - 1);
        }
        sb.append('\n');
        return sb.toString();
    }
    //

    public static String getCoopertationLevelsReport(
            double[][] coopertationLevels, String horizontalName,
            String verticalName, int L1, int L2) {
        StringBuilder sb = new StringBuilder();
        float ALLPDCooLevel = 0.f;
        float CooLevel2 = 0.f;
        float CooLevel3 = 0.f;
        float CooLevel4 = 0.f;
        for (int i = 0; i < L1; i++) {
            for (int j = 0; j < L2; j++) {
                ALLPDCooLevel += coopertationLevels[i][j];
                if (i == 0)
                    CooLevel2 += coopertationLevels[i][j];
                if (j == 0)
                    CooLevel3 += coopertationLevels[i][j];
                if (i == j)
                    CooLevel4 += coopertationLevels[i][j];
            }
        }
        ALLPDCooLevel = ALLPDCooLevel / (L1 * L2);
        CooLevel2 = CooLevel2 / L2;
        CooLevel3 = CooLevel3 / L1;
        CooLevel4 = CooLevel4 / (Math.min(L1, L2));
        sb.append("����ƽ������ˮƽ��" + ALLPDCooLevel + "\r\n");
        sb.append("��һ��ƽ������ˮƽ��" + CooLevel2 + "\r\n");
        sb.append("��һ��ƽ������ˮƽ��" + CooLevel3 + "\r\n");
        sb.append("���ϵ����¶Խ���ƽ������ˮƽ��" + CooLevel4 + "\r\n");
        sb.append("ÿ��" + horizontalName + ":��0����1.0," + STEP_LENGTH
                + "Ϊ�����\r\nÿ��" + verticalName + ":��0����1.0," + STEP_LENGTH
                + "Ϊ���\r\n");
        sb.append(ArrayUtils.getTwoDeArrayString(coopertationLevels));
        return sb.toString();
    }
    
    /**
     * ���ɵ�����rʵ������ĺ����������ı��ļ�
     */
    public static String getCoopertationLevelsReport2(
            double[][] coopertationLevels, String horizontalName,
            String verticalName,float a_add,float a_sub, float a_addMax, float a_subMax, int L1, int L2,float stepLength1,float stepLength2) {
        StringBuilder sb = new StringBuilder();

        sb.append("ÿ��" + horizontalName + ":��"+a_add+"����"+a_addMax+"," + stepLength1
                + "Ϊ�����\r\nÿ��" + verticalName + ":��"+a_sub+"����"+a_subMax+"," + stepLength2
                + "Ϊ���\r\n");
        sb.append(ArrayUtils.getTwoDeArrayString(coopertationLevels));
        return sb.toString();
    }
    
   
    public static String getCoopertationLevelsReport3(
            String[][] type) {
        StringBuilder sb = new StringBuilder();

        
        sb.append(ArrayUtils.getTwoString(type));
        return sb.toString();
    }

}
