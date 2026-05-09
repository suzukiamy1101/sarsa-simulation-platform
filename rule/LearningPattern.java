package com.example.sarsasimulationplatform.rule;

import com.example.sarsasimulationplatform.entity.Individual;
import com.example.sarsasimulationplatform.utils.RandomUtil;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;

public enum LearningPattern {
	
	/**
     * MAXPAYOFF
     */
    MAXPAYOFF{//"max_payoff_learning") {
        @Override
        public Individual getTeacher(Individual in) {
            Individual maxPayoffNeighbour = null;
             ArrayList<Individual> neighbours = in.getNeighbours();
            // System.out.println("imitate:"+neighbours.size());
            if (!neighbours.isEmpty()) {
                maxPayoffNeighbour = neighbours.get(0);
                for (Individual nei : neighbours) {
                    if (nei.getAccumulatedPayoff() > maxPayoffNeighbour
                            .getAccumulatedPayoff())
                        maxPayoffNeighbour = nei;
                }
            }
           // if (maxPayoffNeighbour != null) System.out.println("maxPayoffNeighbour:"+maxPayoffNeighbour.getAccumulatedPayoff());
            if (maxPayoffNeighbour != null
                    && maxPayoffNeighbour.getAccumulatedPayoff() > in.getAccumulatedPayoff())
                return maxPayoffNeighbour;
            else {
                return null;
            }
        }
    },       
   
    FERMI{//"fermi_learning") {

        float noise = 0.1f; //

        @Override
        public Individual getTeacher(Individual in) {
            // TODO Auto-generated method stub
            double imitatePosibility = 0;
            final ArrayList<Individual> neighbours = in.getNeighbours();
            
            if (!neighbours.isEmpty()) {
                Individual neighbour = neighbours.get((int) (RandomUtil
                        .nextFloat() * neighbours.size()));
                imitatePosibility = 1 / (1 + Math.exp((in
                        .getAccumulatedPayoff() - neighbour
                        .getAccumulatedPayoff())
                        / noise));
                if (RandomUtil.nextDouble() < imitatePosibility) {
                    return neighbour;
                    // System.out.println(""+this+" learn from \n\t"+neighbour+" with "
                    // +imitatePosibility);
                }
            }
            return null;
        }
    };
    
    public float learn(Individual in) {
       
        Individual teacher = getTeacher(in);
        if (teacher == null)
            return in.getStrategy();
        else
            return teacher.getStrategy();
    }

    abstract public Individual getTeacher(Individual in);
}
