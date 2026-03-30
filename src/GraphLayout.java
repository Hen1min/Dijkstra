import java.awt.*;

/**
 * Computes vertex positions for rendering.
 * Kept separate from the Swing panel so layout logic is reusable/testable.
 */
public final class GraphLayout {

    private GraphLayout() {}

    /**
     * Places vertices evenly on a circle, centered in the given canvas size.
     */
    public static Point[] circleLayout(int n, int canvasWidth, int canvasHeight) {
        if (n <= 0 || canvasWidth <= 0 || canvasHeight <= 0) {
            return new Point[0];
        }

        Point[] positions = new Point[n];

        int cx = canvasWidth / 2;
        int cy = canvasHeight / 2;

        int margin = 70;
        int r = Math.max(80, Math.min(canvasWidth, canvasHeight) / 2 - margin);

        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            int x = cx + (int) (r * Math.cos(angle));
            int y = cy + (int) (r * Math.sin(angle));
            positions[i] = new Point(x, y);
        }

        return positions;
    }
}
