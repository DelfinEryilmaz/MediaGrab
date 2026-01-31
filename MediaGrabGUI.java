import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JProgressBar;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * MediaGrabGUI class is the main GUI class for the application MediaGrab.
 * Author: Delfin Eryılmaz
 * Date:
 */
public class MediaGrabGUI extends JFrame {
    private static final int FRAME_WIDTH = 500;
    private static final int FRAME_HEIGHT = 300;
    private JProgressBar progressBar;
    private JButton settingsButton;

    /**
     * Constructor method to initialize the main app.
     */
    public MediaGrabGUI() {
        this.setSize(WIDTH, HEIGHT);
        initialize();
        this.setTitle("MediaGrab");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    public void initialize() {
        
    }

    /**
     * Creates progress bar and attachs listener to it.
     */
    public void createProgressBar() {
        progressBar = new JProgressBar();

        /**
         * Custom Listener class to be attached to the progress bar.
         */
        class ProgressBarListener implements ChangeListener {

            @Override
            public void stateChanged(ChangeEvent e) {
                progressBar.setValue(10);
            }
        }

        // Create listener and attach it
        ChangeListener l = new ProgressBarListener();
        progressBar.addChangeListener(l);
    }

    public void createSettingsButton() {
        class buttonListener implements ActionListener {

            @Override
            public void actionPerformed(ActionEvent e) {
                
            }   
        }
    }

    private void savePreferences() {

    }
}
