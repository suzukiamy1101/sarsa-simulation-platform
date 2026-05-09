package com.example.sarsasimulationplatform.entity;

import com.example.sarsasimulationplatform.graphic.Painter;
import com.example.sarsasimulationplatform.gui.DebugWindow;
import org.json.JSONObject;
import com.example.sarsasimulationplatform.rule.*;
import com.example.sarsasimulationplatform.utils.Reporter;
import com.example.sarsasimulationplatform.utils.Snapshot;
import com.example.sarsasimulationplatform.utils.WorldDetail;

import javax.swing.*;
import java.awt.*;
//import java.awt.event.WindowAdapter;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;

import static com.example.sarsasimulationplatform.test.Test.*;

public class SpatialPDGame implements Reporter, JsonEntity {

    private boolean recordSnapShoot;

    public DataPrinter dataPrinter = new DataPrinter();

    private World world;
    private Map<String, Object> param = new HashMap<>();
    private GamblingRule gr;
    private LearningPattern learningPattern;
    private MigrationPattern migrationPattern;
    private StrategyPattern strategyPattern;
    private NeighbourCoverage neighbourCoverage;
    private EvolutionPattern evolutionPattern;
    private float d0;
    
    private float pi;
    
    private int turn;
    
    private int noChangeTurn;
   
    private boolean isFinished;
    
    private int MODE=0;
   
    private Reporter reporter;
   
    private Map<Integer, WorldDetail> worldDetailHistory = new HashMap<>();
  
    private Map<Integer, Snapshot> snapshotMap = new HashMap<>();
   
    private float finalPartCoopLevel =0;

    public SpatialPDGame() {
        world = new World();
        this.recordSnapShoot = true;
        this.reporter = this;
    }

    /**
     * @param recordSnapShoot 
     */
    public SpatialPDGame(boolean recordSnapShoot) {
        world = new World();
        this.recordSnapShoot = recordSnapShoot;
        this.reporter = this;
    }

    public SpatialPDGame(boolean recordSnapShoot, Reporter reporter) {
        world = new World();
        this.recordSnapShoot = recordSnapShoot;
        this.reporter = reporter;
    }

    public void setReporter(Reporter reporter) {
        this.reporter = reporter;
    }
   
    public void done() {
        if (!isFinished) {
            isFinished = true;
            // globalCooperationLevelHistory.put(turn,
            // world.getGlobalCooperationLevel());
            worldDetailHistory.put(turn, world.getWorldDetail());
            recordSnapshoot();
            
        }
    }
   
    public void done(int lastPartTurns) {
        if (!isFinished) {
            isFinished = true;
            // globalCooperationLevelHistory.put(turn,
            // world.getGlobalCooperationLevel());
            worldDetailHistory.put(turn, world.getWorldDetail());
            recordSnapshoot();
            this.setlastPartTurnsCooperationLevel(lastPartTurns);
        }
    }

    // 替换 entity/SpatialPDGame.java 中的同名方法
    public void setlastPartTurnsCooperationLevel(int lastPartTurns){
        int size = worldDetailHistory.keySet().size();

        ArrayList<Integer> keyList = new ArrayList<>();
        keyList.addAll(worldDetailHistory.keySet());
        Collections.sort(keyList);

        // 【核心修复】：取 实际记录数(size) 和 要求步数(lastPartTurns) 中较小的一个
        // 这样即使 size 小于 100，也不会导致数组越界
        int count = Math.min(size, lastPartTurns);

        if (count <= 0) {
            this.finalPartCoopLevel = world.getGlobalCooperationLevel();
        } else {
            float totalCoop = 0;
            // 计算最后 count 步的平均值
            for(int i = 0; i < count; i++){
                // 安全获取倒数第 i+1 个记录
                WorldDetail wd = worldDetailHistory.get(keyList.get(size - 1 - i));
                totalCoop = totalCoop + wd.globalCooperationLevel;
            }
            this.finalPartCoopLevel = totalCoop / count;
        }
    }
    
    

    public float getCooperationLevel() {
        return world.getGlobalCooperationLevel();
    }

    // float averageNeighbourNum = 0;
    public Image getCurrentPicture() {
        return Painter.getPDGameImage(400, 400, world);
    }

