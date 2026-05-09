package com.example.sarsasimulationplatform.entity;

//import com.sun.javafx.scene.traversal.Direction;
import org.json.JSONObject;
import com.example.sarsasimulationplatform.rule.NeighbourCoverage;
import com.example.sarsasimulationplatform.utils.Predicate;
import com.example.sarsasimulationplatform.utils.Vector2;

import java.util.ArrayList;

/**
 * ������ÿһ�����ӣ���������һ������
 */
public class Seat implements JsonEntity {
    /**
     * ��λ��������������λ�� �к�i
     */
    public int seat_i;
    /**
     * ��λ��������������λ�� �к�j
     */
    public int seat_j;
    /**
     * ��λ�ϵĸ��壬û�и���ʱΪnull
     */
    Individual owner;

    ArrayList<Seat> seatAroundList;

    public Seat(int i, int j) {
        seat_i = i;
        seat_j = j;
    }

    public int getX() {
        return seat_i;
    }
    public int getY() {
        return seat_j;
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT;
    }
    // 新增方法：计算当前座位相对于另一个座位的方向
    public Direction getDirectionFrom(Seat other) {
        int dx = this.seat_i - other.seat_i;
        int dy = this.seat_j - other.seat_j;

        if (dx == 0 && dy == -1) return Direction.UP;
        if (dx == 0 && dy == 1)  return Direction.DOWN;
        if (dx == -1 && dy == 0) return Direction.LEFT;
        if (dx == 1 && dy == 0)  return Direction.RIGHT;
        return null; // 非相邻方向
    }

    public void setSeatAroundList(Seat[][] grid, NeighbourCoverage neighbourCoverage) {
        int L = grid.length;
        ArrayList<Vector2> vector2s = neighbourCoverage.getCoverageVector();
        seatAroundList = new ArrayList<>(vector2s.size());
        int x, y;
        for (Vector2 v : vector2s) {
            x = seat_i + v.x;
            y = seat_j + v.y;
          //�����������ڴ���������������������
            if ( x < 0 ) x =  x + L;  
            if ( x >= L ) x = x - L ;
            if ( y < 0 ) y =  y + L;
            if ( y >= L ) y = y - L ;
          //  if (x >= 0 && x < L && y >= 0 && y < L) {
                // System.out.println("seat("+i+","+j+"): "+x+","+y);
                seatAroundList.add(grid[x][y]);
          //  }
        }
    }

    /**
     * �ҵ�����λ��Χ������ֱ���ھӾ��뷶Χ�ڵ���λ
     */
    public ArrayList<Seat> getSeatAround(Predicate<Seat> test) {
        // seatAround.clear();
        ArrayList<Seat> seatAround = new ArrayList<>(seatAroundList.size());
      //  int i, j;
     //   i = seat_i;
     //   j = seat_j;
     //   int x, y;
        for (Seat s : seatAroundList) {
            if (test.test(s)) {
                seatAround.add(s);
            }
        }
        return seatAround;
    }
    
    //该函数只能返回上下左右四个相邻位置
    public ArrayList<Seat> get4SeatAround(Predicate<Seat> test) {
        // seatAround.clear();
        ArrayList<Seat> seatAround = new ArrayList<>(4);
        for (Seat s : seatAroundList) {
         if((s.seat_i == this.seat_i)||(s.seat_j == this.seat_j)){     	
            if (test.test(s)) {           	
                seatAround.add(s);
            }
          }
        }
        return seatAround;
    }
    
    

    /**
     * ��ȡ���ڸ�λ�õĸ��壬û�з���null
     */
    public Individual getOwner() {
        return owner;
    }

    public void setOwner(Individual in) {
        this.owner = in;
        if (in != null)
            in.setSeat(this);
    }

    /**
     * ���ظ���λ�Ƿ��ǿյ�
     */
    public boolean isEmpty() {
        return owner == null;
    }
    
    /**
     * ��������λ�Ƿ���ͬһλ��
     */
    public boolean equeals(Seat aotherSeat) {
    	if (this.seat_i==aotherSeat.seat_i&&this.seat_j==aotherSeat.seat_j) return true;
        return false;
    }

    @Override
    public String toString() {
        return "(" + seat_i + "," + seat_j + ")\t";
    }

    @Override
    public JSONObject getJSONObject() {
        return new JSONObject().put("x", seat_i).put("y", seat_j);
    }

    @Override
    public Seat initFromJSONSource(String source) {
        JSONObject jo = new JSONObject(source);
        return initFromJSONObject(jo);
    }

    @Override
    public Seat initFromJSONObject(JSONObject jsonObject) {
        seat_i = jsonObject.getInt("x");
        seat_j = jsonObject.getInt("y");
        return this;
    }

    public static void main(String[] args) {
        int L = 5;
        Seat[][] grid;
        NeighbourCoverage neighbourCoverage = NeighbourCoverage.Von;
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
                System.out.println("seat " + grid[i][j].seat_i + "," + grid[i][j].seat_j + ": " + grid[i][j].getSeatAround(new Predicate<Seat>() {
                    @Override
                    public boolean test(Seat object) {
                        return true;
                    }
                }));
            }
        }
        System.out.println();
    }

}