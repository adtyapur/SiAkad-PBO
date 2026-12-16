package id.ac.siakad.web;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;
import id.ac.siakad.service.*;

import javax.servlet.*;
import javax.servlet.http.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public abstract class Web extends HttpServlet {
    protected final BasisData db = BasisData.dariLingkungan();
    protected final DirektoriPengguna pengguna = new DirektoriPengguna(db);
    protected final LayananKrs krs = new LayananKrs(db);
    protected final PengelolaMataKuliah katalog = new PengelolaMataKuliah(db);
    protected final PengelolaNilai nilai = new PengelolaNilai(db);

    protected static Pengguna aktor(HttpServletRequest r) {
        return (Pengguna) r.getAttribute("aktor");
    }

    protected static String param(HttpServletRequest r, String nama) {
        return r.getParameter(nama);
    }

    protected static Peran peran(HttpServletRequest r) {
        try {
            return Peran.valueOf(param(r, "peran"));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Pilih peran yang tersedia.");
        }
    }

    protected static int bilangan(HttpServletRequest r, String nama) {
        try {
            return Integer.parseInt(param(r, nama));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Isi " + nama + " dengan bilangan bulat.");
        }
    }

    protected static long idKrs(HttpServletRequest r) {
        try {
            return Long.parseLong(param(r, "krsId"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Pilih KRS yang tersedia.");
        }
    }

    protected static String kodeUrl(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    protected static void tampil(HttpServletRequest r, HttpServletResponse p, String nama)
            throws IOException, ServletException {
        r.getRequestDispatcher("/WEB-INF/views/" + nama + ".jsp").forward(r, p);
    }

    protected static void kembali(
            HttpServletRequest r, HttpServletResponse p, String url, String pesan) {
        if (pesan != null) r.getSession().setAttribute("pesan", pesan);
        p.setStatus(HttpServletResponse.SC_SEE_OTHER);
        p.setHeader("Location", r.getContextPath() + url);
    }
}
