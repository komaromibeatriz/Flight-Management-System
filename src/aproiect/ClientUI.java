package aproiect;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ClientUI extends JFrame {
    private JPanel mainPanel;

    public ClientUI(String email, String flightNumber) {
        // Configureaza fereastra curenta
        setTitle("Client Dashboard");
        setSize(716, 452);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Creeaza panoul principal
        mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(1, 78, 118));
        getContentPane().add(mainPanel);

        // Adauga componentele formularului
        createFormComponents(email, flightNumber);

        setVisible(true);
    }

    private void createFormComponents(String email, String flightNumber) {
        JLabel lblTitle = new JLabel("Client Information");
        lblTitle.setFont(new Font("Cascadia Code", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(207, 10, 300, 30);
        mainPanel.add(lblTitle);

        // Prima coloana
        JLabel lblName = new JLabel("Name:");
        lblName.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        lblName.setForeground(Color.WHITE);
        lblName.setBounds(50, 91, 100, 30);
        mainPanel.add(lblName);

        JTextField txtName = new JTextField();
        txtName.setBounds(150, 91, 150, 30);
        mainPanel.add(txtName);

        JLabel lblAge = new JLabel("Age:");
        lblAge.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        lblAge.setForeground(Color.WHITE);
        lblAge.setBounds(50, 141, 100, 30);
        mainPanel.add(lblAge);

        JTextField txtAge = new JTextField();
        txtAge.setBounds(150, 141, 150, 30);
        mainPanel.add(txtAge);

        // A doua coloana
        JLabel lblDiscount = new JLabel("Discount Code:");
        lblDiscount.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        lblDiscount.setForeground(Color.WHITE);
        lblDiscount.setBounds(350, 91, 150, 30);
        mainPanel.add(lblDiscount);

        JTextField txtDiscount = new JTextField();
        txtDiscount.setBounds(500, 91, 150, 30);
        mainPanel.add(txtDiscount);

        JLabel lblUniversity = new JLabel("University:");
        lblUniversity.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        lblUniversity.setForeground(Color.WHITE);
        lblUniversity.setBounds(350, 141, 150, 30);
        mainPanel.add(lblUniversity);

        JTextField txtUniversity = new JTextField();
        txtUniversity.setBounds(500, 141, 150, 30);
        mainPanel.add(txtUniversity);

        // Butonul Save
        JButton btnSave = new JButton("Save");
        btnSave.setBounds(266, 232, 150, 40);
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.setBackground(new Color(51, 184, 255));
        btnSave.setForeground(Color.WHITE);

        btnSave.addActionListener(e -> {
            String name = txtName.getText();
            int age;
            String discountCode = txtDiscount.getText();
            String university = txtUniversity.getText();

            // Validate inputs
            try {
                age = Integer.parseInt(txtAge.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your name!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = new Client().getConnection()) {
                String insertSQL;
                PreparedStatement stmt;

                if (!discountCode.isEmpty() && !university.isEmpty()) {
                    Student student = new Student();
                    student.setUniversity(university);
                    student.setDiscountCode(discountCode);
                    student.setNume(name);
                    student.setVarsta(age);

                    insertSQL = "INSERT INTO clients (email, name, age, discount_code, university) VALUES (?, ?, ?, ?, ?)";
                    stmt = conn.prepareStatement(insertSQL);
                    stmt.setString(1, email);
                    stmt.setString(2, student.getNume());
                    stmt.setInt(3, student.getVarsta());
                    stmt.setString(4, student.getDiscountCode());
                    stmt.setString(5, student.getUniversity());
                } else {
                    Client client = new Client();
                    client.setNume(name);
                    client.setVarsta(age);

                    insertSQL = "INSERT INTO clients (email, name, age, discount_code, university) VALUES (?, ?, ?, ?, ?)";
                    stmt = conn.prepareStatement(insertSQL);
                    stmt.setString(1, email);
                    stmt.setString(2, client.getNume());
                    stmt.setInt(3, client.getVarsta());
                    stmt.setString(4, discountCode.isEmpty() ? null : discountCode);
                    stmt.setString(5, university.isEmpty() ? null : university);
                }
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Client saved successfully!");
                RezervareUI rezervareUI = new RezervareUI(Client.getLoggedInEmail(), flightNumber);
                rezervareUI.getFrame().setVisible(true);
                dispose();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving client!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        mainPanel.add(btnSave);
    }
}
