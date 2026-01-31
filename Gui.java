import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

public class Gui {
    private static final int FRAME_WIDTH = 500;
    private static final int FRAME_HEIGHT = 300;
    private static JProgressBar progressBar;

    public static void main(String[] args) {
        JFrame frame = new JFrame();

        frame.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createComponents(frame);
        frame.setVisible(true);
    }
    
    public static void createComponents(JFrame frame) {
        JPanel panel = createPanel();
        frame.add(panel);
    }

    public static JPanel createPanel() {
        JPanel panel = new JPanel();

        JPanel urlPanel = new JPanel();
        urlPanel.setLayout(
            new BoxLayout(urlPanel, 0)
        );

        JTextField textField = new JTextField();
        JLabel label = new JLabel("Enter the Url");
        progressBar = new JProgressBar();
        progressBar.setValue(20);
        
        urlPanel.add(label);
        urlPanel.add(textField);
        panel.add(urlPanel);
        panel.add(progressBar);

        return panel;
    }
}
