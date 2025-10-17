package aproiect;

public class Avion {
    private String model;
    private int capacitatePersoane;

    public Avion() {}

    public Avion(String model, int capacitatePersoane) {
        super();
        this.model = model;
        this.capacitatePersoane = capacitatePersoane;
    }

    public String getModel() {
        return model;
    }

    public int getCapacitate() {
        return capacitatePersoane;
    }

    @Override
    public String toString() {
        return "Avion: " +  "model=" + model + ", capacitate=" + capacitatePersoane ;
    }
}
