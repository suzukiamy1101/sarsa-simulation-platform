package com.example.sarsasimulationplatform.test;

public class newtest {
    //输入一个未知n*n的矩阵，里面分别是0和1，1代表i服务器和j服务器之间有连接。
    //求出需要发送几次信号能全部连通
    //这个矩阵是输入多少是多少，比如输入0 1 0，1 0 1，0 1 0，
    public static int min(int[][] matrix) {
        int n = matrix.length;
        boolean[] visited = new boolean[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfs(matrix, visited, i);
                count++;
            }
        }
        return count;
    }

    private static void dfs(int[][] matrix, boolean[] visited, int i) {
        for (int j = 0; j < matrix.length; j++) {
            if (matrix[i][j] == 1 && !visited[j]) {
                visited[j] = true;
                dfs(matrix, visited, j);
            }
        }
    }
}
