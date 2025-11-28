import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.CardLayout; 
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import javax.swing.GroupLayout;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;
import java.util.logging.Level;
import java.util.logging.Logger;

// IMPORTS FOR AUDIO HANDLING
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

// --- MOCKING MISSING CLASSES (Required for compilation) ---
interface StartScreenListener {
    void onStartGameClicked();
}
enum ItemType { FOOD, COIN, SHOE }
class FallingItem {
    int x, y;
    ItemType type;
    Image image;
    FallingItem(int x, ItemType type, Image image) { this.x = x; this.y = 0; this.type = type; this.image = image; }
}
class ActionButton {
    int x, y, width, height;
    String text;
    Color color;
    Color textColor;
    ActionButton(int x, int y, int w, int h, String t, Color c, Color tc) { this.x = x; this.y = y; this.width = w; this.height = h; this.text = t; this.color = c; this.textColor = tc; }
    boolean contains(int px, int py) { return px >= x && px <= x + width && py >= y && py <= y + height; }
    void draw(Graphics2D g) { 
        g.setColor(color);
        g.fillRect(x, y, width, height);
        g.setColor(textColor);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        int textX = x + (width - g.getFontMetrics().stringWidth(text)) / 2;
        int textY = y + (height + g.getFontMetrics().getAscent()) / 2 - 4;
        g.drawString(text, textX, textY);
    }
}
class GameOverAnimator {
    private int offset = 0;
    public void resetOffset() { offset = 0; }
    public void animateAndDraw(Graphics2D g2d, int w, int h, String reason, int score, int coins, ActionButton b1, ActionButton b2) {
        offset = (offset + 1) % 40; 
        int floatOffset = (int)(Math.sin(offset / 10.0) * 10);
        
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, w, h);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        String title = "GAME OVER";
        int titleX = (w - g2d.getFontMetrics().stringWidth(title)) / 2;
        g2d.drawString(title, titleX, h / 3 + floatOffset);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        String reasonStr = reason;
        int reasonX = (w - g2d.getFontMetrics().stringWidth(reasonStr)) / 2;
        g2d.drawString(reasonStr, reasonX, h / 3 + 60);

        String scoreStr = "Final Score: " + score + " | Coins: " + coins;
        int scoreX = (w - g2d.getFontMetrics().stringWidth(scoreStr)) / 2;
        g2d.drawString(scoreStr, scoreX, h / 3 + 100);
        
        b1.draw(g2d);
        b2.draw(g2d);
    }
}
class StartScreenPanel extends JPanel implements MouseListener {
    private final Image catImage;
    private final Image backgroundImage;
    private final StartScreenListener listener;
    private final ActionButton playButton;