    public Map<Integer, Snapshot> getSnapshootMap() {
        return snapshotMap;
    }

    /**
     * 
     *
     * @param pi             
     * @param qi              
     * @param learningPattern 
     * @param migratePattern  
     */
    public void initSpatialPDGame(int L, float d0, float R, float S, float T,
                                  float P, float pi, float qi, 
                                  LearningPattern learningPattern, MigrationPattern migratePattern,
                                  StrategyPattern strategyPattern, NeighbourCoverage neighbourCoverage
                                  ) {
	 
    	world.init_world(L, d0, strategyPattern, neighbourCoverage);
        gr = new GamblingRule(R, S, T, P);
        world.init_GamblingRule(gr);
       
        this.d0 = d0;
        this.pi = pi;
                 
        this.learningPattern = learningPattern;
        this.migrationPattern = migratePattern;
        this.strategyPattern = strategyPattern;
        this.neighbourCoverage = neighbourCoverage;
       
        turn = 0;
        noChangeTurn = 0;
        isFinished = false;
        snapshotMap.clear();
        worldDetailHistory.clear();
        param.clear();

        param.put("L", world.getLength());
        param.put("d0", this.d0);
        param.put("pi", this.pi);
           
        param.put("gr", this.gr);
        param.put("learn",this.learningPattern);
        param.put("migrate",this.migrationPattern);
        param.put("strategy",this.strategyPattern);
        param.put("neighbour",this.neighbourCoverage);
        param.put("evolute", this.evolutionPattern);
        System.out.println(this);
    }

    public void initSpatialPDGame(int L, float d0, float Dr, float Dg,
                                  float pi, float qi, float w, LearningPattern learningPattern,
                                  MigrationPattern migratePattern, StrategyPattern strategyPattern,
                                  NeighbourCoverage neighbourCoverage, EvolutionPattern evolutionPattern,float imateNoise,float moveNoise) {

        initSpatialPDGame(L, d0, 1, -Dr, 1 + Dg, 0, pi, qi, learningPattern,
                migratePattern, strategyPattern, neighbourCoverage);

    }

   
    public void initSpatialPDGame(int L, float d0, float r, float pi, 
            LearningPattern learningPattern,
            MigrationPattern migratePattern, StrategyPattern strategyPattern,
            NeighbourCoverage neighbourCoverage,int MODE, int model) {

    	 world.init_world(L, d0, strategyPattern, neighbourCoverage);
        // 初始化所有个体的 PreState 和 SARSA类型
        for (Individual in : world.getIndividualList()) {
            // 初始状态计算
            int s0 = in.calculateCurrentState(world, com.example.sarsasimulationplatform.test.Test.stateMode);
            in.setPreState(s0);
            // 设置SARSA类型
            SarsaType sarsaType = switch (model) {
                case 0 -> SarsaType.SARSA;
                case 1 -> SarsaType.EXPECTED_SARSA;
                case 2 -> SarsaType.QLEARNING;
                default -> SarsaType.SARSA;
            };
            in.setSarsaType(sarsaType);
        }
    	 gr = new GamblingRule(r);               
         world.init_GamblingRule(gr);             
                                   
         this.d0 = d0;
         this.pi = pi;
         this.MODE=MODE;
        
         this.learningPattern = learningPattern;
         this.migrationPattern = migratePattern;
         this.strategyPattern = strategyPattern;
         this.neighbourCoverage = neighbourCoverage;
         turn = 0;
         noChangeTurn = 0;
         isFinished = false;
         snapshotMap.clear();
         worldDetailHistory.clear();
         param.clear();

         param.put("L", world.getLength());
         param.put("d0", this.d0);
         param.put("pi", this.pi);
       
         param.put("gr", this.gr);
         param.put("learn", this.learningPattern);
         param.put("migrate", this.migrationPattern);
         param.put("strategy", this.strategyPattern);
         param.put("neighbour",this.neighbourCoverage);
       
         System.out.println(this);
    }      

