package id.ac.siakad.web;

import id.ac.siakad.domain.*;
import id.ac.siakad.service.Aturan;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/nilai")
public final class NilaiServlet extends Web {
    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p)
            throws ServletException, IOException {
        var a = aktor(r);
        Aturan.izinkan(a, Peran.DOSEN);
        r.setAttribute("daftarMK", katalog.cari(a, ""));
        r.setAttribute("peserta", nilai.peserta(a));
        tampil(r, p, "nilai");
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) {
        Aturan.izinkan(aktor(r), Peran.DOSEN);
        String input = Aturan.teks(param(r, "angka"), "Nilai", 40);
        double angka;
        try {
            angka = Double.parseDouble(input.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Masukkan nilai berupa angka 0 sampai 100.");
        }
        String aksi = param(r, "aksi");
        if (!"input".equals(aksi) && !"koreksi".equals(aksi))
            throw new IllegalArgumentException("Pilihan nilai tidak dikenal.");
        nilai.simpan(aktor(r), idKrs(r), param(r, "kode"), angka, "koreksi".equals(aksi));
        kembali(r, p, "/nilai", "Nilai tersimpan.");
    }
}
