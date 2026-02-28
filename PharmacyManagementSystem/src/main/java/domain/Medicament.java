package domain;

public class Medicament {
    private int id;
    private String denumire;
    private int cantitate;

    public Medicament(String denumire, int cantitate) {
        this.denumire = denumire;
        this.cantitate = cantitate;
    }

    public String getDenumire() {
        return denumire;
    }

    public int getId() {
        return id;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    @Override
    public String toString() {
        return "Medicament{" +
                "id=" + id +
                ", denumire='" + denumire + '\'' +
                ", cantitate=" + cantitate +
                '}';
    }

    public void actualizeazaStoc(int cantitateComandata) {
        this.cantitate -= cantitateComandata;
        if (this.cantitate < 0) this.cantitate = 0;
    }

}
