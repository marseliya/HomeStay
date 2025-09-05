package com.hotel.hotelbooking.service;

import java.awt.Color;
import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hotel.hotelbooking.model.Pemesanan;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class LaporanServ {

    public void exportLaporan(HttpServletResponse response, List<Pemesanan> data) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font fontTitle = new Font(Font.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Laporan Pemesanan", fontTitle);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" ")); 

        PdfPTable table = new PdfPTable(4); 
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setWidths(new float[]{2f, 2f, 2f, 3f});

        addTableHeader(table, "ID Hotel");
        addTableHeader(table, "ID User");
        addTableHeader(table, "Status");
        addTableHeader(table, "Uang Masuk");

        double totalUang = 0;

        for (Pemesanan p : data) {
            table.addCell(String.valueOf(p.getHotel().getId()));
            table.addCell(String.valueOf(p.getUser().getId()));
            table.addCell(p.getStatus().name());

            double uangMasuk = p.getJumlahDibayar();
            table.addCell("Rp " + String.format("%,.0f", uangMasuk));

            totalUang += uangMasuk;
        }

        document.add(table);

        document.add(new Paragraph(" "));
        Font fontTotal = new Font(Font.HELVETICA, 12, Font.BOLD);
        Paragraph total = new Paragraph("Total Uang Masuk: Rp " + String.format("%,.0f", totalUang), fontTotal);
        total.setAlignment(Paragraph.ALIGN_RIGHT);
        document.add(total);

        document.close();
    }

    private void addTableHeader(PdfPTable table, String headerTitle) {
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(Color.LIGHT_GRAY);
        header.setPadding(5);
        header.setPhrase(new Phrase(headerTitle, new Font(Font.HELVETICA, 12, Font.BOLD)));
        table.addCell(header);
    }
}
