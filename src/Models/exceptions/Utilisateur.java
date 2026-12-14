package Models.exceptions;

import javax.management.Notification;
import java.util.ArrayList;
import java.util.List;

public class Utilisateur {
    private final int id;
    private String nom;
    private final String email;
    private String motDePasse;          // sans getter
    private String telephone;
    private String adresse;
    private boolean actif;             //needs validation
    private final List<Notification> notifications = new ArrayList<>();

}
