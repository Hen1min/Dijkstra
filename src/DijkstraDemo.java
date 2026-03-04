import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.ArrayDeque;
import java.util.Deque;

public class DijkstraDemo extends JPanel{
    // Data structures (dynamically sized)
    private int n;
    private int[][] graph;
    private int source;

    // Dijkstra state
    private int[] dist;
    private boolean[] visited;
    private int currentStep = 0;
    private boolean demoRunning = false;

    private Point[] positions;

    // --- Undo snapshots ---
    private static final class DemoSnapshot {
        final int currentStep;
        final boolean demoRunning;
        final int[] dist;
        final boolean[] visited;

        DemoSnapshot(int currentStep, boolean demoRunning, int[] dist, boolean[] visited) {
            this.currentStep = currentStep;
            this.demoRunning = demoRunning;
            this.dist = dist;
            this.visited = visited;
        }
    }

    // Keep a history of states so we can go back (top = latest).
    private final Deque<DemoSnapshot> history = new ArrayDeque<>();

    private void pushSnapshot() {
        if (dist == null || visited == null) return;
        history.push(new DemoSnapshot(currentStep, demoRunning, Arrays.copyOf(dist, dist.length), Arrays.copyOf(visited, visited.length)));
    }

    private void clearHistoryAndSnapCurrent() {
        history.clear();
        pushSnapshot();
    }

    private void restoreSnapshot(DemoSnapshot s) {
        if (s == null) return;
        currentStep = s.currentStep;
        demoRunning = s.demoRunning;
        dist = Arrays.copyOf(s.dist, s.dist.length);
        visited = Arrays.copyOf(s.visited, s.visited.length);
        updateInfoArea();
        repaint();
    }

    public void prevStep(){
        // If demo isn't running, we don't allow undo navigation.
        if (!demoRunning) return;

        if (history.size() <= 1) {
            // nothing to undo (we always keep the current snapshot)
            return;
        }

        // Pause autoplay when user manually undoes.
        autoTimer.stop();
        autoPlayButton.setSelected(false);
        autoPlayButton.setText("▶ Auto");

        // Discard current snapshot and restore previous.
        history.pop();
        restoreSnapshot(history.peek());
    }

    // UI controls
    private final JTextArea infoArea = new JTextArea();
    private final JToggleButton autoPlayButton = new JToggleButton("▶ Auto");
    private final JSlider speedSlider = new JSlider(100, 2000, 800);
    private final Timer autoTimer;

    // Toolbar buttons (wired in main)
    private JButton prevButton;
    private JButton nextButton;
    private JButton startButton;
    private JButton generateButton;
    private JButton stopButton;
    private JButton resetButton;

    private void setNavEnabled(boolean enabled) {
        if (prevButton != null) prevButton.setEnabled(enabled);
        if (nextButton != null) nextButton.setEnabled(enabled);
        if (autoPlayButton != null) autoPlayButton.setEnabled(enabled);
        if (speedSlider != null) speedSlider.setEnabled(enabled);
    }

    public DijkstraDemo(){
        setPreferredSize(new Dimension(800,600));
        setBackground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        infoArea.setBackground(new Color(250,250,250));
        infoArea.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        autoTimer = new Timer(speedSlider.getValue(), e -> nextStep());
        speedSlider.addChangeListener((ChangeEvent e) -> {
            int d = speedSlider.getValue();
            autoTimer.setDelay(d);
        });

        autoPlayButton.addActionListener((ActionEvent e) -> {
            if (autoPlayButton.isSelected()){
                autoPlayButton.setText("⏸ Pause");
                if (!demoRunning) startDemo();
                autoTimer.start();
            }else{
                autoPlayButton.setText("▶ Auto");
                autoTimer.stop();
            }
        });

        // initial empty state
        n = 0;
        graph = new int[0][0];
        dist = new int[0];
        visited = new boolean[0];
        positions = new Point[0];
        clearHistoryAndSnapCurrent();
        updateInfoArea();
    }

