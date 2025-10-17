package aproiect;

import java.awt.*;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import javax.swing.*;
import java.sql.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class RezervareUI {
    private JFrame frame;
    private Connection connection;

    public RezervareUI(String email, String flightNumber) {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/proiect", "root", "fortysibea2601");
            initialize(email, flightNumber);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void initialize(String email, String flightNumber) {
        frame = new JFrame("Rezervare Zbor");
        frame.setBounds(100, 100, 600, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(null);
        frame.getContentPane().setBackground(new Color(1, 78, 118));
        
        JLabel lblTitle = new JLabel("Rezervare Zbor", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Cascadia Code", Font.BOLD, 30));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 20, 600, 50);
        frame.getContentPane().add(lblTitle);
        
        JLabel lblEmail = new JLabel("Email: " + email);
        lblEmail.setForeground(Color.WHITE);
        lblEmail.setFont(new Font("Times New Roman", Font.BOLD, 18));
        lblEmail.setBounds(50, 80, 500, 30);
        frame.getContentPane().add(lblEmail);
        
        JButton btnNewButton = new JButton("My reservations");
        btnNewButton.setBackground(new Color(0, 102, 204));
        btnNewButton.setForeground(Color.WHITE);
        btnNewButton.setFont(new Font("Times New Roman", Font.BOLD, 18));
        btnNewButton.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		MyReservationsUI myReservationsUI = new MyReservationsUI(Client.getLoggedInEmail(), connection);
                myReservationsUI.displayReservations();
        	}
        });
        btnNewButton.setBounds(274, 492, 187, 29);
        frame.getContentPane().add(btnNewButton);

        // Preia datele utilizatorului din baza de date
        try {
            String selectClientSQL = "SELECT name, age, university, discount_code FROM clients WHERE email = ?";
            PreparedStatement clientStmt = connection.prepareStatement(selectClientSQL);
            clientStmt.setString(1, email);
            ResultSet clientRs = clientStmt.executeQuery();

            if (clientRs.next()) {
            	
                String name = clientRs.getString("name");
                int age = clientRs.getInt("age");
                String university = clientRs.getString("university");
                String discountCode = clientRs.getString("discount_code");

                JLabel lblName = new JLabel("Name: " + name);
                lblName.setForeground(Color.WHITE);
                lblName.setFont(new Font("Times New Roman", Font.BOLD, 18));
                lblName.setBounds(50, 120, 500, 30);
                frame.getContentPane().add(lblName);

                JLabel lblAge = new JLabel("Age: " + age);
                lblAge.setForeground(Color.WHITE);
                lblAge.setFont(new Font("Times New Roman", Font.BOLD, 18));
                lblAge.setBounds(50, 160, 500, 30);
                frame.getContentPane().add(lblAge);
                
                JLabel lblUniversity = new JLabel("University: " + (university != null ? university : "N/A"));
                lblUniversity.setForeground(Color.WHITE);
                lblUniversity.setFont(new Font("Times New Roman", Font.BOLD, 18));
                lblUniversity.setBounds(50, 200, 500, 30);
                frame.getContentPane().add(lblUniversity);

                JLabel lblDiscountCode = new JLabel("Discount Code: " + (discountCode != null ? discountCode : "N/A"));
                lblDiscountCode.setForeground(Color.WHITE);
                lblDiscountCode.setFont(new Font("Times New Roman", Font.BOLD, 18));
                lblDiscountCode.setBounds(50, 240, 500, 30);
                frame.getContentPane().add(lblDiscountCode);
                
                String selectZborSQL = "select destinatie, plecare, data_zbor, ora_plecare, pret_standard,tip_avion from Zboruri where numar_zbor = ?";
                PreparedStatement zborStmt = connection.prepareStatement(selectZborSQL);
                zborStmt.setString(1, flightNumber);
                ResultSet zborRs = zborStmt.executeQuery();

                if (zborRs.next()) {
                    // Datele zborului
                    String destinatie = zborRs.getString("destinatie");
                    String plecare = zborRs.getString("plecare");
                    Date dataZbor = zborRs.getDate("data_zbor");
                    Time oraPlecare = zborRs.getTime("ora_plecare");
                    double pretStandard = zborRs.getDouble("pret_standard");
                    String tipAvion = zborRs.getString("tip_avion");


                    JLabel lblDeparture = new JLabel("Departure: " + plecare);
                    lblDeparture.setForeground(Color.WHITE);
                    lblDeparture.setFont(new Font("Times New Roman", Font.BOLD, 18));
                    lblDeparture.setBounds(50, 280, 500, 30);
                    frame.getContentPane().add(lblDeparture);

                    JLabel lblArrival = new JLabel("Arrival: " + destinatie);
                    lblArrival.setForeground(Color.WHITE);
                    lblArrival.setFont(new Font("Times New Roman", Font.BOLD, 18));
                    lblArrival.setBounds(50, 320, 500, 30);
                    frame.getContentPane().add(lblArrival);

                    JLabel lblDate = new JLabel("Date: " + dataZbor.toString());
                    lblDate.setForeground(Color.WHITE);
                    lblDate.setFont(new Font("Times New Roman", Font.BOLD, 18));
                    lblDate.setBounds(50, 360, 500, 30);
                    frame.getContentPane().add(lblDate);

                    JLabel lblTime = new JLabel("Departure Time: " + oraPlecare.toString());
                    lblTime.setForeground(Color.WHITE);
                    lblTime.setFont(new Font("Times New Roman", Font.BOLD, 18));
                    lblTime.setBounds(50, 400, 500, 30);
                    frame.getContentPane().add(lblTime);
                    
                    boolean isStudent = university != null && !university.isEmpty() && discountCode != null && !discountCode.isEmpty();
                    double pretFinal;

                    if (isStudent) {
                        Student student = new Student();
                        student.setUniversity(university);
                        student.setDiscountCode(discountCode);
                        pretFinal = student.calculeazaReducere(pretStandard);
                    } else {
                    	Client client = new Client();
                        pretFinal = client.calculeazaReducere(pretStandard);
                    }
                    
                    if (tipAvion.equals("personal")) {
                        pretFinal *= 5;
                    }
                    double pret = pretFinal;
                    JLabel lblPret = new JLabel("Price: " + pretFinal + " $");
                    lblPret.setForeground(Color.WHITE);
                    lblPret.setFont(new Font("Times New Roman", Font.BOLD, 18));
                    lblPret.setBounds(50, 440, 500, 30);
                    frame.getContentPane().add(lblPret);
                    
                    ZborUI zborUI = new ZborUI();
                    String internet;
                    String mancareInclusa;
                    internet = "free WIFI";
            		mancareInclusa = "food and drinks included";
                    if(zborUI.areInternet()==true && zborUI.mancareInclusa() == true)
                    	{
                    		JLabel lblPersonal = new JLabel("<html>The personal plane has the following <br>" + 
                    				" benefits: "+ internet + ", " + mancareInclusa + " and " + zborUI.numarDormitoare() + " bedrooms");
                    		lblPersonal.setForeground(Color.WHITE);
                    		lblPersonal.setBounds(300, 250, 250, 120); 
                    		frame.getContentPane().add(lblPersonal);
                    	}
                    else if(zborUI.areInternet()==true && zborUI.mancareInclusa() == false)
                    {
                		JLabel lblPersonal = new JLabel("<html>The personal plane has the following <br>" + 
                				" benefits: " + internet + " and : " + zborUI.numarDormitoare() + " bedrooms");
                		lblPersonal.setForeground(Color.WHITE);
                		lblPersonal.setBounds(300, 250, 250, 120); 
                		frame.getContentPane().add(lblPersonal);
                    }
                    else if(zborUI.areInternet()==false && zborUI.mancareInclusa() == true)
                    {
                		JLabel lblPersonal = new JLabel("<html>The personal plane has the following <br>" + 
                				" benefits: " + mancareInclusa + " and" + zborUI.numarDormitoare() + " bedrooms");
                		lblPersonal.setForeground(Color.WHITE);
                		lblPersonal.setBounds(300, 250, 250, 120); 
                		frame.getContentPane().add(lblPersonal);
                    }
                    else {
                		JLabel lblPersonal = new JLabel("The personal plane has  " + " and " + zborUI.numarDormitoare() + " bedrooms");
                		lblPersonal.setForeground(Color.WHITE);
                		lblPersonal.setBounds(300, 250, 250, 120); 
                		frame.getContentPane().add(lblPersonal);
                    }
                    //JLabel lblPersonal = new JLabel("The personal plane has the following benefits: " + )
                    
                    
                    JLabel lblDiscountInfo = new JLabel("<html>If the information is correct, you benefit from the following discounts:<br>" +
                            "- $50 for students<br>" +
                            "- Free for children 0-2 years old<br>" +
                            "- $50 for children 3-14 years old<br>" +
                            "- $30 for seniors 60+ years old</html>");
                    lblDiscountInfo.setForeground(Color.WHITE);
                    lblDiscountInfo.setFont(new Font("Times New Roman", Font.BOLD, 16));
                    
                    

                    // Mutați informațiile despre reduceri mai sus și spre dreapta
                    lblDiscountInfo.setBounds(300, 120, 250, 120); 
                    frame.getContentPane().add(lblDiscountInfo);

                    
                    
                    
                    JButton btnReserve = new JButton("Reserve the Flight!");
                    btnReserve.setBounds(50, 480, 200, 40);
                    btnReserve.setBackground(new Color(0, 102, 204));
                    btnReserve.setForeground(Color.WHITE);
                    btnReserve.setFont(new Font("Times New Roman", Font.BOLD, 18));

                    btnReserve.addActionListener(e -> {
                        Rezervare rezervare = new Rezervare(email, flightNumber, pret);
                        if (rezervare.verificareNumarLocuri(connection))
                        {
                        	if (rezervare.verificaExistentaRezervare(connection)) {
                            JOptionPane.showMessageDialog(frame, "You already have a reservation for this flight.", "Error", JOptionPane.WARNING_MESSAGE);
                        	} else {
                            // Salvează rezervarea dacă nu există
                        		if (rezervare.salveazaInBD(connection)) {
                        			String subiect = "Reservation Confirmation";
                                    String mesaj = "Dear Customer,\n\n" +
                                            "Your flight reservation has been successfully completed. Here are the details:\n" +
                                            "Flight Number: " + flightNumber + "\n" +
                                            "Departure: " + plecare + "\n" +
                                            "Arrival: " + destinatie + "\n" +
                                            "Date: " + dataZbor + "\n" +
                                            "Time: " + oraPlecare + "\n" +
                                            "Price: $" + pret + "\n\n" +
                                            "Thank you for choosing our service!";
                                    trimiteEmail(email, subiect, mesaj);
                                JOptionPane.showMessageDialog(frame, "Flight successfully reserved!");
                        		} else {
                                JOptionPane.showMessageDialog(frame, "Reservation failed!", "Error", JOptionPane.ERROR_MESSAGE);
                        		}
                            
                        	}
                        } else {
                        	JOptionPane.showMessageDialog(frame, "There are no available seats left. You cand try suggest the flight", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });


                    // Adăugăm butonul în interfață
                    frame.getContentPane().add(btnReserve);

                    

                } else {
                    JOptionPane.showMessageDialog(frame, "No flight data found!", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } else {
                JOptionPane.showMessageDialog(frame, "No client data found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error retrieving client data!", "Error", JOptionPane.ERROR_MESSAGE);
        } 
        frame.setVisible(true);
    }
    
    private void trimiteEmail(String emailDestinatar, String subiect, String mesaj) {
        String host = "smtp.gmail.com";
        String port = "587";
        String emailExpeditor = "komaromibeatriz@gmail.com"; // Înlocuiește cu adresa ta de e-mail
        String parolaExpeditor = "ztpx wmdk iycw ezln"; // Înlocuiește cu parola contului tău (folosește o aplicație cu parole generate)

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);

        Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(emailExpeditor, parolaExpeditor);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emailExpeditor));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailDestinatar));
            message.setSubject(subiect);
            message.setText(mesaj);

            Transport.send(message);
            JOptionPane.showMessageDialog(frame, "Email sent successfully to " + emailDestinatar, "Email Status", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to send email: " + e.getMessage(), "Email Status", JOptionPane.ERROR_MESSAGE);
        }
    }



    public JFrame getFrame() {
        return this.frame;
    }
}
