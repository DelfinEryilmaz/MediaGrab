import java.awt.BorderLayout;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class Gui {
    private static final int FRAME_WIDTH = 300;
    private static final int FRAME_HEIGHT = 300;
    public static void main(String[] args) {
        JFrame frame = new JFrame();

        createComponents(frame);
        frame.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
    
    public static void createComponents(JFrame frame) {
        JPanel panel = panel();
        frame.add(panel);
    }

    public static JPanel panel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        JTextField textField = new JTextField();
        JLabel label = new JLabel("Enter the Url");
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(textField, BorderLayout.CENTER);
        return panel;
    }
}
