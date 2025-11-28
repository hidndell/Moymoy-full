import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class GameHomescreen extends JFrame {

    // --- 1. Custom Panel for Background Image ---
    private class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            // Attempt to load the background image
            try {
                // IMPORTANT: Ensure 'background.jpg' is in the same directory
                // as where you run this program.
                backgroundImage = ImageIO.read(new File(imagePath));
            } catch (Exception e) {
                System.err.println("Error loading background image: " + imagePath);
                e.printStackTrace();
            }
            // Make sure the panel is opaque so we can paint the background
            // We'll make the sub-panels transparent later.
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                // Draw the image scaled to fit the entire panel
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                // Fallback color if the image fails to load
                g.setColor(new Color(150, 200, 255)); // Light blue fallback
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    // --- 2. Main Homescreen Constructor ---
    public GameHomescreen() {
        setTitle("Game Homescreen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null); // Center the window

        // Initialize the custom background panel
        BackgroundPanel mainPanel = new BackgroundPanel("background.jpg");

        // --- 3. Top Header Panel (Coins, Shop, Settings) ---
        JPanel headerPanel = new JPanel(new BorderLayout(20, 0));
        headerPanel.setOpaque(false); // Make transparent to show background
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Upper Left: Coins Display (Now uses a JLabel containing the image and text)
        JPanel coinDisplayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        coinDisplayPanel.setOpaque(true);
        coinDisplayPanel.setBackground(new Color(0, 0, 0, 150)); // Semi-transparent black background
        coinDisplayPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Coin Image
        try {
            ImageIcon originalIcon = new ImageIcon("coin.png");
            // Scale the coin image to 30x30
            Image scaledImage = originalIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
            JLabel coinIconLabel = new JLabel(new ImageIcon(scaledImage));
            coinDisplayPanel.add(coinIconLabel);
        } catch (Exception e) {
            System.err.println("Error loading coin image: coin.png. Falling back to text.");
            coinDisplayPanel.add(new JLabel("\uD83D\uDCB0"));
        }

        // Coin Count Text
        JLabel coinCountLabel = new JLabel("1,250 Coins");
        coinCountLabel.setFont(new Font("Arial", Font.BOLD, 22));
        coinCountLabel.setForeground(Color.YELLOW);
        coinDisplayPanel.add(coinCountLabel);

        // Upper Right: Shop and Settings Icons
        JPanel rightIconsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightIconsPanel.setOpaque(false); // Make transparent

        // Shop Button using image 'shop.png'
        JButton shopButton = createIconButton("shop.png", "Shop", 40, 40);
        shopButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Opening Shop...", "Menu", JOptionPane.INFORMATION_MESSAGE));

        // Settings Button using image 'settings.png'
        JButton settingsButton = createIconButton("settings.png", "Settings", 40, 40);
        settingsButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Opening Settings...", "Menu", JOptionPane.INFORMATION_MESSAGE));

        rightIconsPanel.add(shopButton);
        rightIconsPanel.add(settingsButton);

        headerPanel.add(coinDisplayPanel, BorderLayout.WEST);
        headerPanel.add(rightIconsPanel, BorderLayout.EAST);

        // --- 4. Center Content Panel (Character Image and Play Button) ---
        JPanel centerPanel = new JPanel();
        // BoxLayout stacks components vertically (Y_AXIS)
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        // *** ADJUSTED: Increased padding from 50 to 150 to move content lower ***
        centerPanel.setBorder(BorderFactory.createEmptyBorder(150, 0, 0, 0)); 

        // Center Image (The cat image)
        JLabel characterLabel = new JLabel();
        try {
            // IMPORTANT: Ensure 'back.png' is in the same directory
            // We resize the image slightly for better integration
            ImageIcon originalIcon = new ImageIcon("back.png");
            Image scaledImage = originalIcon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            characterLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            characterLabel.setText("Character Image Placeholder");
            characterLabel.setFont(new Font("Arial", Font.ITALIC, 20));
        }
        characterLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        characterLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0)); // Spacing below image

        // Center Button: Play
        JButton playButton = new JButton("PLAY GAME");
        playButton.setFont(new Font("Comic Sans MS", Font.BOLD, 36));
        playButton.setForeground(Color.WHITE);
        playButton.setBackground(new Color(46, 139, 87)); // Sea green color
        playButton.setFocusPainted(false);
        playButton.setPreferredSize(new Dimension(300, 80));
        playButton.setMaximumSize(new Dimension(350, 80));
        // Add a nice visual effect to the button
        playButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(34, 100, 64), 6), // Darker green outline
            BorderFactory.createEmptyBorder(10, 40, 10, 40)));
        playButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Inside the GameHomescreen constructor, near line 170:

      playButton.addActionListener((ActionEvent e) -> {
    // ACTION: Close the current GameHomescreen and launch GameSelection
    
    // 1. Close the current window (GameHomescreen)
    GameHomescreen.this.setVisible(false);
    GameHomescreen.this.dispose(); 
    
    // 2. Launch the GameSelection window
    System.out.println("Returning to Game Selection...");
    
    SwingUtilities.invokeLater(() -> {
        new GameSelection(); // Creates and displays the new GameSelection frame
    });
});

        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(characterLabel);
        centerPanel.add(playButton);

        // --- 5. Assemble the Main Panel ---
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    /**
     * Helper method to create styled icon buttons (Shop/Settings).
     * Now accepts image path, tooltip, and dimensions.
     */
    private JButton createIconButton(String imagePath, String tooltip, int width, int height) {
        JButton button = new JButton();
        
        try {
            // Load and scale the image to the specified size
            ImageIcon originalIcon = new ImageIcon(imagePath);
            Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            System.err.println("Error loading icon image: " + imagePath);
            // Fallback text if the image fails to load
            button.setText(tooltip.toUpperCase());
            button.setFont(new Font("Arial", Font.BOLD, 14));
        }
        
        button.setToolTipText(tooltip);
        button.setBackground(new Color(255, 255, 255, 150)); // Semi-transparent white background
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setContentAreaFilled(true); // Ensure the background is painted
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 2), // Light gray outline
            BorderFactory.createEmptyBorder(5, 5, 5, 5))); // Padding inside border
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Ensure the button size accommodates the icon
        button.setPreferredSize(new Dimension(width + 10, height + 10));
        
        return button;
    }

    // --- 6. Main Method to Run the Application ---
    public static void main(String[] args) {
        // Ensure GUI updates are handled safely on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new GameHomescreen());
    }
}