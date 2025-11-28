import javax.swing.*;
import java.awt.*;

public class TestBackground {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                BackgroundPanel bg = new BackgroundPanel();
                bg.loadFromFile("C:\\CodingProjects\\MinigameApp\\assets\\bg.png");
                JLabel label = new JLabel("Background test", SwingConstants.CENTER);
                label.setForeground(Color.WHITE);
                label.setFont(label.getFont().deriveFont(Font.BOLD, 28f));
                bg.add(label, BorderLayout.CENTER);

                JFrame f = new JFrame("BackgroundPanel Test");
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                f.setContentPane(bg);
                f.setSize(900,600);
                f.setLocationRelativeTo(null);
                f.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error loading image: " + ex.getMessage());
            }
        });
    }
}