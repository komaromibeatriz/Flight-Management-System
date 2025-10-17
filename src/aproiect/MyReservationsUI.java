package aproiect;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MyReservationsUI {
    private String email;
    private Connection connection;

    public MyReservationsUI(String email, Connection connection) {
        this.email = email;
        this.connection = connection;
    }

    public void displayReservations() {
        JFrame frame = new JFrame("My Reservations");
        frame.setSize(800, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setLayout(new BorderLayout());

        // Configurare fundal
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(50, 100, 200)); // Fundal albastru
        frame.getContentPane().add(mainPanel);

        // Titlu personalizat
        JLabel title = new JLabel("My Reservations", SwingConstants.CENTER);
        title.setFont(new Font("Verdana", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setOpaque(false);
        mainPanel.add(title, BorderLayout.NORTH);

        // Crearea tabelului
        String[] columnNames = {"Reservation ID", "Departure", "Destination", "Date", "Time", "Price"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);

        // Personalizarea tabelului
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));
        table.getTableHeader().setBackground(new Color(30, 75, 175));
        table.getTableHeader().setForeground(Color.WHITE);

        // Centrarea continutului tabelului
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Preluarea datelor din baza de date
        String query = "SELECT r.id_rezervare, z.plecare, z.destinatie, z.data_zbor, z.ora_plecare, r.pret_final " +
                "FROM rezervari AS r " +
                "JOIN Zboruri AS z ON r.id_zbor = z.numar_zbor " +
                "WHERE r.email_client = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idRezervare = rs.getInt("id_rezervare");
                String plecare = rs.getString("plecare");
                String destinatie = rs.getString("destinatie");
                Date data = rs.getDate("data_zbor");
                Time ora = rs.getTime("ora_plecare");
                double pret = rs.getDouble("pret_final");

                // Adaugarea unui rand în tabel
                tableModel.addRow(new Object[]{idRezervare, plecare, destinatie, data, ora, pret});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error fetching reservations!", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Personalizare estetica finala
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 75, 150), 2));
        
        frame.setVisible(true);
    }
}
