import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * MediaGrabGUI class is the main GUI class for the application MediaGrab.
 * Author: Delfin Eryılmaz
 * Date:
 */
public class MediaGrabGUI extends JFrame {
    public static void main(String[] args) {
        JFrame frame = new MediaGrabGUI();
    }

    private static final int FRAME_WIDTH = 500;
    private static final int FRAME_HEIGHT = 300;
    private JPanel innerPanel;
    private JTextField urlField;
    private JProgressBar progressBar;
    private FileChooserFrame fileChooserFrame;
    private JFileChooser fileChooser;
    private JButton settingsButton;

    /**
     * Constructor method to initialize the main app.
     */
    public MediaGrabGUI() {
        this.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        initialize();
   
        this.setTitle("MediaGrab");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    public void initialize() {
        innerPanel = new JPanel();
        urlField = new JTextField("Enter the URL");
        innerPanel.add(urlField);
        fileChooserFrame = new FileChooserFrame();
        createProgressBar();
        createSettingsButton();

        this.add(innerPanel);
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

        innerPanel.add(progressBar);
    }

    public void createSettingsButton() {
        settingsButton = new JButton("S");

        class ButtonListener implements ActionListener {

            @Override
            public void actionPerformed(ActionEvent e) {
                fileChooserFrame.setVisible(true);
            }   
        }
        ActionListener l = new ButtonListener();
        settingsButton.addActionListener(l);

        innerPanel.add(settingsButton);
    }

    public class FileChooserFrame extends JFrame {
        public FileChooserFrame() {
            this.setSize(FRAME_WIDTH, FRAME_HEIGHT);
            this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            this.add(BorderLayout.CENTER, new JFileChooser());
        } 
    }

    private void savePreferences() {

    }
}
