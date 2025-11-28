import javax.swing.*;
import java.awt.*;

public class MoyMoySprite extends JLabel {
    public enum State { NEUTRAL, HAPPY, SAD, HIDED }

    private final ImageIcon neutral;
    private final ImageIcon happy;
    private final ImageIcon sad;
    private ImageIcon scaledNeutral;
    private ImageIcon scaledHappy;
    private ImageIcon scaledSad;
    private State state = State.NEUTRAL;

    public MoyMoySprite(String neutralPath, String happyPath, String sadPath) {
        neutral = new ImageIcon(neutralPath);
        happy = new ImageIcon(happyPath);
        sad = new ImageIcon(sadPath);
        setHorizontalAlignment(SwingConstants.CENTER);
        setVerticalAlignment(SwingConstants.CENTER);
        setOpaque(false);
        scaledNeutral = neutral;
        scaledHappy = happy != null ? happy : neutral;
        scaledSad = sad != null ? sad : neutral;
        setState(State.NEUTRAL);
    }

    public void setState(State s) {
        this.state = s;
        switch (s) {
            case NEUTRAL:
                setIcon(scaledNeutral != null ? scaledNeutral : neutral);
                setVisible(true);
                break;
            case HAPPY:
                setIcon(scaledHappy != null ? scaledHappy : (happy != null ? happy : neutral));
                setVisible(true);
                break;
            case SAD:
                setIcon(scaledSad != null ? scaledSad : (sad != null ? sad : neutral));
                setVisible(true);
                break;
            case HIDED:
                setIcon(null);
                setVisible(false);
                break;
        }
        revalidate();
        repaint();
    }

    public State getState() { return state; }

    public void scaleTo(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (neutral != null && neutral.getImage() != null) {
            Image nImg = neutral.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            scaledNeutral = new ImageIcon(nImg);
        }
        if (happy != null && happy.getImage() != null) {
            Image hImg = happy.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            scaledHappy = new ImageIcon(hImg);
        } else {
            scaledHappy = scaledNeutral;
        }
        if (sad != null && sad.getImage() != null) {
            Image sImg = sad.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            scaledSad = new ImageIcon(sImg);
        } else {
            scaledSad = scaledNeutral;
        }

        if (state == State.NEUTRAL) setIcon(scaledNeutral);
        else if (state == State.HAPPY) setIcon(scaledHappy);
        else if (state == State.SAD) setIcon(scaledSad);

        revalidate();
        repaint();
    }
}