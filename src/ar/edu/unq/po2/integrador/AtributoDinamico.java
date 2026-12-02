package ar.edu.unq.po2.integrador;

public class AtributoDinamico {
    private final String nombre;
    private final boolean obligatorio;
    private final TipoAtributo tipo;

    public AtributoDinamico(String nombre, boolean obligatorio, String tipo) {
        this(nombre, obligatorio, TipoAtributo.valueOf(tipo.trim().toUpperCase()));
    }

    public AtributoDinamico(String nombre, boolean obligatorio, TipoAtributo tipo) {
        this.nombre = nombre;
        this.obligatorio = obligatorio;
        this.tipo = tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean esObligatorio() {
        return obligatorio;
    }

    public boolean validarValor(String valor) {
        if (valor == null || valor.isBlank()) {
            return !obligatorio;
        }
        return tipo.esConsistente(valor);
    }
}