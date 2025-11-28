// FILE: BackgroundPanel.java
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class BackgroundPanel extends JPanel {
    private BufferedImage bgImage;

    public void loadFromFile(String path) {
        try { bgImage = ImageIO.read(new File(path)); }
        catch (Exception e) { System.err.println("BG load failed: " + e.getMessage()); }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // keeps transparency rules
        if (bgImage != null) {
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
        }
    }
}