import java.awt.*;
import java.io.File;
import javax.swing.*;

/**
 * MediaGrabGui class is the main class of the UI part of the application.
 * It transfer the user inputs to the DownloadManager class to handle the process.
 * Author: Delfin Eryılmaz 
 * Date:
 */
public class MediaGrabGUI extends JFrame {
    private static final int HEIGHT = 600, WIDTH = 800;
    private DownloadManager downloadManager;
    private File outputFolder;

    private JTextField urlField;
    private JPanel downloadPanel;
    private JTextArea logArea;
    private JButton settingsButton;
    private JButton mp3Btn;
    private JButton mp4Btn;

    public MediaGrabGUI() {
        try {
            // Get the last selected destination folder
            this.downloadManager = new DownloadManager();

        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this, "Setup Error: " + e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Setup Error: " + e.getMessage());
        }

        setTitle("MediaGrab");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        initialize();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void initialize() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8); 

        // 1. Settings Button (Top Right Corner)
        settingsButton = new JButton("⚙"); 
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.NONE;
        add(settingsButton, gbc);

        // 2. URL Field (Center-Left)
        urlField = new JTextField("Enter the URL");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        add(urlField, gbc);

        // 3. Button Panel (MP3 / MP4)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        mp3Btn = new JButton("Download MP3");
        mp4Btn = new JButton("Download MP4");
        buttonPanel.add(mp3Btn);
        buttonPanel.add(mp4Btn);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2; // Span across both columns
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(buttonPanel, gbc);

        downloadPanel = new JPanel();
        downloadPanel.setLayout(new BoxLayout(downloadPanel, BoxLayout.Y_AXIS)); // Stack tasks vertically
        JScrollPane taskScroll = new JScrollPane(downloadPanel);
        taskScroll.setPreferredSize(new Dimension(WIDTH, 200));

        gbc.gridy = 2;
        gbc.weighty = 0.5; // Give it some space
        gbc.fill = GridBagConstraints.BOTH;
        add(taskScroll, gbc);

        // 5. Log Area (Expansion Zone)
        logArea = new JTextArea(10, 30);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);
        
        gbc.gridy = 3;
        gbc.weighty = 1.0; // Grows as window resizes
        gbc.fill = GridBagConstraints.BOTH;
        add(scrollPane, gbc);

        // Attach ActionListeners
        settingsButton.addActionListener(e -> openFolderDialog());
        mp3Btn.addActionListener(e -> startDownload(DownloadManager.Type.MP3));
        mp4Btn.addActionListener(e -> startDownload(DownloadManager.Type.MP4));
    }

    private JPanel createProgressBarAndAppend() {
        String url = urlField.getText().trim();
        if (url.isEmpty() || url.equals("Enter the URL")) return null;

        // Create the "Task Card"
        JPanel taskContainer = new JPanel(new BorderLayout(5, 2));
        taskContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        taskContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Connecting...");
        // Tagging for easy accessing in the Download Manager
        titleLabel.setName("titleLabel"); 

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        // Tagging to access
        bar.setName("progressBar"); 

        taskContainer.add(titleLabel, BorderLayout.NORTH);
        taskContainer.add(bar, BorderLayout.CENTER);

        downloadPanel.add(taskContainer);
        downloadPanel.revalidate();
        return taskContainer;
    }

    private void openFolderDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Download Directory");
        
        // CRITICAL: Set to select folders only
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        // Pre-select current folder if it exists
        if (outputFolder != null) {
            chooser.setCurrentDirectory(outputFolder);
        }

        // Show the dialog modally (blocks input to the main window until closed)
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            outputFolder = chooser.getSelectedFile();
            savePreferences(outputFolder.getAbsolutePath());
            logArea.append("System: Output folder changed to: " + outputFolder.getAbsolutePath() + "\n");
        }
    }

    /**
     * Starts the download process and creates the progress bars.
     * @param type download process' type.
     */
    private void startDownload(DownloadManager.Type type) {
        String url = urlField.getText().trim();
        JPanel taskContainer = null;
        if ((taskContainer = createProgressBarAndAppend()) != null) {
            downloadManager.submitTask(url, type, logArea, taskContainer, downloadPanel);
        } else {
            JOptionPane.showMessageDialog(this, "Please enter a valid URL.");
        }
    }

    /**
     * Saves the preferences for the output folder for the app.
     * After the folder is selected, it is executed.
     * @param pathOfOutputDestination
     */
    private void savePreferences(String pathOfOutputDestination) {
        try {
            downloadManager.savePreferences(pathOfOutputDestination);
        } catch(Exception e) {
            System.err.println(e.getMessage());
        }
    }
}