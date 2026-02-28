package domain;

public class PersonalMedical {
    private String nume;
    private String sectie;

    public PersonalMedical(String nume, String sectie) {
        this.nume = nume;
        this.sectie = sectie;
    }

    public String getNume() {
        return nume;
    }

    public String getSectie() {
        return sectie;
    }

    public void setSectie(String sectie) {
        this.sectie = sectie;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    @Override
    public String toString() {
        return nume + " - " + sectie;
    }
}
