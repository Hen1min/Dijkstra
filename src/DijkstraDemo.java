import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DijkstraDemo extends JPanel{

    private final DijkstraModel model = new DijkstraModel();

    private Point[] positions = new Point[0];
    private int lastLayoutN = -1;
    private int lastW = -1;
    private int lastH = -1;

    // UI controls
    private final JTextArea infoArea = new JTextArea();
    private final JToggleButton autoPlayButton = new JToggleButton("▶ Auto");
    private final JSlider speedSlider = new JSlider(100, 2000, 800);
    private final Timer autoTimer;

    // Navigation buttons owned by the outer app
    private JButton prevButton;
    private JButton nextButton;

    /** Let the host app provide Prev/Next instances so DijkstraDemo can enable/disable them. */
    public void attachNavButtons(JButton prev, JButton next) {
        this.prevButton = prev;
        this.nextButton = next;
        refreshUI();
    }

    public JTextArea getInfoArea() { return infoArea; }
    public JToggleButton getAutoPlayButton() { return autoPlayButton; }
    public JSlider getSpeedSlider() { return speedSlider; }

    private boolean graphLoaded() {
        return model.getN() > 0;
    }

    private void applyControlState() {
        boolean hasGraph = graphLoaded();
        boolean running = model.isDemoRunning();

        if (prevButton != null) prevButton.setEnabled(running && model.canUndo());
        if (nextButton != null) nextButton.setEnabled(running && model.getCurrentStep() < model.getN());

        autoPlayButton.setEnabled(hasGraph && (running || model.getCurrentStep() < model.getN()));
        speedSlider.setEnabled(autoPlayButton.isEnabled());
    }

    private void refreshUI() {
        infoArea.setText(model.buildInfoText());
        applyControlState();
        repaint();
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
        speedSlider.addChangeListener((ChangeEvent e) -> autoTimer.setDelay(speedSlider.getValue()));

        autoPlayButton.addActionListener((ActionEvent e) -> {
            if (autoPlayButton.isSelected()){
                autoPlayButton.setText("⏸ Pause");
                if (!model.isDemoRunning()) {
                    model.startDemo();
                }
                refreshUI();
                autoTimer.start();
            }else{
                autoPlayButton.setText("▶ Auto");
                autoTimer.stop();
                refreshUI();
            }
        });

        refreshUI();
    }

    private void ensurePositions(){
        int n = model.getN();
        int w = getWidth();
        int h = getHeight();

        if (n <= 0 || w <= 0 || h <= 0) {
            positions = new Point[0];
            lastLayoutN = -1;
            lastW = -1;
            lastH = -1;
            return;
        }

        // Recompute only if needed.
        if (n != lastLayoutN || w != lastW || h != lastH) {
            positions = GraphLayout.circleLayout(n, w, h);
            lastLayoutN = n;
            lastW = w;
            lastH = h;
        }
    }

    // --------- Public actions for host app ---------

    public void generateGraph(int vertices) {
        model.generateRandomGraph(vertices);
        stopAutoplayUIOnly();
        refreshUI();
    }

    public void start() {
        model.startDemo();
        refreshUI();
    }

    public void reset() {
        model.reset();
        stopAutoplayUIOnly();
        refreshUI();
    }

    public void stopHard() {
        model.stopHard();
        stopAutoplayUIOnly();
        refreshUI();
    }

    private void stopAutoplayUIOnly() {
        autoTimer.stop();
        autoPlayButton.setSelected(false);
        autoPlayButton.setText("▶ Auto");
    }

    // --------- Step controls ---------

    public void prevStep(){
        stopAutoplayUIOnly();
        model.prevStep();
        refreshUI();
    }

    public void nextStep(){
        if (!model.isDemoRunning() || model.getCurrentStep() >= model.getN()){
            if (model.getCurrentStep() >= model.getN() && model.getN() > 0){
                stopAutoplayUIOnly();
            }
            refreshUI();
            return;
        }

        boolean moved = model.nextStep();
        refreshUI();

        if (!moved || model.getCurrentStep() >= model.getN()){
            stopAutoplayUIOnly();
            refreshUI();
        }
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        ensurePositions();

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int n = model.getN();

        if (n == 0){
            GraphRenderer.paintEmpty(g2d, w, h, getFont());
            return;
        }

        GraphRenderer.paintGraph(
                g2d,
                w,
                h,
                getFont(),
                model.getGraph(),
                positions,
                model.getDist(),
                model.getVisited(),
                model.getSource(),
                model.getCurrentStep(),
                n
        );
    }
}
