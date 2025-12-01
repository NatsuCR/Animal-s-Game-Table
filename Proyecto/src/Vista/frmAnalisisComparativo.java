package Vista;

import Controlador.AnalizadorEscenarios;
import Modelo.MetricasEscenario;
import org.jfree.chart.*;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

/**
 *
 * @author aleja
 */
public class frmAnalisisComparativo extends javax.swing.JFrame {

    private MetricasEscenario metricasEquilibrado;
    private MetricasEscenario metricasDepredadoresDominantes;
    private MetricasEscenario metricasPresasDominantes;

    private ChartPanel panelGraficoEvolucion;
    private ChartPanel panelGraficoExtinciones;

    /**
     * Constructor que analiza los tres escenarios
     */
    public frmAnalisisComparativo() {
        initComponents();
        configurarVentana();
        realizarAnalisis();
    }

    /**
     * Configuración inicial de la ventana
     */
    private void configurarVentana() {
        setTitle("Análisis Comparativo de Escenarios");
        setLocationRelativeTo(null);
        setResizable(true);
    }

    /**
     * Realiza el análisis de los tres escenarios
     */
    private void realizarAnalisis() {
        // Nota: En un sistema real, tendrías que guardar los estados de cada escenario
        // por separado. Aquí se asume que estado_turnos.txt tiene el último escenario ejecutado.

        // Por ahora, analizamos el escenario actual
        // En producción, deberías tener 3 archivos diferentes o cargar datos guardados
        metricasEquilibrado = AnalizadorEscenarios.analizarEscenario("Equilibrado");
        metricasDepredadoresDominantes = AnalizadorEscenarios.analizarEscenario("Depredadores Dominantes");
        metricasPresasDominantes = AnalizadorEscenarios.analizarEscenario("Presas Dominantes");

        if (metricasEquilibrado != null) {
            cargarDatos();
            crearGraficos();
            generarConclusiones();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No hay datos de simulaciones para analizar.\n"
                    + "Ejecute los tres escenarios primero.",
                    "Sin Datos",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Carga los datos en las tablas
     */
    private void cargarDatos() {
        DecimalFormat df = new DecimalFormat("#.##");

        // Tabla de poblaciones iniciales
        String[][] datosIniciales = {
            {"Presas",
                String.valueOf(metricasEquilibrado.getPoblacionInicialPresas()),
                String.valueOf(metricasDepredadoresDominantes.getPoblacionInicialPresas()),
                String.valueOf(metricasPresasDominantes.getPoblacionInicialPresas())},
            {"Depredadores",
                String.valueOf(metricasEquilibrado.getPoblacionInicialDepredadores()),
                String.valueOf(metricasDepredadoresDominantes.getPoblacionInicialDepredadores()),
                String.valueOf(metricasPresasDominantes.getPoblacionInicialDepredadores())},
            {"Carroñeros",
                String.valueOf(metricasEquilibrado.getPoblacionInicialCarroneros()),
                String.valueOf(metricasDepredadoresDominantes.getPoblacionInicialCarroneros()),
                String.valueOf(metricasPresasDominantes.getPoblacionInicialCarroneros())}
        };

        tblPoblacionesIniciales.setModel(new javax.swing.table.DefaultTableModel(
                datosIniciales,
                new String[]{"Especie", "Equilibrado", "Dep. Dom.", "Presas Dom."}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        // Tabla de poblaciones finales
        String[][] datosFinales = {
            {"Presas",
                String.valueOf(metricasEquilibrado.getPoblacionFinalPresas()),
                String.valueOf(metricasDepredadoresDominantes.getPoblacionFinalPresas()),
                String.valueOf(metricasPresasDominantes.getPoblacionFinalPresas())},
            {"Depredadores",
                String.valueOf(metricasEquilibrado.getPoblacionFinalDepredadores()),
                String.valueOf(metricasDepredadoresDominantes.getPoblacionFinalDepredadores()),
                String.valueOf(metricasPresasDominantes.getPoblacionFinalDepredadores())},
            {"Carroñeros",
                String.valueOf(metricasEquilibrado.getPoblacionFinalCarroneros()),
                String.valueOf(metricasDepredadoresDominantes.getPoblacionFinalCarroneros()),
                String.valueOf(metricasPresasDominantes.getPoblacionFinalCarroneros())}
        };

        tblPoblacionesFinales.setModel(new javax.swing.table.DefaultTableModel(
                datosFinales,
                new String[]{"Especie", "Equilibrado", "Dep. Dom.", "Presas Dom."}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        // Tabla de métricas
        String[][] datosMetricas = {
            {"Turnos Totales",
                String.valueOf(metricasEquilibrado.getTurnosTotales()),
                String.valueOf(metricasDepredadoresDominantes.getTurnosTotales()),
                String.valueOf(metricasPresasDominantes.getTurnosTotales())},
            {"Ocupación Promedio",
                df.format(metricasEquilibrado.getPromedioOcupacion()) + "%",
                df.format(metricasDepredadoresDominantes.getPromedioOcupacion()) + "%",
                df.format(metricasPresasDominantes.getPromedioOcupacion()) + "%"},
            {"Índice Estabilidad",
                df.format(metricasEquilibrado.getIndiceEstabilidad()),
                df.format(metricasDepredadoresDominantes.getIndiceEstabilidad()),
                df.format(metricasPresasDominantes.getIndiceEstabilidad())},
            {"Velocidad Extinción",
                metricasEquilibrado.getVelocidadExtincion() > 0
                ? "T" + (int) metricasEquilibrado.getVelocidadExtincion() : "N/A",
                metricasDepredadoresDominantes.getVelocidadExtincion() > 0
                ? "T" + (int) metricasDepredadoresDominantes.getVelocidadExtincion() : "N/A",
                metricasPresasDominantes.getVelocidadExtincion() > 0
                ? "T" + (int) metricasPresasDominantes.getVelocidadExtincion() : "N/A"}
        };

        tblMetricas.setModel(new javax.swing.table.DefaultTableModel(
                datosMetricas,
                new String[]{"Métrica", "Equilibrado", "Dep. Dom.", "Presas Dom."}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    /**
     * Crea los gráficos comparativos
     */
    private void crearGraficos() {
        // Gráfico de evolución de poblaciones
        JFreeChart graficoEvolucion = crearGraficoEvolucion();
        panelGraficoEvolucion = new ChartPanel(graficoEvolucion);
        panelGraficoEvolucion.setPreferredSize(new Dimension(600, 400));
        pnlGraficoEvolucion.setLayout(new BorderLayout());
        pnlGraficoEvolucion.removeAll();
        pnlGraficoEvolucion.add(panelGraficoEvolucion, BorderLayout.CENTER);
        pnlGraficoEvolucion.validate();

        // Gráfico de barras de extinciones
        JFreeChart graficoExtinciones = crearGraficoExtinciones();
        panelGraficoExtinciones = new ChartPanel(graficoExtinciones);
        panelGraficoExtinciones.setPreferredSize(new Dimension(600, 400));
        pnlGraficoExtinciones.setLayout(new BorderLayout());
        pnlGraficoExtinciones.removeAll();
        pnlGraficoExtinciones.add(panelGraficoExtinciones, BorderLayout.CENTER);
        pnlGraficoExtinciones.validate();
    }

    /**
     * Crea el gráfico de evolución de poblaciones
     */
    private JFreeChart crearGraficoEvolucion() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // Agregar datos del escenario actual (equilibrado como ejemplo)
        // En producción, permitirías seleccionar qué escenario mostrar
        MetricasEscenario metricas = metricasEquilibrado;

        // Limitar a máximo 50 puntos para no saturar el gráfico
        int step = Math.max(1, metricas.getEvolucionPresas().size() / 50);

        for (int i = 0; i < metricas.getEvolucionPresas().size(); i += step) {
            String turno = String.valueOf(i);
            dataset.addValue(metricas.getEvolucionPresas().get(i), "Presas", turno);
            dataset.addValue(metricas.getEvolucionDepredadores().get(i), "Depredadores", turno);
            dataset.addValue(metricas.getEvolucionCarroneros().get(i), "Carroñeros", turno);
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Evolución de Poblaciones - " + metricas.getNombreEscenario(),
                "Turno",
                "Población",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        // Personalizar colores
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getRenderer().setSeriesPaint(0, new Color(76, 175, 80));    // Verde - Presas
        plot.getRenderer().setSeriesPaint(1, new Color(244, 67, 54));    // Rojo - Depredadores
        plot.getRenderer().setSeriesPaint(2, new Color(255, 152, 0));    // Naranja - Carroñeros

        return chart;
    }

    /**
     * Crea el gráfico de barras de extinciones
     */
    private JFreeChart crearGraficoExtinciones() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // Turno de extinción de presas por escenario
        if (metricasEquilibrado.getTurnoExtincionPresas() > 0) {
            dataset.addValue(metricasEquilibrado.getTurnoExtincionPresas(), "Presas", "Equilibrado");
        }
        if (metricasDepredadoresDominantes.getTurnoExtincionPresas() > 0) {
            dataset.addValue(metricasDepredadoresDominantes.getTurnoExtincionPresas(), "Presas", "Dep. Dom.");
        }
        if (metricasPresasDominantes.getTurnoExtincionPresas() > 0) {
            dataset.addValue(metricasPresasDominantes.getTurnoExtincionPresas(), "Presas", "Presas Dom.");
        }

        // Turno de extinción de depredadores por escenario
        if (metricasEquilibrado.getTurnoExtincionDepredadores() > 0) {
            dataset.addValue(metricasEquilibrado.getTurnoExtincionDepredadores(), "Depredadores", "Equilibrado");
        }
        if (metricasDepredadoresDominantes.getTurnoExtincionDepredadores() > 0) {
            dataset.addValue(metricasDepredadoresDominantes.getTurnoExtincionDepredadores(), "Depredadores", "Dep. Dom.");
        }
        if (metricasPresasDominantes.getTurnoExtincionDepredadores() > 0) {
            dataset.addValue(metricasPresasDominantes.getTurnoExtincionDepredadores(), "Depredadores", "Presas Dom.");
        }

        // Turno de extinción de carroñeros por escenario
        if (metricasEquilibrado.getTurnoExtincionCarroneros() > 0) {
            dataset.addValue(metricasEquilibrado.getTurnoExtincionCarroneros(), "Carroñeros", "Equilibrado");
        }
        if (metricasDepredadoresDominantes.getTurnoExtincionCarroneros() > 0) {
            dataset.addValue(metricasDepredadoresDominantes.getTurnoExtincionCarroneros(), "Carroñeros", "Dep. Dom.");
        }
        if (metricasPresasDominantes.getTurnoExtincionCarroneros() > 0) {
            dataset.addValue(metricasPresasDominantes.getTurnoExtincionCarroneros(), "Carroñeros", "Presas Dom.");
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Turno de Extinción por Escenario",
                "Escenario",
                "Turno",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        // Personalizar colores
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getRenderer().setSeriesPaint(0, new Color(76, 175, 80));    // Verde - Presas
        plot.getRenderer().setSeriesPaint(1, new Color(244, 67, 54));    // Rojo - Depredadores
        plot.getRenderer().setSeriesPaint(2, new Color(255, 152, 0));    // Naranja - Carroñeros

        return chart;
    }

    /**
     * Genera las conclusiones automáticas
     */
    private void generarConclusiones() {
        StringBuilder texto = new StringBuilder();

        // Conclusiones individuales
        texto.append(AnalizadorEscenarios.generarConclusiones(metricasEquilibrado));
        texto.append("\n\n");
        texto.append(AnalizadorEscenarios.generarConclusiones(metricasDepredadoresDominantes));
        texto.append("\n\n");
        texto.append(AnalizadorEscenarios.generarConclusiones(metricasPresasDominantes));
        texto.append("\n\n");

        // Análisis transversal
        texto.append(AnalizadorEscenarios.compararEstabilidad(
                metricasEquilibrado,
                metricasDepredadoresDominantes,
                metricasPresasDominantes
        ));

        txtConclusiones.setText(texto.toString());
        txtConclusiones.setCaretPosition(0);
    }

    /**
     * This method is called from within the constructor to initialize the form. WARNING: Do NOT modify this code. The content of this method is always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPoblacionesIniciales = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPoblacionesFinales = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblMetricas = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        pnlGraficoEvolucion = new javax.swing.JPanel();
        pnlGraficoExtinciones = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtConclusiones = new javax.swing.JTextArea();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Análisis Comparativo de Escenarios");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(33, 150, 243));
        jLabel1.setText("ANÁLISIS COMPARATIVO DE ESCENARIOS");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        tblPoblacionesIniciales.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Especie", "Equilibrado", "Dep. Dom.", "Presas Dom."
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPoblacionesIniciales);

        tblPoblacionesFinales.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Especie", "Equilibrado", "Dep. Dom.", "Presas Dom."
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblPoblacionesFinales);

        tblMetricas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Métrica", "Equilibrado", "Dep. Dom.", "Presas Dom."
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblMetricas);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Poblaciones Iniciales");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Poblaciones Finales");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Métricas Comparativas");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(jScrollPane2)
                    .addComponent(jScrollPane3)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addGap(0, 627, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Datos Comparativos", jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        pnlGraficoEvolucion.setBackground(new java.awt.Color(240, 240, 240));
        pnlGraficoEvolucion.setBorder(javax.swing.BorderFactory.createTitledBorder("Evolución de Poblaciones"));

        javax.swing.GroupLayout pnlGraficoEvolucionLayout = new javax.swing.GroupLayout(pnlGraficoEvolucion);
        pnlGraficoEvolucion.setLayout(pnlGraficoEvolucionLayout);
        pnlGraficoEvolucionLayout.setHorizontalGroup(
            pnlGraficoEvolucionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 772, Short.MAX_VALUE)
        );
        pnlGraficoEvolucionLayout.setVerticalGroup(
            pnlGraficoEvolucionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 189, Short.MAX_VALUE)
        );

        pnlGraficoExtinciones.setBackground(new java.awt.Color(240, 240, 240));
        pnlGraficoExtinciones.setBorder(javax.swing.BorderFactory.createTitledBorder("Turnos de Extinción"));

        javax.swing.GroupLayout pnlGraficoExtincionesLayout = new javax.swing.GroupLayout(pnlGraficoExtinciones);
        pnlGraficoExtinciones.setLayout(pnlGraficoExtincionesLayout);
        pnlGraficoExtincionesLayout.setHorizontalGroup(
            pnlGraficoExtincionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlGraficoExtincionesLayout.setVerticalGroup(
            pnlGraficoExtincionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 411, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlGraficoEvolucion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlGraficoExtinciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlGraficoEvolucion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlGraficoExtinciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Gráficos", jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        txtConclusiones.setEditable(false);
        txtConclusiones.setColumns(20);
        txtConclusiones.setFont(new java.awt.Font("Consolas", 0, 12)); // NOI18N
        txtConclusiones.setRows(5);
        jScrollPane4.setViewportView(txtConclusiones);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 782, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 652, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Conclusiones", jPanel4);

        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(btnCerrar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 699, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel pnlGraficoEvolucion;
    private javax.swing.JPanel pnlGraficoExtinciones;
    private javax.swing.JTable tblMetricas;
    private javax.swing.JTable tblPoblacionesFinales;
    private javax.swing.JTable tblPoblacionesIniciales;
    private javax.swing.JTextArea txtConclusiones;
    // End of variables declaration//GEN-END:variables
}
