import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.*;

public class GameSelection extends JFrame {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    public GameSelection() {
        // 1. Frame setup
        setTitle("Arcade Room Selector (Java Swing)");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // 2. Create the main content panel with the background
        // NOTE: For the image 'background2.jpg' to load, it must be in the same directory as this compiled Java class.
        // If the file is not found, a default light purple background will be used.
        BackgroundPanel mainPanel = new BackgroundPanel("background2.jpg");
        mainPanel.setLayout(new GridBagLayout()); // Use GridBagLayout for centering the button panel
        
        // 3. Create the inner panel for buttons and title (now transparent)
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel); 

        add(mainPanel);
        setVisible(true);
    }

    /**
     * Creates the central panel containing the title, subtitle, and buttons.
     * This panel is now set to be fully transparent (no "box").
     */
    private JPanel createButtonPanel() {
        // Use a Box Layout for vertical stacking of components
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        // ACTION: Make the panel fully transparent by setting its opacity to false
        panel.setOpaque(false); 
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60)); 

        // Title
        JLabel title = new JLabel("Welcome to the MoyMoy!");
        title.setFont(new Font("SansSerif", Font.BOLD, 36)); // Larger font
        // ACTION: Set text color to white for contrast against the background image
        title.setForeground(Color.WHITE); 
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);

        // Subtitle
        JLabel subtitle = new JLabel("Choose your Game:");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 20)); // Larger font
        // ACTION: Set text color to white for contrast against the background image
        subtitle.setForeground(Color.WHITE); 
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(subtitle);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Buttons (using different colors for visual distinction)
        // ACTION: Passing an empty string "" instead of the emoji.
        addButton(panel, "Memory Game", new Color(153, 51, 255), ""); 
        panel.add(Box.createRigidArea(new Dimension(0, 25))); // Increased spacing
        // ACTION: Passing an empty string "" instead of the emoji.
        addButton(panel, "Tap MoyMoy", new Color(255, 102, 178), ""); 
        panel.add(Box.createRigidArea(new Dimension(0, 25))); // Increased spacing
        // ACTION: Passing an empty string "" instead of the emoji.
        addButton(panel, "Food Drop", new Color(51, 204, 51), ""); 

        return panel;
    }

    /**
     * Helper method to create and add a styled button to a container.
     */
    /**
     * Helper method to create and add a styled button to a container.
     */
   // I-ilis ni ang tibuok nga addButton method sa imong GameSelection.java file

private void addButton(JPanel container, String text, Color color, String emoji) {
    String buttonLabel = text;
    if (emoji != null && !emoji.isEmpty()) {
        buttonLabel = emoji + " " + text;
    }

    JButton button = new JButton(buttonLabel);
    // ... (Button styling code here) ...
    button.setFont(new Font("SansSerif", Font.BOLD, 18));
    button.setForeground(Color.WHITE);
    button.setBackground(color);
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
    button.setMaximumSize(new Dimension(300, 60));
    button.setAlignmentX(Component.CENTER_ALIGNMENT);
    button.putClientProperty("JComponent.roundRectangle", true);

    // DIRI TA MAG-USAB SA ACTION LISTENER
    button.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            // 1. Isira ang kasamtangan nga GameSelection window
            GameSelection.this.setVisible(false);
            GameSelection.this.dispose();

            System.out.println("Selected \"" + text + "\". Launching game...");

            // 2. I-launch ang saktong game base sa button text
            SwingUtilities.invokeLater(() -> {
                if (text.equals("Memory Game")) {
                    new Memory_Game(); // GITA-WAG ANG IMONG Memory_Game CLASS
                } else if (text.equals("Tap MoyMoy")) {
                    // new TapMoyMoyScreen(); // I-implementar sunod
                    JOptionPane.showMessageDialog(GameSelection.this, "Tap MoyMoy Game is not yet implemented.", "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
                    // Pwede ra tang mobalik sa homescreen kung dili pa ready
                    // new GameHomescreen(); 
                } else if (text.equals("Food Drop")) {
                    // new FoodDropScreen(); // I-implementar sunod
                    JOptionPane.showMessageDialog(GameSelection.this, "Food Drop Game is not yet implemented.", "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
                    // new GameHomescreen(); 
                }
            });
        }
    });

    container.add(button);
}

    /**
     * Custom JPanel class responsible for drawing the background image and overlay.
     */
    private class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        private boolean imageLoaded = false;
        
        public BackgroundPanel(String imagePath) {
            // Attempt to load the image file
            try {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                     // Using ImageIcon to load the image
                     backgroundImage = new ImageIcon(imagePath).getImage();
                     imageLoaded = true;
                } else {
                    // Fallback message if the image is not in the execution path
                    System.err.println("Background image file not found at: " + imagePath);
                    System.err.println("Using a default light purple background color instead.");
                }
            } catch (Exception e) {
                System.err.println("Error loading image: " + e.getMessage());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            if (imageLoaded && backgroundImage != null) {
                // Draw the image scaled to fit the panel
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                // Fallback: Default light purple background color 
                g2d.setColor(new Color(220, 220, 240));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
            
            // Add a slight dark overlay for better contrast, matching the HTML version's opacity
            g2d.setColor(new Color(0, 0, 0, 70)); 
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        // Run the GUI creation on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new GameSelection();
        });
    }
}