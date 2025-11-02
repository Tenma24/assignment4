package topo;

import common.Graph;
import java.util.*;

public class TopologicalSort {
    public long pushes = 0;
    public long pops   = 0;

    public List<Integer> kahn(Graph dag){
        int n = dag.n;
        int[] indeg = new int[n];
        for (Graph.Edge e : dag.edges) indeg[e.v]++;

        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int i=0;i<n;i++) if (indeg[i]==0){ q.add(i); pushes++; }

        List<Integer> out = new ArrayList<>(n);
        while(!q.isEmpty()){
            int v = q.remove(); pops++; out.add(v);
            for (int[] t : dag.adj.get(v)){
                if (--indeg[t[0]] == 0){ q.add(t[0]); pushes++; }
            }
        }
        if (out.size()!=n) throw new IllegalStateException("Not a DAG");
        return out;
    }
}
