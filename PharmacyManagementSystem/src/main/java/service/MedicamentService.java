package service;

import domain.Medicament;
import repository.MedicamentDBRepository;

import java.sql.SQLException;
import java.util.List;

public class MedicamentService {
    private final MedicamentDBRepository medicamentRepo;

    public MedicamentService(MedicamentDBRepository medicamentRepo) {
        this.medicamentRepo = medicamentRepo;
    }

    public void adaugaMedicament(Medicament m) throws SQLException {
        medicamentRepo.addMedicament(m);
    }

    public Medicament cautaDupaId(int id) {
        return medicamentRepo.findById(id);
    }

    public List<Medicament> getToate() {
        return medicamentRepo.findAll();
    }

    public void actualizeazaStoc(Medicament medicament, int cantitateComandata) throws SQLException {
        medicament.actualizeazaStoc(cantitateComandata);
        medicamentRepo.updateMedicament(medicament);
    }
}
