import javax.swing.*;
import java.awt.*;

/**
 * Application entry point / window wiring.
 * Keeps DijkstraDemo as a reusable Swing component.
 */
public final class DijkstraApp {

    private DijkstraApp() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Dijkstra Demo");
            DijkstraDemo panel = new DijkstraDemo();

            JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));

            toolBar.add(new JLabel("Vertices:"));
            SpinnerNumberModel spinnerModel = new SpinnerNumberModel(6, 1, Integer.MAX_VALUE, 1);
            JSpinner vertexSpinner = new JSpinner(spinnerModel);
            ((JSpinner.DefaultEditor) vertexSpinner.getEditor()).getTextField().setColumns(6);
            toolBar.add(vertexSpinner);

            JButton generate = new JButton("✚ Generate Graph");
            JButton start = new JButton("▶ Start");
            JButton prev = new JButton("⬅ Prev");
            JButton next = new JButton("➡ Next");
            JButton stop = new JButton("⏹ Stop");
            JButton reset = new JButton("↺ Reset");

            toolBar.add(generate);
            toolBar.add(start);
            toolBar.add(prev);
            toolBar.add(next);
            toolBar.add(stop);
            toolBar.add(panel.getAutoPlayButton());
            toolBar.add(new JLabel("Speed:"));
            panel.getSpeedSlider().setPreferredSize(new Dimension(160, 20));
            toolBar.add(panel.getSpeedSlider());
            toolBar.add(reset);

            JPanel right = new JPanel(new BorderLayout());
            right.setMinimumSize(new Dimension(180, 0));
            right.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder("Info"),
                    BorderFactory.createEmptyBorder(6, 6, 6, 6)
            ));
            right.add(new JScrollPane(panel.getInfoArea()), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panel, right);
            splitPane.setResizeWeight(1.0);
            splitPane.setOneTouchExpandable(true);
            splitPane.setDividerSize(10);
            splitPane.setDividerLocation(800);

            frame.setLayout(new BorderLayout(8, 8));
            frame.add(splitPane, BorderLayout.CENTER);
            frame.add(toolBar, BorderLayout.SOUTH);

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // Wire buttons to the panel.
            panel.attachNavButtons(prev, next);

            generate.addActionListener(e -> panel.generateGraph((Integer) vertexSpinner.getValue()));
            start.addActionListener(e -> panel.start());
            prev.addActionListener(e -> panel.prevStep());
            next.addActionListener(e -> panel.nextStep());
            stop.addActionListener(e -> panel.stopHard());
            reset.addActionListener(e -> panel.reset());
        });
    }
}
