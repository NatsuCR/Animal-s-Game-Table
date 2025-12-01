/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import Modelo.Reporte;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import org.jfree.chart.ChartPanel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author aleja
 */
public class GeneradorPDF {
    
     // Colores corporativos
    private static final BaseColor COLOR_HEADER = new BaseColor(33, 150, 243);
    private static final BaseColor COLOR_TEXT = BaseColor.DARK_GRAY;
    
    /**
     * Genera un PDF con el reporte completo
     * @param reporte Objeto Reporte con los datos
     * @param panelGraficoPoblacion Panel con gráfico de población
     * @param panelGraficoOcupacion Panel con gráfico de ocupación
     * @return Ruta del archivo PDF generado, o null si falló
     */
    public static String generarReportePDF(Reporte reporte, ChartPanel panelGraficoPoblacion, ChartPanel panelGraficoOcupacion) {
        try {
            // 1. Crear carpeta de reportes si no existe
            File carpetaReportes = new File("reportes");
            if (!carpetaReportes.exists()) {
                carpetaReportes.mkdirs();
            }
            
            // 2. Nombre del archivo con timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String nombreArchivo = "reportes/Reporte_" + reporte.getNombreEscenario().replace(" ", "_") + "_" + sdf.format(new Date()) + ".pdf";
            
            // 3. Crear documento
            Document documento = new Document(PageSize.A4);
            PdfWriter.getInstance(documento, new FileOutputStream(nombreArchivo));
            
            documento.open();
            
            // 4. Agregar contenido
            agregarEncabezado(documento, reporte);
            agregarDatosGenerales(documento, reporte);
            agregarGraficos(documento, panelGraficoPoblacion, panelGraficoOcupacion);
            agregarPiePagina(documento);
            
            documento.close();
            
            System.out.println("✅ PDF generado: " + nombreArchivo);
            return new File(nombreArchivo).getAbsolutePath();
            
        } catch (Exception e) {
            System.err.println("❌ Error al generar PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Agrega el encabezado del documento
     */
    private static void agregarEncabezado(Document documento, Reporte reporte) throws DocumentException {
        // Título principal
        Font fuenteTitulo = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, COLOR_HEADER);
        Paragraph titulo = new Paragraph("REPORTE DE SIMULACIÓN", fuenteTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(10);
        documento.add(titulo);
        
        // Subtítulo con escenario
        Font fuenteSubtitulo = new Font(Font.FontFamily.HELVETICA, 14, Font.NORMAL, COLOR_TEXT);
        Paragraph subtitulo = new Paragraph("Escenario: " + reporte.getNombreEscenario(), fuenteSubtitulo);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(5);
        documento.add(subtitulo);
        
        // Extensión activa
        Paragraph extension = new Paragraph("Extensión: " + reporte.getExtensionActiva(), fuenteSubtitulo);
        extension.setAlignment(Element.ALIGN_CENTER);
        extension.setSpacingAfter(20);
        documento.add(extension);
        
        // Línea separadora
        documento.add(new Paragraph(" "));
        documento.add(new LineSeparator());
        documento.add(new Paragraph(" "));
    }
    
    /**
     * Agrega los datos generales de la simulación
     */
    private static void agregarDatosGenerales(Document documento, Reporte reporte) throws DocumentException {
        Font fuenteSeccion = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COLOR_HEADER);
        Font fuenteNormal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, COLOR_TEXT);
        
        // Título de sección
        Paragraph tituloSeccion = new Paragraph("📊 DATOS GENERALES", fuenteSeccion);
        tituloSeccion.setSpacingBefore(10);
        tituloSeccion.setSpacingAfter(10);
        documento.add(tituloSeccion);
        
        // Tabla con datos
        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);
        tabla.setSpacingAfter(20);
        
        // Encabezados de tabla
        PdfPCell headerCell = new PdfPCell();
        headerCell.setBackgroundColor(COLOR_HEADER);
        headerCell.setPadding(8);
        
        Font fuenteHeader = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
        
        headerCell.setPhrase(new Phrase("Métrica", fuenteHeader));
        tabla.addCell(headerCell);
        
        headerCell.setPhrase(new Phrase("Valor", fuenteHeader));
        tabla.addCell(headerCell);
        
        // Datos
        agregarFilaTabla(tabla, "Total de Turnos Ejecutados", String.valueOf(reporte.getTotalTurnos()));
        agregarFilaTabla(tabla, "Población Final - Presas", String.valueOf(reporte.getCantidadFinalPresas()));
        agregarFilaTabla(tabla, "Población Final - Depredadores", String.valueOf(reporte.getCantidadFinalDepredadores()));
        agregarFilaTabla(tabla, "Población Final - Carroñeros", String.valueOf(reporte.getCantidadFinalTerceraEspecie()));
        
        // Extinciones
        String txtExtincionPresas = reporte.getTurnoExtincionPresas() != -1 
            ? "Turno " + reporte.getTurnoExtincionPresas() 
            : "No se extinguió";
        agregarFilaTabla(tabla, "Extinción - Presas", txtExtincionPresas);
        
        String txtExtincionDepredadores = reporte.getTurnoExtincionDepredadores() != -1 
            ? "Turno " + reporte.getTurnoExtincionDepredadores() 
            : "No se extinguió";
        agregarFilaTabla(tabla, "Extinción - Depredadores", txtExtincionDepredadores);
        
        String txtExtincionCarroneros = reporte.getTurnoExtincionTerceraEspecie() != -1 
            ? "Turno " + reporte.getTurnoExtincionTerceraEspecie() 
            : "No se extinguió";
        agregarFilaTabla(tabla, "Extinción - Carroñeros", txtExtincionCarroneros);
        
        // Ocupación
        agregarFilaTabla(tabla, "Ocupación Final del Ecosistema", 
            String.format("%.2f%%", reporte.getPorcentajeOcupacionFinal()));
        
        documento.add(tabla);
    }
    