    private void recordSnapshoot() {
        if (recordSnapShoot) {
            snapshotMap.put(turn, world.getSnapshot(1));//getCurrentPicture());
            //reporter.report("snapshot at turn " + turn);
        }
    }

    
    public void run(int turnNum) {
        run(turnNum, new SampleCheck() {
            final int[] ids = {1, 2, 3, 4, 5, 6,10,20,30,40,50};

            @Override
            public boolean isWorldDetailHistorySampleTurn(int turn) {
                // TODO Auto-generated method stub
              /*
            	if (Arrays.binarySearch(ids, turn) >= 0) {
                    return true;
                } else if ((turn) % 100 == 0) {
                    return true;
                }
                return false;
                */
            	return true;
            }

            @Override
            public boolean isSnapshootSampleTurn(int turn) {
                // TODO Auto-generated method stub
                if (Arrays.binarySearch(ids, turn) >= 0) {
                    return true;
                } else {
                    int i = 1;
                    while (turn > Math.pow(10, i)) {
                        i++;
                    }
                    if (turn == Math.pow(10, i)) {
                        return true;
                    }
                }
                return false;
            }

        });
    }
    // 0: Cooperate, 1: Defect
    private int selectActionEpsilonGreedy(Individual in, int state) {
        double epsilon = 0.02; // 或从 Test.java 读取
        if (new Random().nextFloat() < epsilon) {
            return new Random().nextInt(2); // 随机选 0 或 1
        } else {
            // 查表选 Q 值大的
            double qC = in.getQTable()[state][0];
            double qD = in.getQTable()[state][1];
            if (qC > qD) return 0; // C
            else if (qD > qC) return 1; // D
            else return new Random().nextInt(2); // 相等则随机
        }
    }

    /**
     * 
     *
     * @param turnNum     
     * @param sampleCheck 
     */
    public void run(int turnNum, SampleCheck sampleCheck) {

        if (!isFinished) {
            int cumulativeTurnNum = 0;           
            
            if (turn == 0) {
                // globalCoopertationLevelHistory.clear();
                worldDetailHistory.clear();
                snapshotMap.clear();
                noChangeTurn = 0;
                
                world.setNeighbours();//设置邻居关系

                worldDetailHistory.put(turn, world.getWorldDetail());

                recordSnapshoot();

            }
 
            //每个时间步执行的逻辑
            while (cumulativeTurnNum < turnNum ) {
            	
            	world.resetConvertion();//重置策略转换以及移动转换
            	
            	turn++;
                
            	cumulativeTurnNum++;
            	
//            	if(turn % 10000==0) System.out.println("************* turn="+turn);

                // 1. 打乱个体顺序
                Collections.shuffle(world.getIndividualList());

                if (MODE == 0) { // (1) 同步策略更新
                    // 第一步：博弈（计算所有人的收益 R）
                    for (Individual in : world.getIndividualList()) {
                        gambleIndividual(in);
                    }

                    // 第二步：SARSA 更新 Q 表 (同时预选下一步动作)
                    // 需要先存起来，因为是同步更新，不能马上改变策略
                    Map<Integer, Integer> nextActionsMap = new HashMap<>();

                    for (Individual in : world.getIndividualList()) {
                        // 1. 获取当前状态 S (基于上一轮策略) 和 上一步动作 A
                        int state = in.getPreState();
                        int action = (in.getStrategy() > 0.5f) ? 0 : 1; // 0:C, 1:D

                        // 2. 获取收益 R
                        float reward = in.getAccumulatedPayoff();

                        // 3. 观察新状态 S' (基于当前邻居情况)
                        int nextState = in.calculateCurrentState(world, com.example.sarsasimulationplatform.test.Test.stateMode);

                        // 4. 基于 S' 选择下一步动作 A' (Epsilon-Greedy)
                        int nextAction = selectActionEpsilonGreedy(in, nextState);
                        nextActionsMap.put(in.id, nextAction); // 暂存 A'

                        // 5. SARSA 更新: Q(S, A) <- R + gamma * Q(S', A')
                        in.updateQValueFlexible(state, action, reward, nextState, nextAction);

                        // 6. 为下一轮做准备：记录 S' 为新的 PreState
                        in.setPreState(nextState);
                    }

                    // 第三步：策略模仿 (混入比例 q, 即变量 pi) + 应用新策略
                    for (Individual in : world.getIndividualList()) {
                        int sarsaNextAction = nextActionsMap.get(in.id);

                        // 混入模仿学习 (pi = q)
                        if (new Random().nextFloat() < this.pi) {
                            // 模仿邻居中最优的
                            Individual bestNeighbor = findBestNeighbor(in);
                            if (bestNeighbor != null) {
                                in.setStrategy(bestNeighbor.getStrategy());
                            }
                            // 注意：如果模仿了，策略就变成了邻居的，覆盖掉 SARSA 选的
                        } else {
                            // 执行 SARSA 选出的动作
                            in.setStrategy(sarsaNextAction == 0 ? 1.0f : 0.0f); // 0->C(1.0), 1->D(0.0)
                        }
                    }

                } else if (MODE == 1) { // (2) 异步策略更新 (Asynchronous)
                    // 异步通常是随机选一个个体执行全套流程
                    Individual in = world.getIndividualList().get(0); // 这里的 List 已经被 shuffle 过了，取第一个就是随机

                    // 1. 博弈 (为了拿到当前收益，需要和邻居算一下)
                    gambleIndividual(in);

                    // 2. SARSA 更新
                    int state = in.getPreState();
                    int action = (in.getStrategy() > 0.5f) ? 0 : 1;
                    float reward = in.getAccumulatedPayoff();

                    int nextState = in.calculateCurrentState(world, com.example.sarsasimulationplatform.test.Test.stateMode);
                    int nextAction = selectActionEpsilonGreedy(in, nextState); // A'

                    // Update Q
                    in.updateQValueFlexible(state, action, reward, nextState, nextAction);
                    in.setPreState(nextState); // 更新记录

                    // 3. 策略应用 (含模仿)
                    if (new Random().nextFloat() < this.pi) {
                        Individual bestNeighbor = findBestNeighbor(in);
                        if (bestNeighbor != null) in.setStrategy(bestNeighbor.getStrategy());
                    } else {
                        in.setStrategy(nextAction == 0 ? 1.0f : 0.0f);
                    }
                }
            }
        }

    }

