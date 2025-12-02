package Controlador;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import datechooser.beans.DateChooserCombo;
import javax.swing.JRadioButton;
import java.util.Date;

/**
 * Controlador para el registro de nuevos usuarios Maneja toda la lógica de
 * validación y registro
 */
public class RegistrarUsuarios {

    /**
     * Registra un nuevo usuario con todos los datos proporcionados
     *
     * @param txtCedula Campo de texto con la cédula
     * @param txtNombre Campo de texto con el nombre
     * @param dateChooser Selector de fecha de nacimiento
     * @param rbnHombre Radio button de género masculino
     * @param rbnMujer Radio button de género femenino
     * @param txtContraseña Campo de contraseña
     * @param txtCorreo Campo de correo
     * @param ventana Ventana padre (frmRegistro) para cerrarla si es exitoso
     * @return true si el registro fue exitoso, false en caso contrario
     */
    public boolean registrarUsuario(JTextField txtCedula, JTextField txtNombre,
            DateChooserCombo dateChooser,
            JRadioButton rbnHombre, JRadioButton rbnMujer,
            JPasswordField txtContraseña, JTextField txtCorreo
    ) {

        // 1. Obtener datos de los campos
        String cedulaStr = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        Date fechaNacimiento = null;

        // Validar que el dateChooser tenga una fecha seleccionada
        if (dateChooser.getSelectedDate() != null) {
            fechaNacimiento = dateChooser.getSelectedDate().getTime();
        }

        String genero = obtenerGeneroSeleccionado(rbnHombre, rbnMujer);
        String contraseña = new String(txtContraseña.getPassword());
        String correo = txtCorreo.getText().trim();

        // 2. Validar que todos los campos estén llenos
        if (cedulaStr.isEmpty() || nombre.isEmpty() || fechaNacimiento == null
                || genero == null || contraseña.isEmpty() || correo.isEmpty()) {

            JOptionPane.showMessageDialog(null,
                    "Por favor complete todos los campos",
                    "Campos Incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 3. Validar formato de cédula
        if (!ValidadorDatos.validarCedula(cedulaStr)) {
            JOptionPane.showMessageDialog(null,
                    "La cédula debe ser un número válido",
                    "Cédula Inválida",
                    JOptionPane.ERROR_MESSAGE);
            txtCedula.requestFocus();
            return false;
        }

        int cedula = Integer.parseInt(cedulaStr);

        // 4. Validar que no exista la cédula
        if (UsuarioControlador.usuarioExiste(cedula)) {
            JOptionPane.showMessageDialog(null,
                    "Ya existe un usuario registrado con esa cédula",
                    "Cédula Duplicada",
                    JOptionPane.ERROR_MESSAGE);
            txtCedula.requestFocus();
            return false;
        }

        // 5. Validar edad (mayor de 18)
        if (!ValidadorDatos.validarEdad(fechaNacimiento)) {
            JOptionPane.showMessageDialog(null,
                    "Debe ser mayor de 18 años para registrarse",
                    "Edad Insuficiente",
                    JOptionPane.ERROR_MESSAGE);
            dateChooser.requestFocus();
            return false;
        }

        // 6. Validar contraseña
        if (!ValidadorDatos.validarContrasena(contraseña)) {
            JOptionPane.showMessageDialog(null,
                    "La contraseña debe tener al menos 4 caracteres",
                    "Contraseña Débil",
                    JOptionPane.ERROR_MESSAGE);
            txtContraseña.requestFocus();
            return false;
        }

        // 7. Validar correo
        if (!ValidadorDatos.validarCorreo(correo)) {
            JOptionPane.showMessageDialog(null,
                    "El formato del correo electrónico no es válido",
                    "Correo Inválido",
                    JOptionPane.ERROR_MESSAGE);
            txtCorreo.requestFocus();
            return false;
        }

        // 8. Intentar registrar el usuario
        String resultado = UsuarioControlador.registrarUsuario(
                cedula, nombre, fechaNacimiento, genero, contraseña, correo
        );

        // 9. Verificar resultado
        if (resultado.equals("OK"))
        
        {
            
            JOptionPane.showMessageDialog(null,
                    "Usuario registrado exitosamente"
                    + "Ahora puede iniciar sesión con su cédula y contraseña",
                    "Registro Exitoso",
                    JOptionPane.INFORMATION_MESSAGE);
            return true;
            
        } else {
            // Mostrar mensaje de error
            JOptionPane.showMessageDialog(null,
                    resultado.replace("ERROR: ", ""),
                    "Error en el Registro",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Obtiene el género seleccionado de los radio buttons
     *
     * @param rbnHombre Radio button de masculino
     * @param rbnMujer Radio button de femenino
     * @return "Masculino", "Femenino" o null si no hay selección
     */
    private String obtenerGeneroSeleccionado(JRadioButton rbnHombre, JRadioButton rbnMujer) {
        if (rbnHombre.isSelected()) {
            return "Masculino";
        } else if (rbnMujer.isSelected()) {
            return "Femenino";
        }
        return null;
    
        
    }

    /**
     * Limpia todos los campos del formulario
     *
     * @param txtCedula Campo de cédula
     * @param txtNombre Campo de nombre
     * @param dateChooser Selector de fecha
     * @param rbnHombre Radio button masculino
     * @param rbnMujer Radio button femenino
     * @param txtContraseña Campo de contraseña
     * @param txtCorreo Campo de correo
     */
    public void limpiarCampos(JTextField txtCedula, JTextField txtNombre,
            DateChooserCombo dateChooser,
            JRadioButton rbnHombre, JRadioButton rbnMujer,
            JPasswordField txtContraseña, JTextField txtCorreo) {
        txtCedula.setText("");
        txtNombre.setText("");
        dateChooser.setSelectedDate(null);
        rbnHombre.setSelected(false);
        rbnMujer.setSelected(false);
        txtContraseña.setText("");
        txtCorreo.setText("");
    }
}
