package aproiect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Rezervare {
    private int idRezervare;
    private String emailClient;
    private String idZbor;
    private double pretFinal;

    // Constructor
    public Rezervare(String emailClient, String idZbor, double pretFinal) {
        this.emailClient = emailClient;
        this.idZbor = idZbor;
        this.pretFinal = pretFinal;
    }

    // Metoda de inserare în tabelul Rezervari
    public boolean salveazaInBD(Connection connection) {
        if (verificaExistentaRezervare(connection)) {
            System.out.println("Eroare: Rezervarea există deja!");
            return false; // Daca rezervarea exista deja, nu mai salvam
        }
        String updateQuery = "update Zboruri set numar_locuri = numar_locuri - 1  where numar_zbor = ?";
        String insertQuery = "INSERT INTO rezervari (email_client, id_zbor, pret_final) VALUES (?, ?, ?)";
        try {
        	try (PreparedStatement stmt = connection.prepareStatement(updateQuery))
        	{
        		stmt.setString(1, this.idZbor);
        		stmt.executeUpdate();
        	}
        
	        try (PreparedStatement stmt = connection.prepareStatement(insertQuery)) {
	            stmt.setString(1, this.emailClient);
	            stmt.setString(2, this.idZbor);
	            stmt.setDouble(3, this.pretFinal);
	
	            stmt.executeUpdate();
	            
	        }
	        return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    public boolean verificareNumarLocuri(Connection connection)
    {
    	String query = "select numar_locuri from Zboruri where numar_zbor = ?";
    	try(PreparedStatement stmt = connection.prepareStatement(query))
    	{
    		stmt.setString(1, this.idZbor);
    		
    		ResultSet rs = stmt.executeQuery();
    		if(rs.next())
    		{
    			int numarLocuri = rs.getInt("numar_locuri");
    			if(numarLocuri > 0)
    				return true;
    		}
    	} catch (SQLException e) {
    		e.printStackTrace();
    	}
    	return false;
    }
    public boolean verificaExistentaRezervare(Connection connection) {
        String query = "SELECT COUNT(*) AS nr FROM rezervari WHERE email_client = ? AND id_zbor = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, this.emailClient);
            stmt.setString(2, this.idZbor);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("nr") > 0; // Returneaza true daca exista deja o rezervare
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // Daca apare o eroare, asumam ca nu exista rezervare
    }

}
