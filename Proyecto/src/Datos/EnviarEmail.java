/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import Modelo.Reporte;
import javax.mail.*;
import javax.mail.internet.*;
import javax.mail.util.ByteArrayDataSource;
import java.io.File;
import java.util.Properties;
import javax.activation.DataHandler;

/**
 *
 * @author aleja
 */
public class EnviarEmail {
    
    // ⚠️ CAMBIAR CON TUS DATOS REALES
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String EMAIL_EMISOR = "laprue5@gmail.com"; // ← CAMBIAR
    private static final String PASSWORD_EMISOR = "lhhzstxrshfalumv"; // ← CAMBIAR
    
    /**
     * Envía el reporte por email con configuración robusta
     */
    public static boolean enviarReportePorEmail(String emailReceptor, String rutaPDF, Reporte reporte) {
        
        // Validar que las credenciales no están en blanco
        if (EMAIL_EMISOR.equals("TU_EMAILgmail.com") || PASSWORD_EMISOR.equals("tu_app_password_16_chars")) {
            System.err.println("❌ ERROR: Debes configurar EMAIL_EMISOR y PASSWORD_EMISOR en EnviarEmail.java");
            return false;
        }
        
        try {
            System.out.println("📧 Intentando enviar email...");
            System.out.println("   Emisor: " + EMAIL_EMISOR);
            System.out.println("   Receptor: " + emailReceptor);
            
            // Configuración de propiedades SMTP
            Properties props = new Properties();
            
            // Usar puerto 587 con STARTTLS (más compatible)
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", "587");
            
            // Configuración de timeouts
            props.put("mail.smtp.connectiontimeout", "10000");
            props.put("mail.smtp.timeout", "10000");
            props.put("mail.smtp.writetimeout", "10000");
            
            // Configuración SSL/TLS
            props.put("mail.smtp.ssl.trust", SMTP_HOST);
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            
            // Debug (útil para ver qué está pasando)
            props.put("mail.debug", "true");
            
            System.out.println("✅ Propiedades configuradas");
            
            // Crear sesión con autenticación
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_EMISOR, PASSWORD_EMISOR);
                }
            });
            
            session.setDebug(true); // Ver logs de conexión
            
            System.out.println("✅ Sesión creada");
            
            // Crear mensaje
            Message mensaje = new MimeMessage(session);
            mensaje.setFrom(new InternetAddress(EMAIL_EMISOR));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailReceptor));
            mensaje.setSubject("📊 Reporte de Simulación - " + reporte.getNombreEscenario());
            
            System.out.println("✅ Mensaje configurado");
            
            // Cuerpo del mensaje
            MimeBodyPart cuerpoMensaje = new MimeBodyPart();
            cuerpoMensaje.setContent(crearCuerpoHTML(reporte), "text/html; charset=utf-8");
            
            // Adjuntar PDF
            MimeBodyPart adjunto = new MimeBodyPart();
            File archivoPDF = new File(rutaPDF);
            
            if (!archivoPDF.exists()) {
                System.err.println("❌ El archivo PDF no existe: " + rutaPDF);
                return false;
            }
            
            java.nio.file.Path path = archivoPDF.toPath();
            byte[] pdfBytes = java.nio.file.Files.readAllBytes(path);
            
            ByteArrayDataSource dataSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
            adjunto.setDataHandler(new DataHandler(dataSource));
            adjunto.setFileName(archivoPDF.getName());
            
            System.out.println("✅ PDF adjuntado");
            
            // Crear multipart
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(cuerpoMensaje);
            multipart.addBodyPart(adjunto);
            
            mensaje.setContent(multipart);
            
            System.out.println("📤 Enviando email...");
            
            // Enviar
            Transport.send(mensaje);
            
            System.out.println("✅ Email enviado exitosamente a: " + emailReceptor);
            return true;
            
        } catch (AuthenticationFailedException e) {
            System.err.println("❌ ERROR DE AUTENTICACIÓN:");
            System.err.println("   - Verifica que EMAIL_EMISOR sea correcto");
            System.err.println("   - Verifica que PASSWORD_EMISOR sea el App Password (no la contraseña normal)");
            System.err.println("   - Asegúrate de tener verificación en 2 pasos activada");
            e.printStackTrace();
            return false;
            
        } catch (MessagingException e) {
            System.err.println("❌ ERROR DE CONEXIÓN:");
            System.err.println("   - Verifica tu conexión a internet");
            System.err.println("   - Verifica que tu firewall/antivirus no bloquee Java");
            System.err.println("   - Intenta desactivar temporalmente el antivirus");
            e.printStackTrace();
            return false;
            
        } catch (Exception e) {
            System.err.println("❌ Error al enviar email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Crea el cuerpo del email en HTML
     */
    private static String crearCuerpoHTML(Reporte reporte) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head><meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 20px; }");
        html.append(".container { background-color: white; padding: 30px; border-radius: 10px; max-width: 600px; margin: 0 auto; }");
        html.append("h1 { color: #2196F3; text-align: center; }");
        html.append("h2 { color: #333; border-bottom: 2px solid #2196F3; padding-bottom: 10px; }");
        html.append(".dato { margin: 10px 0; padding: 10px; background-color: #f9f9f9; border-left: 4px solid #2196F3; }");
        html.append(".dato strong { color: #2196F3; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #999; font-size: 12px; }");
        html.append("</style></head><body><div class='container'>");
        
        html.append("<h1>📊 Reporte de Simulación</h1>");
        html.append("<h2>").append(reporte.getNombreEscenario()).append("</h2>");
        
        html.append("<div class='dato'><strong>Total de Turnos:</strong> ")
            .append(reporte.getTotalTurnos()).append("</div>");
        
        html.append("<div class='dato'><strong>Población Final:</strong><br>");
        html.append("🦌 Presas: ").append(reporte.getCantidadFinalPresas()).append("<br>");
        html.append("🐆 Depredadores: ").append(reporte.getCantidadFinalDepredadores()).append("<br>");
        html.append("🦅 Carroñeros: ").append(reporte.getCantidadFinalTerceraEspecie()).append("</div>");
        
        html.append("<p style='margin-top: 20px; text-align: center; font-style: italic;'>");
        html.append("📄 Adjunto encontrará el reporte completo en PDF con gráficos detallados.");
        html.append("</p>");
        
        html.append("<div class='footer'>Sistema de Simulación de Ecosistemas<br>");
        html.append("Programación Orientada a Objetos - 2025</div>");
        html.append("</div></body></html>");
        
        return html.toString();
    }
}