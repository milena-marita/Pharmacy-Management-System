package service;

import domain.Farmacist;
import repository.FarmacistDBRepository;

import java.util.List;

public class FarmacistService {
    private final FarmacistDBRepository repo;

    public FarmacistService(FarmacistDBRepository repo) {
        this.repo = repo;
    }

    public void addFarmacist(Farmacist f) {
        repo.addFarmacist(f);
    }

    public List<Farmacist> getTotiFarmacistii() {
        return repo.findAll();
    }
}
