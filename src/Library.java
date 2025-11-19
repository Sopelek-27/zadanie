import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Library extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/biblioteka";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private JTextField titleField, authorField, yearField;
    private JTable table;
    private DefaultTableModel model;

    public Library() {
        setTitle("Library Manager");
        setSize(750, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildForm();
        buildTable();
        loadBooks();
    }

    private void buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();

        g.gridx = 0; g.gridy = 0;
        panel.add(new JLabel("Title:"), g);
        g.gridx = 1;
        titleField = new JTextField(18);
        panel.add(titleField, g);

        g.gridx = 0; g.gridy = 1;
        panel.add(new JLabel("Author:"), g);
        g.gridx = 1;
        authorField = new JTextField(18);
        panel.add(authorField, g);

        g.gridx = 0; g.gridy = 2;
        panel.add(new JLabel("Year:"), g);
        g.gridx = 1;
        yearField = new JTextField(18);
        panel.add(yearField, g);

        JPanel buttons = new JPanel();
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        add.addActionListener(e -> addBook());
        update.addActionListener(e -> updateBook());
        delete.addActionListener(e -> deleteBook());

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        panel.add(buttons, g);

        add(panel, BorderLayout.NORTH);
    }

    private void buildTable() {
        String[] cols = {"ID", "Title", "Author", "Year"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> fillFields());

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void loadBooks() {
        model.setRowCount(0);
        String sql = "SELECT id, tytul, autor, rok_wydania FROM ksiazki ORDER BY id";

        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                model.addRow(new Object[]{
                        r.getInt("id"),
                        r.getString("tytul"),
                        r.getString("autor"),
                        r.getInt("rok_wydania") == 0 ? "" : r.getInt("rok_wydania")
                });
            }

        } catch (SQLException ex) {
            showError("Loading failed: " + ex.getMessage());
        }
    }

    private void addBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String year = yearField.getText().trim();

        if (title.isEmpty() || author.isEmpty()) {
            showWarning("Title and Author are required.");
            return;
        }

        String sql = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";

        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, title);
            p.setString(2, author);
            if (year.isEmpty()) p.setNull(3, Types.INTEGER);
            else p.setInt(3, Integer.parseInt(year));

            p.executeUpdate();
            loadBooks();
            clear();

        } catch (Exception ex) {
            showError("Add failed: " + ex.getMessage());
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Select a book to delete.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        if (JOptionPane.showConfirmDialog(this,
                "Delete book with ID = " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;

        String sql = "DELETE FROM ksiazki WHERE id = ?";

        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, id);
            p.executeUpdate();

            loadBooks();
            clear();

        } catch (SQLException ex) {
            showError("Delete failed: " + ex.getMessage());
        }
    }

    private void updateBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Select a book to update.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String year = yearField.getText().trim();

        if (title.isEmpty() || author.isEmpty()) {
            showWarning("Title and Author are required.");
            return;
        }

        String sql = "UPDATE ksiazki SET tytul=?, autor=?, rok_wydania=? WHERE id=?";

        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, title);
            p.setString(2, author);
            if (year.isEmpty()) p.setNull(3, Types.INTEGER);
            else p.setInt(3, Integer.parseInt(year));
            p.setInt(4, id);

            p.executeUpdate();
            loadBooks();

        } catch (SQLException ex) {
            showError("Update failed: " + ex.getMessage());
        }
    }

    private void fillFields() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            titleField.setText(model.getValueAt(row, 1).toString());
            authorField.setText(model.getValueAt(row, 2).toString());
            yearField.setText(model.getValueAt(row, 3).toString());
        }
    }

    private void clear() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Library().setVisible(true));
    }
}
