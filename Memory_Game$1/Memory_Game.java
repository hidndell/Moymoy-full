import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * NOTE: For this code to run, you must place the following image files
 * in the same directory as your compiled Java class file:
 * - back.png (The image for the back of every card)
 * - btn1.jpg, btn2.jpg, btn3.jpg, btn4.jpg, btn5.jpg, btn6.jpg, btn7.jpg, btn8.jpg
 */
public class Memory_Game extends JFrame implements ActionListener {

    // --- High Score Constants ---
    private static final String HIGH_SCORE_KEY = "pou_memory_high_score";
    private int currentHighScore = 0; 

    // --- NEW: Scoring Constants ---
    private final int MATCH_SCORE_VALUE = 20; // Kausaban: +20 Score kada match
    private final int MATCH_COIN_VALUE = 1;   // Kausaban: +1 Coin kada match

    // --- Game Constants ---
    private final String[] ALL_CARD_FILENAMES = {
            "btn1.jpg", "btn2.jpg", "btn3.jpg", "btn4.jpg",
            "btn5.jpg", "btn6.jpg", "btn7.jpg", "btn8.jpg"
    };
    private final String CARD_BACK_FILENAME = "back.png";

    private final int MAX_PAIRS = ALL_CARD_FILENAMES.length; // 8 pairs max
    private final int ICON_SIZE = 72; // Adjusted to a smaller size (72x72) for file scaling
    private final int MAX_TIME = 30; // Max time limit in seconds
    private final int MAX_GRID_COLS = 4; // Keeps the column count stable
    
    // --- Difficulty State ---
    private int currentPairs = MAX_PAIRS; 
    
    // --- Game State ---
    private List<String> cardValues;
    private JButton firstCard = null;
    private JButton secondCard = null;
    private boolean isProcessing = true; 
    private int matchesFound = 0;
    private int score = 0; // Tracks successful matches
    private int coins = 0; // Tracks coins earned
    private int timeRemaining = MAX_TIME; // Timer now counts down

    // --- GUI Components ---
    private JPanel cardPanel;
    private JLabel scoreLabel; 
    private JLabel coinsLabel; 
    private JLabel highScoreLabel; 
    private JProgressBar timerBar; 
    private Timer gameTimer;
    private Timer matchDelayTimer;

