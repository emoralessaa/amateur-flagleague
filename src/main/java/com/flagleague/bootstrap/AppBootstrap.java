package com.flagleague.bootstrap;

/**
 * Punto único de composición e inyección de dependencias de FlagLeague Manager.
 * Se instancia una sola vez al arrancar la aplicación.
 */
public class AppBootstrap {

    private boolean inicializado;

    public AppBootstrap() {
        inicializar();
    }

    private void inicializar() {
        if (inicializado) {
            return;
        }
        // 1. Repositorios en memoria (Carlos)
        // 2. Reglas y CalculadoraMarcador (Yan)
        // 3. Servicios de aplicación (Paul)
        // 4. ClasificacionService y estrategias FormatoCompetencia (Parra)
        // 5. Carga única de DatosDemo (Carlos)
        inicializado = true;
    }

    public boolean estaInicializado() {
        return inicializado;
    }
}