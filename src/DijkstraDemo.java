import javax.swing.*;
import java.awt.*;

public class DijkstraDemo extends JPanel{
    //数据结构
    private static final int MAX_V = 20;
    private int n;
    private int[][] graph = new int[MAX_V][MAX_V];
    private int source;

    //Dijkstra状态
    private int[] dist = new int[MAX_V];
    private boolean[] visited = new boolean[MAX_V];
    private int currentStep = 0;
    private boolean demoRunning = false;

    private Point[] positions = new Point[MAX_V];

    //生成随机有向图
    private void generateRandomGraph(){
        n = (int)(Math.random()*(MAX_V - 2)) + 3;

        //清空矩阵
        for (int i = 0; i < MAX_V; i++){
            java.util.Arrays.fill(graph[i],0);
        }

        //生成有向边
        for (int i = 0; i < n; i++){
            for (int j = 0; j < n; j++){
                if (i !=j && Math.random() <= 0.15){
                    graph[i][j] = (int)(Math.random() *20) + 1;
                }
            }
        }

        //随机源点
        source = (int)(Math.random() * n);

        //重置
        demoRunning = false;
        currentStep = 0;

        //输出结果
        System.out.println("\n 生成了" + n + "个顶点的随机有向图");
        System.out.println("源点：" + source);
        printGraph();
        calcPositions();
        repaint();
    }

    private void printGraph(){
        System.out.println("邻接矩阵： ");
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

    //初始化Dijkstra
    public void startDemo(){
        if (n == 0){
            System.out.println("请先生成随机图！");
            return;
        }

        //初始化距离模组
        java.util.Arrays.fill(dist, Integer.MAX_VALUE/2);
        java.util.Arrays.fill(visited, false);
        dist[source] = 0;

        demoRunning = true;
        currentStep = 0;

        System.out.println("开始演示，源点为 " + source);
        printDistances();
        repaint();
    }

    private void printDistances(){
        System.out.print("步骤" + currentStep + "：距离 = [");
        for (int i = 0; i < n; i++){
            if (dist[i] >= Integer.MAX_VALUE / 2){
                System.out.print("∞");
            }else {
                System.out.printf("%2d", dist[i]);
            }
            if (i < n-1){
                System.out.print("，");
            }
        }
        System.out.println("]");
    }

    public  void nextStep(){
        if (!demoRunning || currentStep >= n){
            if (currentStep >= n){
                System.out.println("结束！");
            }
            return;
        }

        int u = -1;

        //遍历所有顶点
        for (int i = 0; i < n; i++){
            if (!visited[i] && (u == -1 || dist[i] < dist[u])){//i未访问 或者 u还未被赋值或i的距离更短
                u = i;
            }
        }

        if (u == -1){
            return;
        }

        //将选中的u标记为“已确定最短路径”
        visited[u] = true;
        System.out.println(" →选择顶点 " + u + "(当前最短距离 = " + dist[u] + ")");

        //更新u的邻居
        for (int v = 0; v < n; v++){
            if (graph[u][v] > 0 && !visited[v]){//u到v有边且v没被确定
                int newDist = dist[u] + graph[u][v];

                if (newDist < dist[v]){
                    dist[v] = newDist;

                    System.out.println("更新：" + u + " → " + v + "新距离 = " + newDist);
                }
            }
        }

        currentStep++;
        printDistances();
        repaint();
    }

    //计算点的位置
    private void calcPositions(){
        int cx = 400, cy = 250;
        int r = Math.min(180,35*n);

        //将点均匀分布在圆周上
        for (int i = 0; i < n; i++){
            //从顶部（-Π/2）开始顺时针排列
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            int x = cx + (int)(r * Math.cos(angle));
            int y = cy + (int)(r * Math.sin(angle));

            positions[i] = new Point(x,y);
        }
    }

    //绘图
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        //如果还没生成图，则提示
        if (n == 0){
            g2d.drawString("点击“生成随机图”开始", 300, 250);
            return;
        }

        g2d.setColor(Color.LIGHT_GRAY);//浅灰色
        for (int u = 0; u < n; u++){
            for (int v = 0; v < n; v++){
                if (graph[u][v] > 0){
                    g2d.drawLine(
                            positions[u].x,positions[u].y,
                            positions[v].x,positions[v].y
                    );

                    g2d.setColor(Color.BLACK);//权值位黑色
                    g2d.drawString(
                            String.valueOf(graph[u][v]),
                            (positions[u].x + positions[v].x) / 2,
                            (positions[u].y + positions[v].y) / 2
                    );

                    g2d.setColor(Color.LIGHT_GRAY);//恢复颜色
                }
            }
        }

        //画顶点
        for (int i = 0; i < n; i++){
            if (visited[i]){
                g2d.setColor(new Color(0, 100, 0));
            }else if (dist[i] < Integer.MAX_VALUE / 2){
                g2d.setColor(Color.ORANGE);
            }else{
                g2d.setColor(Color.GRAY);
            }

            g2d.fillOval(positions[i].x - 15, positions[i].y - 15, 30, 30);
            //画边框
            g2d.setColor(Color.BLACK);
            g2d.drawOval(positions[i].x - 15, positions[i].y - 15, 30, 30);
            //画编号
            g2d.setColor(Color.WHITE);
            g2d.drawString(
                    String.valueOf(i),
                    positions[i].x -4,
                    positions[i].y +5
            );
        }

        //左上角显示源点合当前步骤
        g2d.setColor(Color.BLUE);
        g2d.drawString(
                "源点：" + source + " | 步骤：" + currentStep + "/" + n,
                20, 30
        );
    }

    public static void main(String[] args){
        JFrame frame = new JFrame("Dijkstra算法演示");

        //绘制画板
        DijkstraDemo panel = new DijkstraDemo();
        panel.setPreferredSize(new Dimension(800,600));

        JPanel controlPanel = new JPanel(new GridBagLayout());
        GridBagConstraints center = new GridBagConstraints();
        center.insets= new Insets(10, 10, 10, 10);
        center.anchor = GridBagConstraints.CENTER;
        center.gridx = 0;

        //绘制按钮
        JButton generate = new JButton("生成随机图");
        JButton start = new JButton("开始演示");
        JButton next = new JButton("下一步");

        //添加按钮
        //能够居中
        center.gridy = 0;
        controlPanel.add(generate, center);
        center.gridy = 1;
        controlPanel.add(start, center);
        center.gridy = 2;
        controlPanel.add(next,center);

        //布局主窗口
        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.add(controlPanel, BorderLayout.WEST);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//终止程序
        frame.pack();//自动调整大小以包裹组件
        frame.setLocationRelativeTo(null);//让窗口在屏幕中央打开
        frame.setVisible(true);

        //按钮绑定
        generate.addActionListener(e -> {
            panel.generateRandomGraph();
        });

        start.addActionListener(e -> {
            panel.startDemo();
        });

        next.addActionListener(e -> {
            panel.nextStep();
        });
    }
}

