package com.example.sarsasimulationplatform.entity;

import org.json.JSONArray;
import org.json.JSONObject;
import com.example.sarsasimulationplatform.rule.GamblingRule;
import com.example.sarsasimulationplatform.rule.LearningPattern;
import com.example.sarsasimulationplatform.rule.MigrationPattern;
import com.example.sarsasimulationplatform.rule.SarsaType;
import com.example.sarsasimulationplatform.utils.RandomUtil;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Individual implements JsonEntity,Comparable {

    public static final int STAY = 0;      // 保持不动
    public static final int UP = 1;        // 向上
    public static final int DOWN = 2;      // 向下
    public static final int LEFT = 3;       // 向左
    public static final int RIGHT = 4;      // 向右

	//当前状态
	private int currentState;
	
	public int getCurrentState() {
    	return currentState;
    } 
	
	// 记录迁移前的状态和动作
    private int preMigrationState;
    
    public void setPreMigrationState() {
		 preMigrationState=currentState;
	 }
    
    private int chosenAction;//根据当前状态计算出的动作
   

    public int getChosenAction() {
    	return chosenAction;
    }
    
    public int getPreMigrationState() {
    	return preMigrationState;
    }
      
	//新增Q-learning相关
//    private float[][] qTable = new float[4][4];  // 探索，4种状态 × 4个动作（C or D,stay or move）
    private double[][] qTable = new double[6][2];
    private double alpha = 0.1f;    // 学习率 α=0.1（论文默认值）
    private double gamma = 0.9f;    // 折扣因子 γ=0.9（论文默认值）
    private double epsilon = 0.02f; // 探索率 ε=0.02（论文默认值）
    
    private SarsaType sarsaType = SarsaType.SARSA; // 默认SARSA

    //Q表初始化
    public void initQTable() {
        for (int i = 0; i < 6; i++) {
            Arrays.fill(qTable[i], 0.0f); // 初始化 Q 值为 0
        }
    }

    //Getter方法
    public double[][] getQTable() {
        return qTable;
    }

    public double getAlpha() {
        return alpha;
    }

    public double getGamma() {
        return gamma;
    }

    public double getEpsilon() {
        return epsilon;
    }   
    
    public void setSarsaType(SarsaType sarsaType) {
        this.sarsaType = sarsaType;
    }

    public SarsaType getSarsaType() {
        return sarsaType;
    }

    public int id;

    private float strategy;
    
    private int teacherId;
    
    private float nextStrategy;
    
    public float getNextStrategy() {
    	return nextStrategy;
    }
    
    private float accumulatedPayoff;

    private ArrayList<Integer> gambleIndivIds;
    
    public ArrayList<Integer> getGambleIndivIds() {
    	return gambleIndivIds;
    }
    
    
    private float prePayoff;
    
    private Seat seat;
    
    private ArrayList<Individual> neighbours;
    
    private int convertType=-2;
    
    public void setConvertType(int convertType) {
		this.convertType = convertType;
	}
    
    public int getConvertType(){
    	return convertType;
    }
    
    private boolean isMoved = false;   
    
    private boolean CMoved = false;
    
    public boolean isCMoved() {
		return CMoved;
	}
	public void setCMoved(boolean cMoved) {
		CMoved = cMoved;
	}
	public boolean isDmoved() {
		return Dmoved;
	}
	public void setDmoved(boolean dmoved) {
		Dmoved = dmoved;
	}

	private boolean Dmoved = false;

    public boolean isMoved() {
		return isMoved;
	}
	public void setMoved(boolean isMoved) {
		this.isMoved = isMoved;
	}
	

	// 统一设置Q-learning默认参数
    private void setQLearningDefaults() {
    	//设置成论文中的值
        this.alpha = 0.1f;//新收益的影响，既学习速度
        this.gamma = 0.9f;//未来的影响，预期
        this.epsilon = 0.02f;//随机探索
    }


    //修改构造函数
	public Individual(){
        neighbours = new ArrayList<>();
        gambleIndivIds = new ArrayList<>();
        initQTable();  // 初始化Q表
        setQLearningDefaults();  // 设置Q-learning默认参数
    }
	
    public Individual(String jsonSouce) {
        neighbours = new ArrayList<>();
        gambleIndivIds = new ArrayList<>();
        initFromJSONSource(jsonSouce);
        initQTable();  // 初始化Q表
        setQLearningDefaults();  // 设置Q-learning默认参数
    }

    public Individual(float strategy, int maxNeighbourNum){
        //this.id = id;
        if (strategy >= 0.0f && strategy <= 1.0f) {
            this.strategy = strategy;
            this.nextStrategy = this.strategy;
        } else {
            this.strategy = GamblingRule.STRATEGY_D;
        }
        teacherId = -1;
        accumulatedPayoff = 0;
        prePayoff = 0;
        seat = null;
        neighbours = new ArrayList<>(maxNeighbourNum);
        gambleIndivIds = new ArrayList<>(maxNeighbourNum);
        
        setQLearningDefaults();  // 设置默认参数
        initQTable();            // 初始化Q表

    }
    
    /**
     * 原来的代码，根据论文
     * 计算当前个体所处的状态 S1-S4
     * @return 状态索引（0=S1, 1=S2, 2=S3, 3=S4）

    public int calculateCurrentState(WorldInfo world) {
        int n_s = 0;    // 同类邻居数（相同策略）
        int n_dis = 0;  // 不同类邻居数
        int n_C = 0;    // 合作邻居数
        int n_emp = 0;  // 相邻空位数量

        // 统计邻居策略信息
        for (Individual neighbor : neighbours) {
            if (neighbor.getStrategy() == this.getStrategy()) {
                n_s++;
            } else {
                n_dis++;
            }
            if (neighbor.getStrategy() == 1.0f) { 
                n_C++;
            }
        }

        // 统计空位数量：通过WorldInfo获取4邻域空位
        if (world != null && this.getSeat() != null) {
            ArrayList<Seat> emptySeats = world.get4EmptySeatAround(this.getSeat());
            n_emp = emptySeats.size();
        } else {
            n_emp = 0; 
        }

        //根据周围上下左右四邻居/空位， 判断状态
        boolean peerSatisfied = (n_s >= n_dis);//根据参考论文同伴相同状态>=不同状态，同伴偏好
        boolean profitSatisfied = (n_C >= n_emp);//根据参考论文合作同伴>=空位，收益偏好

        if (peerSatisfied && profitSatisfied) return 0;      // S1
        else if (peerSatisfied) return 1;                    // S2
        else if (profitSatisfied) return 2;                  // S3
        else return 3;                                       // S4
    }
         */

    // 计算当前状态 s'（基于策略和邻居）
    public int updateCurrentState( WorldInfo world,int stateMode) {
        this.currentState = calculateCurrentState(world,stateMode);
        return currentState;
    }

    private int preState;//前一步状态

    //记录前一步状态
    public void setPreState(int state) {
        preState = state;
    }

    private int preAction;//前一动作
    //记录前一步动作
    public void setPreAction(int action){
        preAction = action;
    }
 
    /**
     * 获取当前点的周围空位信息，并转化为方向（0、1、2、3、4）。
     *
     * @param currentSeat 当前点的位置
     * @param availableSeats 可用座位列表
     * @return 包含有空位的方向列表
     */
    public List<Integer> getAvailableDirections(Seat currentSeat, ArrayList<Seat> availableSeats, int L) {
        List<Integer> availableDirections = new ArrayList<>();
        availableDirections.add(STAY); // 保持不动始终可用

        int x = currentSeat.seat_i;
        int y = currentSeat.seat_j;

        // 检查上方座位是否为空（周期性边界）
        int upY = (y - 1 < 0) ? L - 1 : y - 1;
        if (isSeatAvailable(availableSeats, x, upY)) {
            availableDirections.add(UP);
        }

        // 检查下方座位是否为空（周期性边界）
        int downY = (y + 1 >= L) ? 0 : y + 1;
        if (isSeatAvailable(availableSeats, x, downY)) {
            availableDirections.add(DOWN);
        }

        // 检查左方座位是否为空（周期性边界）
        int leftX = (x - 1 < 0) ? L - 1 : x - 1;
        if (isSeatAvailable(availableSeats, leftX, y)) {
            availableDirections.add(LEFT);
        }

        // 检查右方座位是否为空（周期性边界）
        int rightX = (x + 1 >= L) ? 0 : x + 1;
        if (isSeatAvailable(availableSeats, rightX, y)) {
            availableDirections.add(RIGHT);
        }

        return availableDirections;
    }
    /**
     * 检查指定坐标的座位是否在 availableSeats 列表中
     *
     * @param availableSeats 可用座位列表
     * @param x 目标座位的行坐标
     * @param y 目标座位的列坐标
     * @return 如果座位可用，返回 true；否则返回 false
     */
    private boolean isSeatAvailable(ArrayList<Seat> availableSeats, int x, int y) {
        for (Seat seat : availableSeats) {
            if (seat.seat_i == x && seat.seat_j == y) {
                return true;
            }
        }
        return false;
    }


    // 选择当前状态下 Q 值最大的动作
    public int chooseBestAction(int currentState, List<Integer> availableDirections) {

        int bestAction = availableDirections.get(0);
        double maxQValue = qTable[currentState][bestAction]; // 初始最大 Q 值

        // 用于存储所有具有最大 Q 值的动作
        List<Integer> bestActions = new ArrayList<>();
        bestActions.add(bestAction);

        // 遍历所有可用方向，找到 Q 值最大的动作
        for (int direction : availableDirections) {
            double qValue = qTable[currentState][direction];
            //System.out.print("a="+direction+",value="+qValue+";");
            if (qValue > maxQValue) {
                maxQValue = qValue;
                bestActions.clear(); // 清空之前的动作列表
                bestActions.add(direction); // 添加新的最佳动作
            } else if (qValue == maxQValue) {
                bestActions.add(direction); // 添加具有相同 Q 值的动作
            }
        }

        // 如果有多个最佳动作，则随机选择一个
        if (bestActions.size() > 1) {
            Random random = new Random();
            int randomIndex = random.nextInt(bestActions.size()); // 随机选择一个索引
            bestAction = bestActions.get(randomIndex); // 返回随机选择的动作
        } else {
            bestAction = bestActions.get(0); // 只有一个最佳动作，直接返回
        }
        return bestAction;
    }

    public int chooseBestAction1(int currentState) {

        // 假设动作空间是 0 到 n-1，其中 n 是 Q 表的列数
        int numActions = qTable[currentState].length;

        // 初始化最佳动作和最大 Q 值
        int bestAction = 0;
        double maxQValue = qTable[currentState][bestAction];
        
        // 用于存储所有具有最大 Q 值的动作
        List<Integer> bestActions = new ArrayList<>();
        bestActions.add(bestAction);

        // 遍历所有可能的动作，找到 Q 值最大的动作
        for (int action = 0; action < numActions; action++) {
            double qValue = qTable[currentState][action];
            //System.out.println("action="+action+"-value="+qValue);
            if (qValue > maxQValue) {
                maxQValue = qValue;
                bestActions.clear(); // 清空之前的动作列表
                bestActions.add(action); // 添加新的最佳动作
            } else if (qValue == maxQValue) {
                bestActions.add(action); // 添加具有相同 Q 值的动作
            }
        }

        // 如果有多个最佳动作，则随机选择一个
        if (bestActions.size() > 1) {
            Random random = new Random();
            int randomIndex = random.nextInt(bestActions.size()); // 随机选择一个索引
            bestAction = bestActions.get(randomIndex); // 返回随机选择的动作
        } else {
            bestAction = bestActions.get(0); // 只有一个最佳动作，直接返回
        }
//        System.out.print("Q:");
//        for(int action = 0; action < numActions; action++) {
//        	System.out.print(qTable[currentState][action]+",");
//        }
         //System.out.println("|bestA="+bestAction);

        return bestAction;
    }

    /**
     * 探索，比较NC vs ND，NC vs N0划分四个状态
     * 计算当前个体所处的状态 S1-S4,设置current状态
     * @return 状态索引（0=S1, 1=S2, 2=S3, 3=S4）
     */
//    public int calculateCurrentState(WorldInfo world) {
//
//        int n_C = 0;    // 合作邻居数
//        int n_D = 0;    //不合作（背叛）邻居数
//        int n_emp = 0;  // 相邻空位数量
//
//        // 统计邻居策略信息
//        for (Individual neighbor : neighbours) {
//
//            if (neighbor.getStrategy() == 1.0f) {
//                n_C++;
//            }else {
//            	n_D++;
//            }
//        }
//
//        // 统计空位数量：通过WorldInfo获取4邻域空位
//        if (world != null && this.getSeat() != null) {
//            ArrayList<Seat> emptySeats = world.get4EmptySeatAround(this.getSeat());
//            n_emp = emptySeats.size();
//        } else {
//            n_emp = 0;
//        }
//
//        int state;
//        if((n_C>=n_D)&&(n_C>=n_emp)) {
//        	state= 0;     //S1,n_C大于等于n_D且n_C大于等于N0
//        }else if(n_C>=n_emp) {
//        	state= 1;     //S2,n_C小于n_D且n_C大于等于N0
//        }else if(n_C>=n_D) {
//        	state= 3;     //S4,n_C大于等于n_D且n_C小于N0
//        }else {
//        	state= 2;     //S3，n_C小于n_D且n_C小于N0
//        }
//     //   System.out.println(this.id+":state="+state+". (C="+n_C+",D="+n_D+",empty="+n_emp+")");
//        this.currentState = state;//设置currentState
//        return state;
//    }

    // Individual.java
    public void setChosenAction(int action) {
        this.chosenAction = action;
    }

    /**
     * SARSA 更新公式
     * Q(S, A) = Q(S, A) + alpha * [ R + gamma * Q(S', A') - Q(S, A) ]
     * 注意：这里的 nextAction 是实际上一步选出来的动作，而不是像 Q-learning 那样取 max
     */
    public void updateQValueSARSA(int state, int action, float reward, int nextState, int nextAction) {
        double oldQ = qTable[state][action];
        double nextQ = qTable[nextState][nextAction];

        double newQ = oldQ + alpha * (reward + gamma * nextQ - oldQ);
        qTable[state][action] = newQ;
    }

    /**
     * 灵活的Q值更新方法，支持三种SARSA变体
     * @param state 当前状态
     * @param action 采取的动作
     * @param reward 获得的奖励
     * @param nextState 下一状态
     * @param nextAction 下一动作（用于SARSA和Expected SARSA）
     */
    public void updateQValueFlexible(int state, int action, float reward, int nextState, int nextAction) {
        double oldQ = qTable[state][action];
        double target;
        switch (sarsaType) {
            case SARSA:
                target = reward + gamma * qTable[nextState][nextAction];
                break;
            case EXPECTED_SARSA:
                // 期望SARSA：对所有动作加权平均
                double expectedQ = 0.0;
                int numActions = qTable[nextState].length;
                for (int a = 0; a < numActions; a++) {
                    double prob = (a == nextAction) ? (1 - epsilon + epsilon / numActions) : (epsilon / numActions);
                    expectedQ += prob * qTable[nextState][a];
                }
                target = reward + gamma * expectedQ;
                break;
            case QLEARNING:
            default:
                double maxNextQ = Double.NEGATIVE_INFINITY;
                for (double qValue : qTable[nextState]) {
                    if (qValue > maxNextQ) maxNextQ = qValue;
                }
                target = reward + gamma * maxNextQ;
                break;
        }
        qTable[state][action] = oldQ + alpha * (target - oldQ);
    }
    /**
     * 计算当前状态 (State)
     * 修改点：针对 stateMode=6 实现了毕设要求的 Nc 与 Self 组合判定
     */
    public int calculateCurrentState(WorldInfo world, int stateMode) {

        // ================= 1. 基础数据统计 =================
        int nc = 0;  // 合作策略邻居数量 (Nc)
        int nd = 0;  // 背叛策略邻居数量
        int n0 = world.getEmptySeatAround(seat).size(); // 周围空位数

        // 获取四周被占据的座位（即邻居）
        // 假设是冯·诺依曼邻居（上下左右4个），如果是8邻居逻辑也是通用的
        ArrayList<Seat> neighbours = world.get4OccupiedSeatAround(seat);

        for (Seat neighborSeat : neighbours) {
            Individual neighbor = neighborSeat.getOwner();
            if (neighbor != null) {
                // 假设策略 > 0.5f 为合作(C)，<= 0.5f 为背叛(D)
                if (neighbor.getStrategy() > 0.5f) {
                    nc++;
                } else {
                    nd++;
                }
            }
        }

        // 获取自己的策略状态 (S_self)
        // true = Cooperate (C), false = Defect (D)
        boolean selfIsC = (this.strategy > 0.5f);

        // ================= 2. 状态划分逻辑 =================
        switch (stateMode) {
            // case 0-5 保留原代码逻辑（为了兼容旧代码，防止报错）
            case 0: if (nc > 2) return 0; else if (nc == 2) return 1; else return 2;
            case 1: if (nd > 2) return 0; else if (nd == 2) return 1; else return 2;
            case 2: if (n0 > 2) return 0; else if (n0 == 2) return 1; else return 2;
            case 3: if (nc > nd ) return 0; else if (nc == nd ) return 1; else return 2;
            case 4: if (nc > nd ) return 0; else if (nc == nd && nc == 0 ) return 1; else if(nc < nd) return 2; else return 3;
            case 5: if (nc >= nd && nc >= n0) return 0; else if (nc < nd && nc >= n0) return 1; else if (nc >= nd && nc < n0) return 2; else return 3;

                // ================== 核心修改在这里 ==================
                // 模式6：毕设专用 6状态模型
                // 划分依据：邻居合作数 Nc (分 >2, =2, <2 三档) + 自身策略 Sself (C, D)
            case 6:
                if (nc > 2) {
                    // Nc > 2 (即3或4个合作邻居)
                    return selfIsC ? 0 : 1;  // 状态0: (Nc>2, C) ; 状态1: (Nc>2, D)
                } else if (nc == 2) {
                    // Nc = 2
                    return selfIsC ? 2 : 3;  // 状态2: (Nc=2, C) ; 状态3: (Nc=2, D)
                } else {
                    // Nc < 2 (即0或1个合作邻居)
                    return selfIsC ? 4 : 5;  // 状态4: (Nc<2, C) ; 状态5: (Nc<2, D)
                }
                // ==================================================

            default:
                // 默认返回0，防止意外
                return 0;
        }
    }
    /**
     * 根据算法计算动作
     * 根据当前状态选择Q值最大的动作
     * @return 动作索引（0-3）
     */
    // Individual.java
    public static final int ACTION_UP = 0;    // 上移
    public static final int ACTION_DOWN = 1;  // 下移
    public static final int ACTION_LEFT = 2;  // 左移
    public static final int ACTION_RIGHT = 3; // 右移
    public static final int ACTION_STAY = 4;  // 停留

    public int calculateAction(WorldInfo world) {
        List<Integer> availableActions = new ArrayList<>();

        // 1. 检查各方向是否有空位
        boolean canMoveUp = !world.getEmptySeatAbove(this.seat).isEmpty();
        boolean canMoveDown = !world.getEmptySeatBelow(this.seat).isEmpty();
        boolean canMoveLeft = !world.getEmptySeatLeft(this.seat).isEmpty();
        boolean canMoveRight = !world.getEmptySeatRight(this.seat).isEmpty();

        // 2. 添加可用动作（仅含可达方向）
        if (canMoveUp) availableActions.add(ACTION_UP);
        if (canMoveDown) availableActions.add(ACTION_DOWN);
        if (canMoveLeft) availableActions.add(ACTION_LEFT);
        if (canMoveRight) availableActions.add(ACTION_RIGHT);
        availableActions.add(ACTION_STAY); // 停留始终可用

        // 3. ε-greedy选择
        if (RandomUtil.nextFloat() < epsilon) {
            // 安全生成随机索引（标准库）
            int randomIndex = new Random().nextInt(availableActions.size());
            return availableActions.get(randomIndex);
        } else {
            return selectMaxQAction(availableActions); // 选择Q值最大的动作
        }
    }

    // 辅助方法：选择可用动作中Q值最高的动作
    private int selectMaxQAction(List<Integer> actions) {
        double maxQ = Float.NEGATIVE_INFINITY;
        int bestAction = actions.get(0);
        for (int action : actions) {
            if (qTable[currentState][action] > maxQ) {
                maxQ = qTable[currentState][action];
                bestAction = action;
            }
        }
        return bestAction;
    }
    
    /**
     * 选择Q值最大的动作
     */
    private int selectQAction(boolean canMove) {
    	
        double maxQ = Float.NEGATIVE_INFINITY;
        int bestAction = 0;

        //a0=C+Move,a1=D+Move,a2=C+Stay,a3=D+Stay
        int [] actions = new int [4];
        int counter = 0;
        
        if(canMove) {//可以移动则
        	for(int action = 0; action < 4; action++) {
        		 if (qTable[currentState][action] - maxQ > 0.001) {//这个差值是否有影响？暂定为0.01
                     maxQ = qTable[currentState][action];
                     bestAction = action;
                     counter = 1;//重置counter,此时唯一最大Q动作
                     actions[0] = action;
                 }else if(Math.abs(qTable[currentState][action] - maxQ) <= 0.001) {  
                	 //新的动作与前面动作最大Q值基本相等
                	 actions[counter++]=action;
                 }
        	}
        	if(counter==1) bestAction = actions[0];//唯一Q值最大动作
        	else {
        		int randomAction = new Random().nextInt(counter); // 生成 0 到 counter 的随机整数
        		bestAction = actions[randomAction];//同Q值中随机动作
        	}	
        }else {
        	if (qTable[currentState][2] - qTable[currentState][3]>0.01){
        		bestAction = 2;
        	}else if(Math.abs(qTable[currentState][2] - qTable[currentState][3]) <= 0.01) {  
           	   //两动作Q值相等
        		if(new Random().nextInt(2)==0) bestAction = 2;// 生成 0 和 1 的随机整数
        		else bestAction = 3;		
            }
        }
       
        return bestAction;
    }

    /**
     * 根据论文
     * 根据当前状态选择Q值最大的动作
     * @param state 当前状态（0-3）
     * @return 动作索引（0-4）
     
    public int getBestAction(int state) {
        float maxQ = Float.NEGATIVE_INFINITY;//初始化为负无穷
        int bestAction = 0;
        for (int i = 0; i < 5; i++) {
            if (qTable[state][i] > maxQ) {
                maxQ = qTable[state][i];
                bestAction = i;
            }else if (qTable[state][i] == maxQ) {
                // 如果Q值恰好相同，以一定概率随机替换当前最优动作
                if (RandomUtil.nextFloat()< 0.5f) {
                    bestAction = i;
                }
            }
        }
        return bestAction;
    }*/

    /**
     * 根据Q-learning公式更新Q表
     * @param state 当前状态
     * @param action 采取的动作
     * @param reward 获得的奖励
     * @param nextState 下一状态
     */
    public void updateQValue(int state, int action, float reward, int nextState) {
        double oldQ = qTable[state][action];
        
        // 查找下一状态的最大Q值
        double maxNextQ = Double.NEGATIVE_INFINITY;
        for (double qValue : qTable[nextState]) {
            if (qValue > maxNextQ) {
                maxNextQ = qValue;
            }
        }
        // 处理空数组情况
        if (maxNextQ == Double.NEGATIVE_INFINITY) {
            maxNextQ = 0.0f;
        }
        
        // 更新Q值
        double newQ = (1 - alpha) * oldQ + alpha * (reward + gamma * maxNextQ);
        //System.out.println(qTable[state][action]+" change to "+ newQ);
        
        qTable[state][action] = newQ;       
    }
    
    public void prepareForQUpdate(int state, int action) {
        setPreState(state);
        setPreAction(action);
    }

    public void setId(int id){
        this.id = id;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public float getStrategy() {
        return strategy;
    }
    
    public void setStrategy(float strategy) {
         this.strategy= strategy;
    }
   
  
    public void accumulatePayoff(float payoff) {
        accumulatedPayoff += payoff;
    }

    public void resetAccumulatedPayoff() {
        prePayoff = accumulatedPayoff;
        accumulatedPayoff = 0;
    }

    public float getAccumulatedPayoff() {
        return accumulatedPayoff;
    }

    public boolean addNeighbour(Individual neighbour) {
        return this.neighbours.add(neighbour);
    }

    public boolean hasNeighbour(Individual neighbour) {
        return this.neighbours.contains(neighbour);
    }

    public void clearLastTurnInfo() {
        this.neighbours.clear();
        this.gambleIndivIds.clear();
    }

    public void learnFromNeighbours(LearningPattern learningPattern) {
        Individual teacher = learningPattern.getTeacher(this);
        if (teacher == null) {
            //nextStrategy = strategy;
            teacherId = -1;
        } else {
            nextStrategy = teacher.getStrategy();
            teacherId = teacher.id;
       }
    }
    
    public void setNextStrategy(float nextStrategy) {
		this.nextStrategy = nextStrategy;
	}
	
   
    public void imigrate(WorldInfo world, MigrationPattern imigratePattern) {
        Boolean isMove = moveTo(imigratePattern.migrate(this, world),true);
        if(isMove==false) {//按照action应该移动，但是因为空位被占没有移动
        	//a0=C+Move,a1=D+Move,a2=C+Stay,a3=D+Stay
        	if(this.chosenAction==0)chosenAction=2;
        	if(this.chosenAction==1)chosenAction=3;
        	//System.out.println("fail to move:action="+chosenAction);
        }
    }
    
    public int getID() {
    	return this.id;
    }

    public boolean updateStrategy() {
        if (strategy != nextStrategy) {
            strategy = nextStrategy;
            return true;
        } else {
            return false;
        }
    }

    public final ArrayList<Individual> getNeighbours() {
        return neighbours;
    }

    /**
     * move to emptySeat seat
     *
     * @param emptySeat 
//     * @param isVirtual if "virtual", do NOT update move state
     */
    public boolean moveTo(Seat emptySeat,boolean isVirtual) {
        if (emptySeat.isEmpty()) {
            seat.setOwner(null);
            emptySeat.setOwner(this);
            if(this.strategy==0) this.setDmoved(true);
            else if (this.strategy==1) this.setCMoved(true);
            this.setMoved(true);
           // System.out.println("yidong");
            return true;
        }else {
            this.setMoved(false);
            this.setCMoved(false);
            this.setDmoved(false);
//        System.out.println("buyidong");
            return false;}
    }

    public float gamble(Individual other, GamblingRule gr) {
        float r = gr.getPayOff(this.getStrategy(), other.getStrategy()); // 计算收益
        accumulatePayoff(r); // 累加收益
        gambleIndivIds.add(other.id); // 记录博弈对象
        return r; // 返回收益
    }


    @Override
    public String toString() {
        return "Individual [s=" + strategy + ", ns=" + nextStrategy
                + ", payoff=" + accumulatedPayoff + ",("
                + seat.seat_i + "," + seat.seat_j + ") ] ";// + gambleIndivIds;
    }


    @Override
    public JSONObject getJSONObject() {
        //gambleIndivIds.add(99);
        DecimalFormat df = new DecimalFormat("0.00");
        return new JSONObject().put("id", id).put("stra", df.format(strategy))
                .put("teaId", teacherId)
                //.put("nextStra", nextStrategy)
                .put("gamIds", new JSONArray(gambleIndivIds.toArray()))
                .put("payoff", df.format(accumulatedPayoff))
                .put("seat", seat.getJSONObject());
    }

    @Override
    public Individual initFromJSONSource(String source) {
        return  initFromJSONObject(new JSONObject(source));
    }

    @Override
    public Individual initFromJSONObject(JSONObject jsonObject) {
        id = jsonObject.getInt("id");

        // 修改处 1：使用 Float.valueOf 代替 new Float
        strategy = Float.valueOf(jsonObject.getString("stra"));

        teacherId = jsonObject.getInt("teaId");
        gambleIndivIds.clear();
        JSONArray ja = jsonObject.getJSONArray("gamIds");
        int len = ja.length();
        for (int i = 0; i < len; i++) {
            gambleIndivIds.add(ja.getInt(i));
        }

        // 修改处 2：同上
        accumulatedPayoff = Float.valueOf(jsonObject.getString("payoff"));

        seat = new Seat(0, 0);
        seat.initFromJSONObject(jsonObject.getJSONObject("seat"));
        seat.setOwner(this);
        return this;
    }
    @Override
	public int compareTo(Object other) {
		// TODO Auto-generated method stub
    	Individual otherIndividual = (Individual)other;
    	float payoff=this.getAccumulatedPayoff();
    	float otherPayoff = otherIndividual.getAccumulatedPayoff();
    	if (payoff<otherPayoff)return -1;
    	else if(payoff>otherPayoff)	
    		return 1;
    	
    	else return 0;
	}

    public int getPreState() {
        return preState;
    }

    public int getPreAction() {
        return preAction;
    }
/*
    public static void main(String[] args) {
        Individual in = new Individual( 0.5f, 8, 1,2,0.05f,0.2f);
        in.setId(1);
        in.setSeat(new Seat(8, 9));
        JSONObject jo = in.getJSONObject();
        System.out.println(jo);

        Individual in2 = new Individual( 0.2f, 4, 0.5f,2,0.05f,0.2f);
        in2.setId(3);
        in2.setSeat(new Seat(10, 10));
        System.out.println(in2);
        in2.initFromJSONObject(jo);
        System.out.println(in2);
    }
    */
	
}
