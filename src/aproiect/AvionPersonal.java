package aproiect;

public class AvionPersonal  extends Avion {
    private String proprietar;
    private int nrDormitoare;

    public AvionPersonal(String model, int capacitatePersoane, String proprietar, int nrDormitoare)
    {
        super(model, capacitatePersoane);
        this.nrDormitoare = nrDormitoare;
        this.proprietar = proprietar;
    }

    

}