    // 新增的异步更新辅助方法
    public void migrateIndividual(Individual in, WorldInfo world) {

        Seat currentSeat = in.getSeat();

        //    System.out.print(in.getID()+""+in.getSeat()+in.getStrategy()+":");

        int currentState = in.calculateCurrentState(world,stateMode);
        in.setPreState(currentState);//令 前一步状态s = 当前状态s’

        // 获取可用动作（周围空座位 + 当前座位）
        ArrayList<Seat> availableSeats = world.get4EmptySeatAround(currentSeat);
        availableSeats.add(currentSeat); // 当前座位也视为一个选择

        //  System.out.println("availableSeats:"+availableSeats+"...");

        // 将空位信息转化为方向
        List<Integer> availableDirections = in.getAvailableDirections(currentSeat, availableSeats, world.getLength());

        //   System.out.println("availableDirections:"+availableDirections);

        // ϵ-greedy 策略选择动作
        int action = getAction(in,availableDirections, currentState);
        in.setPreAction(action);//记录前一动作a

        //System.out.println("|action:"+action);

        // 根据动作选择目标座位
        Seat selectedSeat = getTargetSeat(action,availableSeats,currentSeat,world.getLength());

        //System.out.println("currentSeat:"+currentSeat+" selectedSeat:"+selectedSeat);

        // 执行迁移
        in.moveTo(selectedSeat,true);
        // 返回迁移后的目标座位
        //System.out.println("new seat:"+in.getSeat());
    }

    private int getAction(Individual in,List<Integer> availableDirections, int currentState) {
        final float EPSILON = 0.02f;  // 探索率
        Random random = new Random();
        
        if (random.nextFloat() < EPSILON) {
            // 随机选择一个可用方向（探索）
            int randomIndex = random.nextInt(availableDirections.size()); // 随机选择一个索引  
           // System.out.println("randomIndex="+randomIndex+":"+availableDirections);
            return availableDirections.get(randomIndex); // 返回对应的方向
        } else {
            return in.chooseBestAction(currentState, availableDirections);
        }
    }

