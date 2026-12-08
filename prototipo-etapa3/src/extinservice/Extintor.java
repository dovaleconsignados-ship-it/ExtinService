package extinservice;

// dados do extintor que ta sendo atendido na OS
public class Extintor {

    private String numeroSerie;
    private String tipo;

    public Extintor(String numeroSerie, String tipo) {
        this.numeroSerie = numeroSerie;
        this.tipo = tipo;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public String getTipo() {
        return tipo;
    }
}
