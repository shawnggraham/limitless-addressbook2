import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class NewContact {
    // Bound from the .form bindings
    private JPanel mainPanel;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JButton saveButton;
    private JButton cancelButton;

    // IntelliJ GUI Designer calls this init at runtime (generated from the .form).
    {
        $$$setupUI$$$();
    }

    private final ExistingContacts parent;
    private static final String DB_URL = "jdbc:sqlite:identifier.sqlite";

    public NewContact(ExistingContacts parent) {
        this.parent = parent;
        wireEvents();
    }

    private void wireEvents() {
        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> closeWindow());
    }

    private void onSave() {
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();

        if (first.isEmpty() && last.isEmpty()) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Please enter at least a first or last name.",
                    "Missing Data",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT INTO contacts (firstname, lastname) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, first);
                ps.setString(2, last);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error saving contact:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (parent != null) {
            parent.refreshList();
        }

        closeWindow();
    }

    private void closeWindow() {
        Window w = SwingUtilities.getWindowAncestor(mainPanel);
        if (w != null) {
            w.dispose();
        }
    }

    public JPanel getPanel() {
        return mainPanel;
    }

    // ----- Stubs for designer instrumentation -----
    // IntelliJ will replace $$$setupUI$$$ at build-time based on NewContact.form.
    @SuppressWarnings("ALL")
    private void $$$setupUI$$$() { }

    @SuppressWarnings("ALL")
    public JComponent $$$getRootComponent$$$() {
        return mainPanel;
    }
}
