import java.io.*;
import java.util.*;

public class MSTProgram {

    // ------------------- classlar -------------------

    static class Vertex {
        String id;
        List<Edge> adjacency; // Grafın komşu listesi
        float key;            // Prim için anahtarımız
        Vertex pred;          // Prim algoritmasında atanan ebeveyn
        boolean inMST;
        Vertex mstParent;       // MST ağacındaki ebeveyn
        List<Vertex> mstChildren; // MST ağacındaki çocuklar

        public Vertex(String id) {
            this.id = id;
            adjacency = new ArrayList<>();
            key = Float.POSITIVE_INFINITY;
            pred = null;
            inMST = false;
            mstParent = null;
            mstChildren = new ArrayList<>();
        }
    }

    static class Edge {
        Vertex u, v;
        float weight;
        boolean inMST;

        public Edge(Vertex u, Vertex v, float weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
            inMST = false;
        }
        public Vertex other(Vertex x) {
            return (x == u) ? v : u;
        }
    }

    static class Graph {
        Map<String, Vertex> vertices;
        List<Edge> edges;

        public Graph() {
            vertices = new LinkedHashMap<>();
            edges = new ArrayList<>();
        }
        public Vertex getVertex(String id) {
            return vertices.get(id);
        }
        public void addVertex(String id) {
            if (!vertices.containsKey(id))
                vertices.put(id, new Vertex(id));
        }
        public void addEdge(String id1, String id2, float weight) {
            if (edgeExists(id1, id2)) {
                System.out.println("Invalid Operation");
                return;
            }
            Vertex u = vertices.get(id1);
            Vertex v = vertices.get(id2);
            if (u == null || v == null)
                return;
            Edge e = new Edge(u, v, weight);
            edges.add(e);
            u.adjacency.add(e);
            v.adjacency.add(e);
        }
        public boolean edgeExists(String id1, String id2) {
            for (Edge e : edges) {
                if ((e.u.id.equals(id1) && e.v.id.equals(id2)) ||
                    (e.u.id.equals(id2) && e.v.id.equals(id1))) {
                    return true;
                }
            }
            return false;
        }
        public Edge getEdge(String id1, String id2) {
            for (Edge e : edges) {
                if ((e.u.id.equals(id1) && e.v.id.equals(id2)) ||
                    (e.u.id.equals(id2) && e.v.id.equals(id1))) {
                    return e;
                }
            }
            return null;
        }
    }