    // Generate a random directed graph with specified vertex count
    private void generateRandomGraph(int vertexCount){
        n = Math.max(1, vertexCount);

        graph = new int[n][n];
        dist = new int[n];
        visited = new boolean[n];
        positions = new Point[n];

        // generate strictly one-direction edges
        // We iterate unordered pairs (i < j). For each pair we either add no edge, or add exactly one directed edge.
        // Density note: previously each direction existed with probability p=0.18 independently.
        // Probability that at least one edge existed between i and j was 1-(1-p)^2 ≈ 0.3276.
        // We use pairP ≈ 0.33 so the overall number of connections stays similar.
        double pairP = 0.33;
        for (int i = 0; i < n; i++){
            for (int j = i + 1; j < n; j++){
                if (Math.random() <= pairP){
                    int w = (int)(Math.random() * 20) + 1;
                    if (Math.random() < 0.5){
                        graph[i][j] = w; // i -> j
                    }else{
                        graph[j][i] = w; // j -> i
                    }
                }
            }
        }

        // random source vertex
        source = (int)(Math.random() * n);

        // reset state (so UI doesn't keep previous colors)
        demoRunning = false;
        currentStep = 0;
        Arrays.fill(dist, Integer.MAX_VALUE / 2);
        Arrays.fill(visited, false);

        // stop autoplay if it was running
        autoTimer.stop();
        autoPlayButton.setSelected(false);
        autoPlayButton.setText("▶ Auto");

        calcPositions();
        clearHistoryAndSnapCurrent();
        updateInfoArea();
        repaint();

        // keep console output for debugging
        System.out.println("\nGenerated random directed graph with " + n + " vertices");
        System.out.println("Source: " + source);
        printGraph();
    }

