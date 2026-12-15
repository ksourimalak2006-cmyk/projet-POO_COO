package Controller;

import Models.Dechets.Dechet;
import Models.Dechets.DechetOrganique;
import Models.Dechets.DechetRecyclable;
import Models.Notification;
import Models.Utilisateur;
import Models.enums.QualiteTri;
import Models.enums.StatutAnnonce;
import Models.enums.TypeOrganique;
import Models.enums.TypeRecyclable;
import Models.exceptions.PoidsInvalideException;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Petites fonctions partagées par les contrôleurs. */
public final class Outils {

    private Outils() {}

    // ---------- Libellés d'affichage ----------
    private static String capitaliser(String nomEnum) {
        if (nomEnum.equals("METAL")) return "Métal";
        if (nomEnum.equals("MELANGE")) return "Mélange";
        return nomEnum.charAt(0) + nomEnum.substring(1).toLowerCase();
    }

    public static String typeDe(Dechet d) {
        if (d instanceof DechetRecyclable) {
            return capitaliser(((DechetRecyclable) d).getTypeRecyclable().name());
        }
        return capitaliser(((DechetOrganique) d).getTypeOrganique().name());
    }

    public static String qualiteDe(Dechet d) {
        return capitaliser(d.getQualiteTri().name());
    }

    public static String statutDe(StatutAnnonce s) {
        switch (s) {
            case PUBLIEE: return "Publiée";
            case RESERVEE: return "Réservée";
            case COLLECTEE: return "Collectée";
            default: return "Annulée";
        }
    }

    // ---------- Texte (ComboBox) -> enum ----------
    private static String normaliser(String libelle) {
        return libelle.trim().toUpperCase().replace("É", "E");
    }

    /** Renvoie un TypeRecyclable ou un TypeOrganique, ou null. */
    public static Enum<?> parseType(String libelle) {
        if (libelle == null) return null;
        String n = normaliser(libelle);
        try { return TypeRecyclable.valueOf(n); } catch (IllegalArgumentException ignore) { }
        try { return TypeOrganique.valueOf(n); } catch (IllegalArgumentException ignore) { }
        return null;
    }

    public static QualiteTri parseQualite(String libelle) {
        if (libelle == null) return null;
        try { return QualiteTri.valueOf(normaliser(libelle)); }
        catch (IllegalArgumentException e) { return null; }
    }

    public static Dechet creerDechet(int id, double poids, QualiteTri qualite,
                                     LocalDate date, Enum<?> type) throws PoidsInvalideException {
        if (type instanceof TypeRecyclable) {
            return new DechetRecyclable(id, poids, qualite, date, (TypeRecyclable) type);
        }
        return new DechetOrganique(id, poids, qualite, date, (TypeOrganique) type);
    }

    public static String consignes(Enum<?> type) {
        if (type instanceof TypeRecyclable) return ((TypeRecyclable) type).getConsignesTri();
        if (type instanceof TypeOrganique) return ((TypeOrganique) type).getConsignesTri();
        return "";
    }

    public static double parseDouble(String texte) throws NumberFormatException {
        return Double.parseDouble(texte.trim().replace(',', '.'));
    }

    // ---------- Boîtes de dialogue ----------
    public static void info(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void afficherNotifications(Utilisateur u) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        for (Notification n : u.getNotifications()) {
            sb.append(n.isLue() ? "   " : "● ")
                    .append(n.getDate().format(f)).append(" — ")
                    .append(n.getMessage()).append("\n");
            n.marquerLue();
        }
        if (sb.length() == 0) sb.append("Aucune notification.");

        TextArea zone = new TextArea(sb.toString());
        zone.setEditable(false);
        zone.setWrapText(true);
        zone.setPrefSize(480, 260);

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Notifications");
        a.setHeaderText(null);
        a.getDialogPane().setContent(zone);
        a.showAndWait();
    }
}