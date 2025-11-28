import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JPanel;

/**
 * StartScreenPanel.java - A dedicated JPanel for drawing and handling
 * interactions on the game's initial start screen.
 * NOTE: Requires ActionButton.java to be in the same directory.
 */
public class StartScreenPanel extends JPanel implements MouseListener {

    private final Image catImage;
    private final Image backgroundImage;
    private final Dimension panelDimension;
    private final StartScreenListener listener;

    private ActionButton playButton;

    // Constants from Game.java for drawing positions
    private static final int CAT_WIDTH = 150; 
    private static final int CAT_HEIGHT = 150;
    private static final int GAME_DIMENSION_WIDTH = 800;
    private static final int GAME_DIMENSION_HEIGHT = 600;

    public StartScreenPanel(Image catImage, Image backgroundImage, StartScreenListener listener) {
        this.catImage = catImage;
        this.backgroundImage = backgroundImage;
        this.listener = listener;
        this.panelDimension = new Dimension(GAME_DIMENSION_WIDTH, GAME_DIMENSION_HEIGHT);

        setPreferredSize(panelDimension);
        setFocusable(true);
        addMouseListener(this);
        
        setupButtons();
    }

    private void setupButtons() {
        int btnW = 200; 
        int btnH = 60;
        int btnX = (GAME_DIMENSION_WIDTH - btnW) / 2;
        int btnY = GAME_DIMENSION_HEIGHT - 150; 
        
        // This button now only exists inside StartScreenPanel
        playButton = new ActionButton(btnX, btnY, btnW, btnH, "PLAY", new Color(0, 150, 255), Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Draw Background
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, this.getWidth(), this.getHeight(), this);
        } else {
            g2d.setColor(new Color(245, 235, 220)); 
            g2d.fillRect(0, 0, this.getWidth(), this.getHeight());
        }

        // Draw Title
        g2d.setColor(new Color(51, 204, 255)); 
        g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 100f)); 
        FontMetrics fm = g2d.getFontMetrics();
        String title1 = "FOOD";
        String title2 = "DROP";
        int titleX1 = (getWidth() - fm.stringWidth(title1)) / 2;
        int titleY1 = getHeight() / 3 - 50;
        int titleX2 = (getWidth() - fm.stringWidth(title2)) / 2;
        int titleY2 = titleY1 + fm.getHeight() - 20;
        
        g2d.drawString(title1, titleX1, titleY1);
        g2d.drawString(title2, titleX2, titleY2);
        
        // Draw Cat
        g2d.drawImage(catImage, (getWidth() - CAT_WIDTH) / 2, titleY2 + 50, CAT_WIDTH, CAT_HEIGHT, this);
        
        // Draw Button
        playButton.draw(g2d);
    }

    // --- Mouse Listener Implementation ---

    @Override
    public void mouseClicked(MouseEvent e) {
        if (playButton.contains(e.getX(), e.getY())) {
            // Notify the listener (the main Game class) to start the game
            listener.onStartGameClicked(); 
        }
        requestFocusInWindow(); 
    }

    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}