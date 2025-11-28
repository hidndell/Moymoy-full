import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.plaf.basic.BasicButtonUI;

public class SettingsPanel extends JPanel {

    // --- Color and Font Constants ---
    private static final Color PRIMARY_COLOR = new Color(102, 126, 234); // Blue: #667eea
    private static final Color ACCENT_COLOR = new Color(255, 152, 0);   // Orange: #FF9800
    private static final Color TEXT_COLOR = new Color(26, 32, 44);
    private static final Color CONTAINER_SURFACE_COLOR = new Color(252, 228, 236); // Light Pink: #FCE4EC
    private static final Color PINKISH_COLOR = new Color(255, 105, 180); 
    private static final Color BLUEISH_COLOR = new Color(0, 191, 255);   
    
    private static final Font INTER_BOLD = new Font("Inter", Font.BOLD, 16);
    private static final Font INTER_PLAIN = new Font("Inter", Font.PLAIN, 16);

    // Available Languages for the ComboBox
    private static final String[] LANGUAGES = {"English", "Español", "Français", "Deutsch", "日本語", "中文"};
    
    // --- State Variables (Functional Fields) ---
    private JToggleButton soundToggle;
    private JComboBox<String> languageDropdown;
    private JSlider volumeSlider;
    private JLabel volumeValueLabel;
    private JTextField petNameInput;
    private JButton saveButton;
    
    // Initial values
    private int initialVolume = 75;
    private String initialPetName = "Buddy";
    private boolean initialSoundOn = true;
    
    // --- Constructor to set up the UI ---
    public SettingsPanel() {
        this.setLayout(new BorderLayout());
        
        JPanel gradientBackground = createGradientPanel();
        this.add(gradientBackground, BorderLayout.CENTER);
        
        JPanel container = createSettingsContainer();
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1.0;
        gbc.weighty = 1.0; 
        
        gradientBackground.add(container, gbc);
        
        // Final step: Add listeners after all components are created
        addListeners();
    }

    // --- Public Getters for Retrieving Current Settings ---
    public boolean isSoundOn() {
        return soundToggle.isSelected();
    }
    
    public String getLanguage() {
        return (String) languageDropdown.getSelectedItem();
    }
    
    public int getVolume() {
        return volumeSlider.getValue();
    }
    
    public String getPetName() {
        return petNameInput.getText();
    }

    // --- UI Component Creation ---
    
    private JPanel createSettingsContainer() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(CONTAINER_SURFACE_COLOR);
        container.setPreferredSize(new Dimension(450, 550)); 
        container.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // --- Header ---
        JLabel title = createTitleLabel("⚙️ Settings", 32);
        container.add(title, gbc);
        
