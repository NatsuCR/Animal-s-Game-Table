/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.SesionUsuario;
import Modelo.Usuario;
import Vista.frmMenuPrincipal;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import Vista.frmLogin;
import javax.swing.JFrame;

/**
 *
 * @author jarav
 */
public class InciarSesion {

    /*Se hizo esta clase para que no se vea tanto codigo en frmLogin*/
    public void abrirMenuPrincipal(JFrame loginWindow) {
        JOptionPane.showMessageDialog(null,
                "Menú principal en construcción "
                + "Usuario: " + SesionUsuario.getInstance().getNombreActual(),
                "Info",
                JOptionPane.INFORMATION_MESSAGE);

        frmMenuPrincipal menu = new frmMenuPrincipal();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        // Cerrar login REAL
        loginWindow.dispose();
    }

    public void iniciarSesion(JTextField txtCedula, JPasswordField txtContraseña, JFrame loginWindow) {

        // 1. Obtener datos de los campos
        String cedula = txtCedula.getText().trim();
        String contraseña = new String(txtContraseña.getPassword());

        // 2. Validar que no estén vacíos
        if (cedula.isEmpty() || contraseña.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Por favor ingrese su cédula y contraseña",
                    "Campos Incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Intentar autenticar
        Usuario usuario = UsuarioControlador.autenticar(cedula, contraseña);

        // 4. Verificar resultado
        if (usuario != null) {

            // Guardar usuario en sesión
            SesionUsuario.getInstance().setUsuarioActual(usuario);

            // Mensaje de bienvenida
            JOptionPane.showMessageDialog(null,
                    "¡Bienvenido " + usuario.getNombre() + "!",
                    "Login Exitoso",
                    JOptionPane.INFORMATION_MESSAGE);

            // Abrir el menú principal
            abrirMenuPrincipal(loginWindow);

        } else {

            // Login fallido
            JOptionPane.showMessageDialog(null,
                    "Cédula o contraseña incorrectas"
                    + "Por favor verifique sus datos",
                    "Error de Autenticación",
                    JOptionPane.ERROR_MESSAGE);

            // Limpiar campos
            txtContraseña.setText("");
            txtCedula.requestFocus();
        }
    }

}
