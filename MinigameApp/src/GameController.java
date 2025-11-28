import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * GameController coordinates a single round of the cup game:
 * - startRound places the prize under a random cup and moves to PEEK
 * - peek allows a brief reveal (caller may animate or show the prize)
 * - shuffle performs N visual swaps between cups
 * - pick accepts the player's cup choice and leads to reveal()
 */
public class GameController {
    public enum Phase { READY, PEEK, SHUFFLING, AWAIT_PICK, REVEAL, RESET }

    public interface GameListener {
        void onPhaseChanged(Phase phase);
        void onShuffleStep(int step, int total);
        void onRoundResult(boolean correct, String pickedId, String prizeId);
    }

    private final CupComponent[] cups;          // references to visual cup components
    private final Map<String, Integer> idToIndex = new HashMap<>(); // logical index map
    private final Random rnd = new Random();
    private final GameListener listener;

    private Phase phase = Phase.READY;
    private int prizeIndex = -1;                // which logical index currently hides the prize
    private javax.swing.Timer shuffleTimer = null;
    private List<int[]> plannedSwaps = new ArrayList<>(); // list of swap pairs (i,j)
    private int shuffleStep = 0;
    private final int swapAnimationMs = 320;    // must match/fit CupComponent.slideTo duration
    private final int betweenSwapGapMs = 80;    // small gap between swaps

    public GameController(CupComponent[] cups, GameListener listener) {
        if (cups == null || cups.length < 2)
            throw new IllegalArgumentException("Require at least two cups");
        this.cups = cups;
        for (int i = 0; i < cups.length; i++) idToIndex.put(cups[i].getId(), i);
        this.listener = listener;
        setPhase(Phase.READY);
    }

    // PUBLIC API

    public Phase getPhase() { return phase; }

    // Start a new round: choose prize index randomly and move to PEEK.
    public void startRound() {
        if (phase == Phase.SHUFFLING) return;
        resetState();
        prizeIndex = rnd.nextInt(cups.length);
        setPhase(Phase.PEEK);
    }

    // Called when the player (or UI) requests a peek. Leave it to caller to show image.
    public void peek() {
        if (phase != Phase.PEEK) return;
        setPhase(Phase.SHUFFLING); // transition; typically a shuffle follows
    }

    // Shuffle visual count times (non-blocking). Each shuffle will swap two random distinct indices.
    // When shuffle completes the controller enters AWAIT_PICK.
    public void shuffle(int count) {
        if (phase != Phase.SHUFFLING) return;
        if (count <= 0) {
            setPhase(Phase.AWAIT_PICK);
            return;
        }
        planSwaps(count);
        shuffleStep = 0;
        runPlannedSwaps();
    }

    // Player picks a cup by id (the CupComponent id field). Only accepted in AWAIT_PICK.
    public void pick(String cupId) {
        if (phase != Phase.AWAIT_PICK) return;
        Integer pickedIndex = idToIndex.get(cupId);
        if (pickedIndex == null) return;
        setPhase(Phase.REVEAL);
        boolean correct = pickedIndex == prizeIndex;
        // notify listener immediately (UI can animate reveal)
        if (listener != null) listener.onRoundResult(correct, cups[pickedIndex].getId(), cups[prizeIndex].getId());
    }

    // Reveal explicitly (caller may choose when to call). Moves to RESET after.
    public void reveal() {
        if (phase != Phase.REVEAL) return;
        setPhase(Phase.RESET);
    }

    // Reset positions state only; does not change visual bounds. Caller may want to reposition cups.
    public void reset() {
        resetState();
        setPhase(Phase.READY);
    }

    // INTERNAL HELPERS

    private void resetState() {
        stopShuffleTimer();
        plannedSwaps.clear();
        shuffleStep = 0;
        prizeIndex = -1;
    }

    private void setPhase(Phase p) {
        this.phase = p;
        if (listener != null) SwingUtilities.invokeLater(() -> listener.onPhaseChanged(p));
    }

