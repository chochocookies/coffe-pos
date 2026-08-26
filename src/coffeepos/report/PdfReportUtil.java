package coffeepos.report;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Generator PDF sederhana berbasis OpenPDF (com.lowagie.text), dipakai oleh
 * semua form Laporan sebagai pengganti JasperReports. Alasan pindah: satu
 * dependency ringan, tanpa perlu file .jrxml terpisah, langsung dari
 * List&lt;Object[]&gt; hasil query -- konsisten dengan pendekatan yang sama
 * dipakai di proyek Starline SRMS.
 *
 * SETUP: butuh openpdf-#.#.#.jar di Libraries project (lihat SETUP_NOTES.txt).
 */
public final class PdfReportUtil {

    private static final Color BRAND = new Color(111, 78, 55);
    private static final Color STRIPE = new Color(248, 245, 242);
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd-MM-yyyy");
    private static final SimpleDateFormat DATETIME_FMT = new SimpleDateFormat("dd-MM-yyyy HH:mm");

    private PdfReportUtil() {
    }

    /**
     * @param file    tujuan file .pdf (dari JFileChooser)
     * @param title   judul laporan, mis. "Laporan Produk"
     * @param caption keterangan tambahan di bawah judul (mis. rentang tanggal), boleh null
     * @param headers header kolom tabel
     * @param rows    data baris; tipe umum (String, BigDecimal, java.sql.Date/Timestamp, Integer) diformat otomatis
     */
    public static void export(File file, String title, String caption, String[] headers, List<Object[]> rows) throws DocumentException, java.io.IOException {
        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 40, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();

        Paragraph brand = new Paragraph("CoffeePOS", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BRAND));
        brand.setAlignment(Element.ALIGN_CENTER);
        doc.add(brand);

        Paragraph titlePar = new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.DARK_GRAY));
        titlePar.setAlignment(Element.ALIGN_CENTER);
        titlePar.setSpacingBefore(2);
        doc.add(titlePar);

        if (caption != null && !caption.isEmpty()) {
            Paragraph captionPar = new Paragraph(caption, FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY));
            captionPar.setAlignment(Element.ALIGN_CENTER);
            captionPar.setSpacingAfter(14);
            doc.add(captionPar);
        } else {
            titlePar.setSpacingAfter(14);
        }

        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        table.setSpacingBefore(6);

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(BRAND);
            cell.setPadding(6);
            table.addCell(cell);
        }

        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        boolean shaded = false;
        for (Object[] row : rows) {
            for (Object val : row) {
                PdfPCell cell = new PdfPCell(new Phrase(format(val), bodyFont));
                cell.setPadding(5);
                if (shaded) cell.setBackgroundColor(STRIPE);
                table.addCell(cell);
            }
            shaded = !shaded;
        }
        if (rows.isEmpty()) {
            PdfPCell empty = new PdfPCell(new Phrase("Tidak ada data pada rentang/kriteria ini.", bodyFont));
            empty.setPadding(10);
            empty.setColspan(headers.length);
            table.addCell(empty);
        }
        doc.add(table);

        Paragraph footer = new Paragraph(
                "Dicetak " + DATETIME_FMT.format(new Date()) + "   |   Total baris: " + rows.size(),
                FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
        footer.setSpacingBefore(10);
        doc.add(footer);

        doc.close();
    }

    private static String format(Object val) {
        if (val == null) return "-";
        if (val instanceof BigDecimal) return "Rp" + String.format("%,d", ((BigDecimal) val).longValue()).replace(',', '.');
        if (val instanceof java.sql.Timestamp) return DATETIME_FMT.format((Date) val);
        if (val instanceof java.sql.Date) return DATE_FMT.format((Date) val);
        return String.valueOf(val);
    }
}
