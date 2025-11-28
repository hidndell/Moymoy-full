// FILE: TestCupMain.java
import javax.swing.*;
import java.awt.*;

public class TestCupMain {
    private static final String ASSETS = "C:/CodingProjects/MinigameApp/assets/";

    // Easier gameplay constants
    private static final int MIDDLE_RAISE_PX = 80;
    private static final double MOY_SCALE = 0.55;
    private static final int RAISE_ANIM_MS = 420;
    private static final int BETWEEN_STEPS_MS = 360;
    private static final int INITIAL_SHUFFLE_COUNT = 3;

    // Layers (lower number = back; higher number = front)
    private static final int LAYER_BG = 100;
    private static final int LAYER_CUPS = 200;
    private static final int LAYER_MOY = 300;
    private static final int LAYER_HINT = 400;
    private static final int LAYER_UI = 500;
    private static final int LAYER_OVERLAY = 600;

    // gameplay state
    private static int coins = 0;
    private static int difficultyShuffleCount = INITIAL_SHUFFLE_COUNT;
    private static int wrongCount = 0;
    private static final int MAX_WRONG = 3;

    // Freeze Moy position during peek so he doesn't move with cup
    private static boolean lockMoyDuringPeek = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Root layered pane
                JLayeredPane root = new JLayeredPane();
                root.setLayout(null);

                // Background
                BackgroundPanel bg = new BackgroundPanel();
                bg.loadFromFile(ASSETS + "bg.png");
                root.add(bg, Integer.valueOf(LAYER_BG));

                // MoyMoy
                MoyMoySprite moy = new MoyMoySprite(
                    ASSETS + "moy_neutral.png",
                    ASSETS + "moy_happy.png",
                    ASSETS + "moy_sad.png"
                );
                moy.setOpaque(false);
                root.add(moy, Integer.valueOf(LAYER_MOY));

                // Cups
                CupComponent c1 = new CupComponent("cup1", ASSETS + "cup1.png");
                CupComponent c2 = new CupComponent("cup2", ASSETS + "cup2.png");
                CupComponent c3 = new CupComponent("cup3", ASSETS + "cup3.png");
                root.add(c1, Integer.valueOf(LAYER_CUPS));
                root.add(c2, Integer.valueOf(LAYER_CUPS));
                root.add(c3, Integer.valueOf(LAYER_CUPS));

                // HUD under cups (Play button only)
                JPanel hud = new JPanel(null);
                hud.setOpaque(false);
                CuteButton playBtn = new CuteButton("Let's Play!");
                hud.add(playBtn);
                root.add(hud, Integer.valueOf(LAYER_UI));

                // Top-left coins (icon + count)
                JLabel coinIconLabel = new JLabel(new ImageIcon(ASSETS + "coin.png"));
                JLabel coinCountLabel = new JLabel("0");
                coinCountLabel.setFont(new Font("Arial", Font.BOLD, 14));
                coinCountLabel.setForeground(new Color(59, 110, 165));
                root.add(coinIconLabel, Integer.valueOf(LAYER_UI));
                root.add(coinCountLabel, Integer.valueOf(LAYER_UI));

                // Top-right health bar (hearts)
                JPanel livesPanel = new JPanel(null);
                livesPanel.setOpaque(false);
                root.add(livesPanel, Integer.valueOf(LAYER_UI));

                // Top-right settings and shop buttons
                CuteButton settingsBtn = new CuteButton("Settings");
                CuteButton shopBtn = new CuteButton("Shop");
                root.add(settingsBtn, Integer.valueOf(LAYER_UI));
                root.add(shopBtn, Integer.valueOf(LAYER_UI));

                // Game end overlay (Play Again / Main Menu)
                JPanel endOverlay = new JPanel(null);
                endOverlay.setOpaque(false);
                CuteButton playAgainBtn = new CuteButton("Play Again");
                CuteButton mainMenuBtn = new CuteButton("Main Menu");
                root.add(endOverlay, Integer.valueOf(LAYER_OVERLAY));
                endOverlay.setVisible(false);

