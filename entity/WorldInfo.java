package com.example.sarsasimulationplatform.entity;

import com.example.sarsasimulationplatform.utils.WorldDetail;

import java.util.ArrayList;
import java.util.List;

import com.example.sarsasimulationplatform.rule.GamblingRule;

public interface WorldInfo {

    /**
     * ���ض�ά����Ŀ��
     */
    int getLength();

    /**
     * ���ظ�λ����Χ����ˮƽ
     */
    float getSeatDefectionLevel(Seat s);

    /**
     * ���ظ�λ����Χ����ˮƽ
     */
    float getSeatCooperationLevel(Seat s);
    
    float getSeatPayoff(Seat s);
    
    float getSeat4Payoff(Seat s);

    /**
     * �ҵ�����λ��Χ������ֱ���ھӾ��뷶Χ�ڵ�������λ
     */
    ArrayList<Seat> getAllSeatAround(Seat s);

    /**
     * �ҵ�����λ��Χ������ֱ���ھӾ��뷶Χ�ڵġ��ա���λ
     */
    ArrayList<Seat> getEmptySeatAround(Seat s);
    // 新增方向查询方法
    List<Seat> getEmptySeatAbove(Seat seat);
    List<Seat> getEmptySeatBelow(Seat seat);
    List<Seat> getEmptySeatLeft(Seat seat);
    List<Seat> getEmptySeatRight(Seat seat);
    /**
     * �ҵ�����λ��Χ������ֱ���ھӾ��뷶Χ�ڵı�ռ�ݵ���λ
     */
    ArrayList<Seat> getOccupiedSeatAround(Seat s);
    
    ArrayList<Seat> get4OccupiedSeatAround(Seat s);

    ArrayList<Seat> get4EmptySeatAround(Seat s);
    /**
     * ����ģ����ƽ��������
     */
    float getGlobalCooperationLevel();
    
    GamblingRule getGamblingRule();

    /**
     * ����ģ����ƽ�������ʺͲ�ȡ���ֲ��Ը�����ռ�ı���
     */
    WorldDetail getWorldDetail();

    /**
     * ���ظ���ƽ���ھ���Ŀ
     */
    float getAverageNeighbourNum();

    /**
     * ���ظ�������
     */
    int getPopulationNum();
    
    

    /**
     * ���ַ�������ʽ���ص�ǰģ���˿ڷֲ�ͼ
     */
    String getIndividualStrategyPicture();

    /**
     * ���ַ�������ʽ���ص�ǰģ���˿�����ֲ�ͼ
     */
    String getIndividualPayoffPicture();

    String getIndividualAllPicture();

}
