package ma.dentalPro.repository.jdbc;

import ma.dentalPro.domain.Antecedent;
import ma.dentalPro.domain.CategorieAntecedent;
import ma.dentalPro.domain.DossierMedical;
import java.sql.ResultSet;
import java.sql.SQLException;
import ma.dentalPro.domain.Patient;

/**
 * Centralise les fonctions qui transforment une ligne SQL en objet métier.
 * Les futurs mappings Consultation, RendezVous et autres entités seront ajoutés ici.
 */
public final class RowMappers {

    private RowMappers() {
    }

    public static Patient toPatient(ResultSet resultSet) throws SQLException {
        var date = resultSet.getDate("date_naissance");
        return new Patient(
                resultSet.getLong("id_patient"),
                resultSet.getString("nom"),
                resultSet.getString("prenom"),
                resultSet.getString("telephone"),
                resultSet.getString("email"),
                resultSet.getString("adresse"),
                date == null ? null : date.toLocalDate()
        );
    }
    public static DossierMedical toDossier(ResultSet resultSet) throws SQLException {
        var dateCreation = resultSet.getDate("date_creation");
        return new DossierMedical(
                resultSet.getLong("id_dossier"),
                resultSet.getLong("patient_id"),
                resultSet.getObject("medecin_traitant_id", Long.class),
                dateCreation == null ? null : dateCreation.toLocalDate(),
                resultSet.getString("groupe_sanguin"),
                resultSet.getString("observations_generales")
        );
    }
    public static Antecedent toAntecedent(ResultSet resultSet) throws SQLException {
        return new Antecedent(
                resultSet.getLong("id_antecedent"),
                resultSet.getLong("patient_id"),
                CategorieAntecedent.valueOf(resultSet.getString("categorie")),
                resultSet.getString("type")
        );
    }
}
