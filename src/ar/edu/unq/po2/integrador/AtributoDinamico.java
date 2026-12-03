package ar.edu.unq.po2.integrador;

public abstract class AtributoDinamico {
    private final String nombre;
    private final boolean obligatorio;

    public AtributoDinamico(String nombre, boolean obligatorio) {
        this.nombre = nombre;
        this.obligatorio = obligatorio;
    }

    public String getNombre() {
        return nombre;
    }	

    public boolean esObligatorio() {
        return obligatorio;
    }

    public boolean esValido() {
        return !obligatorio || tieneValor();
    }
    
    protected abstract boolean tieneValor();
    
}