        JLabel subtitle = createSubtitleLabel("Customize your game experience");
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 30, 0);
        container.add(subtitle, gbc);
        
        gbc.insets = new Insets(15, 0, 5, 0);
        
        // --- 1. Sound Toggle ---
        container.add(createLabel("🔊 Sound"), gbc);
        gbc.gridy++;
        soundToggle = createSoundToggle(); 
        container.add(soundToggle, gbc);
        gbc.gridy++;
        
        // --- 2. Language Dropdown ---
        container.add(createLabel("🌍 Language"), gbc);
        gbc.gridy++;
        languageDropdown = createLanguageDropdown(); // Assign to field
        container.add(languageDropdown, gbc);
        gbc.gridy++;

        // --- 3. Volume Slider ---
        container.add(createLabel("🎵 Volume"), gbc);
        gbc.gridy++;
        container.add(createVolumeControl(), gbc);
        gbc.gridy++;
        
        // --- 4. Pet Name Input ---
        container.add(createLabel("🐾 Pet Name"), gbc);
        gbc.gridy++;
        petNameInput = createTextInput(); 
        container.add(petNameInput, gbc);
        gbc.gridy++;
        
        // --- 5. Save Button ---
        gbc.insets = new Insets(30, 0, 0, 0);
        saveButton = createSaveButton("💾 Save Changes"); 
        container.add(saveButton, gbc);
        
        return container;
    }

    // --- Event Listener Setup and Save Logic ---
    private void addListeners() {
        // 1. Volume Slider Listener
        volumeSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                volumeValueLabel.setText(volumeSlider.getValue() + "%");
            }
        });

        // 2. Sound Toggle Listener
        soundToggle.addActionListener(e -> {
            if (soundToggle.isSelected()) {
                soundToggle.setBackground(ACCENT_COLOR);
                soundToggle.setText("ON");
            } else {
                soundToggle.setBackground(new Color(226, 232, 240));
                soundToggle.setText("OFF");
            }
        });
        
        // 3. Save Button Listener
        saveButton.addActionListener(e -> saveSettings());
    }
    
    private void saveSettings() {
        System.out.println("--- Settings Saved! ---");
        System.out.println("Sound On: " + isSoundOn());
        System.out.println("Language: " + getLanguage());
        System.out.println("Volume: " + getVolume() + "%");
        System.out.println("Pet Name: " + getPetName());
        
        JOptionPane.showMessageDialog(this, "Settings have been saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    // --- Component Creation Methods ---
    
    private JPanel createGradientPanel() {
        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                    0, 0, PINKISH_COLOR, getWidth(), getHeight(), BLUEISH_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setLayout(new GridBagLayout());
        return gradientPanel;
    }

    private JLabel createTitleLabel(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Inter", Font.BOLD, size));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JLabel createSubtitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(INTER_PLAIN);
        label.setForeground(new Color(113, 128, 150));
        return label;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(INTER_BOLD);
        label.setForeground(TEXT_COLOR);
        return label;
    }
    
    private JToggleButton createSoundToggle() {
        JToggleButton toggle = new JToggleButton(initialSoundOn ? "ON" : "OFF", initialSoundOn);
        toggle.setPreferredSize(new Dimension(80, 32));
        toggle.setBackground(initialSoundOn ? ACCENT_COLOR : new Color(226, 232, 240));
        toggle.setForeground(initialSoundOn ? Color.WHITE : TEXT_COLOR);
        toggle.setFocusPainted(false);
        toggle.setBorderPainted(false);
        return toggle;
    }

    private JComboBox<String> createLanguageDropdown() {
        // --- FIX IS HERE ---
        JComboBox<String> dropdown = new JComboBox<>(LANGUAGES); 
        // -------------------
        dropdown.setFont(INTER_PLAIN);
        dropdown.setPreferredSize(new Dimension(200, 40));
        dropdown.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR.darker(), 1));
        dropdown.setBackground(Color.WHITE);
        return dropdown;
    }
    
    private JPanel createVolumeControl() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        
        volumeSlider = new JSlider(0, 100, initialVolume); 
        volumeSlider.setOpaque(false);
        volumeSlider.setForeground(ACCENT_COLOR); 
        
        volumeValueLabel = new JLabel(initialVolume + "%"); 
        volumeValueLabel.setFont(INTER_BOLD);
        volumeValueLabel.setForeground(PRIMARY_COLOR);

        panel.add(volumeSlider, BorderLayout.CENTER);
        panel.add(volumeValueLabel, BorderLayout.EAST);
        return panel;
    }

    private JTextField createTextInput() {
        JTextField input = new JTextField(initialPetName);
        input.setPreferredSize(new Dimension(200, 40));
        input.setFont(INTER_PLAIN);
        input.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 1));
        return input;
    }
    
    private JButton createSaveButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Button Gradient
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_COLOR, 0, c.getHeight(), PRIMARY_COLOR.darker());
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                
                super.paint(g2, c);
                g2.dispose();
            }
        });

        button.setPreferredSize(new Dimension(200, 50));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Inter", Font.BOLD, 18));
        return button;
    }

    // --- Main method to run and view the standalone UI ---
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Settings UI Preview (Functional)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            frame.setPreferredSize(new Dimension(800, 600)); 
            
            frame.add(new SettingsPanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}