    /**
     * Agrega una fila a la tabla
     */
    private static void agregarFilaTabla(PdfPTable tabla, String columna1, String columna2) {
        Font fuenteCelda = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, COLOR_TEXT);
        
        PdfPCell celda1 = new PdfPCell(new Phrase(columna1, fuenteCelda));
        celda1.setPadding(5);
        celda1.setBorderColor(BaseColor.LIGHT_GRAY);
        tabla.addCell(celda1);
        
        PdfPCell celda2 = new PdfPCell(new Phrase(columna2, fuenteCelda));
        celda2.setPadding(5);
        celda2.setBorderColor(BaseColor.LIGHT_GRAY);
        tabla.addCell(celda2);
    }
    
    /**
     * Agrega los gráficos al PDF
     */
    private static void agregarGraficos(Document documento, ChartPanel panelGraficoPoblacion, ChartPanel panelGraficoOcupacion) throws Exception {
        Font fuenteSeccion = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COLOR_HEADER);
        
        // Título de sección
        Paragraph tituloSeccion = new Paragraph("📈 GRÁFICOS", fuenteSeccion);
        tituloSeccion.setSpacingBefore(10);
        tituloSeccion.setSpacingAfter(10);
        documento.add(tituloSeccion);
        
        // 1. Gráfico de Población
        BufferedImage imagenPoblacion = panelGraficoPoblacion.getChart().createBufferedImage(500, 350);
        File tempPoblacion = File.createTempFile("grafico_poblacion", ".png");
        ImageIO.write(imagenPoblacion, "png", tempPoblacion);
        
        Image imgPoblacion = Image.getInstance(tempPoblacion.getAbsolutePath());
        imgPoblacion.scaleToFit(500, 350);
        imgPoblacion.setAlignment(Element.ALIGN_CENTER);
        documento.add(imgPoblacion);
        tempPoblacion.delete();
        
        documento.add(new Paragraph(" "));
        
        // 2. Gráfico de Ocupación
        BufferedImage imagenOcupacion = panelGraficoOcupacion.getChart().createBufferedImage(500, 350);
        File tempOcupacion = File.createTempFile("grafico_ocupacion", ".png");
        ImageIO.write(imagenOcupacion, "png", tempOcupacion);
        
        Image imgOcupacion = Image.getInstance(tempOcupacion.getAbsolutePath());
        imgOcupacion.scaleToFit(500, 350);
        imgOcupacion.setAlignment(Element.ALIGN_CENTER);
        documento.add(imgOcupacion);
        tempOcupacion.delete();
    }
    
    /**
     * Agrega el pie de página
     */
    private static void agregarPiePagina(Document documento) throws DocumentException {
        documento.add(new Paragraph(" "));
        documento.add(new LineSeparator());
        
        Font fuentePie = new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.GRAY);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        Paragraph pie = new Paragraph("Generado el: " + sdf.format(new Date()), fuentePie);
        pie.setAlignment(Element.ALIGN_CENTER);
        pie.setSpacingBefore(10);
        documento.add(pie);
        
        Paragraph sistema = new Paragraph("Sistema de Simulación de Ecosistemas - POO 2025", fuentePie);
        sistema.setAlignment(Element.ALIGN_CENTER);
        documento.add(sistema);
    }
}
