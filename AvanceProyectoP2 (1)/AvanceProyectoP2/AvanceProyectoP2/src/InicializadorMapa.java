public class InicializadorMapa {

    public static void cargarMapa(NavegadorRutas navegador) {
        // 1. Crear los Nodos
        ZonaNodo base = new ZonaNodo("Base Central", 0, 0);
        ZonaNodo norte = new ZonaNodo("Zona Norte (Industrial)", 0, 20);
        ZonaNodo sur = new ZonaNodo("Zona Sur (Residencial)", 0, -20);
        ZonaNodo este = new ZonaNodo("Zona Este (Comercial)", 20, 0);
        ZonaNodo oeste = new ZonaNodo("Zona Oeste (Rural)", -20, 0);
        ZonaNodo puente = new ZonaNodo("Puente Viejo", 10, 10);
        ZonaNodo autopista = new ZonaNodo("Autopista Central", -5, 5);
        ZonaNodo tunel = new ZonaNodo("Túnel Subterráneo", 5, -15);

        // 2. Conectar la Base con puntos clave
        conectar(base, autopista, 5); // 5km
        conectar(base, puente, 12);
        conectar(base, tunel, 8);

        // 3. Conectar puntos intermedios con las Zonas Finales
        conectar(autopista, norte, 15);
        conectar(autopista, oeste, 10);
        conectar(puente, norte, 8);
        conectar(puente, este, 8);
        conectar(tunel, sur, 10);
        conectar(tunel, este, 15);

        // 4. Conexiones periféricas
        conectar(norte, este, 25);
        conectar(sur, oeste, 30);

        // 5. Guardar todo en el Navegador
        navegador.agregarZona(base);
        navegador.agregarZona(norte);
        navegador.agregarZona(sur);
        navegador.agregarZona(este);
        navegador.agregarZona(oeste);
        navegador.agregarZona(puente);
        navegador.agregarZona(autopista);
        navegador.agregarZona(tunel);
        System.out.println("Mapa cargado correctamente con 8 zonas y sus conexiones.");
    }

    // Método auxiliar para crear conexiones de doble vía
    private static void conectar(ZonaNodo a, ZonaNodo b, double distancia) {
        a.agregarCamino(b, distancia);
        b.agregarCamino(a, distancia);
    }
}