package app;

import common.Graph;
import scc.StrongComponents;
import topo.TopologicalSort;
import dagsp.PathDAG;

import java.nio.file.*;
import java.util.*;
import static common.Graph.*;

public class Main {

    public static void main(String[] args) throws Exception {
        Path in  = Paths.get("data/project_input.json");
        Path out = Paths.get("data/project_output.json");
        Path csv = Paths.get("data/project_metrics.csv");

        long t0 = System.nanoTime();
        Graph.Loaded L = Graph.readJson(in);
        Graph g = L.g; int src = L.source;
        long t1 = System.nanoTime();

        StrongComponents scc = new StrongComponents();
        long sccStart = System.nanoTime();
        StrongComponents.Result r = scc.run(g);
        long sccEnd   = System.nanoTime();
        List<List<Integer>> groups = StrongComponents.groups(r.compId, r.compCount);

        long condStart = System.nanoTime();
        Graph dag = Graph.condense(g, r.compId, r.compCount);
        long condEnd = System.nanoTime();

        TopologicalSort topo = new TopologicalSort();
        long topoStart = System.nanoTime();
        List<Integer> order = topo.kahn(dag);
        long topoEnd   = System.nanoTime();

        PathDAG dsp = new PathDAG();
        long spStart = System.nanoTime();
        PathDAG.Shortest sp = dsp.shortest(dag, order, src < dag.n ? src : 0);
        long spEnd   = System.nanoTime();

        long lpStart = System.nanoTime();
        PathDAG.Longest lp = dsp.longest(dag, order, src < dag.n ? src : 0);
        long lpEnd   = System.nanoTime();

        int bestS = 0, bestL = 0;
        for(int i=0;i<dag.n;i++){
            if (sp.dist[i] < PathDAG.INF && sp.dist[i] > sp.dist[bestS]) bestS=i;
            if (lp.val[i] > lp.val[bestL]) bestL=i;
        }

        List<Integer> pathShort = Graph.restorePath(sp.parent, bestS);
        List<Integer> pathLong  = Graph.restorePath(lp.parent, bestL);

        Graph.writeOutputJson(out, groups, dag, order, sp.dist, pathShort, lp.val, pathLong);

        List<String[]> rows = new ArrayList<>();
        rows.add(row("read", g.n, g.edges.size(), ms(t1-t0), 0,0,0,0,0,0));
        rows.add(row("scc",  g.n, g.edges.size(), ms(sccEnd-sccStart), scc.dfsVertexVisits, scc.dfsEdgeScans,0,0,0,0));
        rows.add(row("condense", dag.n, dag.edges.size(), ms(condEnd-condStart), 0,0,0,0,0,0));
        rows.add(row("topo", dag.n, dag.edges.size(), ms(topoEnd-topoStart), 0,0, topo.pushes, topo.pops,0,0));
        rows.add(row("shortest", dag.n, dag.edges.size(), ms(spEnd-spStart), 0,0,0,0, dsp.relaxationsShort,0));
        rows.add(row("longest",  dag.n, dag.edges.size(), ms(lpEnd-lpStart), 0,0,0,0, 0, dsp.relaxationsLong));
        Graph.writeMetricsCsv(csv, rows);

        System.out.println("SCC count = " + r.compCount + " ; groups = " + groups);
        System.out.println("DAG: V=" + dag.n + " E=" + dag.edges.size());
        System.out.println("Topo: " + order);
        System.out.println("Shortest best(target="+bestS+"): " + pathShort + "  dist=" + sp.dist[bestS]);
        System.out.println("Longest  best(target="+bestL+"): " + pathLong  + "  val="  + lp.val[bestL]);
        System.out.println("Metrics → " + csv);
        System.out.println("Output  → " + out);
    }

    private static String[] row(String stage, int V, int E, long tms,
                                long dv,long de,long kp,long kpop,long rs,long rl){
        return new String[]{
                stage, String.valueOf(V), String.valueOf(E), String.valueOf(tms),
                String.valueOf(dv), String.valueOf(de), String.valueOf(kp),
                String.valueOf(kpop), String.valueOf(rs), String.valueOf(rl)
        };
    }
    private static long ms(long ns){ return ns/1_000_000L; }
}
