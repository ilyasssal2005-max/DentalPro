package ma.dentalPro.repository.mySql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ma.dentalPro.domain.Antecedent;
import ma.dentalPro.repository.api.AntecedentRepo;
import ma.dentalPro.repository.jdbc.JdbcUtil;
import ma.dentalPro.repository.jdbc.RowMappers;
import ma.dentalPro.shared.RepositoryException;

public class AntecedentRepoImpl implements AntecedentRepo {

    private static final String SELECT_COLUMNS = "id_antecedent, patient_id, categorie, type";

    private final Connection connection;

    public AntecedentRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Antecedent> findAll() {
        return lire("SELECT " + SELECT_COLUMNS + " FROM antecedents ORDER BY id_antecedent",
                "Erreur pendant la lecture des antécédents");
    }

    @Override
    public List<Antecedent> findByPatientId(Long patientId) {
        if (patientId == null) {
            return new ArrayList<>();
        }
        return lire("SELECT " + SELECT_COLUMNS + " FROM antecedents WHERE patient_id = ? ORDER BY id_antecedent",
                "Erreur pendant la lecture des antécédents du patient " + patientId, patientId);
    }

    @Override
    public Antecedent findById(Long identity) {
        if (identity == null) {
            return null;
        }
        var liste = lire("SELECT " + SELECT_COLUMNS + " FROM antecedents WHERE id_antecedent = ?",
                "Erreur pendant la recherche de l'antécédent " + identity, identity);
        return liste.isEmpty() ? null : liste.get(0);
    }

    @Override
    public Antecedent save(Antecedent newElement) {
        if (newElement == null) {
            throw new IllegalArgumentException("L'antécédent à enregistrer ne peut pas être null");
        }
        var sql = "INSERT INTO antecedents (patient_id, categorie, type) VALUES (?, ?, ?)";
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;
        try {
            statement = JdbcUtil.prepareStatement(
                    connection, sql, true,
                    newElement.getPatientId(),
                    newElement.getCategorie().name(),
                    newElement.getType()
            );
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Ajout de l'antécédent", affectedRows);
            if (affectedRows == 0) {
                throw new RepositoryException("Aucun antécédent n'a été ajouté");
            }
            generatedKeys = statement.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new RepositoryException("MySQL n'a retourné aucun identifiant d'antécédent");
            }
            newElement.setIdAntecedent(generatedKeys.getLong(1));
            return newElement;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant l'enregistrement de l'antécédent", e);
        } finally {
            JdbcUtil.closeResource(generatedKeys);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean update(Antecedent newValuesElement) {
        if (newValuesElement == null || newValuesElement.getIdAntecedent() == null) {
            return false;
        }
        var sql = "UPDATE antecedents SET categorie = ?, type = ? WHERE id_antecedent = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(
                    connection, sql, false,
                    newValuesElement.getCategorie().name(),
                    newValuesElement.getType(),
                    newValuesElement.getIdAntecedent()
            );
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Modification de l'antécédent", affectedRows);
            return affectedRows > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException(
                    "Erreur pendant la modification de l'antécédent " + newValuesElement.getIdAntecedent(), e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean delete(Antecedent element) {
        return element != null && deleteById(element.getIdAntecedent());
    }

    @Override
    public boolean deleteById(Long identity) {
        if (identity == null) {
            return false;
        }
        var sql = "DELETE FROM antecedents WHERE id_antecedent = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, identity);
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Suppression de l'antécédent", affectedRows);
            return affectedRows > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la suppression de l'antécédent " + identity, e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    // Exécute un SELECT et transforme chaque ligne en Antécédent (évite de répéter le même bloc)
    private List<Antecedent> lire(String sql, String messageErreur, Object... parametres) {
        var liste = new ArrayList<Antecedent>();
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, parametres);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                liste.add(RowMappers.toAntecedent(resultSet));
            }
            return liste;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException(messageErreur, e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }
}