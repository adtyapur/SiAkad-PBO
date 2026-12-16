package id.ac.siakad.web;

import id.ac.siakad.domain.*;
import id.ac.siakad.service.*;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/akademik")
public final class AkademikServlet extends Web {
    private final LayananAutentikasi layanan = new LayananAutentikasi(db);

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p)
            throws ServletException, IOException {
        Pengguna a = aktor(r);
        Aturan.izinkan(a, Peran.PENGURUS_AKADEMIK);
        String q = param(r, "q");
        boolean mk = "katalog".equals(param(r, "tab"));
        r.setAttribute("katalog", mk);
        if (mk) {
            r.setAttribute("mataKuliah", katalog.cari(a, q));
            r.setAttribute(
                    "dosen",
                    pengguna.cari(a, "").stream()
                            .filter(x -> x.getPeran() == Peran.DOSEN)
                            .toList());
        } else r.setAttribute("profil", pengguna.cari(a, q));
        tampil(r, p, "akademik");
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) {
        Pengguna a = aktor(r);
        Aturan.izinkan(a, Peran.PENGURUS_AKADEMIK);
        String aksi = param(r, "aksi"), id = param(r, "id"), kode = param(r, "kode");
        boolean mk = false;
        switch (String.valueOf(aksi)) {
            case "profil-baru" ->
                    pengguna.tambah(
                            a,
                            id,
                            param(r, "nama"),
                            param(r, "email"),
                            peran(r),
                            param(r, "nomor"),
                            param(r, "prodi"));
            case "profil-edit" -> pengguna.edit(a, id, param(r, "nama"), param(r, "email"));
            case "profil-hapus" -> pengguna.hapus(a, id);
            case "kode" ->
                    r.getSession().setAttribute("kodeAktivasi", layanan.terbitkanKode(a, id));
            case "mk-baru", "mk-edit" -> {
                katalog.simpan(
                        a,
                        aksi.equals("mk-baru"),
                        kode,
                        param(r, "nama"),
                        bilangan(r, "sks"),
                        param(r, "dosen"));
                mk = true;
            }
            case "mk-hapus" -> {
                katalog.hapus(a, kode);
                mk = true;
            }
            default -> throw new IllegalArgumentException("Pilihan administrasi tidak dikenal.");
        }
        kembali(r, p, mk ? "/akademik?tab=katalog" : "/akademik", "Perubahan tersimpan.");
    }
}
