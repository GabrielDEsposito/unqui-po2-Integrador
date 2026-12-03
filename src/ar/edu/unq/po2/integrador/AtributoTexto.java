package ar.edu.unq.po2.integrador;

public class AtributoTexto extends AtributoDinamico {
    private String valor;

    public AtributoTexto(String nombre, boolean obligatorio) {
    	super(nombre, obligatorio);
    }
    public AtributoTexto(String nombre, boolean obligatorio, String valor) {
        super(nombre, obligatorio);
        this.valor = valor;
    }

    public String getValor() {
    	return valor;
    }
    public void asignar(String valor) {
    	this.valor = valor;
    }

    @Override
    protected boolean tieneValor() {
    	return valor != null && !valor.isBlank();
    }
    
}
