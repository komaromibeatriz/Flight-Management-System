package aproiect;
  
import java.awt.EventQueue;
import java.util.regex.Pattern;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class LoginUI {

    private JFrame frame;
    private JTextField textField; // textField pentru email
    private JPasswordField passwordField; // passwordField pentru parola
    private Autentificare autentificare; // obiect Autentificare
    Client utilizatorLogat;

    //Launch the application.
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {  
                try {
                    Autentificare autentificare = new Autentificare(); // initalizarea clasa Autentificare
                    LoginUI window = new LoginUI(autentificare); // transmiterea obiectului catre LoginUI
                    window.frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    //Constructorul clasei LoginUI.
    public LoginUI(Autentificare autentificare) {
        this.autentificare = autentificare; 
        initialize();
    }

    // initializarea frame-ului
    private void initialize() {
        frame = new JFrame();
        frame.getContentPane().setBackground(new Color(1, 78, 118));
        frame.setBounds(100, 100, 677, 570);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(null);

        JLabel lblNewLabel = new JLabel("Email");
        lblNewLabel.setForeground(SystemColor.inactiveCaptionBorder);
        lblNewLabel.setFont(new Font("Times New Roman", Font.BOLD, 17));
        lblNewLabel.setBounds(291, 231, 49, 36);
        frame.getContentPane().add(lblNewLabel);

        JLabel lblParola = new JLabel("Password");
        lblParola.setForeground(SystemColor.inactiveCaptionBorder);
        lblParola.setFont(new Font("Times New Roman", Font.BOLD, 17));
        lblParola.setBounds(284, 308, 76, 36);
        frame.getContentPane().add(lblParola);

        textField = new JTextField();
        textField.setBounds(221, 263, 179, 25);
        frame.getContentPane().add(textField);
        textField.setColumns(10);

        passwordField = new JPasswordField();
        passwordField.setBounds(221, 346, 179, 25);
        frame.getContentPane().add(passwordField);

        JLabel lblAutentification = new JLabel("AUTHENTIFICATION");
        lblAutentification.setForeground(SystemColor.inactiveCaptionBorder);
        lblAutentification.setFont(new Font("Times New Roman", Font.BOLD, 17));
        lblAutentification.setBounds(232, 200, 179, 36);
        frame.getContentPane().add(lblAutentification);

        JLabel lblReserveAFlight = new JLabel("RESERVE A FLIGHT");
        lblReserveAFlight.setForeground(SystemColor.inactiveCaptionBorder);
        lblReserveAFlight.setFont(new Font("Cascadia Code", Font.BOLD, 25));
        lblReserveAFlight.setBounds(192, 20, 264, 48);
        frame.getContentPane().add(lblReserveAFlight);

        JLabel lblLoginOrCreate = new JLabel("Login or create your own account");
        lblLoginOrCreate.setForeground(SystemColor.inactiveCaptionBorder);
        lblLoginOrCreate.setFont(new Font("Times New Roman", Font.BOLD, 17));
        lblLoginOrCreate.setBounds(192, 164, 264, 36);
        frame.getContentPane().add(lblLoginOrCreate);
        
        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/aproiect/images/avion.png"));
        Image scaledImage = originalIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH); // Redimensionare la 80x80
        ImageIcon scaledIcon = new ImageIcon(scaledImage);

        JLabel airplaneLabel1 = new JLabel(scaledIcon);
        airplaneLabel1.setBounds(50, 30, 80, 80); 
        frame.getContentPane().add(airplaneLabel1);
        
        JLabel airplaneLabel2 = new JLabel(scaledIcon);
        airplaneLabel2.setBounds(500, 30, 80, 80); 
        frame.getContentPane().add(airplaneLabel2);
        
        // Buton de LOG IN
        JButton btnLogin = new JButton("LOG IN");
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        btnLogin.setBounds(259, 404, 115, 36);
        frame.getContentPane().add(btnLogin);

        // Buton de SIGN UP
        JButton btnSignUp = new JButton("SIGN UP");
        btnSignUp.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleSignup();
            }
        });
        btnSignUp.setBounds(259, 450, 115, 36);
        frame.getContentPane().add(btnSignUp);
    }

    //Logica pentru autentificare
    private void handleLogin() {
        String email = textField.getText();
        String password = new String(passwordField.getPassword());
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(frame, "Invalid email format!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (autentificare.login(email, password)) {
            // setarea email-ului logat 
            Client.setLoggedInEmail(email);
            
            
            JOptionPane.showMessageDialog(frame, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);

            // inchiderea ferestrei curente 
            frame.dispose();

            // deschiderea urmatorului ecran pentru cautarea unui zbor : ZborUI
            EventQueue.invokeLater(() -> {
                try {
                    ZborUI zborUI = new ZborUI();
                    zborUI.getFrame().setVisible(true); // Deschide fereastra ZborUI
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } else {
            JOptionPane.showMessageDialog(frame, "Invalid email or password!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidEmail(String email) {
        // Expresie regulata pentru un email valid
        String emailRegex = "^[\\w-\\.+]*[\\w-\\.]\\@([\\w]+\\.)+[\\w]+[\\w]$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    //Logica pentru creare cont (SIGN UP).
    private void handleSignup() {
        String email = textField.getText();
        String password = new String(passwordField.getPassword());
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(frame, "Invalid email format!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Verificare daca exista deja contul si afisarea unui mesaj
        if (autentificare.signup(email, password)) {
            JOptionPane.showMessageDialog(frame, "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(frame, "Email already exists!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
