package scc;

import common.Graph;
import java.util.*;

public class StrongComponents {

    public long dfsVertexVisits = 0;
    public long dfsEdgeScans   = 0;

    public static class Result {
        public final int[] compId;
        public final int compCount;
        public Result(int[] compId, int compCount){
            this.compId = compId; this.compCount = compCount;
        }
    }

    public Result run(Graph g){
        int n = g.n;
        int time = 0;
        int[] tin = new int[n], low = new int[n], compId = new int[n];
        Arrays.fill(tin, -1);
        Deque<Integer> st = new ArrayDeque<>();
        boolean[] inSt = new boolean[n];
        int compCounter = 0;

        for (int v=0; v<n; v++){
            if (tin[v] == -1){
                time = dfs(v, time, g, tin, low, st, inSt, compId, new int[]{compCounter});
                compCounter = Math.max(compCounter, max(compId)+1);
            }
        }
        return new Result(compId, max(compId)+1);
    }

    private int dfs(int v, int time, Graph g, int[] tin, int[] low,
                    Deque<Integer> st, boolean[] inSt, int[] compId, int[] compCounter){
        tin[v] = low[v] = time++; dfsVertexVisits++;
        st.push(v); inSt[v] = true;

        for (int[] t : g.adj.get(v)){
            int u = t[0]; dfsEdgeScans++;
            if (tin[u] == -1){
                time = dfs(u, time, g, tin, low, st, inSt, compId, compCounter);
                low[v] = Math.min(low[v], low[u]);
            } else if (inSt[u]){
                low[v] = Math.min(low[v], tin[u]);
            }
        }

        if (low[v] == tin[v]){
            while (true){
                int u = st.pop(); inSt[u] = false;
                compId[u] = compCounter[0];
                if (u == v) break;
            }
            compCounter[0]++;
        }
        return time;
    }

    private int max(int[] a){ int mx=-1; for(int x:a) mx=Math.max(mx,x); return mx; }

    public static List<List<Integer>> groups(int[] compId, int compCount){
        List<List<Integer>> gs = new ArrayList<>(compCount);
        for (int i=0;i<compCount;i++) gs.add(new ArrayList<>());
        for (int v=0; v<compId.length; v++) gs.get(compId[v]).add(v);
        return gs;
    }
}
