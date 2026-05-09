package com.example.sarsasimulationplatform.entity;

import com.example.sarsasimulationplatform.rule.*;
import com.example.sarsasimulationplatform.utils.*;

import java.io.File;
import java.util.*;

import static com.example.sarsasimulationplatform.test.Test.stateMode;

public class World implements WorldInfo, Evoluteble {
	
	public ArrayList<Individual> getIndividualList() {
	    return this.individualList;
	}
	
    private ArrayList<Individual> individualList;
    
    private Seat[][] grid;
    
    private int L;

    //private NeighbourCoverage neighbourCoverage;
    private StrategyPattern strategyPattern;

//    private int[][] strategyGamblingMatrix;
//    private float[][] strategyPayoffMatrix;
    
    private GamblingRule gr ;  

    /**
     * init the world
     *
     * @param length           length of world
     * @param density         density of group
     * @param strategyPattern  
     * @param neighbourCoverage 
     */
    public void init_world(int length, float density,StrategyPattern strategyPattern, NeighbourCoverage neighbourCoverage) {

        if (length > 0 && density >= 0
                && (density < 1.0 || density - 1.0f < 1.0e-5)) {
            L = length;
            this.strategyPattern = strategyPattern;
            individualList = new ArrayList<>();
                      
            initGrid(neighbourCoverage);

            initIndividuals(density, neighbourCoverage.getCoverageVector().size());

            randomAllocateSeat();

            assginIndividualId();
        }

    }
    
 
    public void init_GamblingRule(GamblingRule gr ) {

      this.gr=gr;
    }

    
   
    
    public GamblingRule getGamblingRule(){return gr;}

//    private void initMatrix() {
//        int len = strategyPattern.getStrategyNum();
//        strategyGamblingMatrix = ArrayUtils.getIntMatrix(len);
//        strategyPayoffMatrix = ArrayUtils.getFloatMatrix(len);
//    }
//
//    private void clearMatrix() {
//        int len = strategyPattern.getStrategyNum();
//        ArrayUtils.clearIntMatrix(strategyGamblingMatrix, len, len);
//        ArrayUtils.clearFloatMatrix(strategyPayoffMatrix, len, len);
//    }