    /**
     * 根据动作选择目标座位。
     *
     * @param action 动作（0、1、2、3、4）
     */
    public Seat getTargetSeat(int action, ArrayList<Seat> availableSeats,Seat currentSeat, int gridSize) {
        int x = currentSeat.seat_i;
        int y = currentSeat.seat_j;
        switch (action) {
            case 0: // 不动
                break;
            case 1: // 上
                y = y-1;
                break;
            case 2: // 下
                y = y+1;
                break;
            case 3: // 左
                x = x-1;
                break;
            case 4: // 右
                x = x+1;
                break;
        }
//            System.out.println("x:"+x+" y:"+y);

        // 周期性边界条件修正
        x = (x + gridSize+ gridSize) % gridSize; // 处理 x 超出边界的情况
        y = (y + gridSize+ gridSize) % gridSize; // 处理 y 超出边界的情况

        //  查找目标座位
        Seat targetSeat = null;
        for (Seat seat : availableSeats) {
            if (seat.seat_i == x && seat.seat_j == y) {
                targetSeat = seat;
                break;
            }
        }
        return targetSeat;
    }
    //结束

    private void gambleIndividual(Individual in) {

        in.resetAccumulatedPayoff();  // 重置本轮累计收益
        in.clearLastTurnInfo();       // 清除上一轮信息

        ArrayList<Seat> seatAround = world.get4OccupiedSeatAround(in.getSeat());
        // 获取当前时刻的邻居座位（不考虑邻居是否被记录）
        //System.out.print(in.getID()+"="+in.getStrategy()+"|");
        for (Seat s : seatAround) {
            Individual neighbour = s.getOwner();
            // 直接进行博弈（无需检查邻居关系）
            in.gamble(neighbour, gr);  // 只计算当前个体(in)的收益 
         //   System.out.print(neighbour.getID()+"="+neighbour.getStrategy()+","+neighbour.getAccumulatedPayoff()+""+neighbour.getSeat()+";");
        }
        //System.out.println();
        //System.out.println(in.getID()+": payoff="+in.getAccumulatedPayoff()+"|"+in.getSeat()); 
    }


    // 更新 Q 值
    private void updateQValue(Individual in, WorldInfo world) {
        float reward = in.getAccumulatedPayoff();

        double[][] qTable = in.getQTable();

        // 获取前一步状态和动作;
        int preState = in.getPreState();//s
        int preAction = in.getPreAction();//a
   
        // 获取当前状态
        int currentState = in.updateCurrentState(world, com.example.sarsasimulationplatform.test.Test.stateMode);//s'

        // 获取可用动作（周围空座位 + 当前座位）
//        ArrayList<Seat> availableSeats = world.getEmptySeatAround(in.getSeat());
//        availableSeats.add(in.getSeat()); // 当前座位也视为一个选择

        int currentAction = in.chooseBestAction1(currentState);//a'

        // 更新 Q 值
//        System.out.println(in.getID()+","+in.getStrategy()+"|s="+preState+",a="+preAction+",r="+reward+",s'="+currentState+",a'="+currentAction);
//        for (double[] row : qTable) { // 遍历每一行
//            for (double element : row) { // 遍历每一行中的每个元素
//                System.out.print(element + " ");
//            }
//            System.out.println(""); // 每行结束后换行
//        }
       
        qTable[preState][preAction] = (1 - ALPHA) * qTable[preState][preAction]
                + ALPHA * (reward + GAMMA * qTable[currentState][currentAction]);
        
//        for (double[] row : qTable) { // 遍历每一行
//            for (double element : row) { // 遍历每一行中的每个元素
//                System.out.print(element + " ");
//            }
//            System.out.println(); // 每行结束后换行
//        }
    }
    private void updateQValues(Individual in) {
        // 计算迁移后状态
        int nextState = in.calculateCurrentState(this.world,stateMode);

        // 获取迁移前状态和动作
        int preState = in.getPreMigrationState();
        int action = in.getChosenAction();

        // 更新Q值
        float reward = in.getAccumulatedPayoff();
        in.updateQValue(preState, action, reward, nextState);
    }

