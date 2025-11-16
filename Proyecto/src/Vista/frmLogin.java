package Vista;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
import Controlador.UsuarioControlador;
import Modelo.SesionUsuario;
import Modelo.Usuario;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 *
 * @author jarav
 */
public class frmLogin extends javax.swing.JFrame {

    /**
     * Creates new form Login
     */
    public frmLogin() {
        initComponents();
        configurarEventos();
        
        this.setLocationRelativeTo(null); // Centrar en pantalla
        this.setResizable(false);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    
    private void configurarEventos() {
        // Evento del botón Iniciar Sesión
        btnIniciarSesion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarSesion();
            }
        });
        
        // Evento del menú Registrarse
        mniRegistrarse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirRegistro();
            }
        });
        
        // Evento del menú Salir
        mnuSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salir();
            }
        });
        
        // Enter en el campo de contraseña inicia sesión
        jPasswordField1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarSesion();
            }
        });
    }

    private void iniciarSesion() {
        // 1. Obtener datos de los campos
        String cedulaStr = jTextField1.getText().trim();
        String contraseña = new String(jPasswordField1.getPassword());
        
        // 2. Validar que no estén vacíos
        if (cedulaStr.isEmpty() || contraseña.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Por favor ingrese su cédula y contraseña",
                "Campos Incompletos",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 3. Intentar autenticar
        Usuario usuario = UsuarioControlador.autenticar(cedulaStr, contraseña);
        
        // 4. Verificar resultado
        if (usuario != null) {
            // Login exitoso
            
            // Guardar usuario en sesión
            SesionUsuario.getInstance().setUsuarioActual(usuario);
            
            // Mostrar mensaje de bienvenida
            JOptionPane.showMessageDialog(this,
                "¡Bienvenido " + usuario.getNombre() + "!",
                "Login Exitoso",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Abrir ventana del menú principal
            abrirMenuPrincipal();
            
            // Cerrar ventana de login
            this.dispose();
            
        } else {
            // Login fallido
            JOptionPane.showMessageDialog(this,
                "Cédula o contraseña incorrectas\n" +
                "Por favor verifique sus datos",
                "Error de Autenticación",
                JOptionPane.ERROR_MESSAGE);
            
            // Limpiar campos
            jPasswordField1.setText("");
            jTextField1.requestFocus();
        }
    }
    
    /**
     * Abre la ventana de registro (JDialog modal)
     */
    private void abrirRegistro() {
        frmRegistro dialogRegistro = new frmRegistro(this, true);
        dialogRegistro.setVisible(true);
        // Cuando se cierra el dialog, el control vuelve aquí automáticamente
    }
    
    /**
     * Abre el menú principal de la aplicación
     */
    private void abrirMenuPrincipal() {
        // TODO: Crear y abrir frmMenuPrincipal
        // Por ahora solo mostrar mensaje
        JOptionPane.showMessageDialog(this,
            "Menú principal en construcción...\n" +
            "Usuario: " + SesionUsuario.getInstance().getNombreActual(),
            "Info",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Cuando tengas frmMenuPrincipal:
        /*
        frmMenuPrincipal menu = new frmMenuPrincipal();
        menu.setVisible(true);
        this.dispose();
        */
    }
    
    /**
     * Cierra la aplicación
     */
    private void salir() {
        int opcion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro que desea salir?",
            "Confirmar Salida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (opcion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    /**
     * Limpia los campos del formulario
     */
    private void limpiarCampos() {
        jTextField1.setText("");
        jPasswordField1.setText("");
    }
    /**
     * This method is called from within the constructor to initialize the form. WARNING: Do NOT modify this code. The content of this method is always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPrincipal = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jPasswordField1 = new javax.swing.JPasswordField();
        btnIniciarSesion = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        mnbMenu = new javax.swing.JMenuBar();
        mnuOpciones = new javax.swing.JMenu();
        mniRegistrarse = new javax.swing.JMenuItem();
        mnuSalir = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Cedula");

        jLabel3.setText("Contraseña");

        btnIniciarSesion.setText("Iniciar Sesion");
        btnIniciarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIniciarSesionActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel2.setText("Inicio de Sesion");

        javax.swing.GroupLayout pnlPrincipalLayout = new javax.swing.GroupLayout(pnlPrincipal);
        pnlPrincipal.setLayout(pnlPrincipalLayout);
        pnlPrincipalLayout.setHorizontalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPrincipalLayout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPasswordField1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(55, 55, 55))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                                .addComponent(btnIniciarSesion)
                                .addGap(32, 32, 32))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(66, 66, 66))))
                    .addGroup(pnlPrincipalLayout.createSequentialGroup()
                        .addGap(111, 111, 111)
                        .addComponent(jLabel2)))
                .addContainerGap(78, Short.MAX_VALUE))
        );
        pnlPrincipalLayout.setVerticalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(jPasswordField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnIniciarSesion)
                .addGap(62, 62, 62))
        );

        mnuOpciones.setText("Opciones");

        mniRegistrarse.setText("Registrarse");
        mniRegistrarse.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniRegistrarseActionPerformed(evt);
            }
        });
        mnuOpciones.add(mniRegistrarse);

        mnbMenu.add(mnuOpciones);

        mnuSalir.setText("Salir");
        mnuSalir.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mnuSalirMouseClicked(evt);
            }
        });
        mnbMenu.add(mnuSalir);

        setJMenuBar(mnbMenu);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlPrincipal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlPrincipal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void mnuSalirMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mnuSalirMouseClicked
        // TODO add your handling code here:
        System.exit(0);
    }//GEN-LAST:event_mnuSalirMouseClicked

    private void mniRegistrarseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniRegistrarseActionPerformed
        // TODO add your handling code here:
        var registro = new frmRegistro(this, true);
        registro.setLocationRelativeTo(null);
        registro.setVisible(true);


    }//GEN-LAST:event_mniRegistrarseActionPerformed

    private void btnIniciarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarSesionActionPerformed
        // TODO add your handling code here:
        var p = new frmMenuPrincipal();

        p.setVisible(true);

        p.setLocationRelativeTo(null);
        this.dispose();

    }//GEN-LAST:event_btnIniciarSesionActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIniciarSesion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JMenuBar mnbMenu;
    private javax.swing.JMenuItem mniRegistrarse;
    private javax.swing.JMenu mnuOpciones;
    private javax.swing.JMenu mnuSalir;
    private javax.swing.JPanel pnlPrincipal;
    // End of variables declaration//GEN-END:variables
}
