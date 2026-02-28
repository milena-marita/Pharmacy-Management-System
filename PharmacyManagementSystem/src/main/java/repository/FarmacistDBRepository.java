package repository;

import domain.Farmacist;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FarmacistDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/farmacisti.db";

    public FarmacistDBRepository() throws SQLException {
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
        String createSQL = "CREATE TABLE IF NOT EXISTS farmacisti (" +
                "idFarmacist INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nume TEXT NOT NULL)";
        try (Statement statement = connection.createStatement()) {
            statement.execute(createSQL);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului farmacisti", e);
        }
    }

    private void initData() throws SQLException {
        if (countFarmacisti() == 0) {
            addFarmacist(new Farmacist("farmacist1"));
            addFarmacist(new Farmacist("farmacist2"));
            addFarmacist(new Farmacist("farmacist3"));
        }
    }

    private int countFarmacisti() {
        String query = "SELECT COUNT(*) FROM farmacisti";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void addFarmacist(Farmacist farmacist) {
        String insertSQL = "INSERT INTO farmacisti (nume) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(insertSQL)) {
            ps.setString(1, farmacist.getNume());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adăugarea farmacistului", e);
        }
    }

    public List<Farmacist> findAll() {
        List<Farmacist> lista = new ArrayList<>();
        String query = "SELECT * FROM farmacisti";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String nume = rs.getString("nume");
                lista.add(new Farmacist(nume));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la obținerea farmacistilor", e);
        }
        return lista;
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
