package aproiect;

import java.sql.*;

public class Autentificare {

    private Connection connection;

    public Autentificare() {
        try {
            // Stabilim conexiunea cu baza de date MySQL
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/proiect", "root", "fortysibea2601"); 
            
            createTableIfNotExists();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Crearea tabelului utilizatori, daca nu exista
    private void createTableIfNotExists() {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS utilizatori (
                email VARCHAR(255) PRIMARY KEY,
                parola VARCHAR(255)
            )
        """;
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createTableSQL);
        } catch (SQLException e) {
            System.out.println("Eroare la crearea tabelului UTILIZATORI: " + e.getMessage());
        }
    }

    // Metoda pentru a inregistra un utilizator nou
    public boolean signup(String email, String parola) {
        // Verificam daca utilizatorul exista deja
        if (userExists(email)) {
            System.out.println("Emailul este deja utilizat!");
            return false;
        }

        // Inseram utilizatorul in baza de date
        String insertSQL = "INSERT INTO utilizatori (email, parola) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(insertSQL)) {
            stmt.setString(1, email);
            stmt.setString(2, parola);
            stmt.executeUpdate();
            System.out.println("Cont creat cu succes!");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Metoda pentru a face login
    public boolean login(String email, String parola) {
        // Verificam daca exista un utilizator cu email-ul si parola respectiva
        String selectSQL = "SELECT * FROM utilizatori WHERE email = ? AND parola = ?";
        try (PreparedStatement stmt = connection.prepareStatement(selectSQL)) {
            stmt.setString(1, email);
            stmt.setString(2, parola);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("Autentificare reusita!");
                return true;
            } else {
                System.out.println("Email sau parola incorecta!");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Verifica daca un utilizator exista in baza de date
    private boolean userExists(String email) {
        String selectSQL = "SELECT * FROM utilizatori WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(selectSQL)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // Daca exista, returneaza true
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
