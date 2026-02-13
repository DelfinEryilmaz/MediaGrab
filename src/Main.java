/**
 * Main class to start the desktop application MediaGrab.
 */
public class Main {
    public static void main(String[] args) {
        try {
        // Sets up the Flatlf for the UI
        com.formdev.flatlaf.FlatDarkLaf.setup(); 
        System.out.println("FlatLaf initialized successfully!");
    } catch (Exception e) {
        System.err.println("FlatLaf failed to load: " + e.getMessage());
        e.printStackTrace();
    }

    // 2. Launch the UI
    javax.swing.SwingUtilities.invokeLater(() -> {
        try {
            MediaGrabGUI gui = new MediaGrabGUI();
            gui.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    });
    }
}
