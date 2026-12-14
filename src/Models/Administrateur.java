package Models;

public class Administrateur extends Utilisateur {

    public Administrateur(int id, String nom, String email, String motDePasse,
                          String telephone, String adresse) {
        super(id, nom, email, motDePasse, telephone, adresse);
        setActif(true); // le compte administrateur est actif d'office
    }

    public void validerCompte(Utilisateur u) {
        u.setActif(true);
        u.recevoirNotification("Votre compte a été validé. Vous pouvez vous connecter.");
    }

    public void suspendreCompte(Utilisateur u) {
        u.setActif(false);
        u.recevoirNotification("Votre compte a été suspendu par l'administrateur.");
    }

    @Override
    public String getRole() { return "Administrateur"; }
}
