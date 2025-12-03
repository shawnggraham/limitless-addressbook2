import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExistingContacts {
    // Bound from ExistingContacts.form
    private JPanel mainPanel;
    private JList<Contact> contactsList;
    private JButton newContactButton;
    private JButton deleteContactButton;

    // GUI designer init (generated from .form at build time)
    {
        $$$setupUI$$$();
    }

    private static final String DB_URL = "jdbc:sqlite:identifier.sqlite";

    public ExistingContacts() {
        wireEvents();
        loadContacts();
    }

    private void wireEvents() {
        newContactButton.addActionListener(e -> openNewContactPage());
        deleteContactButton.addActionListener(e -> deleteSelectedContact());

        contactsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Contact selected = contactsList.getSelectedValue();
                    if (selected != null) {
                        onContactSelected(selected);
                    }
                }
            }
        });
    }

    private void onContactSelected(Contact contact) {
        JFrame frame = new JFrame("Details: " +
                contact.getLastName() + ", " + contact.getFirstName());
        frame.setContentPane(new ContactDetails(this, contact).getPanel());
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void openNewContactPage() {
        JFrame frame = new JFrame("New Contact");
        frame.setContentPane(new NewContact(this).getPanel());
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void deleteSelectedContact() {
        Contact selected = contactsList.getSelectedValue();
        if (selected == null || selected.getId() < 0) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Select a real contact to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                mainPanel,
                "Delete contact:\n" +
                        selected.getLastName() + ", " + selected.getFirstName() +
                        "\n\nThis will also delete all phone numbers and addresses\n" +
                        "for this contact. This cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int contactId = selected.getId();

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM phone_numbers WHERE contact_id = ?")) {
                    ps.setInt(1, contactId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM addresses WHERE contact_id = ?")) {
                    ps.setInt(1, contactId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM contacts WHERE contact_id = ?")) {
                    ps.setInt(1, contactId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error deleting contact:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        refreshList();
    }

    private void loadContacts() {
        List<Contact> contacts = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL)) {

            // Ensure tables exist
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE TABLE IF NOT EXISTS contacts (" +
                        "contact_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "firstname TEXT, lastname TEXT)");
                stmt.execute("CREATE TABLE IF NOT EXISTS phone_numbers (" +
                        "phone_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "contact_id INTEGER NOT NULL, " +
                        "label TEXT, number TEXT, " +
                        "FOREIGN KEY (contact_id) REFERENCES contacts(contact_id))");
                stmt.execute("CREATE TABLE IF NOT EXISTS addresses (" +
                        "address_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "contact_id INTEGER NOT NULL, " +
                        "label TEXT, line1 TEXT, line2 TEXT, city TEXT, state TEXT, zip TEXT, " +
                        "FOREIGN KEY (contact_id) REFERENCES contacts(contact_id))");
            }

            String sql = "SELECT contact_id, firstname, lastname FROM contacts ORDER BY lastname, firstname";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    int id = rs.getInt("contact_id");
                    String firstName = rs.getString("firstname");
                    String lastName = rs.getString("lastname");
                    contacts.add(new Contact(id, firstName, lastName));
                }
            }
        } catch (SQLException e) {
            contacts.add(new Contact(-1, "Database error:", e.getMessage()));
        }

        DefaultListModel<Contact> model = new DefaultListModel<>();
        if (contacts.isEmpty()) {
            model.addElement(new Contact(-1, "No contacts", " "));
        } else {
            for (Contact c : contacts) {
                model.addElement(c);
            }
        }

        contactsList.setModel(model);
    }

    public void refreshList() {
        loadContacts();
    }

    public JPanel getPanel() {
        return mainPanel;
    }

    // ----- Designer hooks (stubs) -----
    @SuppressWarnings("ALL")
    private void $$$setupUI$$$() { }

    @SuppressWarnings("ALL")
    public JComponent $$$getRootComponent$$$() {
        return mainPanel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Limitless Address Book");
            frame.setContentPane(new ExistingContacts().getPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
