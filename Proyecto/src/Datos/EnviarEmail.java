/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import Modelo.Reporte;

import javax.mail.*;
import javax.mail.internet.*;
import java.io.File;
import java.util.Properties;
import javax.activation.DataHandler;

/**
 *
 * @author aleja
 */
public class EnviarEmail {
    
     // Configuración del servidor SMTP (Gmail)
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "465";
    
    // Credenciales del emisor (CAMBIAR CON TUS DATOS)
    private static final String EMAIL_EMISOR = "ocupovacaciones@gmail.com"; 
    private static final String PASSWORD_EMISOR = "lasocupoya2025"; 
    
    /**
     * Envía el reporte por email
     * @param emailReceptor Email del usuario
     * @param rutaPDF Ruta del archivo PDF
     * @param reporte Objeto Reporte
     * @return true si se envió exitosamente
     */
    public static boolean enviarReportePorEmail(String emailReceptor, String rutaPDF, Reporte reporte) {
    try {
        // 1. Configurar propiedades CON TLS ACTUALIZADO
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.ssl.trust", SMTP_HOST);
        
        // ✅ AGREGAR ESTAS LÍNEAS CRÍTICAS:
        props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        props.put("mail.smtp.ssl.ciphersuites", 
            "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256," +
            "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        
        // 2. Crear sesión
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_EMISOR, PASSWORD_EMISOR);
            }
        });
        
        // 3. Crear mensaje
        Message mensaje = new MimeMessage(session);
        mensaje.setFrom(new InternetAddress(EMAIL_EMISOR));
        mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailReceptor));
        mensaje.setSubject("📊 Reporte de Simulación - " + reporte.getNombreEscenario());
        
        // 4. Crear cuerpo del mensaje
        MimeBodyPart cuerpoMensaje = new MimeBodyPart();
        cuerpoMensaje.setContent(crearCuerpoHTML(reporte), "text/html; charset=utf-8");
        
        // 5. Adjuntar PDF (SIN javax.activation)
        MimeBodyPart adjunto = new MimeBodyPart();
        File archivoPDF = new File(rutaPDF);
        
        // Leer archivo como bytes
        java.nio.file.Path path = archivoPDF.toPath();
        byte[] pdfBytes = java.nio.file.Files.readAllBytes(path);
        
        // Crear DataSource manualmente
        javax.mail.util.ByteArrayDataSource dataSource = 
            new javax.mail.util.ByteArrayDataSource(pdfBytes, "application/pdf");
        
        adjunto.setDataHandler(new DataHandler(dataSource));
        adjunto.setFileName(archivoPDF.getName());
        
        // 6. Crear multipart y enviar
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(cuerpoMensaje);
        multipart.addBodyPart(adjunto);
        
        mensaje.setContent(multipart);
        
        // 7. Enviar
        Transport.send(mensaje);
        
        System.out.println("✅ Email enviado a: " + emailReceptor);
        return true;
        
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
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 20px; }");
        html.append(".container { background-color: white; padding: 30px; border-radius: 10px; max-width: 600px; margin: 0 auto; }");
        html.append("h1 { color: #2196F3; text-align: center; }");
        html.append("h2 { color: #333; border-bottom: 2px solid #2196F3; padding-bottom: 10px; }");
        html.append(".dato { margin: 10px 0; padding: 10px; background-color: #f9f9f9; border-left: 4px solid #2196F3; }");
        html.append(".dato strong { color: #2196F3; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #999; font-size: 12px; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class='container'>");
        
        // Encabezado
        html.append("<h1>📊 Reporte de Simulación</h1>");
        html.append("<h2>").append(reporte.getNombreEscenario()).append("</h2>");
        
        // Datos principales
        html.append("<div class='dato'><strong>Total de Turnos:</strong> ")
            .append(reporte.getTotalTurnos()).append("</div>");
        
        html.append("<div class='dato'><strong>Población Final:</strong><br>");
        html.append("🦌 Presas: ").append(reporte.getCantidadFinalPresas()).append("<br>");
        html.append("🐆 Depredadores: ").append(reporte.getCantidadFinalDepredadores()).append("<br>");
        html.append("🦅 Carroñeros: ").append(reporte.getCantidadFinalTerceraEspecie()).append("</div>");
        
        // Extinciones
        html.append("<div class='dato'><strong>Extinciones:</strong><br>");
        
        if (reporte.getTurnoExtincionPresas() != -1) {
            html.append("❌ Presas: Turno ").append(reporte.getTurnoExtincionPresas()).append("<br>");
        } else {
            html.append("✅ Presas: Sobrevivieron<br>");
        }
        
        if (reporte.getTurnoExtincionDepredadores() != -1) {
            html.append("❌ Depredadores: Turno ").append(reporte.getTurnoExtincionDepredadores()).append("<br>");
        } else {
            html.append("✅ Depredadores: Sobrevivieron<br>");
        }
        
        if (reporte.getTurnoExtincionTerceraEspecie() != -1) {
            html.append("❌ Carroñeros: Turno ").append(reporte.getTurnoExtincionTerceraEspecie());
        } else {
            html.append("✅ Carroñeros: Sobrevivieron");
        }
        
        html.append("</div>");
        
        // Ocupación
        html.append("<div class='dato'><strong>Ocupación Final:</strong> ")
            .append(String.format("%.2f%%", reporte.getPorcentajeOcupacionFinal()))
            .append("</div>");
        
        // Nota
        html.append("<p style='margin-top: 20px; text-align: center; font-style: italic;'>");
        html.append("📄 Adjunto encontrará el reporte completo en PDF con gráficos detallados.");
        html.append("</p>");
        
        // Footer
        html.append("<div class='footer'>");
        html.append("Sistema de Simulación de Ecosistemas<br>");
        html.append("Programación Orientada a Objetos - 2025");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }
}
