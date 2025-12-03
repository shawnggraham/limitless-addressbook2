import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContactDetails {
    // Bound from ContactDetails.form
    private JPanel mainPanel;
    private JLabel titleLabel;
    private JTabbedPane tabbedPane;

    private JList<PhoneRecord> phoneList;
    private JButton addPhoneButton;
    private JButton editPhoneButton;
    private JButton deletePhoneButton;

    private JList<AddressRecord> addressList;
    private JButton addAddressButton;
    private JButton editAddressButton;
    private JButton deleteAddressButton;

    private JButton closeButton;

    // GUI designer init (generated from .form at build time)
    {
        $$$setupUI$$$();
    }

    private final ExistingContacts parent;
    private final Contact contact;

    private DefaultListModel<PhoneRecord> phoneModel;
    private DefaultListModel<AddressRecord> addressModel;

    private static final String DB_URL = "jdbc:sqlite:identifier.sqlite";

    public ContactDetails(ExistingContacts parent, Contact contact) {
        this.parent = parent;
        this.contact = contact;

        phoneModel = new DefaultListModel<>();
        addressModel = new DefaultListModel<>();
        phoneList.setModel(phoneModel);
        addressList.setModel(addressModel);

        if (titleLabel != null) {
            titleLabel.setText("Details for: " +
                    contact.getLastName() + ", " + contact.getFirstName() +
                    "  (ID: " + contact.getId() + ")");
        }

        wireEvents();
        loadPhones();
        loadAddresses();
    }

    private void wireEvents() {
        addPhoneButton.addActionListener(e -> addPhone());
        editPhoneButton.addActionListener(e -> editPhone());
        deletePhoneButton.addActionListener(e -> deletePhone());

        addAddressButton.addActionListener(e -> addAddress());
        editAddressButton.addActionListener(e -> editAddress());
        deleteAddressButton.addActionListener(e -> deleteAddress());

        closeButton.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(mainPanel);
            if (w != null) w.dispose();
        });
    }

    // ---------- LOADERS ----------

    private void loadPhones() {
        phoneModel.clear();
        List<PhoneRecord> phones = new ArrayList<>();

        String sql = "SELECT phone_id, label, number FROM phone_numbers " +
                "WHERE contact_id = ? ORDER BY phone_id";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contact.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("phone_id");
                    String label = rs.getString("label");
                    String number = rs.getString("number");
                    phones.add(new PhoneRecord(id, contact.getId(), label, number));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error loading phones:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        for (PhoneRecord p : phones) {
            phoneModel.addElement(p);
        }
    }

    private void loadAddresses() {
        addressModel.clear();
        List<AddressRecord> addresses = new ArrayList<>();

        String sql = "SELECT address_id, label, line1, line2, city, state, zip " +
                "FROM addresses WHERE contact_id = ? ORDER BY address_id";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contact.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("address_id");
                    String label = rs.getString("label");
                    String line1 = rs.getString("line1");
                    String line2 = rs.getString("line2");
                    String city = rs.getString("city");
                    String state = rs.getString("state");
                    String zip = rs.getString("zip");
                    addresses.add(new AddressRecord(
                            id, contact.getId(), label, line1, line2, city, state, zip));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error loading addresses:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        for (AddressRecord a : addresses) {
            addressModel.addElement(a);
        }
    }

    // ---------- PHONE CRUD ----------

    private void addPhone() {
        PhoneRecord edited = showPhoneDialog(null);
        if (edited == null) return;

        String sql = "INSERT INTO phone_numbers (contact_id, label, number) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contact.getId());
            ps.setString(2, edited.label);
            ps.setString(3, edited.number);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error adding phone:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        loadPhones();
    }

    private void editPhone() {
        PhoneRecord selected = phoneList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Select a phone to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        PhoneRecord edited = showPhoneDialog(selected);
        if (edited == null) return;

        String sql = "UPDATE phone_numbers SET label = ?, number = ? WHERE phone_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, edited.label);
            ps.setString(2, edited.number);
            ps.setInt(3, selected.phoneId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error updating phone:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        loadPhones();
    }

    private void deletePhone() {
        PhoneRecord selected = phoneList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Select a phone to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                mainPanel,
                "Delete phone: " + selected + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM phone_numbers WHERE phone_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selected.phoneId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error deleting phone:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        loadPhones();
    }

    private PhoneRecord showPhoneDialog(PhoneRecord existing) {
        JTextField labelField = new JTextField();
        JTextField numberField = new JTextField();

        if (existing != null) {
            labelField.setText(existing.label == null ? "" : existing.label);
            numberField.setText(existing.number == null ? "" : existing.number);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Label:"));
        panel.add(labelField);
        panel.add(new JLabel("Number:"));
        panel.add(numberField);

        int result = JOptionPane.showConfirmDialog(
                mainPanel,
                panel,
                existing == null ? "Add Phone" : "Edit Phone",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;

        String label = labelField.getText().trim();
        String number = numberField.getText().trim();

        if (number.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Phone number is required.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return new PhoneRecord(
                existing == null ? -1 : existing.phoneId,
                contact.getId(),
                label.isEmpty() ? null : label,
                number
        );
    }

    // ---------- ADDRESS CRUD ----------

    private void addAddress() {
        AddressRecord edited = showAddressDialog(null);
        if (edited == null) return;

        String sql = "INSERT INTO addresses (contact_id, label, line1, line2, city, state, zip) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contact.getId());
            ps.setString(2, edited.label);
            ps.setString(3, edited.line1);
            ps.setString(4, edited.line2);
            ps.setString(5, edited.city);
            ps.setString(6, edited.state);
            ps.setString(7, edited.zip);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error adding address:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        loadAddresses();
    }

    private void editAddress() {
        AddressRecord selected = addressList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Select an address to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        AddressRecord edited = showAddressDialog(selected);
        if (edited == null) return;

        String sql = "UPDATE addresses SET label = ?, line1 = ?, line2 = ?, " +
                "city = ?, state = ?, zip = ? WHERE address_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, edited.label);
            ps.setString(2, edited.line1);
            ps.setString(3, edited.line2);
            ps.setString(4, edited.city);
            ps.setString(5, edited.state);
            ps.setString(6, edited.zip);
            ps.setInt(7, selected.addressId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error updating address:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        loadAddresses();
    }

    private void deleteAddress() {
        AddressRecord selected = addressList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Select an address to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                mainPanel,
                "Delete address:\n" + selected + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM addresses WHERE address_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selected.addressId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Error deleting address:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        loadAddresses();
    }

    private AddressRecord showAddressDialog(AddressRecord existing) {
        JTextField labelField = new JTextField();
        JTextField line1Field = new JTextField();
        JTextField line2Field = new JTextField();
        JTextField cityField = new JTextField();
        JTextField stateField = new JTextField();
        JTextField zipField = new JTextField();

        if (existing != null) {
            labelField.setText(existing.label == null ? "" : existing.label);
            line1Field.setText(existing.line1 == null ? "" : existing.line1);
            line2Field.setText(existing.line2 == null ? "" : existing.line2);
            cityField.setText(existing.city == null ? "" : existing.city);
            stateField.setText(existing.state == null ? "" : existing.state);
            zipField.setText(existing.zip == null ? "" : existing.zip);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Label:"));
        panel.add(labelField);
        panel.add(new JLabel("Line 1:"));
        panel.add(line1Field);
        panel.add(new JLabel("Line 2:"));
        panel.add(line2Field);
        panel.add(new JLabel("City:"));
        panel.add(cityField);
        panel.add(new JLabel("State:"));
        panel.add(stateField);
        panel.add(new JLabel("ZIP:"));
        panel.add(zipField);

        int result = JOptionPane.showConfirmDialog(
                mainPanel,
                panel,
                existing == null ? "Add Address" : "Edit Address",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;

        String line1 = line1Field.getText().trim();
        String city = cityField.getText().trim();
        String state = stateField.getText().trim();
        String zip = zipField.getText().trim();

        if (line1.isEmpty() && city.isEmpty() && state.isEmpty() && zip.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Enter at least some address info.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String label = labelField.getText().trim();
        String line2 = line2Field.getText().trim();

        return new AddressRecord(
                existing == null ? -1 : existing.addressId,
                contact.getId(),
                label.isEmpty() ? null : label,
                line1.isEmpty() ? null : line1,
                line2.isEmpty() ? null : line2,
                city.isEmpty() ? null : city,
                state.isEmpty() ? null : state,
                zip.isEmpty() ? null : zip
        );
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

    // ----- Inner record types -----

    private static class PhoneRecord {
        final int phoneId;
        final int contactId;
        final String label;
        final String number;

        PhoneRecord(int phoneId, int contactId, String label, String number) {
            this.phoneId = phoneId;
            this.contactId = contactId;
            this.label = label;
            this.number = number;
        }

        @Override
        public String toString() {
            if (label == null || label.isBlank()) {
                return number == null ? "(no number)" : number;
            }
            return label + ": " + (number == null ? "(no number)" : number);
        }
    }

    private static class AddressRecord {
        final int addressId;
        final int contactId;
        final String label;
        final String line1;
        final String line2;
        final String city;
        final String state;
        final String zip;

        AddressRecord(int addressId, int contactId, String label,
                      String line1, String line2, String city, String state, String zip) {
            this.addressId = addressId;
            this.contactId = contactId;
            this.label = label;
            this.line1 = line1;
            this.line2 = line2;
            this.city = city;
            this.state = state;
            this.zip = zip;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (label != null && !label.isBlank()) {
                sb.append("[").append(label).append("] ");
            }
            if (line1 != null && !line1.isBlank()) sb.append(line1).append(", ");
            if (line2 != null && !line2.isBlank()) sb.append(line2).append(", ");
            if (city != null && !city.isBlank()) sb.append(city).append(", ");
            if (state != null && !state.isBlank()) sb.append(state).append(" ");
            if (zip != null && !zip.isBlank()) sb.append(zip);
            String s = sb.toString().trim();
            return s.isEmpty() ? "(empty address)" : s;
        }
    }
}
