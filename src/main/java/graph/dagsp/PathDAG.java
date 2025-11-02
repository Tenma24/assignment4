package dagsp;

import common.Graph;
import java.util.*;

public class PathDAG {

    public long relaxationsShort = 0;
    public long relaxationsLong  = 0;

    public static final long INF    = (long)1e18;
    public static final long NEG_INF= -(long)1e18;

    public static class Shortest {
        public final long[] dist; public final int[] parent;
        public Shortest(long[] d, int[] p){ dist=d; parent=p; }
    }
    public static class Longest {
        public final long[] val; public final int[] parent;
        public Longest(long[] v, int[] p){ val=v; parent=p; }
    }

    public Shortest shortest(Graph dag, List<Integer> topo, int src){
        long[] d=new long[dag.n]; int[] p=new int[dag.n];
        Arrays.fill(d, INF); Arrays.fill(p, -1); d[src]=0;
        for(int v: topo){
            if (d[v]==INF) continue;
            for(int[] t: dag.adj.get(v)){
                long nd = d[v] + t[1];
                if (nd < d[t[0]]){ d[t[0]] = nd; p[t[0]] = v; relaxationsShort++; }
            }
        }
        return new Shortest(d,p);
    }

    public Longest longest(Graph dag, List<Integer> topo, int src){
        long[] val=new long[dag.n]; int[] p=new int[dag.n];
        Arrays.fill(val, NEG_INF); Arrays.fill(p, -1); val[src]=0;
        for(int v: topo){
            if (val[v]==NEG_INF) continue;
            for(int[] t: dag.adj.get(v)){
                long nd = val[v] + t[1];
                if (nd > val[t[0]]){ val[t[0]] = nd; p[t[0]] = v; relaxationsLong++; }
            }
        }
        return new Longest(val,p);
    }
}
