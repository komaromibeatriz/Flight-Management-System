package aproiect;

import java.sql.*;

public class Client {
    private String nume;
    private int varsta;
    private static String loggedInEmail;
    protected Connection connection; // Sa ramana protected pentru accesul din clasele derivate

    // Constructor
    public Client() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/proiect", "root", "fortysibea2601");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void setNume(String nume)
    {
    	this.nume = nume;
    }
    public void setVarsta(int varsta)
    {
    	this.varsta = varsta;
    }

    // Metodă publică pentru a obține conexiunea
    public Connection getConnection() {
        return this.connection;
    }

    // Setare și obținere email logat
    public static void setLoggedInEmail(String email) {
        loggedInEmail = email;
    }

    public static String getLoggedInEmail() {
        return loggedInEmail;
    }

    // Inițializează datele clientului
    public boolean initializeClient() {
        if (loggedInEmail == null) {
            System.out.println("Eroare: Nu există utilizator logat.");
            return false;
        }

        String query = "SELECT name, age FROM clients WHERE email = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(query)) { // Folosești metoda getConnection() aici
            stmt.setString(1, loggedInEmail);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                this.nume = rs.getString("name");
                this.varsta = rs.getInt("age");
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public String getNume() {
        return nume;
    }
//    public double calculeazaReducere(double pretZbor) {
//        // Reducere standard (0% implicit, modifică după necesitate)
//        return 0;
//    }

    public int getVarsta() {
        return varsta;
    }
    
    public double calculeazaReducere(double pretZbor) {
        if (varsta >= 0 && varsta <= 2) {
            // Gratuit pentru copii sub 2 ani
            return 0;
        } else if (varsta >= 3 && varsta <= 14) {
            // Reducere de 50 pentru copii intre 3 și 14 ani
            return pretZbor-50;
        } else if (varsta >= 60) {
            // Reducere de 30 pentru seniori peste 60 de ani
            return pretZbor-30;
        } 
        // fara reducere pentru alte categorii
        return pretZbor;
    }

}
