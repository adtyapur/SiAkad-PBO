package id.ac.siakad.web;

import id.ac.siakad.domain.Peran;
import id.ac.siakad.service.Aturan;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/rekap")
public final class RekapServlet extends Web {
    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p)
            throws ServletException, IOException {
        var a = aktor(r);
        Aturan.izinkan(a, Peran.MAHASISWA);
        r.setAttribute("periode", krs.semester(a, a.getId()));
        String semester = param(r, "semester");
        if (semester != null && !semester.isBlank())
            r.setAttribute("rekap", nilai.susunTranskrip(a, semester));
        tampil(r, p, "rekap");
    }
}
