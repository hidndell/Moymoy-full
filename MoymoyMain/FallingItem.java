import java.awt.Image;

/**
 * FallingItem.java - Class to represent a single falling item.
 */
public class FallingItem {
    public int x;
    public int y;
    // Changed to public to allow direct access from Game
    public final ItemType type; 
    public final Image image;
    
    // Constant for drawing size, must be defined or passed in 
    // (Here, we assume the Game class will handle the drawing size)

    public FallingItem(int x, ItemType type, Image image) {
        this.x = x;
        this.y = 0;
        this.type = type;
        this.image = image;
    }
}