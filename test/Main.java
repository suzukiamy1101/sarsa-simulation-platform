package com.example.sarsasimulationplatform.test;

import java.util.*;

public class Main {
    /*给出一个n个点，m条边的有向无环图，以点x为首都，现在需要从任何点出发都可以访问首都，问要添加的边数
    输入：
    3 1 1
    2 3
    输出：
    1
    第二行及以后的输入为每条边的两个端点
    需要保证没有重边和环
    * */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int m = sc.nextInt();
        int x = sc.nextInt();

        // 记录每个点的入度
        int[] inDegree = new int[n + 1];

        for (int i = 0; i < m; i++) {
            int a = sc.nextInt();
            int b = sc.nextInt();
            inDegree[b]++;
        }

        // 统计除首都外入度为 0 的点数
        int count = 0;
        for (int i = 1; i <= n; i++) {
            if (i != x && inDegree[i] == 0) {
                count++;
            }
        }

        System.out.println(count);
    }
}
