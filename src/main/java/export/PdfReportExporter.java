package export;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.table.TableModel;
import java.io.File;
import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PdfReportExporter implements ReportExporter {

    private static final int AMOUNT_COLUMN_INDEX = 5;

    @Override
    public void export(TableModel model, File outputFile) throws Exception {
        Document document = new Document(PageSize.A4.rotate());
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD);
            Font dataFont = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL);

            Paragraph title = new Paragraph("LabaKu - Laporan Manajemen Keuangan", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            Paragraph tanggal = new Paragraph(
                    "Tanggal cetak: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date())
            );
            tanggal.setAlignment(Element.ALIGN_RIGHT);
            tanggal.setSpacingAfter(15);
            document.add(tanggal);

            PdfPTable pdfTable = new PdfPTable(model.getColumnCount());
            pdfTable.setWidthPercentage(100);
            pdfTable.setWidths(new float[]{0.7f, 1.2f, 1.2f, 1.5f, 3f, 1.8f, 1.5f});

            for (int col = 0; col < model.getColumnCount(); col++) {
                PdfPCell cell = new PdfPCell(new Phrase(model.getColumnName(col), headerFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                pdfTable.addCell(cell);
            }

            NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object value = model.getValueAt(row, col);
                    String text = formatCell(value, col, rupiahFormat);
                    PdfPCell cell = new PdfPCell(new Phrase(text, dataFont));
                    cell.setPadding(5);
                    pdfTable.addCell(cell);
                }
            }

            document.add(pdfTable);
            document.close();
        } finally {
        }
    }

    private String formatCell(Object value, int col, NumberFormat rupiahFormat) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        if (col == AMOUNT_COLUMN_INDEX) {
            try {
                return rupiahFormat.format(Double.parseDouble(text));
            } catch (NumberFormatException ignored) {
                return text;
            }
        }
        return text;
    }
}
