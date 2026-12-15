package Models;

import java.time.LocalDateTime;

public class Notification {

    // Les attributs
    private String message;
    private LocalDateTime date;
    private boolean lue;

    // Le constructeur
    public Notification(String message) {
        this.message = message;
        this.date = LocalDateTime.now();
        this.lue = false;
    }

    // Marquer la notification comme lue
    public void marquerLue() {
        this.lue = true;
    }

    // Getters
    public String getMessage() {
        return message;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean isLue() {
        return lue;
    }
}