    // Plan N random swaps as pairs of indices; track prize index through swaps applied to logical positions.
    private void planSwaps(int count) {
        plannedSwaps.clear();
        int n = cups.length;
        // create swaps that are random pairs; allow repeat indices across steps
        for (int s = 0; s < count; s++) {
            int a = rnd.nextInt(n);
            int b = rnd.nextInt(n - 1);
            if (b >= a) b++; // ensure b != a
            plannedSwaps.add(new int[]{a, b});
        }
    }

    // Run planned swaps sequentially using a Swing Timer. Each tick performs one swap animation.
    private void runPlannedSwaps() {
        if (plannedSwaps.isEmpty()) {
            setPhase(Phase.AWAIT_PICK);
            return;
        }
        // compute total delay per step = swap animation + small gap
        final int stepDelay = swapAnimationMs + betweenSwapGapMs;
        shuffleTimer = new javax.swing.Timer(stepDelay, null);
        shuffleTimer.addActionListener(e -> {
            if (shuffleStep >= plannedSwaps.size()) {
                stopShuffleTimer();
                setPhase(Phase.AWAIT_PICK);
                return;
            }
            int[] pair = plannedSwaps.get(shuffleStep);
            performSwap(pair[0], pair[1], shuffleStep + 1, plannedSwaps.size());
            shuffleStep++;
        });
        // fire first step immediately
        shuffleTimer.setInitialDelay(0);
        shuffleTimer.start();
    }

    private void stopShuffleTimer() {
        if (shuffleTimer != null) {
            shuffleTimer.stop();
            shuffleTimer = null;
        }
    }

    // Perform a visual swap between logical indices i and j:
    // - animate cups moving to each other's current location with slideTo
    // - swap logical positions in the idToIndex mapping and cups array order after animation start
    private void performSwap(int i, int j, int stepNumber, int totalSteps) {
        // defensive bounds
        if (i < 0 || j < 0 || i >= cups.length || j >= cups.length || i == j) {
            if (listener != null) SwingUtilities.invokeLater(() -> listener.onShuffleStep(stepNumber, totalSteps));
            return;
        }

        // notify listener about shuffle step
        if (listener != null) SwingUtilities.invokeLater(() -> listener.onShuffleStep(stepNumber, totalSteps));

        // capture current target locations
        Point locI = new Point(cups[i].getX(), cups[i].getY());
        Point locJ = new Point(cups[j].getX(), cups[j].getY());

        // animate both cups to each other's position (vertical)
        cups[i].slideTo(locJ.y);
        cups[j].slideTo(locI.y);
        // animate horizontal movement with a helper timer
        animateHorizontalSwap(cups[i], cups[j], locI.x, locJ.x);

        // swap cups references in array and update idToIndex mapping immediately
        CupComponent temp = cups[i];
        cups[i] = cups[j];
        cups[j] = temp;
        // update mapping
        for (int k = 0; k < cups.length; k++) idToIndex.put(cups[k].getId(), k);

        // keep prizeIndex updated since logical indices swapped
        if (prizeIndex == i) prizeIndex = j;
        else if (prizeIndex == j) prizeIndex = i;
    }

    // A very lightweight horizontal interpolation to move components' X coordinate over swapAnimationMs.
    // Uses a small Swing Timer to step X; vertical animation is handled by slideTo inside CupComponent.
    private void animateHorizontalSwap(CupComponent a, CupComponent b, int startXa, int startXb) {
        final int duration = swapAnimationMs;
        final int fps = 60;
        final int steps = Math.max(1, duration * fps / 1000);
        final int[] step = {0};
        final int dxA = startXb - startXa;
        final int dxB = startXa - startXb;

        javax.swing.Timer t = new javax.swing.Timer(1000 / fps, null);
        t.addActionListener(e -> {
            step[0]++;
            double tNorm = (double) step[0] / steps;
            double ease = 1 - Math.pow(1 - tNorm, 3); // ease out
            int newXa = startXa + (int) Math.round(dxA * ease);
            int newXb = startXb + (int) Math.round(dxB * ease);
            a.setLocation(newXa, a.getY());
            b.setLocation(newXb, b.getY());
            if (step[0] >= steps) {
                t.stop();
                a.setLocation(startXb, a.getY());
                b.setLocation(startXa, b.getY());
            }
        });
        t.setInitialDelay(0);
        t.start();
    }
}