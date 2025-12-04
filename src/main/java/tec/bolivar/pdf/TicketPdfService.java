package tec.bolivar.pdf;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import tec.bolivar.model.DetallePedido;
import tec.bolivar.model.Pedido;

@Service
public class TicketPdfService {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Genera el ticket PDF usando:
     * - Pedido (cabecera)
     * - Detalles (cantidades, precios)
     * - nombresProducto: mapa idProducto -> nombre para imprimir
     */
    public byte[] generarTicket(Pedido pedido,
                                List<DetallePedido> detalles,
                                Map<Integer, String> nombresProducto) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Document doc = new Document(PageSize.A5, 20, 20, 20, 20);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            // ===== Encabezado =====
            Paragraph title = new Paragraph("TICKET DE VENTA",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Pedido #: " + pedido.getIdPedido()));
            if (pedido.getCliente() != null && pedido.getCliente().getNombre() != null) {
                doc.add(new Paragraph("Cliente: " + pedido.getCliente().getNombre()));
            }
            if (pedido.getFecha() != null) {
                doc.add(new Paragraph("Fecha: " + DF.format(pedido.getFecha())));
            }
            doc.add(new Paragraph(" "));

            // ===== Tabla =====
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell(header("Producto"));
            table.addCell(header("Cant."));
            table.addCell(header("Precio"));
            table.addCell(header("Subtotal"));

            BigDecimal total = BigDecimal.ZERO;

            if (detalles != null && !detalles.isEmpty()) {
                for (DetallePedido det : detalles) {
                    String nombre = nombresProducto.getOrDefault(det.getIdProducto(), "Producto");
                    BigDecimal cant = BigDecimal.valueOf(det.getCantidad() != null ? det.getCantidad() : 0);
                    BigDecimal precio = det.getPrecioUnitario() != null ? det.getPrecioUnitario() : BigDecimal.ZERO;
                    BigDecimal sub = precio.multiply(cant);

                    table.addCell(cell(nombre, Element.ALIGN_LEFT));
                    table.addCell(cell(strip(cant), Element.ALIGN_CENTER));
                    table.addCell(cell("$" + two(precio), Element.ALIGN_RIGHT));
                    table.addCell(cell("$" + two(sub), Element.ALIGN_RIGHT));

                    total = total.add(sub);
                }
            }

            doc.add(table);

            // ===== Total =====
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Total: $" + two(total),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));

            // ===== Pie =====
            doc.add(new Paragraph("\n¡Gracias por su compra!",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10)));

            doc.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generando ticket PDF", e);
        }
    }

    // --- helpers mínimos ---
    private static PdfPCell header(String t) {
        PdfPCell c = new PdfPCell(new Phrase(t, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        return c;
    }
    private static PdfPCell cell(String t, int align) {
        PdfPCell c = new PdfPCell(new Phrase(t, FontFactory.getFont(FontFactory.HELVETICA, 9)));
        c.setHorizontalAlignment(align);
        return c;
    }
    private static String strip(BigDecimal n) { return n.stripTrailingZeros().toPlainString(); }
    private static String two(BigDecimal n) {
        return (n == null ? BigDecimal.ZERO : n).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
