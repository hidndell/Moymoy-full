import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

/**
 * CupComponent
 * - Displays a cup image (respects transparency)
 * - Non-opaque so things behind it (MoyMoy) can peek through transparent pixels
 * - Supports sliding the component vertically with a simple timing animation (slideTo)
 * - Exposes getId() and a click listener hook for GameController
 */
public class CupComponent extends JComponent {
    private final String id;
    private Image cupImage;
    private CupClickListener clickListener;

    // Animation state for slideTo
    private javax.swing.Timer slideTimer;
    private int slideStartY;
    private int slideTargetY;
    private long slideStartTime;
    private int slideDuration = 300; // ms

    public CupComponent(String id, String imagePath) {
        this.id = id;
        setOpaque(false);
        loadImage(imagePath);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (clickListener != null) clickListener.onCupClicked(CupComponent.this.id);
            }
        });
    }

    public String getId() {
        return id;
    }

    private void loadImage(String path) {
        try {
            File f = new File(path);
            if (f.exists()) {
                cupImage = ImageIO.read(f);
            } else {
                cupImage = ImageIO.read(getClass().getResourceAsStream("/" + path));
            }
        } catch (Exception ex) {
            cupImage = null;
            System.err.println("Failed to load cup image: " + path + " -> " + ex.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            if (cupImage != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(cupImage, 0, 0, getWidth(), getHeight(), null);
            } else {
                g2.setColor(new Color(120, 120, 120, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        if (cupImage != null) return new Dimension(cupImage.getWidth(null), cupImage.getHeight(null));
        return new Dimension(120, 160);
    }

    public void slideTo(int targetY) {
        if (slideTimer != null && slideTimer.isRunning()) slideTimer.stop();
        slideStartY = getY();
        slideTargetY = targetY;
        slideStartTime = System.currentTimeMillis();
        final int fps = 60;
        final int interval = 1000 / fps;

        slideTimer = new javax.swing.Timer(interval, null);
        slideTimer.addActionListener(e -> {
            long now = System.currentTimeMillis();
            double t = (double) (now - slideStartTime) / slideDuration;
            if (t >= 1.0) {
                setLocation(getX(), slideTargetY);
                slideTimer.stop();
                slideTimer = null;
                return;
            }
            double ease = 1 - Math.pow(1 - t, 3);
            int newY = slideStartY + (int) Math.round((slideTargetY - slideStartY) * ease);
            setLocation(getX(), newY);
        });
        slideTimer.setInitialDelay(0);
        slideTimer.start();
    }

    public void setSlideDuration(int ms) {
        if (ms > 0) slideDuration = ms;
    }

    public void setClickListener(CupClickListener l) {
        this.clickListener = l;
    }

    public interface CupClickListener {
        void onCupClicked(String cupId);
    }
}