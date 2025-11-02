package common;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Graph {

    public static class Edge {
        public final int u, v, w;
        public Edge(int u, int v, int w){ this.u=u; this.v=v; this.w=w; }
    }

    public final int n;
    public final List<Edge> edges;
    public final List<List<int[]>> adj; // (to, w)

    public Graph(int n, List<Edge> edges){
        this.n = n;
        this.edges = List.copyOf(edges);
        this.adj = new ArrayList<>(n);
        for(int i=0;i<n;i++) adj.add(new ArrayList<>());
        for(Edge e: edges) adj.get(e.u).add(new int[]{e.v, e.w});
    }

    // JSON INPUT
    public static class Loaded {
        public final Graph g;
        public final int source;
        public Loaded(Graph g, int source){ this.g=g; this.source=source; }
    }


    public static Loaded readJson(Path p) throws IOException {
        String s = Files.readString(p);

        int n = extractInt(s, "\"n\"\\s*:\\s*(\\d+)");
        int source = extractInt(s, "\"source\"\\s*:\\s*(\\d+)");

        Pattern trip = Pattern.compile("\\[\\s*(-?\\d+)\\s*,\\s*(-?\\d+)\\s*,\\s*(-?\\d+)\\s*\\]");
        Matcher m = trip.matcher(s);
        List<Edge> es = new ArrayList<>();
        while (m.find()) {
            int u = Integer.parseInt(m.group(1));
            int v = Integer.parseInt(m.group(2));
            int w = Integer.parseInt(m.group(3));
            es.add(new Edge(u,v,w));
        }
        if (n <= 0) throw new IllegalArgumentException("n must be > 0");
        for (Edge e : es) {
            if (e.u < 0 || e.u >= n || e.v < 0 || e.v >= n)
                throw new IllegalArgumentException("Vertex out of range");
        }
        return new Loaded(new Graph(n, es), source);
    }

    private static int extractInt(String s, String regex){
        Matcher m = Pattern.compile(regex).matcher(s);
        if (!m.find()) throw new IllegalArgumentException("Missing: " + regex);
        return Integer.parseInt(m.group(1));
    }

    //CONDENSATION
    public static Graph condense(Graph g, int[] compId, int compCount){
        Set<Long> seen = new HashSet<>();
        List<Edge> es = new ArrayList<>();
        for (Edge e : g.edges) {
            int a = compId[e.u], b = compId[e.v];
            if (a != b) {
                long key = (((long)a)<<32) ^ (b & 0xffffffffL);
                if (seen.add(key)) es.add(new Edge(a,b,e.w));
            }
        }
        return new Graph(compCount, es);
    }

    // JSON OUTPUT
    public static void writeOutputJson(
            Path path,
            List<List<Integer>> sccGroups,
            Graph dag,
            List<Integer> topo,
            long[] distShort, List<Integer> pathShort,
            long[] valLong,   List<Integer> pathLong) throws IOException
    {
        try (BufferedWriter w = Files.newBufferedWriter(path)) {
            w.write("{\n");

            w.write("  \"scc\": [\n");
            for (int i = 0; i < sccGroups.size(); i++){
                w.write("    " + sccGroups.get(i).toString());
                w.write(i+1<sccGroups.size()? ",\n" : "\n");
            }
            w.write("  ],\n");

            w.write("  \"condensation\": {\n");
            w.write("    \"n\": " + dag.n + ",\n");
            w.write("    \"edges\": [");
            for (int i=0;i<dag.edges.size();i++){
                Edge e = dag.edges.get(i);
                w.write("[" + e.u + "," + e.v + "," + e.w + "]");
                if (i+1<dag.edges.size()) w.write(",");
            }
            w.write("]\n  },\n");

            w.write("  \"topo_order\": " + topo.toString() + ",\n");

            w.write("  \"shortest\": {\n");
            w.write("    \"dist\": " + Arrays.toString(distShort) + ",\n");
            w.write("    \"path\": " + pathShort.toString() + "\n");
            w.write("  },\n");

            w.write("  \"longest\": {\n");
            w.write("    \"value\": " + Arrays.toString(valLong) + ",\n");
            w.write("    \"path\": " + pathLong.toString() + "\n");
            w.write("  }\n");

            w.write("}\n");
        }
    }

    //  CSV
    public static void writeMetricsCsv(Path path, List<String[]> rows) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path)) {
            w.write("stage,V,E,time_ms,dfs_visits,dfs_edges,kahn_pushes,kahn_pops,relax_short,relax_long\n");
            for (String[] r : rows) { w.write(String.join(",", r)); w.write("\n"); }
        }
    }

    // Helpers
    public static List<Integer> restorePath(int[] parent, int target){
        ArrayDeque<Integer> st = new ArrayDeque<>();
        int v = target;
        while (v != -1){ st.push(v); v = parent[v]; }
        return new ArrayList<>(st);
    }
}
