package service;

import domain.Comanda;
import repository.ComandaDBRepository;

import java.util.List;

public class ComandaService {
    private final ComandaDBRepository repo;

    public ComandaService(ComandaDBRepository repo) {
        this.repo = repo;
    }

    public void adaugaComanda(Comanda comanda, String sectie) {
        repo.adaugaComanda(comanda, sectie);
    }

    public List<Comanda> getComenziNeonorate() {
        return repo.getComenziNeonorate();
    }

    public List<Comanda> getComenziNeonoratePeSectie(String sectie) {
        return repo.getComenziNeonoratePeSectie(sectie);
    }

    public void onoreazaComanda(int idComanda) {
        repo.onoreazaComanda(idComanda);
        repo.stergeComanda(idComanda);
    }

}
