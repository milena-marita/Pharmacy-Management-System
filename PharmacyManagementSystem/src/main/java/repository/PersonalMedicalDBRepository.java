package repository;

import domain.PersonalMedical;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonalMedicalDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/personal.db";

    public PersonalMedicalDBRepository() throws SQLException {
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
        String sql = "CREATE TABLE IF NOT EXISTS personal (" +
                "idPersonal INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nume TEXT NOT NULL, " +
                "sectie TEXT NOT NULL)";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului personal", e);
        }
    }

    private void initData() throws SQLException {
        if (countPersonal() == 0) {
            adaugaPersonal(new PersonalMedical("doctor1", "chirurgie"));
            adaugaPersonal(new PersonalMedical("asistenta1", "cardiologie"));
        }
    }

    private int countPersonal() {
        String sql = "SELECT COUNT(*) FROM personal";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void adaugaPersonal(PersonalMedical p) {
        String sql = "INSERT INTO personal (nume, sectie) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, p.getNume());
            ps.setString(2, p.getSectie());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adăugarea personalului medical", e);
        }
    }

    public List<PersonalMedical> getAll() {
        List<PersonalMedical> lista = new ArrayList<>();
        String sql = "SELECT * FROM personal";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new PersonalMedical(rs.getString("nume"), rs.getString("sectie")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la obținerea personalului medical", e);
        }
        return lista;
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
