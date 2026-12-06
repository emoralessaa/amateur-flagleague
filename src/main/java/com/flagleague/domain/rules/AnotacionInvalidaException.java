package com.flagleague.domain.rules;

public class AnotacionInvalidaException extends ReglaNegocioException {

    public AnotacionInvalidaException(String mensaje) {
        super(mensaje);
    }

    public AnotacionInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}