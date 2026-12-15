package Models.exceptions;


/*Levée par Acheteur.reserver() quand le lot dépasse la capacité restante du mois  */
public class CapaciteDepasseeException extends Exception {
    public CapaciteDepasseeException(String message) {
        super(message);
    }
}

