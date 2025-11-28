import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * GameOverAnimator.java - Utility class to handle drawing the Game Over screen elements,
 * using a clean, static layout instead of a complex floating animation.
 */
public class GameOverAnimator {
    // Reverted to a simple frame counter to control subtle animation,
    // making the animation independent of the main GameLoop's frame rate.
    private int animationFrame = 0; 

    // Public reset method for when the game goes back to the start screen
    public void resetOffset() {
        animationFrame = 0;
    }

    public void animateAndDraw(
        Graphics2D g2d, 
        int width, 
        int height, 
        String reason, 
        int score, 
        int coins,
        ActionButton tryAgainButton,
        ActionButton homeButton
    ) {
        // --- Setup for smooth drawing ---
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Update animation frame (used for subtle floating effect)
        animationFrame = (animationFrame + 1) % 40; 
        int floatOffset = (int)(Math.sin(animationFrame / 10.0) * 8); // Subtle floating effect (max 8 pixels)
        
        int center_X = width / 2;
        int startY = height / 4; 

        // --- 1. Draw "GAME OVER" Title (Large and centered) ---
        g2d.setColor(new Color(255, 51, 51)); 
        g2d.setFont(new Font("Arial", Font.BOLD, 80)); // Reduced font size to 80 for safety
        FontMetrics fmTitle = g2d.getFontMetrics();
        String goText = "GAME OVER";
        int goX = center_X - fmTitle.stringWidth(goText) / 2;
        int goY = startY + fmTitle.getAscent() + floatOffset; // Apply subtle float here
        g2d.drawString(goText, goX, goY);
        
        // --- 2. Draw Reason and Score (Smaller text below title) ---
        g2d.setColor(Color.WHITE); // Use White for contrast against a dark overlay
        g2d.setFont(new Font("Arial", Font.PLAIN, 32)); 
        
        FontMetrics fmReason = g2d.getFontMetrics();
        int lineSpacing = fmReason.getHeight() + 10;
        
        // Line 1: Reason
        String reasonText = reason;
        int reasonX = center_X - fmReason.stringWidth(reasonText) / 2;
        int reasonY = goY + lineSpacing + 20; 
        g2d.drawString(reasonText, reasonX, reasonY);
        
        // Line 2: Score
        String scoreText = "Score: " + score + " | Coins: " + coins;
        int scoreX = center_X - fmReason.stringWidth(scoreText) / 2;
        int scoreY = reasonY + lineSpacing; 
        g2d.drawString(scoreText, scoreX, scoreY);
        
        // --- 3. Draw Buttons (Positioned by the Game class) ---
        tryAgainButton.draw(g2d);
        homeButton.draw(g2d);
    }
}