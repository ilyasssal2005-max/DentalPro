package ma.dentalPro.repository.mySql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.dentalPro.domain.DossierMedical;
import ma.dentalPro.repository.api.DossierMedicalRepo;
import ma.dentalPro.repository.jdbc.JdbcUtil;
import ma.dentalPro.repository.jdbc.RowMappers;
import ma.dentalPro.shared.RepositoryException;

public class DossierMedicalRepoImpl implements DossierMedicalRepo {

    private static final String SELECT_COLUMNS =
            "id_dossier, patient_id, medecin_traitant_id, date_creation, groupe_sanguin, observations_generales";

    private final Connection connection;

    public DossierMedicalRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<DossierMedical> findAll() {
        var sql = "SELECT " + SELECT_COLUMNS + " FROM dossiers_medicaux ORDER BY id_dossier";
        var liste = new ArrayList<DossierMedical>();
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                liste.add(RowMappers.toDossier(resultSet));
            }
            return liste;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la lecture des dossiers médicaux", e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public DossierMedical findById(Long identity) {
        if (identity == null) {
            return null;
        }
        var sql = "SELECT " + SELECT_COLUMNS + " FROM dossiers_medicaux WHERE id_dossier = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, identity);
            resultSet = statement.executeQuery();
            return resultSet.next() ? RowMappers.toDossier(resultSet) : null;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la recherche du dossier " + identity, e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public DossierMedical findByPatientId(Long patientId) {
        if (patientId == null) {
            return null;
        }
        var sql = "SELECT " + SELECT_COLUMNS + " FROM dossiers_medicaux WHERE patient_id = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, patientId);
            resultSet = statement.executeQuery();
            return resultSet.next() ? RowMappers.toDossier(resultSet) : null;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la recherche du dossier du patient " + patientId, e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public DossierMedical save(DossierMedical newElement) {
        if (newElement == null) {
            throw new IllegalArgumentException("Le dossier à enregistrer ne peut pas être null");
        }
        var dateCreation = newElement.getDateCreation() == null
                ? LocalDate.now()
                : newElement.getDateCreation();
        var sql = "INSERT INTO dossiers_medicaux "
                + "(patient_id, medecin_traitant_id, date_creation, groupe_sanguin, observations_generales) "
                + "VALUES (?, ?, ?, ?, ?)";
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;
        try {
            statement = JdbcUtil.prepareStatement(
                    connection, sql, true,
                    newElement.getPatientId(),
                    newElement.getMedecinTraitantId(),
                    dateCreation,
                    newElement.getGroupeSanguin(),
                    newElement.getObservationsGenerales()
            );
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Ajout du dossier médical", affectedRows);
            if (affectedRows == 0) {
                throw new RepositoryException("Aucun dossier n'a été ajouté");
            }
            generatedKeys = statement.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new RepositoryException("MySQL n'a retourné aucun identifiant de dossier");
            }
            newElement.setIdDossier(generatedKeys.getLong(1));
            newElement.setDateCreation(dateCreation);
            return newElement;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant l'enregistrement du dossier médical", e);
        } finally {
            JdbcUtil.closeResource(generatedKeys);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean update(DossierMedical newValuesElement) {
        if (newValuesElement == null || newValuesElement.getIdDossier() == null) {
            return false;
        }
        var sql = "UPDATE dossiers_medicaux SET medecin_traitant_id = ?, groupe_sanguin = ?, "
                + "observations_generales = ? WHERE id_dossier = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(
                    connection, sql, false,
                    newValuesElement.getMedecinTraitantId(),
                    newValuesElement.getGroupeSanguin(),
                    newValuesElement.getObservationsGenerales(),
                    newValuesElement.getIdDossier()
            );
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Modification du dossier médical", affectedRows);
            return affectedRows > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException(
                    "Erreur pendant la modification du dossier " + newValuesElement.getIdDossier(), e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean delete(DossierMedical element) {
        return element != null && deleteById(element.getIdDossier());
    }

    @Override
    public boolean deleteById(Long identity) {
        if (identity == null) {
            return false;
        }
        var sql = "DELETE FROM dossiers_medicaux WHERE id_dossier = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, identity);
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Suppression du dossier médical", affectedRows);
            return affectedRows > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la suppression du dossier " + identity, e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }
}