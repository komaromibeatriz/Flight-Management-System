package aproiect;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.time.*;

public class SuggestFlightUI {

    private JFrame suggestFrame;
    private JTextField dateField;
    private JComboBox<String> departureComboBox;
    private JComboBox<String> destinationComboBox;
    private HashMap<String, Integer> flightSuggestions;

    // Constructorul care primeste datele relevante despre sugestiile de zboruri
    public SuggestFlightUI(HashMap<String, Integer> flightSuggestions) {
        this.flightSuggestions = flightSuggestions;
        initialize();
    }

    // Initializam fereastra pentru sugerarea unui zbor
    private void initialize() {
        suggestFrame = new JFrame();
        suggestFrame.getContentPane().setBackground(new Color(1, 78, 118));
        suggestFrame.setBounds(300, 300, 500, 400);
        suggestFrame.getContentPane().setLayout(null);

        // ComboBox pentru selectia locului de plecare
        JLabel lblFrom = new JLabel("Leaving from:");
        lblFrom.setForeground(Color.WHITE);
        lblFrom.setBounds(50, 50, 150, 30);
        suggestFrame.getContentPane().add(lblFrom);

        departureComboBox = new JComboBox<>(new String[]{"Bucharest", "London", "Paris", "Rome", "Budapest"});
        departureComboBox.setBounds(200, 50, 200, 30);
        suggestFrame.getContentPane().add(departureComboBox);

        // ComboBox pentru selectia destinatiei
        JLabel lblTo = new JLabel("Going to:");
        lblTo.setForeground(Color.WHITE);
        lblTo.setBounds(50, 100, 150, 30);
        suggestFrame.getContentPane().add(lblTo);

        destinationComboBox = new JComboBox<>(new String[]{"Bucharest", "London", "Paris", "Rome", "Budapest"});
        destinationComboBox.setBounds(200, 100, 200, 30);
        suggestFrame.getContentPane().add(destinationComboBox);

        // Camp pentru selectarea datei zborului
        JLabel lblDate = new JLabel("Date (yyyy-MM-dd):");
        lblDate.setForeground(Color.WHITE);
        lblDate.setBounds(50, 150, 150, 30);
        suggestFrame.getContentPane().add(lblDate);

        dateField = new JTextField();
        dateField.setBounds(200, 150, 200, 30);
        suggestFrame.getContentPane().add(dateField);

        // Text explicativ despre cum sa sugerezi un zbor
        JLabel lblInfo = new JLabel("If 50 people suggest this flight, it will be created!");
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setBounds(50, 200, 400, 30);
        suggestFrame.getContentPane().add(lblInfo);

        // Buton pentru a inregistra zborul sugerat
        JButton btnSuggest = new JButton("Suggest Flight");
        btnSuggest.setBounds(150, 250, 150, 30);
        suggestFrame.getContentPane().add(btnSuggest);

        // Logica pentru a inregistra zborul sugerat si contoriza numarul de sugestii
        btnSuggest.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                suggestFlight();
            }
        });

        suggestFrame.setVisible(true);
    }

    // Functia care proceseaza sugerarea unui zbor
    private void suggestFlight() {
        String from = (String) departureComboBox.getSelectedItem();
        String to = (String) destinationComboBox.getSelectedItem();
        String date = dateField.getText();

        // Verifica daca locul de plecare este acelasi cu destinatia
        if (from.equals(to)) {
            JOptionPane.showMessageDialog(suggestFrame, "Departure and destination must be different!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String routeKey = from + "-" + to;

        // Inregistreaza sugestia si numara sugestiile
        flightSuggestions.put(routeKey, flightSuggestions.getOrDefault(routeKey, 0) + 1);

        // Daca numarul de sugestii ajunge la 50, cream un zbor
        if (flightSuggestions.get(routeKey) >= 50) {
            JOptionPane.showMessageDialog(suggestFrame, "The flight has been created!", "Flight Created", JOptionPane.INFORMATION_MESSAGE);
            // Adauga logica pentru a crea un nou zbor daca exista 50 de sugestii
            createNewFlight(from, to, date);
            flightSuggestions.remove(routeKey);  // Reseteaza contorul pentru acea ruta
        } else {
            JOptionPane.showMessageDialog(suggestFrame, 
                "Suggestion recorded! Current count: " + flightSuggestions.get(routeKey), 
                "Flight Suggested", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Functie pentru a crea un nou zbor dupa ce s-a ajuns la 50 de sugestii
    private void createNewFlight(String from, String to, String date) {
        // Crearea unui zbor fictiv pentru exemplu
//        Zbor newFlight = new Zbor("NEW" + System.currentTimeMillis(), from, to, LocalDate.parse(date), LocalTime.of(10, 0), 
//            new Avion("Generic Model", 180), 100, 2);

        // Ar trebui sa adaugi logica de adaugare a zborului la compania corecta si la lista de zboruri
        // De exemplu:
        // addFlight(newFlight);
    }
}