    public StartScreenPanel(Image catImage, Image backgroundImage, StartScreenListener listener) {
        this.catImage = catImage;
        this.backgroundImage = backgroundImage;
        this.listener = listener;
        this.setLayout(null);
        this.addMouseListener(this);
        setPreferredSize(new Dimension(800, 600));

        int btnW = 200;
        int btnH = 70;
        int btnX = (800 - btnW) / 2;
        int btnY = 600 - 150;
        
        playButton = new ActionButton(btnX, btnY, btnW, btnH, "START GAME", new Color(100, 255, 100), Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Draw Background
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g2d.setColor(new Color(240, 240, 240));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        // Draw Cat
        if (catImage != null) {
            g2d.drawImage(catImage, (getWidth() - 150) / 2, getHeight() - 150 - 50, this);
        }

        // Draw Title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 60));
        String title = "Food Drop Mania";
        int titleX = (getWidth() - g2d.getFontMetrics().stringWidth(title)) / 2;
        g2d.drawString(title, titleX, getHeight() / 4);

        // Draw Play Button
        playButton.draw(g2d);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (playButton.contains(e.getX(), e.getY())) {
            listener.onStartGameClicked();
        }
    }
    
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
// --- END MOCKING MISSING CLASSES ---


/**
 * Game.java - The Food Drop Game implementation with Start and Game Over screens.
 */
public class Game extends javax.swing.JFrame implements KeyListener, StartScreenListener { 

    // --- Game Constants ---
    private static final int ITEM_DRAW_SIZE = 50; 
    private static final int CAT_WIDTH = 150; 
    private static final int CAT_HEIGHT = 150;
    private static final int GAME_SPEED = 20; // Milliseconds per frame (50 FPS)
    private static final int CAT_MOVE_STEP = 20;
    private static final int MAX_MISSED = 10;
    private static final Dimension GAME_DIMENSION = new Dimension(800, 600);
    
    // DYNAMIC DIFFICULTY SETTINGS
    private static final int DROP_SPEED_SLOW = 1; 
    private static final int DROP_SPEED_MEDIUM = 4; 
    private static final int DROP_SPEED_FAST = 6; 

    private static final long SPAWN_INTERVAL = 500; 
    
    // Difficulty Tracking
    private int secondsElapsed = 0; 
    private int currentDropSpeed = DROP_SPEED_SLOW;
    private Timer spawnTimer; 
    private static final int MAX_SIMULTANEOUS_ITEMS = 2;
    
    // Height of the scoreboard panel
    private static final int SCOREBOARD_HEIGHT = 45; 

    // --- Game State Variables ---
    private enum GameState {
        START_SCREEN, RUNNING, GAME_OVER
    }
    
    private GameState currentState = GameState.START_SCREEN;
    private int score = 0;
    private int coins = 0;
    private int missed = 0;
    
    private Timer gameTimer;
    private final Random random = new Random();
    
    private int catX;
    private int catY;
    private Image catImage;
    private Image startBackgroundImage; 
    private Image gameAreaBackgroundImage; 
    
    private final ArrayList<FallingItem> items = new ArrayList<>();
    
    // --- Image Resources ---
    // Change foodImage to a list to hold multiple food types
    private final ArrayList<Image> foodImages = new ArrayList<>(); 
    private Image coinImage;
    private Image shoeImage;
    private String gameOverReason = "";

    // --- Game Over Floating Text State ---
    private final GameOverAnimator animator = new GameOverAnimator(); 

    // --- Action Buttons ---
    private ActionButton tryAgainButton; 
    private ActionButton homeButton; 
    
    // --- PANEL MEMBERS ---
    private StartScreenPanel startScreenPanel;
    private JPanel cardPanel; 
    private CardLayout cardLayout = new CardLayout();

    // 🔥 AUDIO VARIABLES
    private Clip backgroundClip; 

    // --- Constructor and Initialization ---
    
    public Game() {
        loadImages();
        
        // Initialize buttons for Game Over screen
        int btnH = 60;
        int margin = 20;
        int btnY_GO = GAME_DIMENSION.height - 150;
        int btnW_GO = 180;
        int btnX_TryAgain = GAME_DIMENSION.width / 2 + margin;
        int btnX_Home = GAME_DIMENSION.width / 2 - btnW_GO - margin;

        tryAgainButton = new ActionButton(btnX_TryAgain, btnY_GO, btnW_GO, btnH, "Try Again", new Color(255, 100, 100), Color.WHITE);
        homeButton = new ActionButton(btnX_Home, btnY_GO, btnW_GO, btnH, "Home", new Color(150, 200, 255), Color.BLACK);
        
        initComponents(); 
        
        // Initialize the dedicated start screen panel
        startScreenPanel = new StartScreenPanel(catImage, startBackgroundImage, this);
        
        // Setup CardLayout and add panels
        cardPanel = new JPanel(cardLayout);
        cardPanel.add(startScreenPanel, "START");
        cardPanel.add(gameArea, "GAME");
        
        // Replace jPanel2 with the cardPanel
        jPanel2.removeAll();
        jPanel2.setLayout(new java.awt.BorderLayout());
        jPanel2.add(cardPanel, java.awt.BorderLayout.CENTER);
        
        currentState = GameState.START_SCREEN;
        cardLayout.show(cardPanel, "START");
        
        setTitle("Food Drop Game");
        setResizable(false); 
        
        pack(); 
        
        catX = (GAME_DIMENSION.width - CAT_WIDTH) / 2;
        
        // 🔥 Start 'homefooddropscreen.wav' as the initial background music
        loopBackgroundMusic("/homefooddropscreen.wav"); 
    }

    private void loadImages() {
        // !!! IMPORTANT: Adjust these paths if your images are located elsewhere. !!!
        catImage = getScaledImage("/OIP_Nero_AI_Background_Remover.png", CAT_WIDTH, CAT_HEIGHT);
        
        // 🔥 ADDED NEW FOOD IMAGES
        foodImages.add(getScaledImage("/yeye_Nero_AI_Background_Remover.png", ITEM_DRAW_SIZE, ITEM_DRAW_SIZE));
        foodImages.add(getScaledImage("/cake.png", ITEM_DRAW_SIZE, ITEM_DRAW_SIZE));
        foodImages.add(getScaledImage("/fried.png", ITEM_DRAW_SIZE, ITEM_DRAW_SIZE));
        foodImages.add(getScaledImage("/pork.png", ITEM_DRAW_SIZE, ITEM_DRAW_SIZE));
        
        coinImage = getScaledImage("/coin.png", ITEM_DRAW_SIZE, ITEM_DRAW_SIZE); 
        shoeImage = getScaledImage("/Gemini_Generated_Image_toxnjgtoxnjgtoxn_Nero_AI_Background_Remover.png", ITEM_DRAW_SIZE, ITEM_DRAW_SIZE);
        
        // Original background for Start and Game Over Screens
        startBackgroundImage = getScaledImage("/kitchen_background.png", GAME_DIMENSION.width, GAME_DIMENSION.height);
        
        // Background image for the running game area.
        gameAreaBackgroundImage = getScaledImage("/bc1.png", GAME_DIMENSION.width, GAME_DIMENSION.height);
    }
    
    private Image getScaledImage(String path, int width, int height) {
        try {
            URL imgURL = getClass().getResource(path);
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                return icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            } else {
                System.err.println("Warning: Image not found at path: " + path + ". Using placeholder image.");
                return new ImageIcon().getImage(); 
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
            return new ImageIcon().getImage();
        }
    }
    
    // --- AUDIO METHOD ---

    private void loopBackgroundMusic(String soundFilePath) {
        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.close();
        }
        try {
            URL soundURL = getClass().getResource(soundFilePath);
            
            if (soundURL == null) {
                System.err.println("❌ ERROR: Background music file not found! Checked path: " + soundFilePath);
                return;
            }
            System.out.println("✅ Found sound file at URL: " + soundURL);

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundURL);
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audioIn);
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY); // Loop the music
        } catch (UnsupportedAudioFileException e) {
            System.err.println("❌ ERROR: Unsupported audio file format! Ensure it is a PCM WAV file. " + e.getMessage());
        } catch (IOException e) {
            System.err.println("❌ ERROR: IO Exception reading audio file: " + e.getMessage());
        } catch (LineUnavailableException e) {
            System.err.println("❌ ERROR: Audio line unavailable: " + e.getMessage());
        } catch (Exception e) {
             System.err.println("❌ ERROR: Unknown error playing sound: " + e.getMessage());
        }
    }

    private void stopBackgroundMusic() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
        }
    }

    // --- StartScreenListener Implementation ---
    @Override
    public void onStartGameClicked() {
        loopBackgroundMusic("/playingsound.wav"); 
        startGame(); 
    }

    // --- Game Logic ---

    private void startGame() {
        score = 0;
        coins = 0;
        missed = 0;
        currentDropSpeed = DROP_SPEED_SLOW; 
        secondsElapsed = 0; 
        items.clear();
        gameOverReason = "";

        // Switch to the GameArea panel
        cardLayout.show(cardPanel, "GAME"); 

        if (gameArea != null) {
            catY = gameArea.getHeight() - CAT_HEIGHT;
            catX = (gameArea.getWidth() - CAT_WIDTH) / 2;
        }
        
        animator.resetOffset(); 
        
        // Show scoreboard labels and update immediately
        scoreLabel.setVisible(true);
        coinsLabel.setVisible(true);
        missedLabel.setVisible(true);
        updateScoreboard();
        
        if (gameTimer != null) gameTimer.stop();
        gameTimer = new Timer(GAME_SPEED, new GameLoop());
        currentState = GameState.RUNNING;
        gameTimer.start();
        
        if (spawnTimer != null) spawnTimer.stop();
        spawnTimer = new Timer((int)SPAWN_INTERVAL, new SpawnAndDifficultyUpdater());
        spawnTimer.start();
        
        if (gameArea != null) {
            gameArea.requestFocusInWindow(); 
        }
        gameArea.repaint();
    }
    
    private void stopGame(String reason) {
        if (currentState != GameState.RUNNING) return;

        gameOverReason = reason;
        currentState = GameState.GAME_OVER;
        if (gameTimer != null) gameTimer.stop();
        if (spawnTimer != null) spawnTimer.stop();
        
        // Hide scoreboard JLabels on game over
        scoreLabel.setVisible(false);
        coinsLabel.setVisible(false);
        missedLabel.setVisible(false);
        
        loopBackgroundMusic("/homefooddropscreen.wav"); 

        gameArea.repaint(); 
    }
    
    private class SpawnAndDifficultyUpdater implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (currentState != GameState.RUNNING) return;
            
            if (secondsElapsed % 2 == 0) {
                if (secondsElapsed / 2 < 10) {
                    currentDropSpeed = DROP_SPEED_SLOW; 
                } else if (secondsElapsed / 2 < 20) {
                    currentDropSpeed = DROP_SPEED_MEDIUM; 
                } else {
                    currentDropSpeed = DROP_SPEED_FAST; 
                }
            }
            secondsElapsed++; 

            if (items.size() < MAX_SIMULTANEOUS_ITEMS) {
                spawnSingleItem();
            }
        }
    }

    private class GameLoop implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (currentState != GameState.RUNNING) return;
            
            updateItems();
            checkCollisions();
            
            updateScoreboard();
            gameArea.repaint(); 
        }
    }

    private void spawnSingleItem() {
        int itemChance = random.nextInt(100);
        ItemType type;
        Image img;
        
        if (itemChance < 60) {
            type = ItemType.FOOD;
            // 🔥 MODIFIED: Select a random food image from the list
            if (!foodImages.isEmpty()) {
                img = foodImages.get(random.nextInt(foodImages.size()));
            } else {
                img = coinImage; // Fallback
            }
        } else if (itemChance < 85) { 
            type = ItemType.COIN;
            img = coinImage;
        } else { 
            type = ItemType.SHOE;
            img = shoeImage;
        }
        
        int maxX = gameArea.getWidth() - ITEM_DRAW_SIZE;
        int spawnX = random.nextInt(maxX > 0 ? maxX : 1);
        
        items.add(new FallingItem(spawnX, type, img));
    }
    
    private void updateItems() {
        Iterator<FallingItem> iterator = items.iterator();
        
        while (iterator.hasNext()) {
            FallingItem item = iterator.next();
            item.y += currentDropSpeed; 
            
            if (item.y > gameArea.getHeight()) {
                
                if (item.type == ItemType.FOOD) { 
                    missed++;
                }
                
                iterator.remove();
                
                if (missed >= MAX_MISSED) {
                    stopGame("Missed too many food items!");
                }
            }
        }
    }
    
    private void checkCollisions() {
        Iterator<FallingItem> iterator = items.iterator();
        
        while (iterator.hasNext()) {
            FallingItem item = iterator.next();
            
            boolean collided = (item.x < catX + CAT_WIDTH &&
                                 item.x + ITEM_DRAW_SIZE > catX &&
                                 item.y + ITEM_DRAW_SIZE > catY &&
                                 item.y < catY + CAT_HEIGHT);
            
            if (collided) {
                switch (item.type) {
                    case FOOD:
                        score++;
                        break;
                    case COIN:
                        coins++; 
                        break;
                    case SHOE:
                        stopGame("EATEN SHOE! Game Over.");
                        return; 
                }
                iterator.remove(); 
            }
        }
    }
    
    private void updateScoreboard() {
        scoreLabel.setText("Score: " + score);
        coinsLabel.setText("Coins: " + coins);
        missedLabel.setText("Missed: " + missed + " / " + MAX_MISSED);
    }
    
    // --- Custom Game Area Panel (Inner Class) ---

    private class GameArea extends JPanel implements MouseListener {

        public GameArea() {
            setPreferredSize(GAME_DIMENSION); 
            setBackground(new Color(204, 255, 204)); 
            
            addKeyListener(Game.this); 
            setFocusable(true); 
            addMouseListener(this); 
        }
        
        private void drawGameOverScreen(Graphics2D g2d) {
             // Game Over uses the original startBackgroundImage
             if (startBackgroundImage != null) {
                 g2d.drawImage(startBackgroundImage, 0, 0, this.getWidth(), this.getHeight(), this);
             } else {
                 g2d.setColor(new Color(245, 235, 220)); 
                 g2d.fillRect(0, 0, this.getWidth(), this.getHeight());
             }
            
            // Draw remaining items (though they should stop moving)
            for (FallingItem item : items) {
                g2d.drawImage(item.image, item.x, item.y, this);
            }

            // Draw the cat at its last known position
            g2d.drawImage(catImage, catX, catY, this);
            
            // Delegate drawing to the GameOverAnimator
            animator.animateAndDraw(
                g2d, 
                getWidth(), 
                getHeight(), 
                gameOverReason, 
                score, 
                coins,
                tryAgainButton,
                homeButton
            );
            
            // Schedule repaint to continue the floating effect
            SwingUtilities.invokeLater(() -> gameArea.repaint());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            switch (currentState) {
                case START_SCREEN:
                    // Do nothing, StartScreenPanel is visible instead
                    break;
                case RUNNING:
                    // Draw the gameAreaBackgroundImage (bc1.png)
                    if (gameAreaBackgroundImage != null) {
                        g2d.drawImage(gameAreaBackgroundImage, 0, 0, this.getWidth(), this.getHeight(), this);
                    } else {
                        g2d.setColor(getBackground());
                        g2d.fillRect(0, 0, getWidth(), getHeight());
                    }
                    
                    // Draw falling items 
                    for (FallingItem item : items) {
                        g2d.drawImage(item.image, item.x, item.y, this);
                    }
                    
                    g2d.drawImage(catImage, catX, catY, this);
                    break;
                case GAME_OVER:
                    drawGameOverScreen(g2d);
                    break;
            }
        }
        
        // --- Mouse Listener Implementation (FINAL FIX) ---

        @Override
        public void mouseClicked(MouseEvent e) {
            if (currentState == GameState.GAME_OVER) {
                if (tryAgainButton.contains(e.getX(), e.getY())) {
                    loopBackgroundMusic("/playingsound.wav"); 
                    startGame();
                } else if (homeButton.contains(e.getX(), e.getY())) {
                    currentState = GameState.START_SCREEN;
                    animator.resetOffset(); 
                    loopBackgroundMusic("/homefooddropscreen.wav"); 
                    cardLayout.show(cardPanel, "START");
                    startScreenPanel.requestFocusInWindow();
                }
            }
            requestFocusInWindow(); 
        }

        @Override public void mousePressed(MouseEvent e) {}
        @Override public void mouseReleased(MouseEvent e) {}
        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e) {}
    }
    
    // --- KeyListener Implementation ---
    
    @Override public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (currentState != GameState.RUNNING) return;
        
        int width = gameArea.getWidth();
        
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            catX -= CAT_MOVE_STEP;
            if (catX < 0) catX = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            catX += CAT_MOVE_STEP;
            if (catX > width - CAT_WIDTH) catX = width - CAT_WIDTH;
        }
        
        gameArea.repaint();
    }

    @Override public void keyReleased(KeyEvent e) {}
    
    // --- NetBeans Generated Code for UI Layout (Restored) ---

    @SuppressWarnings("unchecked")
    private void initComponents() {

        // RESTORED JPanels
        jPanel1 = new javax.swing.JPanel(); 
        scoreLabel = new javax.swing.JLabel();
        coinsLabel = new javax.swing.JLabel();
        missedLabel = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel(); 
        gameArea = new GameArea(); 

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        // Scoreboard Panel (jPanel1) styling
        // Set background to a semi-transparent/light color for contrast
        jPanel1.setBackground(new Color(240, 240, 240, 180)); 

        // 🔥 MODIFIED: Increased Font Size to 24
        scoreLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); 
        scoreLabel.setText("Score: 0");
        scoreLabel.setForeground(Color.BLACK); 

        coinsLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); 
        coinsLabel.setText("Coins: 0");
        coinsLabel.setForeground(Color.BLACK); 

        missedLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); 
        missedLabel.setText("Missed: 0 / 10");
        missedLabel.setForeground(Color.BLACK); 
        
        // --- Layout for jPanel1 (Scoreboard) ---
        jPanel1.setPreferredSize(new Dimension(GAME_DIMENSION.width, SCOREBOARD_HEIGHT));
        
        GroupLayout jPanel1Layout = new GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scoreLabel)
                .addGap(30, 30, 30) 
                .addComponent(coinsLabel)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(missedLabel)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(scoreLabel)
                    .addComponent(missedLabel)
                    .addComponent(coinsLabel))
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255)); 

        
        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, GroupLayout.Alignment.TRAILING, GroupLayout.DEFAULT_SIZE, GAME_DIMENSION.width, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, GroupLayout.PREFERRED_SIZE, SCOREBOARD_HEIGHT, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, GroupLayout.DEFAULT_SIZE, GAME_DIMENSION.height, Short.MAX_VALUE))
        );

        pack();
    } 
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            Logger.getLogger(Game.class.getName()).log(Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            Game game = new Game();
            game.setVisible(true);
        });
    }

    // Variables declaration - do not modify 
    private Game.GameArea gameArea;
    private javax.swing.JPanel jPanel1; 
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel coinsLabel;
    private javax.swing.JLabel missedLabel;
    private javax.swing.JLabel scoreLabel;
    // End of variables declaration 
}