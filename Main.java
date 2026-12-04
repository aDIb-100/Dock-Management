import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.Font;
import java.util.Enumeration;

// Entry point of the Ferry Management System.
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setDefaultFont(new FontUIResource("SansSerif", Font.PLAIN, 14));
            new FerryApp().setVisible(true);
        });
    }

    // Gives every Swing component the same, slightly larger font
    private static void setDefaultFont(FontUIResource font) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, font);
            }
        }
    }
}