    private void updateStrategyIndividual(Individual in,int MODE) {
        // best-take-over规则
        Individual bestNeighbor = findBestNeighbor(in);
        
       // System.out.println(in.getID()+"("+in.getAccumulatedPayoff()+")learn "
        //      +bestNeighbor.getID()+"("+bestNeighbor.getAccumulatedPayoff()+")");
        if (bestNeighbor != null) {
        	  in.setNextStrategy(bestNeighbor.getStrategy());
            if(MODE==1)in.updateStrategy();//异步时立刻更新
        }
    }
    

    private Individual findBestNeighbor(Individual current) {
    	//BTO
        ArrayList<Seat> neis = world.get4OccupiedSeatAround(current.getSeat());
        ArrayList<Individual> neighbors = new ArrayList<Individual>();
        neighbors.add(current);
        for(Seat seat : neis) {
        	neighbors.add(seat.getOwner());
        }
//        for(Individual indi : neighbors) {
//        	System.out.print(indi.getAccumulatedPayoff()+",");
//        }
        ArrayList<Individual> bests = new ArrayList<Individual>();
        Individual best = neighbors.get(0);
        bests.add(neighbors.get(0));
        for (int i=1; i<neighbors.size();i++) {
            if (neighbors.get(i).getAccumulatedPayoff() > best.getAccumulatedPayoff()) {
                best = neighbors.get(i);
                bests.clear();
                bests.add(best);
            }else if(neighbors.get(i).getAccumulatedPayoff() == best.getAccumulatedPayoff()) {
            	best = neighbors.get(i);
            	bests.add(best);
            }
        }
       // System.out.println("|"+bests.get(0).getAccumulatedPayoff());
        if(bests.size()==1) return bests.get(0);
        else return bests.get(new Random().nextInt(bests.size()));

    	//Fermi
//    	ArrayList<Seat> neis = world.get4OccupiedSeatAround(current.getSeat());
//        ArrayList<Individual> neighbors = new ArrayList<Individual>();
//        for(Seat seat : neis) {
//        	neighbors.add(seat.getOwner());
//        }
//    	if(neighbors.size()==0)return null;
//    	int rand = new Random().nextInt(neighbors.size());
//    	//System.out.print("rand="+rand);
//        Individual y = neighbors.get(rand);
//        float noise = 0.1f;
//        double imitatePosibility = 0;
//        imitatePosibility = 1 / (1 + Math.exp((current.getAccumulatedPayoff()
//        		- y.getAccumulatedPayoff()) / noise));
//        //System.out.println(";x="+current.getAccumulatedPayoff()+",y="
//        //		+y.getAccumulatedPayoff()+";rate="+imitatePosibility);
//        if (new Random().nextDouble() < imitatePosibility) return y;
//        else return null;
    }


    public String getlastType(){
    	if(Math.abs(this.finalPartCoopLevel-0)<=0.01) return "D";
    	else if(Math.abs(this.finalPartCoopLevel-1)<=0.01) return "C";
    	else return "M";
    }
    
     public float getlastPartTurnsCooperationLevel(){
    	
    	return this.finalPartCoopLevel;
    }

    public int getTurn() {
        return turn;
    }

    public World getWorld() {
        return world;
    }

    public Map<String, Object> getParam() {
        return param;
    }

    @Override
    public String toString() {
        DecimalFormat df = new DecimalFormat("0.00");
        StringBuffer sb = new StringBuffer("");
        sb.append('[');
        for (Map.Entry<String, Object> p : param.entrySet()) {
            sb.append(p.getKey());
            sb.append('=');
            if (p.getValue().getClass() == Float.class
                    || p.getValue().getClass() == Double.class) {
                sb.append(df.format(p.getValue()));
            } else {
                sb.append(p.getValue());
            }
            sb.append(", ");
        }
        sb.delete(sb.length() - 2, sb.length());
        sb.append(']');
        return sb.toString();
    }

   
    public void initFromToString(String toString) {
        String s = toString.substring(1, toString.length() - 1);
        param.clear();
        param.put("L", Integer.parseInt(getStringValue(s, "L")));
        param.put("d0", Float.parseFloat(getStringValue(s, "d0")));
        param.put("pi", Float.parseFloat(getStringValue(s, "pi")));
        param.put("mode", Float.parseFloat(getStringValue(s, "mode")));
        GamblingRule gr = new GamblingRule(0);
        gr.initFromToString(getStringValue(s, "gr"));
        param.put("gr", gr);
        param.put("learn",
                LearningPattern.valueOf(getStringValue(s, "learn")));
        param.put("migrate",
                MigrationPattern.valueOf(getStringValue(s, "migrate")));
        param.put("strategy",
                StrategyPattern.valueOf(getStringValue(s, "strategy")));
        param.put("neighbour",
                NeighbourCoverage.valueOf(getStringValue(s, "neighbour")));
    }

