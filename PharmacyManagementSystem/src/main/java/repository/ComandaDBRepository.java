package repository;

import domain.Comanda;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComandaDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/comenzi.db";

    public ComandaDBRepository() throws SQLException {
        openConnection();
        createTable();
    }

    private void openConnection() throws SQLException {
        SQLiteDataSource ds = new SQLiteDataSource();
        ds.setUrl(DB_URL);
        if (connection == null || connection.isClosed()) {
            connection = ds.getConnection();
        }
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS comenzi (" +
                "idComanda INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idMedicament INTEGER NOT NULL, " +
                "cantitate INTEGER NOT NULL, " +
                "dataOra TEXT NOT NULL, " +
                "onorata INTEGER NOT NULL, " +
                "sectie TEXT)";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului comenzi", e);
        }
    }

    public void adaugaComanda(Comanda comanda, String sectie) {
        String sql = "INSERT INTO comenzi (idMedicament, cantitate, dataOra, onorata, sectie) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, comanda.getIdMedicament());
            ps.setInt(2, comanda.getCantitate());
            ps.setString(3, comanda.getDataOra().toString());
            ps.setInt(4, comanda.isOnorata() ? 1 : 0);
            ps.setString(5, sectie);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adăugarea comenzii", e);
        }
    }

    public List<Comanda> getComenziNeonorate() {
        List<Comanda> comenzi = new ArrayList<>();
        String sql = "SELECT * FROM comenzi WHERE onorata = 0 ORDER BY dataOra";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Comanda c = new Comanda(rs.getInt("idMedicament"), rs.getInt("cantitate"));
                c.setIdComanda(rs.getInt("idComanda"));
                c.setDataOra(LocalDateTime.parse(rs.getString("dataOra")));
                c.setOnorata(rs.getInt("onorata") == 1);
                c.setSectie(rs.getString("sectie"));
                comenzi.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la citirea comenzilor", e);
        }
        return comenzi;
    }

    public List<Comanda> getComenziNeonoratePeSectie(String sectie) {
        List<Comanda> comenzi = new ArrayList<>();
        String sql = "SELECT * FROM comenzi WHERE onorata = 0 AND sectie = ? ORDER BY dataOra";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, sectie);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Comanda c = new Comanda(rs.getInt("idMedicament"), rs.getInt("cantitate"));
                c.setIdComanda(rs.getInt("idComanda"));
                c.setDataOra(LocalDateTime.parse(rs.getString("dataOra")));
                c.setOnorata(rs.getInt("onorata") == 1);
                c.setSectie(rs.getString("sectie"));
                comenzi.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la citirea comenzilor pe secție", e);
        }
        return comenzi;
    }

    public void onoreazaComanda(int idComanda) {
        String sql = "UPDATE comenzi SET onorata = 1 WHERE idComanda = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idComanda);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la onorarea comenzii", e);
        }
    }

    public void stergeComanda(int idComanda) {
        String sql = "DELETE FROM comenzi WHERE idComanda = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idComanda);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la ștergerea comenzii", e);
        }
    }

    public void closeConnection() {
        try {
            if (connection != null)
                connection.close();
        } catch (SQLException e) {
            System.out.println("Eroare la închiderea conexiunii: " + e.getMessage());
        }
    }
}
