package repository;

import domain.Medicament;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/medicamente.db";

    public MedicamentDBRepository() throws SQLException {
        openConnection();
        createTable();
        initData();
    }

    private void openConnection() throws SQLException {
        SQLiteDataSource ds = new SQLiteDataSource();
        ds.setUrl(DB_URL);
        if (connection == null || connection.isClosed()) {
            connection = ds.getConnection();
        }
    }

    private void createTable() {
        String createSQL = "CREATE TABLE IF NOT EXISTS medicamente (" +
                "idMedicament INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "denumire TEXT NOT NULL, " +
                "cantitate INTEGER NOT NULL);";
        try (Statement createStatement = connection.createStatement()) {
            createStatement.execute(createSQL);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului medicamente", e);
        }
    }

    private void initData() throws SQLException {
        if (countMedicamente() == 0) {
            addMedicament(new Medicament("Paracetamol", 10));
            addMedicament(new Medicament("Alprazolam", 20));
            addMedicament(new Medicament("Brufen", 25));
            addMedicament(new Medicament("Xyzal", 2));
            addMedicament(new Medicament("Aerius", 30));
        }
    }

    private int countMedicamente() {
        String countQuery = "SELECT COUNT(*) FROM medicamente";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(countQuery)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void addMedicament(Medicament m) throws SQLException {
        String sql = "INSERT INTO medicamente (denumire, cantitate) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, m.getDenumire());
            ps.setInt(2, m.getCantitate());
            ps.executeUpdate();
        }
    }

    public Medicament findById(int id) {
        String query = "SELECT * FROM medicamente WHERE idMedicament = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Medicament medicament = new Medicament(rs.getString("denumire"), rs.getInt("cantitate"));
                medicament.setId(rs.getInt("idMedicament"));
                return medicament;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Medicament> findAll() {
        List<Medicament> medicamente = new ArrayList<>();
        String query = "SELECT * FROM medicamente";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                Medicament medicament = new Medicament(resultSet.getString("denumire"), resultSet.getInt("cantitate"));
                medicament.setId(resultSet.getInt("idMedicament"));
                medicamente.add(medicament);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la obținerea medicamentelor din baza de date", e);
        }
        return medicamente;
    }

    public void updateMedicament(Medicament medicament) {
        String query = "UPDATE medicamente SET denumire = ?, cantitate = ? WHERE idMedicament = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, medicament.getDenumire());
            statement.setInt(2, medicament.getCantitate());
            statement.setInt(3, medicament.getId());
            int rows = statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea medicamentului în baza de date", e);
        }
    }

    public void closeConnection() {
        if (connection != null)
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("Eroare la închiderea conexiunii: " + e.getMessage());
            }
    }
}
