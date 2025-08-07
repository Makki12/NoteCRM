package util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import model.Customer;
import java.awt.Color;
import java.io.FileOutputStream;
import java.util.List;

public class PdfExporter {
    public static void exportCustomerList(List<Customer> customers, String path) {
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(path));
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph("Müşteri Listesi", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            PdfPTable table = new PdfPTable(6); // 6 sütun
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            String[] headers = {"Ad Soyad", "Firma", "Telefon", "E-posta", "Durum", "Notlar"};
            for (String h : headers) {
                PdfPCell header = new PdfPCell(new Phrase(h));
                header.setBackgroundColor(new Color(220, 220, 220)); // LIGHT_GRAY alternatifi
                table.addCell(header);
            }

            for (Customer c : customers) {
                table.addCell(c.getName());
                table.addCell(c.getCompany());
                table.addCell(c.getPhone());
                table.addCell(c.getEmail());
                table.addCell(c.getStatus());
                table.addCell(c.getNotes());
            }

            document.add(table);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }
}