    // Print adjacency matrix (console)
    private void printGraph(){
        System.out.println("Adjacency matrix:");
        System.out.print(" ");
        for (int j = 0; j < n; j++){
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

    // Initialize Dijkstra
    public void startDemo(){
        if (n == 0){
            System.out.println("Please generate a graph first!");
            return;
        }

        Arrays.fill(dist, Integer.MAX_VALUE/2);
        Arrays.fill(visited, false);
        dist[source] = 0;

        demoRunning = true;
        currentStep = 0;

        setNavEnabled(true);
        clearHistoryAndSnapCurrent();
        updateInfoArea();
        repaint();
    }

    private void printDistances(){
        System.out.print("Step " + currentStep + ": distances = [");
        for (int i = 0; i < n; i++){
            if (dist[i] >= Integer.MAX_VALUE / 2){
                System.out.print("∞");
            }else {
                System.out.printf("%2d", dist[i]);
            }
            if (i < n-1){
                System.out.print(", ");
            }
        }
        System.out.println("]");
    }

    public void nextStep(){
        if (!demoRunning || currentStep >= n){
            if (currentStep >= n){
                System.out.println("Finished!");
                autoPlayButton.setSelected(false);
                autoPlayButton.setText("▶ Auto");
                autoTimer.stop();
                // keep navigation enabled so user can still Prev after finishing
            }
            return;
        }

        int u = -1;
        for (int i = 0; i < n; i++){
            if (!visited[i] && (u == -1 || dist[i] < dist[u])){
                u = i;
            }
        }

        if (u == -1){
            currentStep = n; // force end
            pushSnapshot();
            updateInfoArea();
            repaint();
            return;
        }

        visited[u] = true;
        System.out.println("Selected vertex " + u + " (current shortest distance = " + dist[u] + ")");

        for (int v = 0; v < n; v++){
            if (graph[u][v] > 0 && !visited[v]){
                int newDist = dist[u] + graph[u][v];
                if (newDist < dist[v]){
                    dist[v] = newDist;
                    System.out.println("Update: " + u + " -> " + v + " new distance = " + newDist);
                }
            }
        }

        currentStep++;
        printDistances();
        pushSnapshot();
        updateInfoArea();
        repaint();
    }

    // compute vertex positions (centered in the drawing canvas)
    private void calcPositions(){
        if (n <= 0) return;

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        int cx = w / 2;
        int cy = h / 2;

        // leave some padding so nodes/labels don't go outside
        int margin = 70;
        int r = Math.max(80, Math.min(w, h) / 2 - margin);

        for (int i = 0; i < n; i++){
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            int x = cx + (int)(r * Math.cos(angle));
            int y = cy + (int)(r * Math.sin(angle));
            positions[i] = new Point(x,y);
        }
    }

    // update right-side info area
    private void updateInfoArea(){
        StringBuilder sb = new StringBuilder();
        sb.append("Source: ").append(n>0?source:"-").append("\n");
        sb.append("Step: ").append(currentStep).append("/").append(n).append("\n\n");
        sb.append(String.format("%-6s %-8s %s\n", "Vertex", "Distance", "Status"));
        for (int i = 0; i < n; i++){
            String d = dist.length == 0 || dist[i] >= Integer.MAX_VALUE/2 ? "∞" : String.valueOf(dist[i]);
            String st = (visited.length != 0 && visited[i]) ? "Finalized" : ((dist.length != 0 && dist[i] < Integer.MAX_VALUE/2) ? "Reachable" : "Unknown");
            sb.append(String.format("%-6d %-8s %s\n", i, d, st));
        }
        infoArea.setText(sb.toString());
    }

    // draw an arrow from a to b
    private void drawArrow(Graphics2D g2d, Point a, Point b){
        // shorten the line at both ends to avoid overlapping node circles
        double dx = b.x - a.x, dy = b.y - a.y;
        double distAB = Math.hypot(dx, dy);
        if (distAB < 1) return;
        double offset = 18; // node radius + margin
        double sx = a.x + dx * (offset / distAB);
        double sy = a.y + dy * (offset / distAB);
        double ex = b.x - dx * (offset / distAB);
        double ey = b.y - dy * (offset / distAB);

        g2d.drawLine((int)sx, (int)sy, (int)ex, (int)ey);

        double angle = Math.atan2(ey - sy, ex - sx);
        double ah = 10; // arrowhead size
        Path2D.Double path = new Path2D.Double();
        path.moveTo(ex, ey);
        path.lineTo(ex - ah * Math.cos(angle - Math.PI / 7), ey - ah * Math.sin(angle - Math.PI / 7));
        path.lineTo(ex - ah * Math.cos(angle + Math.PI / 7), ey - ah * Math.sin(angle + Math.PI / 7));
        path.closePath();
        g2d.fill(path);
    }

    // painting
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        // keep layout centered even after window resize
        if (n > 0 && positions != null && positions.length == n) {
            calcPositions();
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // background gradient
        int w = getWidth(), h = getHeight();
        GradientPaint gp = new GradientPaint(0,0,new Color(245,250,255), 0,h,new Color(220,230,250));
        g2d.setPaint(gp);
        g2d.fillRect(0,0,w,h);

        if (n == 0){
            g2d.setColor(new Color(60,60,60));
            g2d.setFont(getFont().deriveFont(Font.BOLD, 18f));

            String msg = "Click \"Generate Graph\" to start the Dijkstra demo";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (w - fm.stringWidth(msg)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(msg, Math.max(10, x), y);
            return;
        }

        // draw directed edges (lines + arrowheads)
        g2d.setStroke(new BasicStroke(2f));
        for (int u = 0; u < n; u++){
            for (int v = 0; v < n; v++){
                if (graph[u][v] > 0){
                    // edge color
                    g2d.setColor(new Color(180,180,180,200));
                    drawArrow(g2d, positions[u], positions[v]);

                    // weight label (with small background) at middle
                    int mx = (positions[u].x + positions[v].x) / 2;
                    int my = (positions[u].y + positions[v].y) / 2;
                    String wtxt = String.valueOf(graph[u][v]);
                    FontMetrics fm = g2d.getFontMetrics();
                    int tw = fm.stringWidth(wtxt) + 8;
                    int th = fm.getHeight() - 2;
                    g2d.setColor(new Color(255,255,240,220));
                    g2d.fillRoundRect(mx - tw/2, my - th/2, tw, th, 8, 8);
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.drawRoundRect(mx - tw/2, my - th/2, tw, th, 8, 8);
                    g2d.drawString(wtxt, mx - fm.stringWidth(wtxt)/2, my + fm.getAscent()/2 - 2);
                }
            }
        }

        // draw vertices (shadow -> fill -> border -> id)
        for (int i = 0; i < n; i++){
            Point p = positions[i];
            // shadow
            g2d.setColor(new Color(0,0,0,40));
            g2d.fillOval(p.x - 13, p.y - 10, 30, 18);

            // color by state
            if (visited[i]){
                g2d.setColor(new Color(0,120,0));
            }else if (dist[i] < Integer.MAX_VALUE / 2){
                g2d.setColor(new Color(255,165,0));
            }else{
                g2d.setColor(new Color(160,160,160));
            }

            g2d.fillOval(p.x - 15, p.y - 15, 30, 30);

            // border
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval(p.x - 15, p.y - 15, 30, 30);

            // id text
            g2d.setColor(Color.WHITE);
            g2d.setFont(getFont().deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g2d.getFontMetrics();
            String id = String.valueOf(i);
            g2d.drawString(id, p.x - fm.stringWidth(id)/2, p.y + fm.getAscent()/2 - 2);
        }

        // top-left info
        g2d.setFont(getFont().deriveFont(Font.PLAIN, 13f));
        g2d.setColor(new Color(30,60,120));
        g2d.drawString("Source: " + source + "   Step: " + currentStep + " / " + n, 18, 28);
    }

    // UI entry point
    public static void main(String[] args){
        JFrame frame = new JFrame("Dijkstra Demo");
        DijkstraDemo panel = new DijkstraDemo();

        // bottom toolbar
        JPanel toolBar = new JPanel();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 8));

        // vertex count input (no upper cap)
        toolBar.add(new JLabel("Vertices:"));
        SpinnerNumberModel model = new SpinnerNumberModel(6, 1, Integer.MAX_VALUE, 1);
        JSpinner vertexSpinner = new JSpinner(model);
        ((JSpinner.DefaultEditor) vertexSpinner.getEditor()).getTextField().setColumns(6);
        toolBar.add(vertexSpinner);

        JButton generate = new JButton("✚ Generate Graph");
        JButton start = new JButton("▶ Start");
        JButton prev = new JButton("⬅ Prev");
        JButton next = new JButton("➡ Next");
        JButton stop = new JButton("⏹ Stop");
        JButton reset = new JButton("↺ Reset");

        // Expose buttons to panel so it can enable/disable them consistently
        panel.generateButton = generate;
        panel.startButton = start;
        panel.prevButton = prev;
        panel.nextButton = next;
        panel.stopButton = stop;
        panel.resetButton = reset;

        // On initial screen (no graph), navigation should be disabled
        panel.setNavEnabled(false);

        toolBar.add(generate);
        toolBar.add(start);
        toolBar.add(prev);
        toolBar.add(next);
        toolBar.add(stop);
        toolBar.add(panel.autoPlayButton);
        toolBar.add(new JLabel("Speed:"));
        panel.speedSlider.setPreferredSize(new Dimension(160,20));
        toolBar.add(panel.speedSlider);
        toolBar.add(reset);

        // right info panel
        JPanel right = new JPanel(new BorderLayout());
        right.setMinimumSize(new Dimension(180, 0));
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Info"),
                BorderFactory.createEmptyBorder(6,6,6,6)
        ));
        right.add(new JScrollPane(panel.infoArea), BorderLayout.CENTER);

        // split pane: adjustable widths between canvas and info
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panel, right);
        splitPane.setResizeWeight(1.0); // give extra space to the canvas
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerSize(10);
        splitPane.setDividerLocation(800); // initial divider position