    private void initGrid(NeighbourCoverage neighbourCoverage) {
        grid = new Seat[L][];
        for (int i = 0; i < L; i++) {
            grid[i] = new Seat[L];
            for (int j = 0; j < L; j++) {
                grid[i][j] = new Seat(i, j);
            }
        }

        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
                grid[i][j].setSeatAroundList(grid, neighbourCoverage);
            }
        }
    }

   
    private void initIndividuals(float d0,int maxNeighbourNum) {


        int num = (int) (d0 * L * L); 
       
        int strategyNum = strategyPattern.getStrategyNum();

        int count = 0;
        for (int i = 0; i < strategyNum; i++) {
            //strategySample[i] = 0 + i / (float) (strategyNum - 1);
            for (int j = 0; j < num / strategyNum; j++) {
                this.individualList.add(new Individual(strategyPattern.getStrategySample(i),maxNeighbourNum));
                count++;
            }
        }
        
        if (count < num) {
            for (int i = 0; i < strategyNum; i++) {
            	this.individualList.add(new Individual(strategyPattern.getStrategySample(i),maxNeighbourNum));
                    count++;
                if (count >= num) {
                    break;
                }
            }
        }
    }

   
    private void randomAllocateSeat() {
        int i = 0;
        
        for (Iterator<Individual> e = individualList.iterator(); e.hasNext(); ) {
            getSeat(i).setOwner(e.next());
            i++;
        }
        
        for (i = 0; i < L * L; i++) {
            swapSeat(getSeat(i),
                    getSeat((int) (RandomUtil.nextFloat() * L * L)));
        }
    }

    private void assginIndividualId() {
        int inId = 0;
        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
                Individual in;
                if ((in = grid[i][j].getOwner()) != null) {
                    in.setId(++inId);
                }
            }
        }
    }

  
    private void swapSeat(Seat seat1, Seat seat2) {
        Individual tmp = seat1.getOwner();
        seat1.setOwner(seat2.getOwner());
        seat2.setOwner(tmp);
    }

    public int getW() { return this.L; }
    public int getH() { return this.L; }

    // 必须在 World 类里面
    public double calculateCooRate() {
        if (this.individualList == null || this.individualList.isEmpty()) {
            return 0.0;
        }

        int cooCount = 0;
        for (Individual individual : this.individualList) {
            // 确保你的 Individual 类里 getStrategy() 返回 1 代表合作
            if (individual.getStrategy() == 1) {
                cooCount++;
            }
        }
        return (double) cooCount / this.individualList.size();
    }

   
    public Seat getSeat(int loc) {
        int i = loc / L;
        int j = loc % L;
        return grid[i][j];
    }
    
    public Seat getSeat(int i,int j){
    	
    	 return grid[i][j];
    }

    @Override
    public int getLength() {
        return L;
    }

    public Individual getIndividual(int i, int j) {
        return grid[i][j].getOwner();
    }

    /**
     * 所有个体两两博弈且累积收益
     *
     * @param gr 博弈矩阵参数
     */
    public void gambling(GamblingRule gr) {

        Individual neighbour;
        ArrayList<Seat> seatAround;
        
        for (Individual in : individualList) {
            in.resetAccumulatedPayoff();
            in.clearLastTurnInfo();
        }

        for (Individual in : individualList) {

            seatAround = get4OccupiedSeatAround(in.getSeat());
            //System.out.println("game neiber:"+seatAround.size());
            for (Seat s : seatAround) {
                neighbour = s.getOwner();
                if (!in.hasNeighbour(neighbour)) {
                        in.addNeighbour(neighbour);
                        neighbour.addNeighbour(in);
                        in.gamble(neighbour, gr);
                        neighbour.gamble(in, gr);
                }
            }
        }
    }
    
    
    public void setNeighbours() {

        Individual neighbour;
        ArrayList<Seat> seatAround;
        
        for (Individual in : individualList) {
            in.resetAccumulatedPayoff();
            in.clearLastTurnInfo();
        }

        for (Individual in : individualList) {

            seatAround = get4OccupiedSeatAround(in.getSeat());
           // System.out.println("id:"+in.getID()+","+seatAround.size());
            for (Seat s : seatAround) {
                neighbour = s.getOwner();
                if (!in.hasNeighbour(neighbour)) {
                        in.addNeighbour(neighbour);
                        neighbour.addNeighbour(in);
                }
            }
        }
//        for(Individual in : individualList) {
//        	System.out.print("id="+in.getID()+":");
//        		for (Individual nei : in.getNeighbours()) {
//        			System.out.print(nei.getID()+",");
//                }
//        	System.out.println(".");
//        }	
     }
    
    /**
     * 所有个体计算并设置当前状态
     */
    public void setCurrentState() {
        int states[] = {0,0,0,0};
        for (Individual in : individualList) {
        	int state = in.calculateCurrentState(this,stateMode);
        	states[state]++;
        }
        //可以在此处统计状态
    }
    
    /**
     * 所有个体计算并设置当前动作
     */
    public void calAction() {
        int actions[] = {0,0,0,0};
        int action = -1;
        for (Individual in : individualList) {  	
        	action = in.calculateAction(this);   
            actions[action]++;
            if(action>3 ||action<0) System.out.println("wrong action!:"+action);
        }
      //可以在此处统计动作选择   
    }
    
    
    /**
     * 所有个体设置策略strategy
     */
    public void setAllStrategy() {
        
        for (Individual in : individualList) {  	
        	int action = in.getChosenAction();   
            //a0=C+Move,a1=D+Move,a2=C+Stay,a3=D+Stay
            
            if( action==0 || action==2 ) {            	   
            	in.setNextStrategy(1.0f);
            }
            else if( action==1 || action==3 ) {
            	in.setNextStrategy(0.0f);
            }
            else System.out.println("wrong action!:"+action);
        }
      //可以在此处统计动作选择   
    }
    
    /**
     * 更新所有个体的Q值
     */
    public void updateAllIndividualsQValues() {
        for (Individual ind : individualList) {
            // 获取迁移后的新状态
            int nextState = ind.calculateCurrentState(this,stateMode);
            // 获取迁移前的状态和动作
            int preState = ind.getPreMigrationState();
            int action = ind.getChosenAction();
            // 获取互动阶段的收益作为奖励
            float reward = ind.getAccumulatedPayoff();
            // 更新Q值
            ind.updateQValue(preState, action, reward, nextState);
        }
    }
    
    /**
     * 所有个体将当前状态设置为前状态
     */
    public void setPreviousState() {
        for (Individual in : individualList) {  	
        	in.setPreMigrationState();
        } 
    }
    
    public void resetConvertion() {
       //将所有个体是否发生迁移，是否策略更新设置为初始状态
    	for (Individual in : individualList) {
            in.setMoved(false);
            in.setConvertType(0); 
            in.setDmoved(false);
            in.setCMoved(false);
        }
    }
   
    public float evolute(EvolutionPattern evolutionPattern,
                         float pi, float qi, LearningPattern learningPattern,
                         MigrationPattern migrationPattern) {
    	//ÿ���ݻ�ǰ��������Ĳ���ת��״̬��Ǩ��״̬����
    	for (Individual in : individualList) {
    		in.setMoved(false);
    		in.setConvertType(0); 
    		in.setDmoved(false);
    		in.setCMoved(false);
    	}
    	
    	
        int change = evolutionPattern.evolute(this, pi, qi, learningPattern, migrationPattern);
        
        return change / (float) individualList.size();
    }

    @Override
    public void learning(float pi, LearningPattern learningPattern) {
      
    	for (Individual in : individualList) {
            if (RandomUtil.nextFloat() < pi) {//每个个体按照pi概率执行模型
            	//System.out.println(in.getID()+":leanring...");
                in.learnFromNeighbours(learningPattern);     
            }
    	}
    }

    @Override
    public void migrate(MigrationPattern migrationPattern) {
    	
    	if( migrationPattern.equals(MigrationPattern.NONE)) return;  
    	
    	Collections.shuffle(individualList);//打乱移动次序
             
        for (Individual in : individualList) {          
            	int action = in.getChosenAction();
            	//a0=C+Move,a1=D+Move,a2=C+Stay,a3=D+Stay
            	if( action==0 ||action==1 )
                in.imigrate(this, migrationPattern);                    
        }        
    }

    @Override
    public int updateIndividualStrategy() {
        int change = 0;
        for (Individual in : individualList) {
        	float preStrategy = in.getStrategy();
        	float newStrategy = in.getNextStrategy();
            
        	if(Math.abs(newStrategy-0)<0.01&&Math.abs(preStrategy-1)<0.01)  in.setConvertType(-1);
            else if(Math.abs(newStrategy-1)<0.01&&Math.abs(preStrategy-0)<0.01)  in.setConvertType(1);
            else  in.setConvertType(0);       	

            if (in.updateStrategy()) {            
                change++;
            }
        }

        return change;
    }

    @Override
    public float getSeatDefectionLevel(Seat s) {
        ArrayList<Seat> seatAround = getOccupiedSeatAround(s);
        return seatAround.size() - getSeatCooperationLevel(s);
    }

    @Override
    public float getSeatCooperationLevel(Seat s) {
        ArrayList<Seat> seatAround = getOccupiedSeatAround(s);
        // int n = 0;
        float seatCooperateLevel = 0.f;
        // Individual in;
        for (Seat sa : seatAround) {
        	
        	  seatCooperateLevel += sa.owner.getStrategy();
            // n++;
        }
        return seatCooperateLevel;
    }
    
    public float getSeatPayoff(Seat s) {
    	//if (s.owner==null) System.out.println(s);
        ArrayList<Seat> seatAround = getOccupiedSeatAround(s);
        // int n = 0;
        float seatPayoff = 0.f;
        // Individual in;
        for (Seat sa : seatAround) {
        	
        	seatPayoff+= gr.getPayOff(s
        			.owner
        			.getStrategy(),
        			sa.owner.getStrategy());
            
            // n++;
        }
        return seatPayoff;
    }
    
    public float getSeat4Payoff(Seat s) {
    	//if (s.owner==null) System.out.println(s);
        ArrayList<Seat> seatAround = get4OccupiedSeatAround(s);
        //System.out.println(seatAround.size());
        // int n = 0;  
        float seatPayoff = 0.f;
        // Individual in;
        for (Seat sa : seatAround) {
        	
        	seatPayoff+= gr.getPayOff(s
        			.owner
        			.getStrategy(),
        			sa.owner.getStrategy());
            
            // n++;
        }
        return seatPayoff;
    }

    // ArrayList<Seat> seatAround = new ArrayList<>();

    
    public ArrayList<Seat> getSeatAround(Seat s, Predicate<Seat> test) {
        if (s != null) {
            return s.getSeatAround(test);
        }
        return null;
    }
    
    public ArrayList<Seat> get4SeatAround(Seat s, Predicate<Seat> test) {
        if (s != null) {
            return s.get4SeatAround(test);
        }
        return null;
    }
    

    @Override
    public ArrayList<Seat> getAllSeatAround(Seat s) {
        return getSeatAround(s, new Predicate<Seat>() {

            @Override
            public boolean test(Seat object) {

                return true;
            }

        });
    }

    @Override
    public ArrayList<Seat> getEmptySeatAround(Seat s) {
        return getSeatAround(s, new Predicate<Seat>() {

            @Override
            public boolean test(Seat object) {
                return object.isEmpty();
            }

        });
    }
    @Override
    public List<Seat> getEmptySeatAbove(Seat seat) {
        return getEmptySeatsInDirection(seat, 0, -1); // 向上: y-1
    }

    @Override
    public List<Seat> getEmptySeatBelow(Seat seat) {
        return getEmptySeatsInDirection(seat, 0, 1); // 向下: y+1
    }

    @Override
    public List<Seat> getEmptySeatLeft(Seat seat) {
        return getEmptySeatsInDirection(seat, -1, 0); // 向左: x-1
    }

    @Override
    public List<Seat> getEmptySeatRight(Seat seat) {
        return getEmptySeatsInDirection(seat, 1, 0); // 向右: x+1
    }

    // 通用方向查询方法
    private List<Seat> getEmptySeatsInDirection(Seat seat, int dx, int dy) {
        List<Seat> emptySeats = new ArrayList<>();
        int L = grid.length;
        int x = (seat.getX() + dx + L) % L; // 周期性边界
        int y = (seat.getY() + dy + L) % L;

        // 检查坐标是否合法且座位为空
        if (isValidCoordinate(x, y) && grid[x][y].isEmpty()) {
            emptySeats.add(grid[x][y]);
        }
        return emptySeats;
    }

    private boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < grid.length && y >= 0 && y < grid[0].length;
    }
    @Override
    public ArrayList<Seat> get4EmptySeatAround(Seat s) {
        return get4SeatAround(s, new Predicate<Seat>() {

            @Override
            public boolean test(Seat object) {
                return object.isEmpty();
            }

        });
    }

    // ArrayList<Seat> emptySeatAround = new ArrayList<>();

    @Override
    public ArrayList<Seat> getOccupiedSeatAround(Seat s) {
        return getSeatAround(s, new Predicate<Seat>() {

            @Override
            public boolean test(Seat object) {
                return !object.isEmpty();
            }

        });
    }
    
    @Override
    public ArrayList<Seat> get4OccupiedSeatAround(Seat s) {
        return get4SeatAround(s, new Predicate<Seat>() {

            @Override
            public boolean test(Seat object) {
                return !object.isEmpty();
            }

        });
    }

    @Override
    public float getGlobalCooperationLevel() {
        float cp = 0;
        for (Individual e : individualList) {
            cp += e.getStrategy();
        }
        return cp / individualList.size();
    }

    @Override
    public WorldDetail getWorldDetail() {
        int i;
        float globalCooperationLevel = 0;
        float globalCtoD = 0;
        float globalDtoC = 0;
        float globalNoChange = 0;
        float globalMoved=0;
        float globalCMoved=0;
        float globalDMoved=0;
        float globalChan =0;
       
        int strategyNum = strategyPattern.getStrategyNum();
        float[] strategyProportion = new float[strategyNum+7];
        for (i = 0; i < strategyNum; i++) {
            strategyProportion[i] = 0;
        }
       
        for (Individual e : individualList) {
            globalCooperationLevel += e.getStrategy();
            for (i = 0; i < strategyNum; i++) {
                if (Math.abs(e.getStrategy() - strategyPattern.getStrategySample(i)) < 1.0e-4) {
                    strategyProportion[i] += 1.0f;
                    break;
                }
            }
            if(e.getConvertType()==-1) globalCtoD++;
            else if(e.getConvertType()==1) globalDtoC++;
            else globalNoChange++;
            
            if(e.isMoved()) globalMoved++;
            if(e.isCMoved()) globalCMoved++;
            if(e.isDmoved()) globalDMoved++;
                    
        }
        float DmovedRate = globalDMoved*1.0f/individualList.size();
        float CmovedRate = globalCMoved*1.0f/individualList.size();
        float AllmovedRate = globalMoved*1.0f/individualList.size();
        //globalQi = globalQi/individualList.size();
        globalCooperationLevel = globalCooperationLevel / individualList.size();
        globalCtoD = globalCtoD *1.0f/ individualList.size();
        globalDtoC = globalDtoC *1.0f/ individualList.size();
        globalChan =(individualList.size()- globalNoChange)*1.0f/individualList.size() ;
     //   globalMoved = globalMoved / individualList.size();
     //   globalCMoved = globalCMoved / individualList.size();
     //   globalDMoved = globalDMoved / individualList.size();
        
        for (i = 0; i < strategyProportion.length-7; i++) {
            strategyProportion[i] = strategyProportion[i]
                    / individualList.size();
        }
        strategyProportion[strategyProportion.length-1] = DmovedRate;
        strategyProportion[strategyProportion.length-2] = CmovedRate;        
        strategyProportion[strategyProportion.length-3] = AllmovedRate;
        strategyProportion[strategyProportion.length-4] = this.getAverageNeighbourNum();
        strategyProportion[strategyProportion.length-7] = globalCtoD;
        strategyProportion[strategyProportion.length-6] = globalDtoC;
        strategyProportion[strategyProportion.length-5] = globalChan;
//        float[][] PM = ArrayUtils.copyFloatMatrix(
//                strategyPayoffMatrix, strategyNum, strategyNum);
//        int[][] GM = ArrayUtils.copyIntMatrix(
//                strategyGamblingMatrix, strategyNum, strategyNum);
//        clearMatrix();
        return new WorldDetail(globalCooperationLevel,
                strategyProportion, null, null);// GM, PM);
    }

    @Override
    public float getAverageNeighbourNum() {
        float ann = 0;
        for (Individual e : individualList) {
            ann += (getAllSeatAround(e.getSeat()).size() - getEmptySeatAround(
                    e.getSeat()).size());
           //  System.out.println("getAverageNeighbourNum "+getAllSeatAround(e.getSeat()).size()
           //  +","+ getEmptySeatAround(
           //  e.getSeat()).size());
        }
        return ann / individualList.size();
    }
    
    public float getCoopAverageNeighbourNum(){
        float ann = 0;
        int cn = 0;
        for (Individual e : individualList) {
        	if(e.getStrategy()>0.99){//说明是合作者
            ann += (getAllSeatAround(e.getSeat()).size() - getEmptySeatAround(
                    e.getSeat()).size());
        	cn ++;
        	}
        }
        if (cn==0) return 0;
        return ann / cn;
    }

    @Override
    public int getPopulationNum() {
        return individualList.size();
    }

    @Override
    public String getIndividualStrategyPicture() {
        StringBuilder sb = new StringBuilder();
        Individual in;
        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
              
            	in = grid[i][j].getOwner();
            	
//            	if(in != null&&this.isMixP){//��������Ⱥ��ͼ����ʾ����
//            		if(in.getStrategy()<0.5&&in.getQi()>0.5)  sb.append(15);
//                  	else if(in.getStrategy()<0.5&&in.getQi()<0.5)  sb.append(16);
//                	else if(in.getStrategy()>0.5&&in.getQi()>0.5)  sb.append(17);
//                 	else   sb.append(18);  
//                }
//            	else 
            	sb.append(in == null ? null : in.getStrategy());
                sb.append('\t');
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    @Override
    public String getIndividualPayoffPicture() {
        StringBuilder sb = new StringBuilder();
        Individual in;
        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
                in = grid[i][j].getOwner();
                sb.append(in == null ? null : in.getAccumulatedPayoff());
                sb.append('\t');
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    @Override
    public String getIndividualAllPicture() {
        StringBuilder sb = new StringBuilder();
        Individual in;
        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
                in = grid[i][j].getOwner();
                sb.append(in == null ? null : in.getJSONObject());
                sb.append('\t');
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    public Snapshot getSnapshot(int type) {
    	if (type==1) return new Snapshot(getIndividualStrategyPicture(), getIndividualAllPicture());
    	else  return new Snapshot(getIndividualAllPicture());
    	
    }

    public void initFromIndividualAllPicture(String individualAllPicture) {

        String[] ss = individualAllPicture.split("\r\n");

        individualList = new ArrayList<>();
        L = ss.length;
        grid = new Seat[ss.length][];

        for (int i = 0; i < ss.length; i++) {
            String[] ss2 = ss[i].split("\t");
            grid[i] = new Seat[ss2.length];
            for (int j = 0; j < ss2.length; j++) {
                //System.out.println(">>>>>>>>>>>>>>>>>"+ss2[j]);
                Individual in = new Individual(ss2[j]);
                grid[i][j] = in.getSeat();
                individualList.add(in);
            }
        }
    }

    public void printIndividualPayoff() {
        StringBuilder sb = new StringBuilder();
        Individual in;
        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
                in = grid[i][j].getOwner();
                sb.append(in == null ? null : in.getAccumulatedPayoff());
                sb.append('\t');
            }
            sb.append("\r\n");
        }
        System.out.println(sb.toString());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < L; i++) {
            for (int j = 0; j < L; j++) {
                sb.append(grid[i][j]);
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    public static String convertAllPicToStraPic(String allpic) {

        StringBuilder sb = new StringBuilder();
        String[] ss = allpic.split("\r\n");
        Individual in = new Individual();
        for (String line : ss) {
            //System.out.println(">>>>>>>>>>>1>>>>"+line);
            String[] ss2 = line.split("\t");
            for (String line2 : ss2) {
                //System.out.println(">>>>>>>>>>>2>>>>" + line);
                sb.append(line2.compareTo("null") == 0 ? null : in.initFromJSONSource(line2).getStrategy());
                sb.append("\t");
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    // 1. 无参构造函数：为了兼容你原本代码里的 new World()
    public World() {
    }

    // 2. 带参数构造函数：为了支持前端传来的网络规模 L
    public World(int length) {
        this.L = length;
    }

    public static void main(String[] args) {
        World world = new World();
        world.initFromIndividualAllPicture(
                FileUtils.readStringFromFile(
                        new File("C:\\Users\\hyx\\Desktop\\kk" +
                                "\\INTERACTIVE_FERMI_$_NONE_$_CONTINUOUS_$_Von_$_CDO_$_pi=1.00_$_qi=0.00_$_w=1.00" +
                                "\\gr=(1.00,-0.10,1.10,0.00)_$_d0=1.00\\txt_format\\all_1.txt")));
        String straPic = world.getIndividualStrategyPicture();
        String allPic = world.getIndividualAllPicture();
        System.out.println(straPic);
        System.out.println(allPic);
        System.out.println(World.convertAllPicToStraPic(allPic));

    }
}
