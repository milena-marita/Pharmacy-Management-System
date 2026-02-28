package domain;

import java.time.LocalDateTime;

public class Comanda {
    private int idComanda;
    private int idMedicament;
    private int cantitate;
    private LocalDateTime dataOra;
    private boolean onorata;
    private String sectie;

    // Constructor standard (fără secție)
    public Comanda(int idMedicament, int cantitate) {
        this.idMedicament = idMedicament;
        this.cantitate = cantitate;
        this.dataOra = LocalDateTime.now();
        this.onorata = false;
    }

    // Constructor extins cu secție
    public Comanda(int idMedicament, int cantitate, String sectie) {
        this.idMedicament = idMedicament;
        this.cantitate = cantitate;
        this.sectie = sectie;
        this.dataOra = LocalDateTime.now();
        this.onorata = false;
    }

    public int getIdComanda() {
        return idComanda;
    }

    public void setIdComanda(int idComanda) {
        this.idComanda = idComanda;
    }

    public int getIdMedicament() {
        return idMedicament;
    }

    public void setIdMedicament(int idMedicament) {
        this.idMedicament = idMedicament;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    public LocalDateTime getDataOra() {
        return dataOra;
    }

    public void setDataOra(LocalDateTime dataOra) {
        this.dataOra = dataOra;
    }

    public boolean isOnorata() {
        return onorata;
    }

    public void setOnorata(boolean onorata) {
        this.onorata = onorata;
    }

    public String getSectie() {
        return sectie;
    }

    public void setSectie(String sectie) {
        this.sectie = sectie;
    }

    @Override
    public String toString() {
        return "Comanda{" +
                "idComanda=" + idComanda +
                ", idMedicament=" + idMedicament +
                ", cantitate=" + cantitate +
                ", dataOra=" + dataOra +
                ", onorata=" + onorata +
                ", sectie='" + sectie + '\'' +
                '}';
    }
}
