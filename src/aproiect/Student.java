package aproiect;

import java.sql.*;

public class Student extends Client {
    private String university;
    private String discountCode;

    public Student() {
        super();
    }

    public boolean initializeStudent() {
        if (Client.getLoggedInEmail() == null) {
            System.out.println("Eroare: Nu există utilizator logat.");
            return false;
        }

        String query = "SELECT c.name, c.age, s.university, s.discount_code " +
                       "FROM clients c " +
                       "JOIN students s ON c.email = s.email " +
                       "WHERE c.email = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(query)) { // Utilizăm metoda getConnection()
            stmt.setString(1, Client.getLoggedInEmail());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                // Inițializează atributul Client
                super.initializeClient();

                // Inițializează atributele Student
                this.university = rs.getString("university");
                this.discountCode = rs.getString("discount_code");
                return true;
            } else {
                System.out.println("Eroare: Studentul nu a fost găsit.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }
//
//    @Override
    public double calculeazaReducere(double pretZbor) {
        double reducereStandard = super.calculeazaReducere(pretZbor);
        double reducereStudent = pretZbor - 50; // 10% reducere pentru studenți
        return reducereStandard + reducereStudent;
    }

}