    private String getStringValue(String s, String name) {
        s += ",";
        int nameIndex = s.indexOf(name);
        if (nameIndex < 0) {
            return null;
        }
        int start = s.indexOf("=", nameIndex) + 1;
        int end = s.indexOf(",", start);
        String value = s.substring(start, end);
        if (value.contains("[")) {
            end = s.indexOf(",", s.indexOf("]", start));
            value = s.substring(start, end);
        }
        return value;
    }

    @Override
    public void report(String s) {
        // TODO Auto-generated method stub
        System.out.println(s);
    }

    @Override
    public JSONObject getJSONObject() {
        JSONObject jo = new JSONObject();
        for (Map.Entry<String, Object> p : param.entrySet()) {
//            Class<?> type = p.getValue().getClass();
//            if( type.isEnum()){
//                jo.put(p.getKey(), p.getValue().toString());
//            }else{
//                jo.put(p.getKey(),p.getValue());
//            }
            if (p.getValue() instanceof JsonEntity) {
                jo.put(p.getKey(), ((JsonEntity) p.getValue()).getJSONObject());
            } else {
                jo.put(p.getKey(), p.getValue());
            }
        }
        return jo;
    }

    /**
     * ע�⣺ֻ�ָ��˲����б�param
     */
    @Override
    public SpatialPDGame initFromJSONObject(JSONObject jsonObject) {
        param.clear();
        param.put("L", jsonObject.get("L"));
        param.put("d0", jsonObject.get("d0"));
        param.put("pi", jsonObject.get("pi"));
        GamblingRule gr = new GamblingRule(0);
        gr.initFromJSONObject(jsonObject.getJSONObject("gr"));
        param.put("gr", gr);
        param.put("learn",
                LearningPattern.valueOf((String) jsonObject.get("learn")));
        param.put("migrate",
                MigrationPattern.valueOf((String) jsonObject.get("migrate")));
        param.put("strategy",
                StrategyPattern.valueOf((String) jsonObject.get("strategy")));
        param.put("neighbour",
                NeighbourCoverage.valueOf((String) jsonObject.get("neighbour")));
        return this;
    }

   
    @Override
    public SpatialPDGame initFromJSONSource(String source) {
        return initFromJSONObject(new JSONObject(source));
    }

    public interface SampleCheck {
       
        boolean isWorldDetailHistorySampleTurn(int turn);

        boolean isSnapshootSampleTurn(int turn);
    }

    public class DataPrinter {

        public static final String GlobalCooperationLevelString = "Global cooperate level = ";
        public static final String UnderwentTurnPrefix = "underwent ";
        public static final String UnderwentTurnSuffix = " turns";

