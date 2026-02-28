package domain;

public class Farmacist {
    private String nume;

    public Farmacist(String nume) {
        this.nume = nume;
    }

    public String getNume() {
        return nume;
    }

    @Override
    public String toString() {
        return "Farmacist: " + nume;
    }
}
