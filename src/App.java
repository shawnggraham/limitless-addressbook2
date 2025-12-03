import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExistingContacts view = new ExistingContacts();
            JPanel root = view.getPanel();

            JFrame frame = new JFrame("Limitless Address Book");
            frame.setContentPane(root);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