                // layout runnable
                Runnable layoutAll = () -> {
                    int pw = root.getWidth();
                    int ph = root.getHeight();
                    if (pw <= 0 || ph <= 0) return;

                    // Background fills root
                    bg.setBounds(0, 0, pw, ph);

                    // Compute cup layout (leave top margin)
                    int cupH = Math.min(Math.max(100, (int) (ph * 0.20)), ph - 160);
                    int cupW = (int) (cupH * 0.95);
                    int spacing = Math.max(16, (int) (cupW * 0.3));
                    int totalW = cupW * 3 + spacing * 2;
                    int startX = Math.max(8, (pw - totalW) / 2);
                    int yBase = ph - (int) (ph * 0.45);

                    c1.setBounds(startX, yBase, cupW, cupH);
                    c2.setBounds(startX + (cupW + spacing), yBase - MIDDLE_RAISE_PX, cupW, cupH);
                    c3.setBounds(startX + 2 * (cupW + spacing), yBase, cupW, cupH);

                    // HUD centered under cups
                    int hudHeight = 64;
                    int hudY = yBase + cupH + 12;
                    int hudW = 220;
                    int hudX = (pw - hudW) / 2;
                    hud.setBounds(hudX, hudY, hudW, hudHeight);
                    playBtn.setBounds((hudW - 140) / 2, 10, 140, 40);

                    // Top-left coin
                    int padding = 12;
                    coinIconLabel.setBounds(padding, padding, 28, 28);
                    coinCountLabel.setBounds(padding + 36, padding + 6, 80, 18);

                    // Top-right: Settings, Shop, Lives
                    int settingsW = 100, settingsH = 32;
                    int shopW = 90, shopH = 32;
                    int livesW = 28, livesH = 28;
                    int gap = 12;
                    int totalLivesW = (livesW * MAX_WRONG) + (8 * (MAX_WRONG - 1));

                    int settingsX = pw - padding - settingsW;
                    int settingsY = padding;
                    settingsBtn.setBounds(settingsX, settingsY, settingsW, settingsH);

                    int shopX = settingsX - gap - shopW;
                    int shopY = padding;
                    shopBtn.setBounds(shopX, shopY, shopW, shopH);

                    int livesX = shopX - gap - totalLivesW;
                    int livesY = padding + Math.max(0, (settingsH - livesH) / 2);
                    livesPanel.setBounds(livesX, livesY, totalLivesW, livesH);
                    refreshLives(livesPanel);

                    // MoyMoy initial position under middle cup (skip if locked)
                    if (!lockMoyDuringPeek) {
                        int moyW = (int) Math.round(c2.getWidth() * MOY_SCALE);
                        int moyH = (int) Math.round(c2.getHeight() * MOY_SCALE);
                        int moyX = c2.getX() + (c2.getWidth() - moyW) / 2;
                        int moyY = c2.getY() + c2.getHeight() - (int) (moyH * 0.4) - 12;
                        moy.setBounds(moyX, moyY, moyW, moyH);
                        moy.scaleTo(moyW, moyH);
                    }

                    // Centered end overlay
                    int overlayW = 360, overlayH = 180;
                    int overlayX = (pw - overlayW) / 2;
                    int overlayY = (ph - overlayH) / 2;
                    endOverlay.setBounds(overlayX, overlayY, overlayW, overlayH);

                    // overlay backdrop
                    endOverlay.removeAll();
                    JLabel panelBg = new JLabel() {
                        @Override protected void paintComponent(Graphics g) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(0,0,0,140));
                            g2.fillRoundRect(0, 0, overlayW, overlayH, 20, 20);
                            g2.dispose();
                        }
                    };
                    panelBg.setBounds(0, 0, overlayW, overlayH);
                    endOverlay.add(panelBg);

                    playAgainBtn.setBounds((overlayW - 160) / 2, 40, 160, 40);
                    mainMenuBtn.setBounds((overlayW - 160) / 2, 100, 160, 40);
                    endOverlay.add(playAgainBtn);
                    endOverlay.add(mainMenuBtn);

                    endOverlay.revalidate();
                    endOverlay.repaint();
                };

                // frame
                JFrame f = new JFrame("Find MoyMoy");
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                f.setContentPane(root);
                f.setSize(1000,700);
                f.setLocationRelativeTo(null);
                f.setVisible(true);

                // initial layout and show MoyMoy immediately, above cups
                SwingUtilities.invokeLater(() -> {
                    layoutAll.run();
                    moy.setState(MoyMoySprite.State.NEUTRAL);
                    moy.setVisible(true);
                    // Explicitly ensure Moy is above cups at start
                    root.setLayer(moy, LAYER_MOY);
                    root.repaint();
                });

                root.addComponentListener(new java.awt.event.ComponentAdapter() {
                    public void componentResized(java.awt.event.ComponentEvent e) { layoutAll.run(); }
                });

                // GameController wiring
                final GameController[] gcHolder = new GameController[1];
                GameController.GameListener listener = new GameController.GameListener() {
                    @Override public void onPhaseChanged(GameController.Phase phase) {}
                    @Override public void onShuffleStep(int step, int total) {}

                    @Override
                    public void onRoundResult(boolean correct, String pickedId, String prizeId) {
                        SwingUtilities.invokeLater(() -> {
                            CupComponent pickedCup = findCupById(c1, c2, c3, pickedId);
                            CupComponent prizeCup = findCupById(c1, c2, c3, prizeId);
                            if (pickedCup == null || prizeCup == null) return;

                            lockMoyDuringPeek = true; // freeze before raising cup
                            final int origPickedY = pickedCup.getY();
                            pickedCup.slideTo(origPickedY - MIDDLE_RAISE_PX);

                            if (correct) {
                                flashPlacementHint(root, pickedCup);

                                javax.swing.Timer t = new javax.swing.Timer(BETWEEN_STEPS_MS + 420, ev -> {
                                    pickedCup.slideTo(origPickedY);
                                    lockMoyDuringPeek = false; // allow reposition again
                                    positionMoyUnderCup(root, moy, pickedCup);
                                    moy.setState(MoyMoySprite.State.HAPPY);
                                    moy.setVisible(true);

                                    coins++;
                                    coinCountLabel.setText(String.valueOf(coins));
                                    difficultyShuffleCount = Math.min(8, difficultyShuffleCount + 1);

                                    javax.swing.Timer t2 = new javax.swing.Timer(600, ev2 -> {
                                        moy.setState(MoyMoySprite.State.NEUTRAL);
                                        moy.setVisible(true);
                                        if (wrongCount < MAX_WRONG) {
                                            GameController gc = gcHolder[0];
                                            if (gc != null) startAutoRound(root, gc, c2, moy);
                                        }
                                    });
                                    t2.setRepeats(false);
                                    t2.start();
                                });
                                t.setRepeats(false);
                                t.start();
                            } else {
                                wrongCount++;
                                refreshLives(livesPanel);

                                javax.swing.Timer afterWrong = new javax.swing.Timer(BETWEEN_STEPS_MS + 360, ev -> {
                                    pickedCup.slideTo(origPickedY);
                                    lockMoyDuringPeek = false; // unlock after picked cup returns

                                    if (prizeCup != null) {
                                        flashPlacementHint(root, prizeCup);

                                        positionMoyUnderCup(root, moy, prizeCup);
                                        moy.setState(MoyMoySprite.State.HAPPY);
                                        moy.setVisible(true);

                                        final int origPrizeY = prizeCup.getY();
                                        lockMoyDuringPeek = true; // freeze during prize reveal
                                        javax.swing.Timer revealPrize = new javax.swing.Timer(120, ev2 -> {
                                            prizeCup.slideTo(origPrizeY - MIDDLE_RAISE_PX);

                                            javax.swing.Timer finish = new javax.swing.Timer(700, ev3 -> {
                                                prizeCup.slideTo(origPrizeY);
                                                lockMoyDuringPeek = false; // unlock after reveal down
                                                layoutAll.run();
                                                moy.setState(MoyMoySprite.State.NEUTRAL);
                                                moy.setVisible(true);

                                                if (wrongCount >= MAX_WRONG) {
                                                    playBtn.setEnabled(false);
                                                    playBtn.setVisible(false);
                                                    endOverlay.setVisible(true); // show game end overlay
                                                } else {
                                                    javax.swing.Timer next = new javax.swing.Timer(700, ev4 -> {
                                                        GameController gc = gcHolder[0];
                                                        if (gc != null) startAutoRound(root, gc, c2, moy);
                                                    });
                                                    next.setRepeats(false);
                                                    next.start();
                                                }
                                            });
                                            finish.setRepeats(false);
                                            finish.start();
                                        });
                                        revealPrize.setRepeats(false);
                                        revealPrize.start();
                                    }
                                });
                                afterWrong.setRepeats(false);
                                afterWrong.start();
                            }
                        });
                    }
                };
                GameController gc = new GameController(new CupComponent[]{c1, c2, c3}, listener);
                gcHolder[0] = gc;

                // forward cup clicks when awaiting pick
                CupComponent.CupClickListener forwarder = id -> {
                    if (gc.getPhase() == GameController.Phase.AWAIT_PICK) gc.pick(id);
                };
                c1.setClickListener(forwarder);
                c2.setClickListener(forwarder);
                c3.setClickListener(forwarder);

                // Play button: hide during play, show peek and hint, then start round
                playBtn.addActionListener(ev -> {
                    if (wrongCount >= MAX_WRONG) { playBtn.setEnabled(false); playBtn.setVisible(false); return; }
                    playBtn.setEnabled(false);
                    playBtn.setVisible(false);

                    layoutAll.run();

                    // Pre-play: show Moy clearly and flash placement hint
                    positionMoyUnderCup(root, moy, c2);
                    moy.setState(MoyMoySprite.State.NEUTRAL);
                    moy.setVisible(true);
                    flashPlacementHint(root, c2);

                    lockMoyDuringPeek = true; // freeze Moy during peek raise
                    int middleOrigY = c2.getY();
                    c2.slideTo(middleOrigY + MIDDLE_RAISE_PX);

                    javax.swing.Timer coverDelay = new javax.swing.Timer(RAISE_ANIM_MS + 120, ev2 -> {
                        moy.setVisible(false);
                        lockMoyDuringPeek = false; // allow reposition after covering

                        GameController g = gcHolder[0];
                        if (g != null) {
                            g.startRound();
                            javax.swing.Timer t1 = new javax.swing.Timer(160, ev3 -> {
                                if (g.getPhase() == GameController.Phase.PEEK) g.peek();
                                javax.swing.Timer t2 = new javax.swing.Timer(300, ev4 -> {
                                    if (g.getPhase() == GameController.Phase.SHUFFLING) g.shuffle(difficultyShuffleCount);
                                });
                                t2.setRepeats(false);
                                t2.start();
                            });
                            t1.setRepeats(false);
                            t1.start();
                        }
                    });
                    coverDelay.setRepeats(false);
                    coverDelay.start();
                });

                // Re-show Play button when ready/reset and game not ended
                javax.swing.Timer enablePoll = new javax.swing.Timer(120, ev -> {
                    GameController.Phase p = gcHolder[0].getPhase();
                    if ((p == GameController.Phase.RESET || p == GameController.Phase.READY) && wrongCount < MAX_WRONG) {
                        playBtn.setEnabled(true);
                        playBtn.setVisible(true);
                    } else {
                        playBtn.setEnabled(false);
                        playBtn.setVisible(false);
                    }
                });
                enablePoll.start();

                // Settings button (simple modal placeholder)
                settingsBtn.addActionListener(ev -> {
                    JOptionPane.showMessageDialog(f,
                        "Settings:\n- Music On/Off\n- Sound On/Off\n- Vibration On/Off\n- Side notifications",
                        "Settings", JOptionPane.INFORMATION_MESSAGE);
                });

                // Shop button (simple modal placeholder)
                shopBtn.addActionListener(ev -> {
                    JOptionPane.showMessageDialog(f,
                        "Shop: Spend coins to unlock MoyMoy skins (coming soon).",
                        "Shop", JOptionPane.INFORMATION_MESSAGE);
                });

                // Overlay button actions
                playAgainBtn.addActionListener(e -> {
                    endOverlay.setVisible(false);
                    resetGameState(coinCountLabel, livesPanel, playBtn);
                    // Optional auto-start: playBtn.doClick();
                });
                mainMenuBtn.addActionListener(e -> {
                    endOverlay.setVisible(false);
                    showMainMenu();
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        });
    }

    // helper: find cup by id
    private static CupComponent findCupById(CupComponent a, CupComponent b, CupComponent c, String id) {
        if (a.getId().equals(id)) return a;
        if (b.getId().equals(id)) return b;
        if (c.getId().equals(id)) return c;
        return null;
    }

    // helper: position Moy under cup and scale (keeps moy above cups layer-wise)
    private static void positionMoyUnderCup(JLayeredPane root, MoyMoySprite moy, CupComponent cup) {
        if (lockMoyDuringPeek) return; // do not reposition while peeking
        int mw = (int) Math.round(cup.getWidth() * MOY_SCALE);
        int mh = (int) Math.round(cup.getHeight() * MOY_SCALE);
        int mx = cup.getX() + (cup.getWidth() - mw) / 2;
        int my = cup.getY() + cup.getHeight() - (int) (mh * 0.4) - 12;
        moy.setBounds(mx, my, mw, mh);
        moy.scaleTo(mw, mh);
        // Ensure Moy stays above cups
        root.setLayer(moy, LAYER_MOY);
        root.repaint();
    }

    // helper to start auto round (includes pre-peek)
    private static void startAutoRound(JLayeredPane root, GameController gc, CupComponent middleCup, MoyMoySprite moy) {
        if (gc.getPhase() == GameController.Phase.SHUFFLING || gc.getPhase() == GameController.Phase.AWAIT_PICK) return;
        SwingUtilities.invokeLater(() -> {
            // show moy briefly before covering
            positionMoyUnderCup(root, moy, middleCup);
            moy.setVisible(true);
            flashPlacementHint(root, middleCup);

            lockMoyDuringPeek = true;
            int middleOrigY = middleCup.getY();
            middleCup.slideTo(middleOrigY + MIDDLE_RAISE_PX);
            javax.swing.Timer coverDelay = new javax.swing.Timer(RAISE_ANIM_MS + 120, ev -> {
                moy.setVisible(false);
                lockMoyDuringPeek = false;
                gc.startRound();
                javax.swing.Timer t1 = new javax.swing.Timer(160, ev2 -> {
                    if (gc.getPhase() == GameController.Phase.PEEK) gc.peek();
                    javax.swing.Timer t2 = new javax.swing.Timer(300, ev3 -> {
                        if (gc.getPhase() == GameController.Phase.SHUFFLING) gc.shuffle(difficultyShuffleCount);
                    });
                    t2.setRepeats(false);
                    t2.start();
                });
                t1.setRepeats(false);
                t1.start();
            });
            coverDelay.setRepeats(false);
            coverDelay.start();
        });
    }

    // subtle placement hint under a cup (500ms) — always above cups
    private static void flashPlacementHint(JLayeredPane root, CupComponent cup) {
        JLabel hint = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 230, 100, 120)); // soft yellow glow
                int w = getWidth(), h = getHeight();
                g2.fillOval(0, Math.max(0, h/2 - 10), w, 20);
                g2.dispose();
            }
        };
        hint.setBounds(cup.getX(), cup.getY() + cup.getHeight() - 18, cup.getWidth(), 24);
        hint.setOpaque(false);
        root.add(hint, Integer.valueOf(LAYER_HINT));
        root.repaint();

        javax.swing.Timer t = new javax.swing.Timer(500, e -> { root.remove(hint); root.repaint(); });
        t.setRepeats(false);
        t.start();
    }

    // top-right hearts refresh
    private static void refreshLives(JPanel livesPanel) {
        livesPanel.removeAll();
        int livesW = 28, livesH = 28;
        ImageIcon heartFull = new ImageIcon(ASSETS + "heart_full.png");
        int remaining = Math.max(0, MAX_WRONG - wrongCount);
        for (int i = 0; i < remaining; i++) {
            JLabel heart = new JLabel(heartFull);
            heart.setBounds(i * (livesW + 8), 0, livesW, livesH);
            livesPanel.add(heart);
        }
        livesPanel.revalidate();
        livesPanel.repaint();
    }

    // reset game state and refresh UI
    private static void resetGameState(JLabel coinCountLabel, JPanel livesPanel, JButton playBtn) {
        coins = 0;
        wrongCount = 0;
        difficultyShuffleCount = INITIAL_SHUFFLE_COUNT;
        coinCountLabel.setText(String.valueOf(coins));
        refreshLives(livesPanel);
        playBtn.setEnabled(true);
        playBtn.setVisible(true);
    }

    // placeholder main menu (modal dialog)
    private static void showMainMenu() {
        JDialog dialog = new JDialog((Frame) null, "Main Menu", true);
        dialog.setLayout(new BorderLayout(8,8));
        JLabel title = new JLabel("Main Menu", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        dialog.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.add(new JLabel("Start a new game or exit."));
        dialog.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton start = new JButton("Start New Game");
        JButton exit = new JButton("Exit");
        start.addActionListener(ev -> dialog.dispose());
        exit.addActionListener(ev -> System.exit(0));
        bottom.add(start);
        bottom.add(exit);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setSize(360, 220);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    // Cute rounded button
    private static class CuteButton extends JButton {
        private boolean hover = false;
        public CuteButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 14f));
            setOpaque(false);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                Color c1 = new Color(255, 140, 172);
                Color c2 = new Color(255, 96, 130);
                if (!isEnabled()) { c1 = new Color(220,220,220); c2 = new Color(200,200,200); }
                else if (hover) { c1 = c1.brighter(); c2 = c2.brighter(); }
                g2.setPaint(new GradientPaint(0,0,c1,0,h,c2));
                g2.fillRoundRect(0,0,w,h,16,16);
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(getText());
                int tx = (w - tw) / 2;
                int ty = (h + fm.getAscent()) / 2 - 3;
                g2.drawString(getText(), tx, ty);
            } finally {
                g2.dispose();
            }
        }
        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.width += 24;
            d.height = Math.max(d.height, 40);
            return d;
        }
    }
}