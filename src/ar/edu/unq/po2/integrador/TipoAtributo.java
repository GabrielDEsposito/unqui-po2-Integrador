    package ar.edu.unq.po2.integrador;

public enum TipoAtributo implements EstrategiaValidacion {

    TEXTO(new ValidacionTexto()),
    NUMERICO(new ValidacionNumerico()),
    BOOLEANO(new ValidacionBooleano()),
    FECHA(new ValidacionFecha());

    private final EstrategiaValidacion estrategia;

    private TipoAtributo(EstrategiaValidacion estrategia) {
        this.estrategia = estrategia;
    }

    @Override
    public boolean esConsistente(String valor) {
        return estrategia.esConsistente(valor);
    }
}
