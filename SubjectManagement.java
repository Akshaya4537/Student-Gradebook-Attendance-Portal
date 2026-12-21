import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SubjectManagement extends JFrame {

    private JTextField idField, subjectField;

    public SubjectManagement() {
        setTitle("Subject Management");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        idField = new JTextField();
        subjectField = new JTextField();

        panel.add(new JLabel("Subject ID (Update/Delete):"));
        panel.add(idField);

        panel.add(new JLabel("Subject Name:"));
        panel.add(subjectField);

        JButton addButton = new JButton("Add Subject");
        JButton viewButton = new JButton("View Subjects");
        JButton updateButton = new JButton("Update Subject");
        JButton deleteButton = new JButton("Delete Subject");

        panel.add(addButton);
        panel.add(viewButton);
        panel.add(updateButton);
        panel.add(deleteButton);

        add(panel);

        addButton.addActionListener(e -> addSubject());
        viewButton.addActionListener(e -> viewSubjects());
        updateButton.addActionListener(e -> updateSubject());
        deleteButton.addActionListener(e -> deleteSubject());
    }

    private void addSubject() {
        String name = subjectField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter subject name.");
            return;
        }

        String sql = "INSERT INTO subjects (subject_name) VALUES (?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Subject added successfully!");

            subjectField.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void viewSubjects() {
        StringBuilder data = new StringBuilder();

        String sql = "SELECT * FROM subjects";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.append("ID: ")
                    .append(rs.getInt("subject_id"))
                    .append(" | Name: ")
                    .append(rs.getString("subject_name"))
                    .append("\n");
            }

            JTextArea area = new JTextArea(
                    data.length() == 0 ? "No subjects found." : data.toString());

            area.setEditable(false);

            JOptionPane.showMessageDialog(this,
                    new JScrollPane(area), "Subject List",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateSubject() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = subjectField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter subject name.");
                return;
            }

            String sql =
                    "UPDATE subjects SET subject_name=? WHERE subject_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setInt(2, id);

                int result = ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        result > 0 ? "Subject updated successfully."
                                   : "Subject ID not found.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteSubject() {
        try {
            int id = Integer.parseInt(idField.getText().trim());

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this subject and its related marks?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                try {
                    try (PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM marks WHERE subject_id=?")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM subjects WHERE subject_id=?")) {
                        ps.setInt(1, id);

                        int result = ps.executeUpdate();
                        con.commit();

                        JOptionPane.showMessageDialog(this,
                                result > 0 ? "Subject deleted successfully."
                                           : "Subject ID not found.");
                    }

                } catch (Exception ex) {
                    con.rollback();
                    throw ex;
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}