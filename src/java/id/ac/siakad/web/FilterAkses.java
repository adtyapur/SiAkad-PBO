package id.ac.siakad.web;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;
import id.ac.siakad.service.*;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

import java.io.IOException;
import java.util.Objects;

@WebFilter(urlPatterns = {"/app", "/akun", "/akademik", "/krs", "/nilai", "/rekap"})
public final class FilterAkses implements Filter {
    private final DirektoriPengguna profil = new DirektoriPengguna(BasisData.dariLingkungan());

    @Override
    public void doFilter(ServletRequest raw, ServletResponse reply, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) raw;
        HttpServletResponse p = (HttpServletResponse) reply;
        r.setCharacterEncoding("UTF-8");
        p.setCharacterEncoding("UTF-8");
        p.setHeader("Cache-Control", "no-store");
        p.setHeader("X-Content-Type-Options", "nosniff");
        HttpSession http = r.getSession();
        if (http.getAttribute("csrf") == null)
            http.setAttribute("csrf", LayananAutentikasi.token());
        try {
            Sesi sesi = (Sesi) http.getAttribute("sesi");
            Pengguna aktor =
                    sesi == null || !sesi.isAktif()
                            ? null
                            : profil.pemilikAkun(sesi.getPemilikId(), sesi.getAkunId())
                                    .orElse(null);
            if (aktor == null && !"/akun".equals(r.getServletPath())) {
                Web.kembali(r, p, "/akun", null);
                return;
            }
            if ("POST".equals(r.getMethod())
                    && !Objects.equals(http.getAttribute("csrf"), r.getParameter("csrf")))
                throw new SecurityException("Formulir sudah tidak berlaku. Buka halaman kembali.");
            r.setAttribute("aktor", aktor);
            if ("GET".equals(r.getMethod())) {
                r.setAttribute("pesan", http.getAttribute("pesan"));
                http.removeAttribute("pesan");
                if ("/akademik".equals(r.getServletPath())) {
                    r.setAttribute("kodeAktivasi", http.getAttribute("kodeAktivasi"));
                    http.removeAttribute("kodeAktivasi");
                }
            }
            chain.doFilter(raw, reply);
        } catch (SecurityException e) {
            gagal(r, p, 403, e.getMessage());
        } catch (IllegalArgumentException e) {
            gagal(r, p, 422, e.getMessage());
        } catch (IllegalStateException e) {
            r.getServletContext().log("Permintaan SiAkad gagal", e);
            gagal(
                    r,
                    p,
                    500,
                    "Layanan belum dapat menyimpan atau membaca data. Periksa konfigurasi basis"
                        + " data.");
        }
    }

    private void gagal(HttpServletRequest r, HttpServletResponse p, int status, String pesan)
            throws ServletException, IOException {
        if (p.isCommitted()) throw new ServletException(pesan);
        p.setStatus(status);
        r.setAttribute("alasan", pesan);
        r.setAttribute("kembaliKe", r.getServletPath());
        Web.tampil(r, p, "kesalahan");
    }
}