        // main frame layout
        frame.setLayout(new BorderLayout(8,8));
        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(toolBar, BorderLayout.SOUTH);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // bind events
        generate.addActionListener(e -> {
            int vertices = (Integer) vertexSpinner.getValue();
            panel.generateRandomGraph(vertices);
            // after generating a graph, allow stepping controls (but demo isn't started yet)
            panel.setNavEnabled(true);
        });
        start.addActionListener(e -> panel.startDemo());
        prev.addActionListener(e -> panel.prevStep());
        next.addActionListener(e -> panel.nextStep());
        stop.addActionListener(e -> {
            // Hard stop: stop autoplay + lock navigation + clear undo history
            panel.demoRunning = false;
            panel.autoTimer.stop();
            panel.autoPlayButton.setSelected(false);
            panel.autoPlayButton.setText("▶ Auto");

            panel.clearHistoryAndSnapCurrent();
            panel.setNavEnabled(false);

            panel.updateInfoArea();
            panel.repaint();
        });
        reset.addActionListener(e -> {
            panel.demoRunning = false;
            panel.currentStep = 0;
            Arrays.fill(panel.dist, Integer.MAX_VALUE/2);
            Arrays.fill(panel.visited, false);
            panel.clearHistoryAndSnapCurrent();
            panel.updateInfoArea();
            panel.repaint();
            panel.autoPlayButton.setSelected(false);
            panel.autoPlayButton.setText("▶ Auto");
            panel.autoTimer.stop();

            // After reset, user can start/step again.
            panel.setNavEnabled(true);
        });
    }
}
