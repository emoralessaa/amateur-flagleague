package com.flagleague.domain.rules;

public class DatoInvalidoException extends ReglaNegocioException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }

    public DatoInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}