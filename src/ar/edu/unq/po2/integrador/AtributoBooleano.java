package ar.edu.unq.po2.integrador;

public class AtributoBooleano extends AtributoDinamico {
	private Boolean valor;

	public AtributoBooleano(String nombre, boolean obligatorio) {
        super(nombre, obligatorio);
    }
	public AtributoBooleano(String nombre, boolean obligatorio, Boolean valor) {
        super(nombre, obligatorio);
        this.valor = valor;
    }
	public Boolean getValor() {
		return valor;
	}
    public void asignar(Boolean valor) {
    	this.valor = valor;
    }

    @Override
    protected boolean tieneValor() {
    	return valor != null;
    }
    
}
