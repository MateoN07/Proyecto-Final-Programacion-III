import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener; // Importante para los eventos
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class MainFrame extends JFrame {

    // --- 1. REFERENCIAS A TU LÓGICA ---
    private final GestorReportes gestorReportes;
    private final ControladorTriage controladorTriage;
    private final NavegadorRutas navegador;
    private final GestorHistorico gestorHistorico;

    // --- 2. COMPONENTES VINCULADOS AL .FORM ---
    private JPanel mainPanel;
    private JTabbedPane tabbedPane1;
    private JPanel pnlFormularioReportes;
    private JComboBox<String> cboTipoReporte;
    private JComboBox<String> cboZonaReporte;
    private JTextField txtDescripcion;
    private JSlider sliderPrioridad;
    private JTextField txtFecha;
    private JButton btnCrearReporte;
    private JButton btnAtenderReporte;
    private JTable tblColaReportes;
    private JButton btnIngresoRojo;
    private JButton btnIngresoAmarillo;
    private JButton btnIngresoVerde;
    private JButton btnSimularTiempo;
    private JLabel lblEstadisticasTriage;
    private JList<String> listRojos;
    private JList<String> listAmarillos;
    private JList<String> listVerdes;
    private JList<String> listNegros;
    private JComboBox<String> cboOrigen;
    private JComboBox<String> cboDestino;
    private JButton btnCalcularRuta;
    private JPanel pnlContenedorMapa;
    private JTable tblHistorico;
    private JTextArea txtEstadisticasArbol;

    private PanelMapa dibujoMapa;
    private List<ZonaNodo> rutaParaDibujar = new ArrayList<>();

    public MainFrame() {
        // Inicialización de la lógica
        gestorReportes = new GestorReportes();
        controladorTriage = new ControladorTriage();
        navegador = new NavegadorRutas();
        gestorHistorico = new GestorHistorico();

        InicializadorMapa.cargarMapa(navegador);

        // Configuración de la Ventana
        this.setContentPane(mainPanel);
        this.setTitle("Sistema de Gestión de Desastres - 2026");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1100, 750);
        this.setLocationRelativeTo(null);

        // Configuración de Componentes
        configurarTablas();
        llenarCombosDesdeLogica();
        configurarMapaPersonalizado();
        configurarEventos(); // <--- AQUÍ ESTÁ LA LÓGICA ROBUSTA

        txtFecha.setToolTipText("Formato: DD/MM/YYYY");

        // Timer visual para alerta de pacientes críticos
        Timer parpadeoTimer = new Timer(500, e -> {
            if (listRojos.getModel().getSize() > 0) {
                if (listRojos.getBackground().equals(Color.WHITE)) {
                    listRojos.setBackground(new Color(255, 200, 200));
                } else {
                    listRojos.setBackground(Color.WHITE);
                }
            } else {
                listRojos.setBackground(Color.WHITE);
            }
        });
        parpadeoTimer.start();
    }

    private void configurarTablas() {
        // 1. Tabla de Reportes Pendientes
        String[] colReportes = {"ID", "Tipo", "Zona", "Prioridad", "Descripción"};
        tblColaReportes.setModel(new DefaultTableModel(colReportes, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });

        // 2. Tabla de Histórico (SOLUCIÓN A TABLA BLANCA)
        String[] colHistorico = {"ID", "Tipo", "Zona", "Fecha"};
        DefaultTableModel modeloHistorico = new DefaultTableModel(colHistorico, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistorico.setModel(modeloHistorico);

        // 3. Listener para ver detalles al hacer clic
        tblHistorico.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                try {
                    int fila = tblHistorico.getSelectedRow();
                    if (fila != -1) {
                        int id = (int) tblHistorico.getValueAt(fila, 0);
                        Reporte r = gestorHistorico.buscarRegistro(id);
                        if (r != null) {
                            // Formato ficha técnica
                            String detalle = String.format(
                                    "REPORTE DE INCIDENTE #%d\n" +
                                            "============================\n" +
                                            "Fecha: %s\n" +
                                            "Zona: %s | 🚨 Tipo: %s\n" +
                                            "Descripción: %s\n" +
                                            "----------------------------\n" +
                                            "BALANCE DE VÍCTIMAS ATENDIDAS:\n" +
                                            "Críticos: %d | Urgentes: %d\n" +
                                            "Leves:    %d | Fallecidos: %d\n" +
                                            "============================",
                                    r.getId(), r.getFecha(), r.getZona(), r.getTipo(),
                                    r.getDescripcion(), r.getVictimasRojas(),
                                    r.getVictimasAmarillas(), r.getVictimasVerdes(),
                                    r.getVictimasNegras()
                            );
                            txtEstadisticasArbol.setText(detalle);
                            txtEstadisticasArbol.setCaretPosition(0);
                        }
                    }
                } catch (Exception ex) {
                    System.err.println("Error UI al seleccionar: " + ex.getMessage());
                }
            }
        });
    }

    private void llenarCombosDesdeLogica() {
        List<ZonaNodo> zonas = navegador.obtenerTodasLasZonas();
        for (ZonaNodo z : zonas) {
            cboZonaReporte.addItem(z.getNombre());
            cboOrigen.addItem(z.getNombre());
            cboDestino.addItem(z.getNombre());
        }
    }

    private void configurarMapaPersonalizado() {
        dibujoMapa = new PanelMapa();
        pnlContenedorMapa.setLayout(new BorderLayout());
        pnlContenedorMapa.add(dibujoMapa, BorderLayout.CENTER);
    }

    private void configurarEventos() {

        btnCrearReporte.addActionListener(e -> {
            try {
                String fecha = txtFecha.getText().trim();
                String desc = txtDescripcion.getText().trim();

                if (fecha.isEmpty() || desc.isEmpty()) {
                    throw new IllegalArgumentException("Documentación incompleta: Fecha y descripción obligatorias.");
                }

                if (!fecha.matches("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(19|20)\\d\\d$")) {
                    throw new IllegalArgumentException("Formato de fecha inválido. Requerido: DD/MM/YYYY");
                }

                boolean exito = gestorReportes.crearReporte(
                        (String) cboTipoReporte.getSelectedItem(),
                        (String) cboZonaReporte.getSelectedItem(),
                        desc,
                        sliderPrioridad.getValue(),
                        fecha
                );

                if (!exito) {
                    throw new IllegalStateException("El sistema de reportes está saturado o duplicado.");
                }

                actualizarTablaReportes();
                txtDescripcion.setText("");
                txtFecha.setText("");
                sliderPrioridad.setValue(5);
                JOptionPane.showMessageDialog(this, "Reporte registrado en el sistema.");

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Error de Validación: " + ex.getMessage(), "Datos Inválidos", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error Inesperado: " + ex.getMessage());
            }
        });

        ActionListener ingresoListener = e -> {
            try {
                JButton origen = (JButton) e.getSource();
                EstadoPaciente estado = (origen == btnIngresoRojo) ? EstadoPaciente.ROJO :
                        (origen == btnIngresoAmarillo) ? EstadoPaciente.AMARILLO : EstadoPaciente.VERDE;

                int cantidadActual = 0;
                if(estado == EstadoPaciente.ROJO) cantidadActual = controladorTriage.obtenerNombresRojos().length;
                else if(estado == EstadoPaciente.AMARILLO) cantidadActual = controladorTriage.obtenerNombresAmarillos().length;
                else cantidadActual = controladorTriage.obtenerNombresVerdes().length;

                if (cantidadActual >= 15) { // Capacidad de camillas
                    throw new IllegalStateException("CAPACIDAD MÁXIMA ALCANZADA en área " + estado.getEtiqueta());
                }

                ingresarPaciente(estado);

            } catch (IllegalStateException ex) {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(this, "¡ALERTA DE COLAPSO! " + ex.getMessage(), "Hospital Lleno", JOptionPane.ERROR_MESSAGE);
            }
        };

        btnIngresoRojo.addActionListener(ingresoListener);
        btnIngresoAmarillo.addActionListener(ingresoListener);
        btnIngresoVerde.addActionListener(ingresoListener);

        btnSimularTiempo.addActionListener(e -> {
            try {
                boolean hayPacientes = controladorTriage.obtenerNombresRojos().length > 0 ||
                        controladorTriage.obtenerNombresAmarillos().length > 0;

                if (!hayPacientes) {
                    throw new RuntimeException("Sala de espera vacía. No hay evolución clínica que simular.");
                }

                int cambios = controladorTriage.actualizarEnvejecimiento();
                if(lblEstadisticasTriage != null) lblEstadisticasTriage.setText(controladorTriage.getResumenColas());
                actualizarListasTriage();
                JOptionPane.showMessageDialog(this, "Han pasado 30 minutos. Pacientes agravados: " + cambios);

            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Información", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnCalcularRuta.addActionListener(e -> {
            try {
                String origen = (String) cboOrigen.getSelectedItem();
                String destino = (String) cboDestino.getSelectedItem();

                if (origen.equals(destino)) {
                    throw new IllegalArgumentException("Origen y destino son el mismo punto.");
                }

                ZonaNodo o = navegador.buscarZona(origen);
                ZonaNodo d = navegador.buscarZona(destino);

                rutaParaDibujar = navegador.buscarRutaAEstrella(o, d);

                if (rutaParaDibujar == null || rutaParaDibujar.isEmpty()) {
                    throw new IllegalStateException("No existe camino terrestre entre estas zonas.");
                }

                dibujoMapa.repaint();

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Navegación", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ruta Bloqueada", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnAtenderReporte.addActionListener(e -> {
            try {
                if (gestorReportes.obtenerListaReportes().isEmpty()) {
                    throw new NoSuchElementException("No hay llamadas de emergencia pendientes.");
                }

                Reporte atendido = gestorReportes.atenderReporte();

                if (atendido != null) {
                    // 1. CAPTURAR DATOS (FOTO DEL MOMENTO)
                    atendido.setVictimasRojas(controladorTriage.obtenerNombresRojos().length);
                    atendido.setVictimasAmarillas(controladorTriage.obtenerNombresAmarillos().length);
                    atendido.setVictimasVerdes(controladorTriage.obtenerNombresVerdes().length);
                    atendido.setVictimasNegras(controladorTriage.obtenerNombresNegros().length);

                    // 2. GUARDAR EN HISTORIAL
                    gestorHistorico.guardarEnBuffer(atendido);
                    gestorHistorico.agregarAlHistorico();

                    // 3. LIMPIEZA DE SALAS
                    controladorTriage.limpiarPacientes();

                    // 4. ACTUALIZACIÓN VISUAL (CRÍTICO)
                    actualizarListasTriage();
                    if (lblEstadisticasTriage != null) lblEstadisticasTriage.setText("R: 0, A: 0, V: 0, N: 0");

                    actualizarTablaReportes();
                    actualizarTablaHistorico();
                    actualizarAnaliticaBST(); // Muestra resumen global por defecto

                    JOptionPane.showMessageDialog(this, "Emergencia atendida. Pacientes derivados y salas limpias.");
                }
            } catch (NoSuchElementException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Sin Actividad", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error crítico al atender: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        ((javax.swing.text.AbstractDocument) txtFecha.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                String fixedText = text.replaceAll("[^0-9/]", "");
                super.replace(fb, offset, length, fixedText, attrs);
            }
        });
    }

    private void actualizarListasTriage() {
        String[] rojos = controladorTriage.obtenerNombresRojos();
        String[] amarillos = controladorTriage.obtenerNombresAmarillos();
        String[] verdes = controladorTriage.obtenerNombresVerdes();
        String[] negros = controladorTriage.obtenerNombresNegros();

        listRojos.setListData(rojos);
        listAmarillos.setListData(amarillos);
        listVerdes.setListData(verdes);
        listNegros.setListData(negros);

        listRojos.repaint();
        listAmarillos.repaint();
        listVerdes.repaint();
        listNegros.repaint();
    }

    private void ingresarPaciente(EstadoPaciente estado) {
        controladorTriage.ingresarPaciente(new Paciente(estado));
        if (lblEstadisticasTriage != null) {
            lblEstadisticasTriage.setText(controladorTriage.getResumenColas());
        }
        actualizarListasTriage();
    }

    private void actualizarTablaReportes() {
        DefaultTableModel model = (DefaultTableModel) tblColaReportes.getModel();
        model.setRowCount(0);
        for (Reporte r : gestorReportes.obtenerListaReportes()) {
            model.addRow(new Object[]{r.getId(), r.getTipo(), r.getZona(), r.getPrioridad(), r.getDescripcion()});
        }
    }

    private void actualizarTablaHistorico() {
        DefaultTableModel model = (DefaultTableModel) tblHistorico.getModel();
        model.setRowCount(0);

        List<Reporte> lista = gestorHistorico.obtenerHistorico();

        if (lista != null) {
            for (Reporte r : lista) {
                model.addRow(new Object[]{
                        r.getId(),
                        r.getTipo(),
                        r.getZona(),
                        r.getFecha()
                });
            }
        }
        tblHistorico.revalidate();
        tblHistorico.repaint();
    }

    private void actualizarAnaliticaBST() {
        if (txtEstadisticasArbol != null) {
            List<String> statsZonas = gestorHistorico.obtenerEstadisticasPorZona();
            StringBuilder sb = new StringBuilder();
            sb.append("ANALÍTICA GLOBAL DE EMERGENCIAS (Datos del Árbol BST)\n");
            sb.append("============================================================\n");
            sb.append(String.format("%-15s | %-10s | %-10s | %-10s\n", "ZONA", "REPORTES", "HERIDOS", "MUERTOS"));
            sb.append("------------------------------------------------------------\n");

            for (String linea : statsZonas) {
                sb.append(linea).append("\n");
            }
            sb.append("============================================================\n");
            sb.append(gestorHistorico.calcularResumenSupervivencia());

            txtEstadisticasArbol.setText(sb.toString());
            txtEstadisticasArbol.setFont(new Font("Monospaced", Font.PLAIN, 12));
        }
    }

    class PanelMapa extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int escala = 10;
            int ox = getWidth() / 2;
            int oy = getHeight() / 2;

            g2.setColor(Color.LIGHT_GRAY);
            for (ZonaNodo z : navegador.obtenerTodasLasZonas()) {
                for (Adyacencia a : z.getAdyacentes()) {
                    g2.drawLine((int)z.getX()*escala+ox, (int)z.getY()*escala+oy,
                            (int)a.getDestino().getX()*escala+ox, (int)a.getDestino().getY()*escala+oy);
                }
            }

            if (!rutaParaDibujar.isEmpty()) {
                g2.setColor(Color.RED);
                g2.setStroke(new BasicStroke(3));
                for (int i = 0; i < rutaParaDibujar.size() - 1; i++) {
                    ZonaNodo z1 = rutaParaDibujar.get(i);
                    ZonaNodo z2 = rutaParaDibujar.get(i+1);
                    g2.drawLine((int)z1.getX()*escala+ox, (int)z1.getY()*escala+oy,
                            (int)z2.getX()*escala+ox, (int)z2.getY()*escala+oy);
                }
            }

            g2.setColor(Color.BLUE);
            for (ZonaNodo z : navegador.obtenerTodasLasZonas()) {
                g2.fillOval((int)z.getX()*escala+ox-5, (int)z.getY()*escala+oy-5, 10, 10);
                g2.drawString(z.getNombre(), (int)z.getX()*escala+ox+8, (int)z.getY()*escala+oy);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}