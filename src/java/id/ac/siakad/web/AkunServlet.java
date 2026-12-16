package id.ac.siakad.web;

import id.ac.siakad.domain.*;
import id.ac.siakad.service.*;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/akun")
public final class AkunServlet extends Web {
    private final LayananAutentikasi layanan = new LayananAutentikasi(db);
    private final Autentikasi autentikasi = layanan;

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p)
            throws ServletException, IOException {
        if (aktor(r) != null) {
            kembali(r, p, "/app", null);
            return;
        }
        r.setAttribute("daftar", "daftar".equals(param(r, "mode")));
        tampil(r, p, "akun");
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) {
        String aksi = param(r, "aksi");
        if ("logout".equals(aksi)) {
            autentikasi.logout((Sesi) r.getSession().getAttribute("sesi"));
            r.getSession().invalidate();
            kembali(r, p, "/akun", null);
        } else if ("daftar".equals(aksi)) {
            if (layanan.registrasi(param(r, "email"), param(r, "sandi"), peran(r), param(r, "kode"))
                    .isEmpty())
                throw new IllegalArgumentException(
                        "Registrasi gagal. Cocokkan kode, email, dan peran dengan profil dari"
                            + " pengurus.");
            kembali(r, p, "/akun", "Akun aktif. Silakan masuk.");
        } else if ("login".equals(aksi)) {
            Sesi sesi =
                    autentikasi
                            .login(param(r, "email"), param(r, "sandi"))
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Email atau kata sandi belum cocok."));
            r.getSession().invalidate();
            r.getSession(true).setAttribute("sesi", sesi);
            kembali(r, p, "/app", null);
        } else throw new IllegalArgumentException("Pilihan akun tidak dikenal.");
    }
}
