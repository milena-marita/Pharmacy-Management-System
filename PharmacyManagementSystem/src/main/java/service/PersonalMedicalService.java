package service;

import domain.PersonalMedical;
import repository.PersonalMedicalDBRepository;

import java.util.List;

public class PersonalMedicalService {
    private final PersonalMedicalDBRepository repo;

    public PersonalMedicalService(PersonalMedicalDBRepository repo) {
        this.repo = repo;
    }

    public void adaugaPersonal(PersonalMedical p) {
        repo.adaugaPersonal(p);
    }

    public List<PersonalMedical> getTotPersonalul() {
        return repo.getAll();
    }
}
