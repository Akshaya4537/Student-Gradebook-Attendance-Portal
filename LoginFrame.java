import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;
    JComboBox<String> roleBox;

    public LoginFrame() {
        setTitle("Student Gradebook Portal");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        panel.add(new JLabel("Login As:"));
        roleBox = new JComboBox<>(new String[]{"ADMIN", "STUDENT"});
        panel.add(roleBox);

        JButton loginButton = new JButton("Login");
        panel.add(loginButton);

        JButton clearButton = new JButton("Clear");
        panel.add(clearButton);

        add(panel);

        loginButton.addActionListener(e -> login());
        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = roleBox.getSelectedItem().toString();

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username=? AND password=? AND role=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful!");

                if (role.equals("ADMIN")) {
                    new AdminDashboard().setVisible(true);
                } else {
                    new StudentDashboard(rs.getInt("student_id")).setVisible(true);
                }

                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Login Details!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}