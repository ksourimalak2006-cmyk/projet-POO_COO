package Services;

import Models.Acheteur;
import Models.Producteur;
import Models.Utilisateur;
import Models.enums.TypeAcheteur;
import Models.enums.TypeProducteur;

import java.util.List;
import java.util.regex.Pattern;

public class AuthService {

    public static class AuthException extends Exception {
        public AuthException(String message) { super(message); }
    }

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEPHONE = Pattern.compile("^[0-9 +]{8,15}$");

    private final List<Utilisateur> utilisateurs;   // la liste du gestionnaire central
    private int prochainId;

    public AuthService(List<Utilisateur> utilisateurs) {
        this.utilisateurs = utilisateurs;
        int max = 0;
        for (Utilisateur u : utilisateurs) max = Math.max(max, u.getId());
        this.prochainId = max + 1;
    }

    // ---------- Connexion ----------
    public Utilisateur authentifier(String email, String mdp) throws AuthException {
        if (email == null || email.trim().isEmpty() || mdp == null || mdp.isEmpty()) {
            throw new AuthException("Veuillez saisir votre e-mail et votre mot de passe.");
        }
        Utilisateur u = trouverParEmail(email);
        if (u == null || !u.motDePasseCorrect(mdp)) {
            throw new AuthException("Identifiants incorrects.");
        }
        if (!u.seConnecter(email, mdp)) {
            throw new AuthException("Votre compte est en attente de validation (ou suspendu) par l'administrateur.");
        }
        return u;
    }

    // ---------- Inscription ----------
    public Producteur inscrireProducteur(String nom, String email, String mdp, String telephone,
                                         String adresse, TypeProducteur type) throws AuthException {
        verifierChampsCommuns(nom, email, mdp, telephone, adresse);
        if (type == null) throw new AuthException("Veuillez choisir votre catégorie.");
        Producteur p = new Producteur(prochainId++, nom.trim(), email, mdp, telephone.trim(), adresse.trim(), type);
        utilisateurs.add(p);
        return p;
    }

    public Acheteur inscrireAcheteur(String nom, String email, String mdp, String telephone,
                                     String adresse, TypeAcheteur type,
                                     double capaciteMensuelle) throws AuthException {
        verifierChampsCommuns(nom, email, mdp, telephone, adresse);
        if (type == null) throw new AuthException("Veuillez choisir votre catégorie.");
        if (capaciteMensuelle <= 0) throw new AuthException("La capacité mensuelle doit être positive.");
        Acheteur a = new Acheteur(prochainId++, nom.trim(), email, mdp, telephone.trim(), adresse.trim(), type, capaciteMensuelle);
        utilisateurs.add(a);
        return a;
    }

    // ---------- Utilitaires ----------
    public Utilisateur trouverParEmail(String email) {
        if (email == null) return null;
        for (Utilisateur u : utilisateurs) {
            if (u.emailCorrect(email)) return u;
        }
        return null;
    }

    private void verifierChampsCommuns(String nom, String email, String mdp,
                                       String telephone, String adresse) throws AuthException {
        if (nom == null || nom.trim().isEmpty()) throw new AuthException("Le nom est obligatoire.");
        if (email == null || !EMAIL.matcher(email.trim()).matches()) throw new AuthException("Adresse e-mail invalide.");
        if (trouverParEmail(email) != null) throw new AuthException("Cette adresse e-mail est déjà utilisée."); // RG02
        if (mdp == null || mdp.length() < 6) throw new AuthException("Le mot de passe doit contenir au moins 6 caractères.");
        if (telephone == null || !TELEPHONE.matcher(telephone.trim()).matches()) throw new AuthException("Numéro de téléphone invalide.");
        if (adresse == null || adresse.trim().isEmpty()) throw new AuthException("L'adresse est obligatoire.");
    }
}

