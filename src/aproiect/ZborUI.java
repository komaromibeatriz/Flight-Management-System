package aproiect;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.Date;


public class ZborUI implements OptiuniSuplimentare{
	private static Connection connection;
    private JFrame frame;
    private JTextField txtDeparture;
    private JTextField txtDestination;
    private JTextField txtDate;
    private JComboBox<String> companyComboBox;
    private JRadioButton RadioAvionPersonal;
    private JRadioButton RadioAvionStandard;

    public ZborUI()
    {
    	try {
            // Stabilirea conexiunii cu baza de date MySQL
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/proiect", "root", "fortysibea2601"); 
        } catch (SQLException e) {
            e.printStackTrace();
        }
    	initialize();
    }

    
    private void initialize() {
        frame = new JFrame();
        frame.getContentPane().setBackground(new Color(1, 78, 118));
        frame.setBounds(100, 100, 700, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(null);

        JLabel lblCompany = new JLabel("Select Company:");
        lblCompany.setForeground(Color.WHITE);
        lblCompany.setBounds(100, 50, 150, 25);
        frame.getContentPane().add(lblCompany);

        companyComboBox = new JComboBox<>();
        try (Statement stmt = connection.createStatement()) {
            String selectSQL = "SELECT nume FROM CompanieAeriana";
            ResultSet rs = stmt.executeQuery(selectSQL);
            
            while (rs.next()) {
                String companyName = rs.getString("nume");
                companyComboBox.addItem(companyName);  // Adaugarea companiei în ComboBox
            }
        } catch (SQLException e) {
            System.out.println("Eroare la obținerea companiilor: " + e.getMessage());
        }
    
        companyComboBox.setBounds(300, 50, 200, 25);
        frame.getContentPane().add(companyComboBox);

        JLabel lblDeparture = new JLabel("Departure:");
        lblDeparture.setForeground(Color.WHITE);
        lblDeparture.setBounds(100, 100, 150, 25);
        frame.getContentPane().add(lblDeparture);

        txtDeparture = new JTextField();
        txtDeparture.setBounds(300, 100, 200, 25);
        frame.getContentPane().add(txtDeparture);

        JLabel lblDestination = new JLabel("Destination:");
        lblDestination.setForeground(Color.WHITE);
        lblDestination.setBounds(100, 150, 150, 25);
        frame.getContentPane().add(lblDestination);

        txtDestination = new JTextField();
        txtDestination.setBounds(300, 150, 200, 25);
        frame.getContentPane().add(txtDestination);

        JLabel lblDate = new JLabel("Date (yyyy-MM-dd):");
        lblDate.setForeground(Color.WHITE);
        lblDate.setBounds(100, 200, 150, 25);
        frame.getContentPane().add(lblDate);

        txtDate = new JTextField();
        txtDate.setBounds(300, 200, 200, 25);
        frame.getContentPane().add(txtDate);
        
        RadioAvionPersonal = new JRadioButton("Avion personal");
        RadioAvionPersonal.setBounds(100, 251, 131, 21);
        RadioAvionPersonal.setBackground(Color.DARK_GRAY);
        RadioAvionPersonal.setForeground(Color.WHITE);
        frame.getContentPane().add(RadioAvionPersonal);

        RadioAvionStandard = new JRadioButton("Avion standard");
        RadioAvionStandard.setBounds(100, 285, 131, 21);
        RadioAvionStandard.setBackground(Color.DARK_GRAY);
        RadioAvionStandard.setForeground(Color.WHITE);
        frame.getContentPane().add(RadioAvionStandard);

        // Gruparea butoanelor pentru a permite selecția unui singur tip
        ButtonGroup group = new ButtonGroup();
        group.add(RadioAvionPersonal);
        group.add(RadioAvionStandard);
        
        JButton btnSubmit = new JButton("Check Flight");
        btnSubmit.setBounds(100, 333, 150, 30);
        frame.getContentPane().add(btnSubmit);

        btnSubmit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkFlight();
            }
        });

        JButton btnSuggestFlight = new JButton("Suggest a Flight")	;
        btnSuggestFlight.setBounds(300, 333, 150, 30);
        frame.getContentPane().add(btnSuggestFlight);
        
        JButton btnSubmit_1 = new JButton("My reservations");
        btnSubmit_1.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		MyReservationsUI myReservationsUI = new MyReservationsUI(Client.getLoggedInEmail(), connection);
                myReservationsUI.displayReservations();
        	}
        });
        btnSubmit_1.setBounds(199, 373, 150, 30);
        frame.getContentPane().add(btnSubmit_1);
        
       

        // Deschide fereastra pentru a sugerea un zbor
        btnSuggestFlight.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openSuggestFlightFrame();
            }
        });

        frame.setVisible(true);
    }

   
    private void checkFlight() {
        String departure = txtDeparture.getText().trim();
        String destination = txtDestination.getText().trim();
        String date = txtDate.getText().trim();

        // Validare intrari
        if (departure.isEmpty() || destination.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "All fields must be filled!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate flightDate;
        try {
            flightDate = LocalDate.parse(date); // Conversie data
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Invalid date format! Use yyyy-MM-dd.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
  
        // Obtnerea ID-ului  companiei selectate din ComboBox
        String selectedCompanyName = (String) companyComboBox.getSelectedItem();
        int companieId = getCompanieIdByName(selectedCompanyName); // Funcție care returneaza ID-ul companiei din baza de date
        
        if (companieId == -1) {
            JOptionPane.showMessageDialog(frame, "No company selected!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
//        String selectedTip = (String) Radi
        // se cauta zborul in baza de date, luand în calcul și compania aleasa
        String query = """
            SELECT * FROM zboruri
            WHERE plecare = ? AND destinatie = ? AND data_zbor = ? AND companie_id = ? and tip_avion = ?
        """;
        
        String tip;
        if(RadioAvionPersonal.isSelected())
        	tip = "personal";
        else if(RadioAvionStandard.isSelected())
        	tip = "standard";
        else {
        	 JOptionPane.showMessageDialog(frame, "Vă rugăm să selectați tipul de avion.", "Eroare", JOptionPane.ERROR_MESSAGE);
        	    return;
        }
        String TipAvion = tip.trim();
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, departure);
            stmt.setString(2, destination);
            stmt.setDate(3, Date.valueOf(flightDate));
            stmt.setInt(4, companieId);  
            //stmt.setInt(5, numarLocuri);
            stmt.setString(5, TipAvion);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Dacă se gaseste un zbor, afisam detaliile acestuia
                String flightNumber = rs.getString("numar_zbor");
                String airplane = rs.getString("avion");
                LocalTime departureTime = rs.getTime("ora_plecare").toLocalTime();
                double price = rs.getDouble("pret_standard");
                int numarLocuri = rs.getInt("numar_locuri");
                //String tipAvion = rs.getString("tip_avion");
                // Obtinem numele companiei
                
                String companyName = getCompanyNameById(companieId); // Funcție ce îți returnează numele companiei după ID
                
                String tipAvion = rs.getString("tip_avion");
                
                
                
                
//                	+
//            	    "Plane type: " + tipAvion
                // Afisam detaliile zborului
                JOptionPane.showMessageDialog(frame,
                	    "Flight found!\n" +
                	    "Flight Number: " + flightNumber + "\n" +
                	    "Airplane: " + airplane + "\n" +
                	    "Departure Time: " + departureTime + "\n" +
                	    "Operating Company: " + companyName + "\n" +
                	    "Number of seats left: " + numarLocuri + "\n" +
                	    "Plane type : " + tipAvion,
                	    "Flight Details",
                	    JOptionPane.INFORMATION_MESSAGE);

                String email = Client.getLoggedInEmail();
                Client client = new Client();
                if (client.initializeClient()) {
                    RezervareUI rezervareUI = new RezervareUI(email, flightNumber);
                    rezervareUI.getFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Clientul nu a fost găsit!", "Eroare", JOptionPane.ERROR_MESSAGE);
                    ClientUI clientUI = new ClientUI(email, flightNumber);
                    clientUI.setVisible(true);
                }
                frame.dispose();
            } else {
                // Dacă nu gasim zborul
                JOptionPane.showMessageDialog(frame, "No flight found for the given criteria, but you can try to suggest it", "No Results", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error while searching for flights: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getCompanieIdByName(String companyName) {
        String query = "SELECT companie_id FROM CompanieAeriana WHERE nume = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, companyName);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("companie_id");  // Returneaza ID-ul companiei
            }
        } catch (SQLException e) {
            System.out.println(" ");
        }
        return -1;  // Returneaza -1 dacă nu gasim compania
    }

    private String getCompanyNameById(int companieId) {
        String query = "SELECT nume FROM CompanieAeriana WHERE companie_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, companieId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("nume");  // Returneaza numele companiei
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving company name: " + e.getMessage());
        }
        return "";  // Returneaza un șir gol dacă nu gasim compania
    }



    // Logica pentru sugerea unui zbor (adaugarea zborurilor in baza de date)
    private void openSuggestFlightFrame() {
        JFrame suggestFrame = new JFrame();
        suggestFrame.setBounds(300, 300, 500, 400);
        suggestFrame.getContentPane().setLayout(null);
        suggestFrame.getContentPane().setBackground(new Color(70,130,180));
        

        
        
        Font labelFont = new Font("Arial", Font.BOLD, 14);
        Font textFieldFont = new Font("Arial", Font.PLAIN, 14);
        
        JLabel lblFrom = new JLabel("Leaving from:");
        lblFrom.setBounds(50, 50, 150, 30);
        lblFrom.setFont(labelFont);
        lblFrom.setForeground(Color.WHITE);
        suggestFrame.getContentPane().add(lblFrom);

        JComboBox<String> leavingFromCombo = new JComboBox<>(new String[]{"Bucharest", "London", "Paris", "Rome", "Budapest", "Timisoara", "Valencia"});
        leavingFromCombo.setBounds(200, 50, 200, 30);
        suggestFrame.getContentPane().add(leavingFromCombo);
        leavingFromCombo.setFont(textFieldFont);

        JLabel lblTo = new JLabel("Going to:");
        lblTo.setBounds(50, 100, 150, 30);
        lblTo.setFont(labelFont);
        lblTo.setForeground(Color.WHITE);
        suggestFrame.getContentPane().add(lblTo);

        JComboBox<String> goingToCombo = new JComboBox<>(new String[]{"Bucharest", "London", "Paris", "Rome", "Budapest", "Timisoara", "Valencia"});
        goingToCombo.setBounds(200, 100, 200, 30);
        suggestFrame.getContentPane().add(goingToCombo);
        goingToCombo.setFont(textFieldFont);

        JLabel lblDate = new JLabel("Date (yyyy-MM-dd):");
        lblDate.setBounds(50, 150, 150, 30);
        lblDate.setFont(labelFont);
        lblDate.setForeground(Color.WHITE);
        suggestFrame.getContentPane().add(lblDate);
        

        JTextField dateField = new JTextField();
        dateField.setBounds(200, 150, 200, 30);
        suggestFrame.getContentPane().add(dateField);
        dateField.setFont(textFieldFont);
        
        
     // RadioButton pentru "Avion Personal"
        JRadioButton RadioAvionPersonal = new JRadioButton("Avion Personal");
        RadioAvionPersonal.setBounds(50, 250, 150, 30); // Mutat mai jos, sub textul informativ
        RadioAvionPersonal.setFont(new Font("Arial", Font.PLAIN, 14));
        RadioAvionPersonal.setForeground(Color.WHITE);
        RadioAvionPersonal.setBackground(Color.DARK_GRAY);
        suggestFrame.getContentPane().add(RadioAvionPersonal);

        // RadioButton pentru "Avion Standard"
        JRadioButton RadioAvionStandard = new JRadioButton("Avion Standard");
        RadioAvionStandard.setBounds(250, 250, 150, 30); // Mutat pe aceeași linie cu "Avion Personal", dar mai la dreapta
        RadioAvionStandard.setFont(new Font("Arial", Font.PLAIN, 14));
        RadioAvionStandard.setForeground(Color.WHITE);
        RadioAvionStandard.setBackground(Color.DARK_GRAY);
        suggestFrame.getContentPane().add(RadioAvionStandard);

        // Gruparea RadioButton-urilor pentru a permite selectarea unui singur tip
        ButtonGroup group = new ButtonGroup();
        group.add(RadioAvionPersonal);
        group.add(RadioAvionStandard);

        // Textul informativ despre sugestii
        JLabel lblInfo = new JLabel("If 50 people suggest this flight, it will be created!");
        lblInfo.setBounds(50, 200, 400, 30); // Rămâne pe poziția originală
        lblInfo.setFont(labelFont);
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        suggestFrame.getContentPane().add(lblInfo);


        // Buton pentru a trimite sugestia de zbor
        JButton btnSuggest = new JButton("Suggest Flight");
        btnSuggest.setBounds(150, 300, 150, 30);
        btnSuggest.setFont(new Font("Arial", Font.BOLD, 14));
        btnSuggest.setBackground(new Color(30, 144, 255));
        btnSuggest.setForeground(Color.WHITE);
        btnSuggest.setFocusPainted(false);
        btnSuggest.setAlignmentX(Component.CENTER_ALIGNMENT);
        suggestFrame.getContentPane().add(btnSuggest);

        
        // Logica pentru gestionarea sugerarii unui zbor
        btnSuggest.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	
                String from = (String) leavingFromCombo.getSelectedItem();
                String to = (String) goingToCombo.getSelectedItem();
                String date = dateField.getText();
                
                String tip;
                if(RadioAvionPersonal.isSelected())
                	tip = "personal";
                else if(RadioAvionStandard.isSelected())
                		tip = "standard";
            	else {
            		JOptionPane.showMessageDialog(suggestFrame, "Please select an airplane type!", "Error", JOptionPane.ERROR_MESSAGE);
            		return;
            	}

                
                String tipAvion = tip.trim();
                
                if (from.equals(to)) {
                    JOptionPane.showMessageDialog(suggestFrame, "Departure and destination must be different!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    // Verifica daca ruta exista deja în baza de date
                    String checkSQL = """
                        SELECT suggestions_count FROM zboruri
                        WHERE plecare = ? AND destinatie = ? AND data_zbor = ? and tip_avion = ?;
                    """; 

                    try (PreparedStatement checkStmt = connection.prepareStatement(checkSQL)) {
                        checkStmt.setString(1, from);
                        checkStmt.setString(2, to);
                        checkStmt.setDate(3, Date.valueOf(date));
                        checkStmt.setString(4, tipAvion);

                        ResultSet rs = checkStmt.executeQuery();

                        if (rs.next()) {
                            // Daca ruta exista, incrementeaza 'suggestions_count'
                            int currentSuggestions = rs.getInt("suggestions_count");
                            
                            if (currentSuggestions >= 8) {
                                JOptionPane.showMessageDialog(suggestFrame, "The flight has already been created!", "Flight Created", JOptionPane.INFORMATION_MESSAGE);
                                return;
                            }
                            
                            // Incrementare count daca mai este sub 50
                            updateSuggestFlights(from, to, date, tipAvion, currentSuggestions + 1);

                            if (currentSuggestions + 1 == 8) {
                                // Cand numarul ajunge la 50, se creeaza un zbor aleatoriu
                                createFlight(from, to, date, tipAvion, suggestFrame);
                                JOptionPane.showMessageDialog(suggestFrame, "The flight has been created!", "Flight Created", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(suggestFrame,
                                        "Suggestion recorded! Current count: " + (currentSuggestions + 1),
                                        "Flight Suggested",
                                        JOptionPane.INFORMATION_MESSAGE);
                            }
                        } else {
                            // Daca ruta nu exista, adauga initial `suggestions_count = 1`
                            addInitialSuggestFlights(from, to, date, tipAvion);
                            JOptionPane.showMessageDialog(suggestFrame, "Suggestion recorded! Current count: 1", "Flight Suggested", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(suggestFrame, "Error while handling suggestion: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });


        suggestFrame.setVisible(true);
    }
    
    private void updateSuggestFlights(String from, String to, String date, String tip, Integer newCount) throws SQLException {
        String updateSQL = """
            UPDATE zboruri
            SET suggestions_count = ?
            WHERE plecare = ? AND destinatie = ? AND data_zbor = ? and tip_avion = ?;
        """;

        try (PreparedStatement stmt = connection.prepareStatement(updateSQL)) {
            if (newCount == null) {
                stmt.setNull(1, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(1, newCount);
            }
            stmt.setString(2, from);
            stmt.setString(3, to);
            
            stmt.setDate(4, Date.valueOf(date));
            stmt.setString(5, tip);
            stmt.executeUpdate();
        }
    }

    private void addInitialSuggestFlights(String from, String to, String date, String tip) throws SQLException {
        String insertSQL = """
            INSERT INTO zboruri (plecare, destinatie, data_zbor, tip_avion, suggestions_count)
            VALUES (?, ?, ?, ?, ?)
        """;
//suggestions_count
        try (PreparedStatement stmt = connection.prepareStatement(insertSQL)) {
            stmt.setString(1, from);
            stmt.setString(2, to);
            stmt.setDate(3, Date.valueOf(date));
            stmt.setString(4, tip);
            stmt.setInt(5, 1); // Prima sugestie
            
            stmt.executeUpdate();
        }
    }

    private String getRandomAvion() {
        String[] avions = {"Boeing 737", "Airbus A320", "Airbus A321", "Embraer E195"};
        Random rand = new Random();
        return avions[rand.nextInt(avions.length)];
    }

    // Metodă pentru generarea unui număr de zbor aleator (8 cifre)
    private String generateRandomFlightNumber() {
        Random rand = new Random();
        return String.format("%08d", rand.nextInt(100000000)); // Asigură-te că numărul are 8 caractere
    }

    // Metodă pentru generarea unei ore aleatorii
    private LocalTime generateRandomTime() {
        Random rand = new Random();
        int hour = rand.nextInt(24); // Ora între 0 și 23
        int minute = rand.nextInt(60); // Minute între 0 și 59
        return LocalTime.of(hour, minute);
    }

    // Metodă pentru generarea unui preț aleatoriu între 100 și 500
    private int generateRandomPrice() {
        Random rand = new Random();
        return rand.nextInt(401) + 100; // Generează un număr între 100 și 500
    }
    

    
    
    private void createFlight(String from, String to, String date, String tip, JFrame suggestFrame) throws SQLException {
        try {
            // Generare random pentru avion, numar de zbor, companie, ora si preț
            String avion = getRandomAvion();
            String flightNumber = generateRandomFlightNumber();  // Numar de zbor aleator
            int price = generateRandomPrice(); // Pret aleator
            LocalTime departureTime = generateRandomTime(); // Ora aleatorie
            LocalDate flightDate = LocalDate.parse(date); // Conversia datei
            // Alege un ID de companie random
            Random rand = new Random();
            int randomCompanyId = rand.nextInt(3) + 1; // Presupunem 1, 2, 3 pentru companii diferite
                        	if (avion.equals("Boeing 737")) {
                    addFlightToDatabase(avion, flightNumber, from, to, tip, departureTime, flightDate, price, randomCompanyId, 180);
                } else if (avion.equals("Airbus A320")) {
                    addFlightToDatabase(avion, flightNumber, from, to, tip, departureTime, flightDate, price, randomCompanyId, 150);
                } else if (avion.equals("Airbus A321")) {
                    addFlightToDatabase(avion, flightNumber, from, to, tip, departureTime, flightDate, price, randomCompanyId, 190);
                } else if (avion.equals("Embraer E195")) {
                    addFlightToDatabase(avion, flightNumber, from, to, tip, departureTime, flightDate, price, randomCompanyId, 100);
                } else {
                    addFlightToDatabase(avion, flightNumber, from, to, tip, departureTime, flightDate, price, randomCompanyId, 120); // număr default
                }
            	
//                        	if (AvionPersonal.isSelected()) {

            

            // Schimbarea sugerarilor pentru a se marca zborul ca deja creat
            updateSuggestFlights(from, to, date, tip, 8);  // Se resetează suggest count la 50 pentru acest zbor

            // stergerea liniei initiale de sugestii
            deleteSuggestion(from, to, date, tip);
            updateSuggestFlights(from, to, date, tip, null); // Sau

            resetSuggestionsCount(from, to, date, tip); // Setarea suggestions_count la NULL

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(suggestFrame, "Error while creating flight: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resetSuggestionsCount(String from, String to, String date, String tip) throws SQLException {
        String resetSQL = """
            UPDATE zboruri
            SET suggestions_count = NULL
            WHERE plecare = ? AND destinatie = ? AND data_zbor = ? and tip_avion = ?;
        """;

        try (PreparedStatement stmt = connection.prepareStatement(resetSQL)) {
            stmt.setString(1, from);
            stmt.setString(2, to);
            stmt.setDate(3, Date.valueOf(date));
            stmt.setString(4, tip);
            stmt.executeUpdate();
        }
    }


    private void deleteSuggestion(String from, String to, String date, String tip) throws SQLException {
        String deleteSQL = """
            DELETE FROM zboruri
            WHERE plecare = ? AND destinatie = ? AND data_zbor = ? and tip_avion = ?
            AND suggestions_count IS NOT NULL and numar_zbor IS NULL; -- Sau alte criterii care sunt relevante
        """;

        try (PreparedStatement stmt = connection.prepareStatement(deleteSQL)) {
            stmt.setString(1, from);
            stmt.setString(2, to);
            stmt.setDate(3, Date.valueOf(date));
            stmt.setString(4,tip);
            stmt.executeUpdate();
        }
    }





    // Metoda pentru a adauga zborul in baza de date
    private void addFlightToDatabase(String avion, String flightNumber, String from, String to, String tip, LocalTime departureTime, LocalDate flightDate, int price, int companyId, int numarLocuri) throws SQLException {
        String insertSQL = """
            INSERT INTO zboruri (avion, numar_zbor, plecare, destinatie, ora_plecare, data_zbor, pret_standard, companie_id, suggestions_count, numar_locuri, tip_avion)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, NULL, ?, ?);
        """;

        try (PreparedStatement stmt = connection.prepareStatement(insertSQL)) {
            stmt.setString(1, avion);
            stmt.setString(2, flightNumber);
            stmt.setString(3, from);
            stmt.setString(4, to);
            stmt.setTime(5, Time.valueOf(departureTime));
            stmt.setDate(6, Date.valueOf(flightDate));
            stmt.setInt(7, price);
            stmt.setInt(8, companyId); 
            stmt.setInt(9, numarLocuri);
            stmt.setString(10, tip);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error adding flight to database: " + e.getMessage());
        }
    }


    public boolean areInternet()
    {
        return true;
    }
    
    public boolean mancareInclusa()
    {
    	return true;
    }

    public int numarDormitoare()
    {
        return 3;
    }

    public boolean permiteZboruriNocturne()
    {
    	return false;
    }

    public JFrame getFrame() {
        return this.frame;
    }
}
