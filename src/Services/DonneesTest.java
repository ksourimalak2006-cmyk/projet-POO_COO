package Services;

import java.time.LocalDate;
import Models.*;
import Models.enums.*;
import Models.Dechets.*;
import Models.exceptions.PoidsInvalideException;
import Services.GestionnaireCentral;

public class DonneesTest {

    public static void charger(GestionnaireCentral gestionnaire) throws PoidsInvalideException {

        // Création des acheteurs
        Acheteur acheteur1 = new Acheteur(
                1,
                "Ahmed",
                "ahmed@gmail.com",
                "1234",
                "22111222",
                "Tunis",
                TypeAcheteur.RECYCLAGE,
                500
        );

        Acheteur acheteur2 = new Acheteur(
                2,
                "Sara",
                "sara@gmail.com",
                "1234",
                "22333444",
                "Ariana",
                TypeAcheteur.COMPOSTAGE,
                300
        );

        // Création des producteurs
        Producteur producteur1 = new Producteur(
                3,
                "Restaurant Eco",
                "eco@gmail.com",
                "1234",
                "55444555",
                "Carthage",
                TypeProducteur.RESTAURANT
        );

        // Création des déchets
        Dechet recyclable = new DechetRecyclable(
                1,
                20,
                QualiteTri.PARFAIT,
                LocalDate.now(),
                TypeRecyclable.CARTON
        );

        Dechet organique = new DechetOrganique(
                2,
                15,
                QualiteTri.PARFAIT,
                LocalDate.now(),
                TypeOrganique.ALIMENTAIRE
        );

        // Création des annonces
        Annonce annonce1 = new Annonce(
                 producteur1, recyclable
        );

        Annonce annonce2 = new Annonce(
                 producteur1, organique
        );

        // Ajout au gestionnaire central
        gestionnaire.ajouterUtilisateur(acheteur1);
        gestionnaire.ajouterUtilisateur(acheteur2);
        gestionnaire.ajouterUtilisateur(producteur1);

        gestionnaire.ajouterAnnonce(annonce1);
        gestionnaire.ajouterAnnonce(annonce2);

        System.out.println("Jeu de données chargé !");
    }
}

