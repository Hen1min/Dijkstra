import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Paint-only helper for the demo. No algorithm logic.
 */
public final class GraphRenderer {

    private GraphRenderer() {}

    private static void drawArrow(Graphics2D g2d, Point a, Point b){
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

    public static void paintEmpty(Graphics2D g2d, int w, int h, Font baseFont) {
        GradientPaint gp = new GradientPaint(0,0,new Color(245,250,255), 0,h,new Color(220,230,250));
        g2d.setPaint(gp);
        g2d.fillRect(0,0,w,h);

        g2d.setColor(new Color(60,60,60));
        g2d.setFont(baseFont.deriveFont(Font.BOLD, 18f));
        String msg = "Click \"Generate Graph\" to start the Dijkstra demo";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (w - fm.stringWidth(msg)) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(msg, Math.max(10, x), y);
    }

    public static void paintGraph(
            Graphics2D g2d,
            int w,
            int h,
            Font baseFont,
            int[][] graph,
            Point[] positions,
            int[] dist,
            boolean[] visited,
            int source,
            int currentStep,
            int n
    ) {
        // background
        GradientPaint gp = new GradientPaint(0,0,new Color(245,250,255), 0,h,new Color(220,230,250));
        g2d.setPaint(gp);
        g2d.fillRect(0,0,w,h);

        // edges
        g2d.setStroke(new BasicStroke(2f));
        for (int u = 0; u < n; u++){
            for (int v = 0; v < n; v++){
                if (graph[u][v] > 0){
                    g2d.setColor(new Color(180,180,180,200));
                    drawArrow(g2d, positions[u], positions[v]);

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

        // vertices
        for (int i = 0; i < n; i++){
            Point p = positions[i];
            g2d.setColor(new Color(0,0,0,40));
            g2d.fillOval(p.x - 13, p.y - 10, 30, 18);

            if (visited[i]){
                g2d.setColor(new Color(0,120,0));
            }else if (dist[i] < DijkstraModel.INF){
                g2d.setColor(new Color(255,165,0));
            }else{
                g2d.setColor(new Color(160,160,160));
            }

            g2d.fillOval(p.x - 15, p.y - 15, 30, 30);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval(p.x - 15, p.y - 15, 30, 30);

            g2d.setColor(Color.WHITE);
            g2d.setFont(baseFont.deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g2d.getFontMetrics();
            String id = String.valueOf(i);
            g2d.drawString(id, p.x - fm.stringWidth(id)/2, p.y + fm.getAscent()/2 - 2);
        }

        // overlay info
        g2d.setFont(baseFont.deriveFont(Font.PLAIN, 13f));
        g2d.setColor(new Color(30,60,120));
        g2d.drawString("Source: " + source + "   Step: " + currentStep + " / " + n, 18, 28);
    }
}