    /**
     * Main constructor to set up the game window and components.
     */
    public Memory_Game() {
        // Load the high score right when the game starts
        loadHighScore(); 

        setTitle("Memory Match Game"); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10)); 
        getContentPane().setBackground(new Color(247, 230, 207)); 

        setupControlPanel();

        cardPanel = new JPanel();
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(cardPanel, BorderLayout.CENTER);

        // Score, Coins, ug High Score mo-display dayon sa initial state.
        scoreLabel.setText("Score: " + score);
        coinsLabel.setText("Coins: " + coins);
        highScoreLabel.setText("High Score: " + currentHighScore); 

        initializeGame();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- High Score Logic ---

    /**
     * Loads the high score from the Java Preferences API.
     */
    private void loadHighScore() {
        Preferences prefs = Preferences.userNodeForPackage(Memory_Game.class);
        currentHighScore = prefs.getInt(HIGH_SCORE_KEY, 0); // Default to 0 if not found
    }

    /**
     * Saves the new high score to the Java Preferences API.
     */
    private void saveHighScore(int newScore) {
        Preferences prefs = Preferences.userNodeForPackage(Memory_Game.class);
        prefs.putInt(HIGH_SCORE_KEY, newScore);
        currentHighScore = newScore; // Update the in-memory variable
    }

    // --- Game Setup ---

    /**
     * Creates and configures the control panel at the top (Timer, Score, Coins, and High Score).
     */
    private void setupControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BorderLayout(10, 10)); 
        controlPanel.setBackground(new Color(255, 237, 186));
        controlPanel.setBorder(BorderFactory.createLineBorder(new Color(253, 224, 71), 2, true));

        // --- Left: Score, Coins, and High Score ---
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10)); 
        statsPanel.setOpaque(false);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Inter", Font.BOLD, 16));
        scoreLabel.setForeground(new Color(120, 53, 15));
        
        coinsLabel = new JLabel("Coins: 0");
        coinsLabel.setFont(new Font("Inter", Font.BOLD, 16));
        coinsLabel.setForeground(new Color(120, 53, 15));

        highScoreLabel = new JLabel("High Score: " + currentHighScore); 
        highScoreLabel.setFont(new Font("Inter", Font.BOLD, 16));
        highScoreLabel.setForeground(new Color(192, 38, 38)); 

        statsPanel.add(scoreLabel);
        statsPanel.add(coinsLabel);
        statsPanel.add(highScoreLabel); 

        // --- Center: Timer Bar ---
        timerBar = new JProgressBar(0, MAX_TIME);
        timerBar.setValue(MAX_TIME);
        timerBar.setStringPainted(true);
        timerBar.setString("Time: " + MAX_TIME + "s");
        timerBar.setForeground(new Color(34, 197, 94));
        timerBar.setBackground(new Color(255, 255, 255));
        timerBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        timerBar.setPreferredSize(new Dimension(300, 30));

        // --- Right: Restart Button ---
        JButton restartButton = new JButton("Restart Game");
        restartButton.setFont(new Font("Inter", Font.BOLD, 14));
        restartButton.setBackground(new Color(253, 224, 71)); 
        restartButton.setForeground(new Color(120, 53, 15));
        restartButton.setFocusPainted(false);
        restartButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        restartButton.addActionListener(e -> {
            // Kinahanglan i-reset ang Score ug Coins sa manual restart
            score = 0; 
            coins = 0;
            currentPairs = MAX_PAIRS; 
            initializeGame();
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(restartButton);

        controlPanel.add(statsPanel, BorderLayout.WEST);
        controlPanel.add(timerBar, BorderLayout.CENTER);
        controlPanel.add(buttonPanel, BorderLayout.EAST);

        add(controlPanel, BorderLayout.NORTH);
    }

    /**
     * Initializes the card values and sets up the game board based on currentPairs.
     */
    private void initializeGame() {
        // Stop any running timer
        if (gameTimer != null) gameTimer.stop();
        if (matchDelayTimer != null) matchDelayTimer.stop();
        
        // Reset state
        firstCard = null;
        secondCard = null;
        isProcessing = true; 
        matchesFound = 0;
        timeRemaining = MAX_TIME; 

        // Update GUI stats
        scoreLabel.setText("Score: " + score); 
        coinsLabel.setText("Coins: " + coins);
        highScoreLabel.setText("High Score: " + currentHighScore); 
        timerBar.setValue(MAX_TIME);
        timerBar.setString("Time: " + MAX_TIME + "s");
        
        // Ensure action listeners are reset for all cards on restart
        for (Component comp : cardPanel.getComponents()) {
            if (comp instanceof JButton) {
                for(ActionListener al : ((JButton) comp).getActionListeners()) {
                    ((JButton) comp).removeActionListener(al);
                }
            }
        }

        // 1. Determine card count and grid layout
        int totalCards = currentPairs * 2;
        int rows = (int) Math.ceil((double) totalCards / MAX_GRID_COLS); 
        
        // 2. Update card panel layout
        cardPanel.removeAll();
        cardPanel.setLayout(new GridLayout(rows, MAX_GRID_COLS, 10, 10)); 

        // 3. Prepare and shuffle card values 
        cardValues = new ArrayList<>();
        for (int i = 0; i < currentPairs; i++) {
            String filename = ALL_CARD_FILENAMES[i]; 
            cardValues.add(filename);
            cardValues.add(filename);
        }
        Collections.shuffle(cardValues);

        // 4. Draw cards
        for (int i = 0; i < totalCards; i++) {
            JButton card = createCard(cardValues.get(i));
            cardPanel.add(card);
        }
        cardPanel.revalidate();
        
        // Start the initial reveal sequence
        initialCardReveal();
    }
    
    // --- Helper Methods (initialCardReveal, createImageIcon, createCard, flipCardBack, flipCardUp - No Change) ---

    /**
     * Shows all cards face-up for 1 second before starting the game.
     */
    private void initialCardReveal() {
        // 1. Show all cards face-up
        for (Component comp : cardPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton card = (JButton) comp;
                String filename = (String) card.getClientProperty("value");
                
                ImageIcon frontIcon = createImageIcon(filename);
                if (frontIcon != null) {
                    card.setIcon(frontIcon);
                    card.setText(null);
                } else {
                    card.setText(filename);
                    card.setFont(new Font("Inter", Font.BOLD, 18));
                }
                card.setBackground(Color.WHITE);
                card.setForeground(Color.BLACK);
            }
        }
        
        // 2. Set 1-second delay
        Timer initialDelayTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 3. Flip all cards back face-down
                for (Component comp : cardPanel.getComponents()) {
                    if (comp instanceof JButton) {
                        flipCardBack((JButton) comp);
                    }
                }
                // 4. Allow interaction and start the main game timer
                isProcessing = false; 
                startGameTimer();
                ((Timer)e.getSource()).stop(); // Stop this initial timer
            }
        });
        initialDelayTimer.setRepeats(false);
        initialDelayTimer.start();
    }

    /**
     * Creates a scaled ImageIcon from a filename.
     */
    private ImageIcon createImageIcon(String filename) {
        java.net.URL imgURL = getClass().getResource(filename);
        if (imgURL != null) {
            ImageIcon originalIcon = new ImageIcon(imgURL);
            Image originalImage = originalIcon.getImage();
            // Scaling the image to the new ICON_SIZE
            Image scaledImage = originalImage.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } else {
            // System.err.println("Couldn't find file: " + filename); // Gikomentaryohan aron dili mag-spam sa console
            return null;
        }
    }

    /**
     * Creates a single JButton representing a game card.
     */
    private JButton createCard(String value) {
        JButton card = new JButton();
        card.putClientProperty("value", value); 
        card.putClientProperty("isMatched", false);
        card.addActionListener(this); 

        // Initial back view
        flipCardBack(card); 

        card.setFocusPainted(false);
        Dimension size = new Dimension(ICON_SIZE + 20, ICON_SIZE + 20); 
        card.setPreferredSize(size);

        return card;
    }

    /**
     * Sets up and starts the continuous countdown timer.
     */
    private void startGameTimer() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }

        // Timer that ticks every second and counts DOWN
        gameTimer = new Timer(1000, e -> {
            timeRemaining--;
            timerBar.setValue(timeRemaining);
            timerBar.setString("Time: " + timeRemaining + "s");

            if (timeRemaining <= 0) {
                gameTimer.stop();
                showGameOverMessage(); 
            }
        });
        gameTimer.start();
    }

    /**
     * Handles card click events.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (isProcessing) return; 

        JButton clickedCard = (JButton) e.getSource();

        if ((boolean) clickedCard.getClientProperty("isMatched") || clickedCard == firstCard) {
            return;
        }

        // Flip the card face up
        String filename = (String) clickedCard.getClientProperty("value");
        ImageIcon frontIcon = createImageIcon(filename);
        
        if (frontIcon != null) {
            clickedCard.setIcon(frontIcon);
            clickedCard.setText(null);
        } else {
            clickedCard.setText(filename);
            clickedCard.setFont(new Font("Inter", Font.BOLD, 18));
        }
        
        clickedCard.setBackground(Color.WHITE);
        clickedCard.setForeground(Color.BLACK);


        if (firstCard == null) {
            firstCard = clickedCard;
        } else {
            secondCard = clickedCard;
            isProcessing = true; // Lock controls
            
            // Set a delay to check for match (2000ms / 2 seconds)
            matchDelayTimer = new Timer(1000, checkMatchEvent -> checkForMatch());
            matchDelayTimer.setRepeats(false); 
            matchDelayTimer.start();
        }
    }

    /**
     * Checks if the two flipped cards are a match. 
     */
    private void checkForMatch() {
        matchDelayTimer.stop(); 

        String value1 = (String) firstCard.getClientProperty("value");
        String value2 = (String) secondCard.getClientProperty("value");

        if (value1.equals(value2)) {
            // Match found!
            matchesFound++;
            
            // Increment score by 20 and coins by 1 on a successful match
            score += MATCH_SCORE_VALUE; // <-- Kausaban: +20 Score
            coins += MATCH_COIN_VALUE;   // <-- Kausaban: +1 Coin
            
            scoreLabel.setText("Score: " + score);
            coinsLabel.setText("Coins: " + coins);
            
            firstCard.putClientProperty("isMatched", true);
            secondCard.putClientProperty("isMatched", true);
            
            // Disable matched cards
            firstCard.setEnabled(false);
            secondCard.setEnabled(false);

            // Visually indicate match
            firstCard.setBackground(new Color(253, 230, 138)); 
            secondCard.setBackground(new Color(253, 230, 138));

            if (matchesFound == currentPairs) {
                showWinMessage();
            }
        } else {
            // No match, flip both cards back
            flipCardBack(firstCard);
            flipCardBack(secondCard);
        }

        // Reset for the next turn
        firstCard = null;
        secondCard = null;
        isProcessing = false;
    }

    /**
     * Flips a single card back to its hidden state.
     */
    private void flipCardBack(JButton card) {
        ImageIcon backIcon = createImageIcon(CARD_BACK_FILENAME);
        if (backIcon != null) {
            card.setIcon(backIcon);
            card.setText(null);
        } else {
            card.setText("");
            card.setFont(new Font("Inter", Font.BOLD, 24));
        }
        card.setBackground(new Color(123, 79, 59));
        card.setForeground(Color.WHITE);
    }

    /**
     * Flips a card face up to reveal its value (used for Game Over reveal).
     */
    private void flipCardUp(JButton card) {
        // Only reveal if not already matched
        if (!(boolean) card.getClientProperty("isMatched")) {
            String filename = (String) card.getClientProperty("value");
            ImageIcon frontIcon = createImageIcon(filename);
            
            if (frontIcon != null) {
                card.setIcon(frontIcon);
                card.setText(null);
            } else {
                card.setText(filename);
                card.setFont(new Font("Inter", Font.BOLD, 18));
            }
            card.setBackground(new Color(255, 240, 240)); 
            card.setForeground(Color.BLACK);
        }
    }

    /**
     * Displays the winning message box. 
     */
    private void showWinMessage() {
        gameTimer.stop();
        
        String highScoreText = "";
        // Check for a new high score
        if (score > currentHighScore) { 
            saveHighScore(score); 
            highScoreLabel.setText("High Score: " + currentHighScore); 
            highScoreText = "<br><b>🎉 NEW HIGH SCORE! 🎉</b>";
        }
        
        String message = String.format(
            "<html><center><b>Congratulations! You mastered the Memory Match!</b><br>" +
            "Time Left: <b>%d seconds</b><br>" +
            "Total Score: <b>%d</b><br>" +
            "Total Coins Earned: <b>%d</b>%s</center></html>", 
            timeRemaining, score, coins, highScoreText
        );
        
        JOptionPane.showMessageDialog(this, message, "Game Master! ", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Displays the game over message box when time runs out.
     */
    private void showGameOverMessage() {
        // Only show if the game hasn't been won already
        if (matchesFound < currentPairs) {
            String highScoreText = "";
            // Check for a new high score (possible kung naay nindot nga score bisan natalo)
            if (score > currentHighScore) { 
                saveHighScore(score); 
                highScoreLabel.setText("High Score: " + currentHighScore); 
                highScoreText = "<br><b>🎉 NEW HIGH SCORE! (Game Over) 🎉</b>";
            }
            
            String message = String.format(
                "<html><center>Time ran out!<br>" +
                "You found <b>%d of %d</b> matches.<br>" +
                "Final Score: <b>%d</b><br>" +
                "Coins Earned: <b>%d</b>%s</center></html>",
                matchesFound, currentPairs, score, coins, highScoreText
            );
            
            // Reveal all unmatched cards and lock the board
            for (Component comp : cardPanel.getComponents()) {
                if (comp instanceof JButton) {
                    flipCardUp((JButton) comp);
                    ((JButton) comp).removeActionListener(this); 
                } 
            }
            JOptionPane.showMessageDialog(this, message, "Game Over! ", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Main method to start the game.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Memory_Game::new);
    }
}