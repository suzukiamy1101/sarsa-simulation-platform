package com.example.sarsasimulationplatform.rule;

import com.example.sarsasimulationplatform.entity.Individual;
import com.example.sarsasimulationplatform.entity.Seat;
import com.example.sarsasimulationplatform.entity.WorldInfo;
import com.example.sarsasimulationplatform.utils.RandomUtil;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.function.Predicate;

public enum MigrationPattern {
    /**
     * NONE, do nothing
     */
    NONE{
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            return in.getSeat();
        }
    },
    /**
     * SARSA1: 标准SARSA迁移策略
     */
    SARSA1 {
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            int currentState = in.calculateCurrentState(world, 6); // 默认6状态
            ArrayList<Seat> availableSeats = new ArrayList<>();
            availableSeats.add(in.getSeat());
            availableSeats.addAll(world.get4EmptySeatAround(in.getSeat()));
            int chosenActionIndex;
            if (RandomUtil.nextFloat() < in.getEpsilon()) {
                chosenActionIndex = new Random().nextInt(availableSeats.size());
            } else {
                chosenActionIndex = selectBestAction(in, currentState, availableSeats);
            }
            int qAction = seatToQAction(availableSeats.get(chosenActionIndex), in.getSeat());
            in.prepareForQUpdate(currentState, qAction);
            if (chosenActionIndex >= 0 && chosenActionIndex < availableSeats.size()) {
                return availableSeats.get(chosenActionIndex);
            }
            return in.getSeat();
        }

        private int selectBestAction(Individual in, int state, ArrayList<Seat> availableSeats) {
            double[][] qTable = in.getQTable();
            double maxQ = Double.NEGATIVE_INFINITY;
            int bestIndex = 0;
            for (int i = 0; i < availableSeats.size(); i++) {
                Seat seat = availableSeats.get(i);
                int qAction = seatToQAction(seat, in.getSeat());
                if (qTable[state][qAction] > maxQ) {
                    maxQ = qTable[state][qAction];
                    bestIndex = i;
                }
            }
            return bestIndex;
        }

        private int seatToQAction(Seat targetSeat, Seat currentSeat) {
            if (targetSeat.equals(currentSeat)) return 0;
            int di = targetSeat.seat_i - currentSeat.seat_i;
            int dj = targetSeat.seat_j - currentSeat.seat_j;
            if (di == -1 && dj == 0) return 1;
            else if (di == 1 && dj == 0) return 2;
            else if (dj == -1 && di == 0) return 3;
            else if (dj == 1 && di == 0) return 4;
            else return 0;
        }
    },
    /**
     * SARSA2: SARSA变体2（如可实现带不同epsilon或奖励修正等）
     */
    SARSA2 {
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            int currentState = in.calculateCurrentState(world, 6);
            ArrayList<Seat> availableSeats = new ArrayList<>();
            availableSeats.add(in.getSeat());
            availableSeats.addAll(world.get4EmptySeatAround(in.getSeat()));
            int chosenActionIndex;
            // 变体2：epsilon更大
            double epsilon = 0.1;
            if (RandomUtil.nextFloat() < epsilon) {
                chosenActionIndex = new Random().nextInt(availableSeats.size());
            } else {
                chosenActionIndex = selectBestAction(in, currentState, availableSeats);
            }
            int qAction = seatToQAction(availableSeats.get(chosenActionIndex), in.getSeat());
            in.prepareForQUpdate(currentState, qAction);
            if (chosenActionIndex >= 0 && chosenActionIndex < availableSeats.size()) {
                return availableSeats.get(chosenActionIndex);
            }
            return in.getSeat();
        }

        private int selectBestAction(Individual in, int state, ArrayList<Seat> availableSeats) {
            double[][] qTable = in.getQTable();
            double maxQ = Double.NEGATIVE_INFINITY;
            int bestIndex = 0;
            for (int i = 0; i < availableSeats.size(); i++) {
                Seat seat = availableSeats.get(i);
                int qAction = seatToQAction(seat, in.getSeat());
                if (qTable[state][qAction] > maxQ) {
                    maxQ = qTable[state][qAction];
                    bestIndex = i;
                }
            }
            return bestIndex;
        }

        private int seatToQAction(Seat targetSeat, Seat currentSeat) {
            if (targetSeat.equals(currentSeat)) return 0;
            int di = targetSeat.seat_i - currentSeat.seat_i;
            int dj = targetSeat.seat_j - currentSeat.seat_j;
            if (di == -1 && dj == 0) return 1;
            else if (di == 1 && dj == 0) return 2;
            else if (dj == -1 && di == 0) return 3;
            else if (dj == 1 && di == 0) return 4;
            else return 0;
        }
    },
    /**
     * SARSA3: SARSA变体3（如可实现奖励惩罚不同、gamma不同等）
     */
    SARSA3 {
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            int currentState = in.calculateCurrentState(world, 6);
            ArrayList<Seat> availableSeats = new ArrayList<>();
            availableSeats.add(in.getSeat());
            availableSeats.addAll(world.get4EmptySeatAround(in.getSeat()));
            int chosenActionIndex;
            // 变体3：gamma更小
            double epsilon = in.getEpsilon();
            if (RandomUtil.nextFloat() < epsilon) {
                chosenActionIndex = new Random().nextInt(availableSeats.size());
            } else {
                chosenActionIndex = selectBestAction(in, currentState, availableSeats);
            }
            int qAction = seatToQAction(availableSeats.get(chosenActionIndex), in.getSeat());
            in.prepareForQUpdate(currentState, qAction);
            if (chosenActionIndex >= 0 && chosenActionIndex < availableSeats.size()) {
                return availableSeats.get(chosenActionIndex);
            }
            return in.getSeat();
        }

        private int selectBestAction(Individual in, int state, ArrayList<Seat> availableSeats) {
            double[][] qTable = in.getQTable();
            double maxQ = Double.NEGATIVE_INFINITY;
            int bestIndex = 0;
            for (int i = 0; i < availableSeats.size(); i++) {
                Seat seat = availableSeats.get(i);
                int qAction = seatToQAction(seat, in.getSeat());
                if (qTable[state][qAction] > maxQ) {
                    maxQ = qTable[state][qAction];
                    bestIndex = i;
                }
            }
            return bestIndex;
        }

        private int seatToQAction(Seat targetSeat, Seat currentSeat) {
            if (targetSeat.equals(currentSeat)) return 0;
            int di = targetSeat.seat_i - currentSeat.seat_i;
            int dj = targetSeat.seat_j - currentSeat.seat_j;
            if (di == -1 && dj == 0) return 1;
            else if (di == 1 && dj == 0) return 2;
            else if (dj == -1 && di == 0) return 3;
            else if (dj == 1 && di == 0) return 4;
            else return 0;
        }
    },
    /**
     * RANDOM
     */
    RANDOM{//("random_migrate") {
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            // TODO Auto-generated method stub
            ArrayList<Seat> emptySeatAround = world.getEmptySeatAround(in
                    .getSeat());
            if (!emptySeatAround.isEmpty()) {
                Seat emptySeat = emptySeatAround.get((int) (RandomUtil
                        .nextFloat() * emptySeatAround.size()));
                return emptySeat;
            }
            return in.getSeat();
        }

    },
    
    /*当前收益满足期待就不移动，否则就移动  期望收益p=k*A，A为控制参数，k为实际邻居数量
     *如果没有邻居则必须移动
     **/
    ASP_Driven_Move{
    	@Override
        public Seat migrate(Individual in, WorldInfo world) {
            // TODO Auto-generated method stub
    		Seat currentSeat = in.getSeat();
    		 		
    		ArrayList<Seat> emptySeatAround = world.get4EmptySeatAround(in
                    .getSeat());
    		int ki = world.get4OccupiedSeatAround(currentSeat).size();//实际邻居数    		
    		//System.out.println("neis = "+ki+"; empty = "+emptySeatAround.size());
            if(emptySeatAround.size()==4) {
            	Seat randomEmptySeat = emptySeatAround.get((int) (RandomUtil
                        .nextFloat() * emptySeatAround.size()));
                 return randomEmptySeat;//返回随机空位            	
            }
            else if (!emptySeatAround.isEmpty()) {
            	float rt = in.getAccumulatedPayoff();//当前实际收益
            	float A = 0.5f;  //参数A
            	float pi = ki*A; 
            	//System.out.println("rt="+rt+";A="+A);
            	if(pi>rt) {  //期望>实际收益，不满意
                Seat randomEmptySeat = emptySeatAround.get((int) (RandomUtil
                        .nextFloat() * emptySeatAround.size()));
                 return randomEmptySeat;//返回随机空位
                }  
            }
            
            return currentSeat; 
        }   	
    },
   
    FERMIMOVE{//("FERMIMOVE_migrate") {
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            // TODO Auto-generated method stub
            ArrayList<Seat> emptySeatAround = world.getEmptySeatAround(in
                    .getSeat());// Get empty seats around in

            Seat result = in.getSeat();// Current position
            float px = world.getSeatPayoff(in.getSeat());// Payoff at current position

            if (!emptySeatAround.isEmpty()) {// If there are empty seats
                Seat tmpSeat = in.getSeat();
                Seat emptySeat = emptySeatAround.get((int) (RandomUtil
                        .nextFloat() * emptySeatAround.size()));// Select a random empty seat

                // Move to empty seat temporarily to calculate payoff
                in.moveTo(emptySeat,true);
              
                float py = world.getSeatPayoff(emptySeat);// Payoff at empty seat

                double imigratePosibility = 1 / (1 + Math.exp((px - py)/(0.1f)));// Fermi migration probability with K=0.1

                if (RandomUtil.nextDouble() < imigratePosibility) {
                    result = emptySeat;
                }
                // Return to original position
                in.moveTo(tmpSeat,true);
            }
            return result;
        }

    },
   
    FITNESSMove{
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            // TODO Auto-generated method stub
        	float fitnessParameter = 0.5f;// Fitness parameter

            ArrayList<Seat> emptySeatAround = world.getEmptySeatAround(in
                    .getSeat());// Get empty seats around in

            emptySeatAround.add(in.getSeat());// Include current position

            Collections.shuffle(emptySeatAround); // Shuffle

            int emptyneiborNum = emptySeatAround.size();
            
            Seat currentSeat = in.getSeat();// Current position
            Seat result = currentSeat;
           
            if(emptyneiborNum==1) return result;// No empty seats, return current
          //  System.out.println("empty seats = "+emptyneiborNum);
            // Calculate exp values for each position
            final ArrayList<Float> exps = new ArrayList();// Exp values for each position including current

            for (int i=0;i<emptyneiborNum;i++) {// For each position including self, calculate exp(pi+1)*a
            	if(!emptySeatAround.get(i).equals(currentSeat)) {
            		// Move to position temporarily to calculate payoff
            		in.moveTo(emptySeatAround.get(i),true);// Move to position
            	    float f=(float)(Math.exp((world.getSeatPayoff(emptySeatAround.get(i)))*fitnessParameter));
  	                  //System.out.print(f+"  ");
  	                exps.add(f);
  	              // Return to original position
  	               in.moveTo(currentSeat,true);
            	}else{// For current position
            		float f=(float)(Math.exp((world.getSeatPayoff(emptySeatAround.get(i)))*fitnessParameter));
  	                  // System.out.print(f+"  ");
  	                exps.add(f);
            	}
            }//System.out.println();
            // Sum the exp values
            float sum=0;
            for (int i=0;i<emptyneiborNum;i++) {
            	sum += exps.get(i);
        	}//System.out.println(sum);
            
            float temp=0;
            for (int i=0;i<emptyneiborNum;i++) {
            	temp+=exps.get(i)/sum;
            	exps.set(i,temp);            	
        	}
            
            //DecimalFormat df1 = new DecimalFormat("0.00");            
	        // for (int i=0;i<emptyneiborNum;i++) 
	         //  	System.out.print(df1.format(exps.get(i))+"  ");     
	        // 	System.out.println();
            
            int seatNum=-1;
            double rand= RandomUtil.nextDouble();// Random number
            for (int i=0;i<emptyneiborNum;i++) {
            	if(rand<exps.get(i)) { 
            		seatNum=i;
            	     break;
            	}
        	}
            //System.out.println("seatNum="+seatNum);
            if(seatNum==-1) return currentSeat;
            
               return emptySeatAround.get(seatNum);
            }
    },
    
    /**
     *
     * @author vivian_zhao
     * @since 2025-2-16
     */
    BestPositionMove{
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            // TODO Auto-generated method stub
        	
            ArrayList<Seat> emptySeatAround = world.get4EmptySeatAround(in
                    .getSeat());
            
            //emptySeatAround.add(in.getSeat());
            
            Collections.shuffle(emptySeatAround); 
	         
            int emptyneiborNum = emptySeatAround.size();
            //System.out.println("emptyneiborNum="+emptyneiborNum);
            Seat currentSeat = in.getSeat();
            Seat result = currentSeat;
           
            if(emptyneiborNum==0) return currentSeat;
         
            float best = in.getAccumulatedPayoff();
          
            for (int i=0;i<emptyneiborNum;i++) {
            	       		
            		in.moveTo(emptySeatAround.get(i),true);//
            	    float f=world.getSeatPayoff(emptySeatAround.get(i));
            	    
  	                if(f>=best) {
  	                	best = f ; result = emptySeatAround.get(i);
  	                }
  	                in.moveTo(currentSeat,true);
            	
            }  //System.out.println();
            
               return result;
            }
    },
    
    
    /**
     */
    ESCAPE{//("escape_migrate") {
        @Override
        public Seat migrate(Individual in, WorldInfo world) {
            ArrayList<Seat> emptySeatAround = world.getAllSeatAround(in.getSeat());
            int seatNum = emptySeatAround.size();
            emptySeatAround.removeIf(new Predicate<Seat>() {
                @Override
                public boolean test(Seat seat) {
                    if(seat.isEmpty())
                        return true;
                    return false;
                }
            });
            if (!emptySeatAround.isEmpty()) {
                Seat emptySeat = emptySeatAround.get((int) (RandomUtil
                        .nextFloat() * emptySeatAround.size()));
                if( seatNum == emptySeatAround.size()){
                    return emptySeat;
                }else {
                    float dl = world.getSeatDefectionLevel(in.getSeat());
                    double migratePossibility = dl / seatNum;
                    if (RandomUtil.nextDouble() < migratePossibility) {
                        return emptySeat;
                    }
                }
            }
            return in.getSeat();
        }

    };

    abstract public Seat migrate(Individual in, WorldInfo world);
}
