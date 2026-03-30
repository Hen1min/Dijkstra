import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

/**
 * Pure data + algorithm state for a step-by-step Dijkstra demo.
 * No Swing code here.
 */
public final class DijkstraModel {

    public static final int INF = Integer.MAX_VALUE / 2;

    public static final class Snapshot {
        public final int currentStep;
        public final boolean demoRunning;
        public final int[] dist;
        public final boolean[] visited;

        Snapshot(int currentStep, boolean demoRunning, int[] dist, boolean[] visited) {
            this.currentStep = currentStep;
            this.demoRunning = demoRunning;
            this.dist = dist;
            this.visited = visited;
        }
    }

    private final Random rnd = new Random();

    private int n;
    private int[][] graph;
    private int source;

    private int[] dist;
    private boolean[] visited;
    private int currentStep;
    private boolean demoRunning;

    private final Deque<Snapshot> history = new ArrayDeque<>();

    public DijkstraModel() {
        setEmpty();
    }

    private void setEmpty() {
        this.n = 0;
        this.graph = new int[0][0];
        this.source = 0;
        this.dist = new int[0];
        this.visited = new boolean[0];
        this.currentStep = 0;
        this.demoRunning = false;
        clearHistoryAndSnapCurrent();
    }

    // region getters
    public int getN() { return n; }
    public int[][] getGraph() { return graph; }
    public int getSource() { return source; }
    public int[] getDist() { return dist; }
    public boolean[] getVisited() { return visited; }
    public int getCurrentStep() { return currentStep; }

    /** True only while the interactive demo is allowed to step forward/backward. */
    public boolean isDemoRunning() { return demoRunning; }

    /** True if there's a previous snapshot we can restore to. */
    public boolean canUndo() { return demoRunning && history.size() > 1; }
    // endregion

    // region history/undo
    private void pushSnapshot() {
        if (dist == null || visited == null) return;
        history.push(new Snapshot(currentStep, demoRunning,
                Arrays.copyOf(dist, dist.length),
                Arrays.copyOf(visited, visited.length)));
    }

    private void clearHistoryAndSnapCurrent() {
        history.clear();
        pushSnapshot();
    }

    public void prevStep() {
        if (!demoRunning) return;
        if (history.size() <= 1) return;
        // discard current
        history.pop();
        Snapshot s = history.peek();
        if (s == null) return;
        this.currentStep = s.currentStep;
        this.demoRunning = s.demoRunning;
        this.dist = Arrays.copyOf(s.dist, s.dist.length);
        this.visited = Arrays.copyOf(s.visited, s.visited.length);
    }
    // endregion

    private static String formatDistArray(int[] dist) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < dist.length; i++) {
            if (dist[i] >= INF) sb.append("∞");
            else sb.append(dist[i]);
            if (i < dist.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Generate a random directed graph with strictly one-direction edges between any pair.
     */
    public void generateRandomGraph(int vertexCount) {
        n = Math.max(1, vertexCount);
        graph = new int[n][n];
        dist = new int[n];
        visited = new boolean[n];

        double pairP = 0.33; // keep density similar to old p=0.18 each direction
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (rnd.nextDouble() <= pairP) {
                    int w = rnd.nextInt(20) + 1;
                    if (rnd.nextBoolean()) graph[i][j] = w;
                    else graph[j][i] = w;
                }
            }
        }

        source = rnd.nextInt(n);

        demoRunning = false;
        currentStep = 0;
        Arrays.fill(dist, INF);
        Arrays.fill(visited, false);

        clearHistoryAndSnapCurrent();

        // Console diagnostics
        System.out.println("\nGenerated random directed graph with " + n + " vertices");
        System.out.println("Source: " + source);
        printGraphToConsole();
    }

    private void printGraphToConsole() {
        System.out.println("Adjacency matrix:");
        System.out.print(" ");
        for (int j = 0; j < n; j++) {
            System.out.printf("%3d", j);
        }
        System.out.println();
        for (int i = 0; i < n; i++) {
            System.out.printf("%2d", i);
            for (int j = 0; j < n; j++) {
                System.out.printf("%3d", graph[i][j]);
            }
            System.out.println();
        }
    }

    public void startDemo() {
        if (n == 0) return;
        Arrays.fill(dist, INF);
        Arrays.fill(visited, false);
        dist[source] = 0;
        demoRunning = true;
        currentStep = 0;
        clearHistoryAndSnapCurrent();

        // Console diagnostics
        System.out.println("\nStart Dijkstra. Source = " + source);
        System.out.println("Step " + currentStep + ": dist = " + formatDistArray(dist));
    }

    public void reset() {
        if (n == 0) {
            setEmpty();
            return;
        }
        demoRunning = false;
        currentStep = 0;
        Arrays.fill(dist, INF);
        Arrays.fill(visited, false);
        clearHistoryAndSnapCurrent();
    }

    /** Hard stop: stop demo and clear undo history so you can't Prev back into a running state. */
    public void stopHard() {
        demoRunning = false;
        clearHistoryAndSnapCurrent();
    }

    public boolean nextStep() {
        if (!demoRunning || currentStep >= n) return false;

        int u = -1;
        for (int i = 0; i < n; i++) {
            if (!visited[i] && (u == -1 || dist[i] < dist[u])) {
                u = i;
            }
        }

        if (u == -1) {
            currentStep = n;
            pushSnapshot();
            System.out.println("Finished (no selectable vertex). Final dist = " + formatDistArray(dist));
            return false;
        }

        visited[u] = true;
        System.out.println("Selected vertex " + u + " (dist = " + (dist[u] >= INF ? "∞" : dist[u]) + ")");

        for (int v = 0; v < n; v++) {
            if (graph[u][v] > 0 && !visited[v]) {
                int newDist = dist[u] + graph[u][v];
                if (newDist < dist[v]) {
                    dist[v] = newDist;
                    System.out.println("  Relax: " + u + " -> " + v + " (w=" + graph[u][v] + "), new dist = " + newDist);
                }
            }
        }

        currentStep++;
        pushSnapshot();

        System.out.println("Step " + currentStep + ": dist = " + formatDistArray(dist));
        if (currentStep >= n) {
            System.out.println("Finished. Final dist = " + formatDistArray(dist));
        }
        return true;
    }

    public String buildInfoText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Source: ").append(n > 0 ? source : "-").append("\n");
        sb.append("Step: ").append(currentStep).append("/").append(n).append("\n\n");
        sb.append(String.format("%-6s %-8s %s\n", "Vertex", "Distance", "Status"));
        for (int i = 0; i < n; i++) {
            String d = (dist.length == 0 || dist[i] >= INF) ? "∞" : String.valueOf(dist[i]);
            String st = (visited.length != 0 && visited[i]) ? "Finalized" : ((dist.length != 0 && dist[i] < INF) ? "Reachable" : "Unknown");
            sb.append(String.format("%-6d %-8s %s\n", i, d, st));
        }
        return sb.toString();
    }
}
