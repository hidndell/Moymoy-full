import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/**
 * ActionButton.java - Helper class for drawing and clicking the stylized button.
 */
public class ActionButton {
    int x, y, width, height;
    String text;
    Color color = new Color(0, 150, 255); 
    Color textColor = Color.WHITE;

    public ActionButton(int x, int y, int width, int height, String text, Color buttonColor, Color txtColor) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
        this.color = buttonColor;
        this.textColor = txtColor;
    }

    public void draw(Graphics2D g2d) {
        // Draw background and shadow/border
        g2d.setColor(color);
        g2d.fillRoundRect(x, y, width, height, 40, 40);
        g2d.setColor(color.darker());
        g2d.drawRoundRect(x, y, width, height, 40, 40);

        // Draw text
        g2d.setColor(textColor);
        g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 32f)); 
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(text, textX, textY);
    }

    public boolean contains(int clickX, int clickY) {
        return clickX >= x && clickX <= x + width &&
               clickY >= y && clickY <= y + height;
    }
}