    static class MinHeap {
        List<Vertex> heap;
        Map<Vertex, Integer> pos;
        public MinHeap() {
            heap = new ArrayList<>();
            pos = new HashMap<>();
        }
        public void add(Vertex v) {
            heap.add(v);
            int idx = heap.size() - 1;
            pos.put(v, idx);
            decreaseKey(v, v.key);
        }
        public boolean isEmpty() {
            return heap.isEmpty();
        }
        public Vertex extractMin() {
            if (heap.isEmpty())
                return null;
            Vertex min = heap.get(0);
            Vertex last = heap.remove(heap.size() - 1);
            pos.remove(min);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                pos.put(last, 0);
                heapify(0);
            }
            return min;
        }
        public void decreaseKey(Vertex v, float newKey) {
            int i = pos.get(v);
            v.key = newKey;
            while (i > 0) {
                int p = (i - 1) / 2;
                if (heap.get(p).key > heap.get(i).key) {
                    swap(i, p);
                    i = p;
                } else break;
            }
        }
        public void heapify(int i) {
            while (true) {
                int left = 2 * i + 1, right = 2 * i + 2, smallest = i;
                if (left < heap.size() && heap.get(left).key < heap.get(smallest).key)
                    smallest = left;
                if (right < heap.size() && heap.get(right).key < heap.get(smallest).key)
                    smallest = right;
                if (smallest != i) {
                    swap(i, smallest);
                    i = smallest;
                } else break;
            }
        }
        public void swap(int i, int j) {
            Vertex vi = heap.get(i);
            Vertex vj = heap.get(j);
            heap.set(i, vj);
            heap.set(j, vi);
            pos.put(vi, j);
            pos.put(vj, i);
        }
    }

    // ---------- en başta olan  MST Hesaplama (Prim Algoritmasıyla) ----------
    static void computeMST(Graph graph, String startId) {
        for (Vertex v : graph.vertices.values()) {
            v.key = Float.POSITIVE_INFINITY;
            v.pred = null;
            v.inMST = false;
            v.mstParent = null;
            v.mstChildren.clear();
        }
        Vertex start = graph.getVertex(startId);
        if (start == null)
            return;
        start.key = 0;
        MinHeap heap = new MinHeap();
        for (Vertex v : graph.vertices.values()) {
            heap.add(v);
        }
        while (!heap.isEmpty()) {
            Vertex u = heap.extractMin();
            u.inMST = true;
            if (u.pred != null) {
                u.mstParent = u.pred;
                u.pred.mstChildren.add(u);
            }
            for (Edge e : u.adjacency) {
                Vertex w = (e.u == u) ? e.v : e.u;
                if (!w.inMST && e.weight < w.key) {
                    w.pred = u;
                    heap.decreaseKey(w, e.weight);
                }
            }
        }
    }

    // ---------- Evert (Kök Değiştirdik) ----------
    static void evert(Vertex u) {
        Vertex cur = u;
        Vertex par = cur.mstParent;
        cur.mstParent = null;
        while (par != null) {
            par.mstChildren.remove(cur);
            cur.mstChildren.add(par);
            Vertex temp = par.mstParent;
            par.mstParent = cur;
            cur = par;
            par = temp;
        }
    }

    // ---------- MST'yi Preorder Yazdıralım ----------
    static void printMST(Vertex root, int depth) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            sb.append(". ");
        }
        System.out.println(sb.toString() + root.id);
        List<Vertex> kids = new ArrayList<>(root.mstChildren);
        kids.sort((a, b) -> a.id.compareTo(b.id));
        for (Vertex child : kids) {
            printMST(child, depth + 1);
        }
    }

    // ---------- MST Üzerinde Yol Bulalım  ----------
    static List<Vertex> getMSTPath(Vertex u, Vertex v) {
        List<Vertex> pathU = new ArrayList<>();
        List<Vertex> pathV = new ArrayList<>();
        Vertex cur = u;
        while (cur != null) {
            pathU.add(cur);
            cur = cur.mstParent;
        }
        cur = v;
        while (cur != null) {
            pathV.add(cur);
            cur = cur.mstParent;
        }
        Set<Vertex> setU = new HashSet<>(pathU);
        Vertex common = null;
        for (Vertex x : pathV) {
            if (setU.contains(x)) {
                common = x;
                break;
            }
        }
        List<Vertex> path = new ArrayList<>();
        if (common == null)
            return path;
        int idxU = pathU.indexOf(common);
        int idxV = pathV.indexOf(common);
        for (int i = 0; i < idxU; i++) {
            path.add(pathU.get(i));
        }
        path.add(common);
        List<Vertex> rev = new ArrayList<>();
        for (int i = 0; i < idxV; i++) {
            rev.add(pathV.get(i));
        }
        Collections.reverse(rev);
        path.addAll(rev);
        return path;
    }

    // ---------- Yardımcım1: MST Kenar Ağırlığı ----------
    static float getMSTEdgeWeight(Graph g, Vertex a, Vertex b) {
        Edge e = g.getEdge(a.id, b.id);
        return (e != null) ? e.weight : Float.POSITIVE_INFINITY;
    }

    // ---------- Yardımcım2: MST Bileşeninin Kökünü Bulma ----------
    static Vertex getMSTRoot(Vertex v) {
        while (v.mstParent != null)
            v = v.mstParent;
        return v;
    }

    // ---------- Incremental MST ile  Güncelleme ----------
    static void incrementalUpdate(Graph graph, String uid, String vid, float newEdgeWeight) {
        Vertex u = graph.getVertex(uid);
        Vertex v = graph.getVertex(vid);
        if (u == null || v == null)
            return;
        List<Vertex> path = getMSTPath(u, v);
        if (path.size() < 2)
            return;
        float maxW = -1;
        int maxIdx = -1;
        for (int i = 0; i < path.size() - 1; i++) {
            float wgt = getMSTEdgeWeight(graph, path.get(i), path.get(i + 1));
            if (wgt > maxW) {
                maxW = wgt;
                maxIdx = i;
            }
        }
        if (newEdgeWeight >= maxW)
            return;
        Vertex x = path.get(maxIdx);
        Vertex y = path.get(maxIdx + 1);
        if (x.mstChildren.contains(y)) {
            x.mstChildren.remove(y);
            y.mstParent = null;
        } else if (y.mstChildren.contains(x)) {
            y.mstChildren.remove(x);
            x.mstParent = null;
            Vertex temp = x;
            x = y;
            y = temp;
        }
        Vertex rootU = getMSTRoot(u);
        Vertex rootY = getMSTRoot(y);
        Vertex r, s;
        if (rootU == rootY) {
            r = u;
            s = v;
        } else {
            r = v;
            s = u;
        }
        if (getMSTRoot(s) != getMSTRoot(y)) {
            Vertex temp = r;
            r = s;
            s = temp;
        }
        evert(s);
        s.mstParent = r;
        r.mstChildren.add(s);
    }

    // ---------- Güncellemede kullandığım kısım----------
    static void updateAndIncremental(Graph graph, String id1, String id2, float value, boolean isDecrease) {
        if (!isDecrease) {
            if (graph.edgeExists(id1, id2)) {
                System.out.println("Invalid Operation");
                return;
            }
            graph.addEdge(id1, id2, value);
            incrementalUpdate(graph, id1, id2, value);
        } else {
            Edge e = graph.getEdge(id1, id2);
            if (e == null) {
                System.out.println("Invalid Operation");
                return;
            }
            float newW = e.weight - value;
            if (newW <= 0)
                newW = 0.001f;
            e.weight = newW;
            incrementalUpdate(graph, id1, id2, newW);
        }
    }

    // ---------- Ana Programım ----------
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java MSTProgram <inputfile>");
            return;
        }
        String filename = args[0];
        Scanner sc = new Scanner(new File(filename));
        int V = Integer.parseInt(sc.nextLine().trim());
        Graph graph = new Graph();
        for (int i = 0; i < V; i++) {
            String vid = sc.nextLine().trim();
            graph.addVertex(vid);
        }
        int E = Integer.parseInt(sc.nextLine().trim());
        for (int i = 0; i < E; i++) {
            String[] parts = sc.nextLine().trim().split("\\s+");
            if (parts.length != 3) {
                System.out.println("Invalid edge format");
                continue;
            }
            graph.addEdge(parts[0], parts[1], Float.parseFloat(parts[2]));
        }
        String startId = graph.vertices.keySet().iterator().next();
        computeMST(graph, startId);
        
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty())
                continue;
            // "quit" komutu geldiğinde, hiçbir çıktı vermeden döngüden çık.
            if (line.equals("quit"))
                break;
            System.out.println("Directive-----------------> " + line);
            String[] parts = line.split("\\s+");
            String directive = parts[0];
            switch (directive) {
                case "print-mst":
                    String rootId = parts[1];
                    Vertex root = graph.getVertex(rootId);
                    if (root == null)
                        continue;
                    if (!root.id.equals(startId)) {
                        evert(root);
                        printMST(root, 0);
                    } else {
                        printMST(root, 0);
                    }
                    break;
                case "path":
                    Vertex u = graph.getVertex(parts[1]);
                    Vertex v = graph.getVertex(parts[2]);
                    if (u == null || v == null)
                        continue;
                    List<Vertex> path = getMSTPath(u, v);
                    if (path.isEmpty()) {
                        System.out.println("No path found");
                    } else {
                        StringJoiner sj = new StringJoiner(", ");
                        for (Vertex vertex : path)
                            sj.add(vertex.id);
                        System.out.println(sj.toString());
                    }
                    break;
                case "insert-edge":
                    updateAndIncremental(graph, parts[1], parts[2], Float.parseFloat(parts[3]), false);
                    break;
                case "decrease-weight":
                    updateAndIncremental(graph, parts[1], parts[2], Float.parseFloat(parts[3]), true);
                    break;
            }
        }
        sc.close();
    }
}


