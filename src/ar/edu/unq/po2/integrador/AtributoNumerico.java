package ar.edu.unq.po2.integrador;

public class AtributoNumerico extends AtributoDinamico {
    private Double valor;
    
    public AtributoNumerico(String nombre, boolean obligatorio) {
    	super(nombre, obligatorio);
    }
    public AtributoNumerico(String nombre, boolean obligatorio, Double valor) {
        super(nombre, obligatorio);
        this.valor = valor;
    }

    public Double getValor() {
    	return valor;
    }
    public void asignar(Double valor) {
    	this.valor = valor;
    }

    @Override
    protected boolean tieneValor() {
    	return valor != null;
    }
    
}