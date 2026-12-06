package com.flagleague.bootstrap;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class AppBootstrapTest {

    @Test
    void debeInicializarUnaSolaVezSinAbrirJavaFX() {
        AppBootstrap bootstrap = new AppBootstrap();
        assertTrue(bootstrap.estaInicializado());
    }
}