        public String getJsonString() {
            return getJSONObject().toString();
        }

        
        public String getDetailReport() {
            
        	DecimalFormat df = new DecimalFormat("0.000");
        	
            StringBuilder sb = new StringBuilder();
            ArrayList<Integer> keyList = new ArrayList<>();
            // keyList.addAll(globalCoopertationLevelHistory.keySet());
            // Collections.sort(keyList);
            keyList.addAll(worldDetailHistory.keySet());
            Collections.sort(keyList);

            sb.append(SpatialPDGame.this.toString());
            sb.append("\r\n");
            sb.append(GlobalCooperationLevelString +
                    +world.getGlobalCooperationLevel());
            sb.append("\t");
            sb.append(UnderwentTurnPrefix).append(turn).append(UnderwentTurnSuffix).append("\r\n");
            sb.append("average neigbour num: ").append(world.getAverageNeighbourNum()).append("\r\n");
            sb.append("last part coopLevel : ").append(df.format(finalPartCoopLevel)).append("\r\n");   
            sb.append("turn\tcoopLev\t");

            WorldDetail wd = worldDetailHistory.get(0);
            int strategyNum = 2;
            
            for (int i = 0; i < strategyNum; i++) {
                sb.append("stra" + i + "\t");
            }
            sb.append("CtoD"  + "\t");
            sb.append("DtoC"  + "\t");
            sb.append("StraCha"  + "\t");
            sb.append("neigbour"  + "\t");
            sb.append("isMov"  + "\t");
            sb.append("CMov"  + "\t");
            sb.append("DMov"  + "\t");
            sb.append("\r\n");


            for (Integer i : keyList) {
                sb.append(i);
                sb.append('\t');
                wd = worldDetailHistory.get(i);
                sb.append(df.format(wd.globalCooperationLevel));
                sb.append('\t');
                
                //System.out.println("length="+wd.strategyProportion.length);
                for (int j = 0; j < wd.strategyProportion.length; j++) {
                    sb.append(df.format(wd.strategyProportion[j]));
                    sb.append('\t');
                }
                 sb.append("\r\n");               
            }
            
           // sb.append("\r\n");  
           
           // sb.append("\r\nfinal stragety picture:\r\n");
           // sb.append(world.getIndividualStrategyPicture());
            return sb.toString();
        }

        public float getGlobalCooperationLevelFromDetailReport(String detailReport) {
            int start = detailReport.indexOf(GlobalCooperationLevelString) + GlobalCooperationLevelString.length();
            int end = detailReport.indexOf("\t", start);
            return Float.parseFloat(detailReport.substring(start, end));
        }


        public Integer getUnderwentTurnFromDetailReport(String detailReport) {
            int start = detailReport.indexOf(UnderwentTurnPrefix) + UnderwentTurnPrefix.length();
            int end = detailReport.indexOf(UnderwentTurnSuffix, start);
            return Integer.parseInt(detailReport.substring(start, end));
        }

        public void printPicture() {

            // ����frame
            JFrame frame = new DebugWindow(world);
            // ����frame�Ĵ�С�ͳ�ʼλ��
            frame.setSize(880, 880);
            frame.setLocation(100, 100);
            // ���Ӵ��ڼ����¼���ʹ���ڲ��෽�������ü�������Ĭ��������
//            frame.addWindowListener(new WindowAdapter() {
//
//                // ��д���ڹر��¼�
//                @Override
//                public void windowClosing(WindowEvent arg0) {
//                    System.exit(0);
//                }
//
//            });
            frame.setTitle(this.toString());
            // ��ʾ����
            frame.setVisible(true);
        }

        public String constructFilePath(String base) {
            DecimalFormat df = new DecimalFormat("0.00");
            return base + "\\" + learningPattern + "_$_" + migrationPattern
                    + "_$_" + strategyPattern + "_$_" + neighbourCoverage
                     + "_$_pi=" + df.format(pi);
        }

        public String constructDetailReportFileName(String base) {
            DecimalFormat df = new DecimalFormat("0.00");
            return constructFilePath(base) + "\\" + "gr=("
                    + df.format(gr.getR()) + "," + df.format(gr.getS()) + ","
                    + df.format(gr.getT()) + "," + df.format(gr.getP()) + ")"
                    + "_$_d0=" + df.format(d0) + ".txt";
        }

        public String constructImageFilePath(String base) {
            return constructDetailReportFileName(base).replace(".txt", "");
        }

    }

    public static void main(String[] args) {
        SpatialPDGame spdg = new SpatialPDGame(true);
        spdg.initSpatialPDGame(5, 1.0f, 0.1f, 0.1f, 1.0f, 0, 1.0f,
                LearningPattern.MAXPAYOFF, MigrationPattern.NONE,
                StrategyPattern.CONTINUOUS, NeighbourCoverage.Von, EvolutionPattern.CDO,0.1f,0.1f);
        System.out.println(spdg.getJSONObject());
        spdg.initFromToString(spdg.toString());
        System.out.println(spdg.getJSONObject());
        spdg.new DataPrinter().printPicture();
    }
}
