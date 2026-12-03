package ar.edu.unq.po2.integrador;

import java.time.LocalDate;

public class AtributoFecha extends AtributoDinamico {
	private LocalDate valor;

	public AtributoFecha(String nombre, boolean obligatorio) {
        super(nombre, obligatorio);
    }
	public AtributoFecha(String nombre, boolean obligatorio, LocalDate valor) {
        super(nombre, obligatorio);
        this.valor = valor;
    }

    public LocalDate getValor() {
    	return valor;
    }
    public void asignar(LocalDate valor) {
    	this.valor = valor;
    }

    @Override
    protected boolean tieneValor() {
    	return valor != null;
    }
    
}
