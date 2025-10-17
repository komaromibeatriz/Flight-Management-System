package aproiect;

import javax.swing.SwingUtilities;
import java.util.*;
import java.time.*;

public class Main {
    public static void main(String[] args) {
    	 
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Creeaza obiectul de autentificare
                Autentificare autentificare = new Autentificare();

                // Deschide interfata grafica 
                new LoginUI(autentificare);
            }
        });
    }
}
