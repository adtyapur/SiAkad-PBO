package id.ac.siakad.web;

import static id.ac.siakad.domain.Peran.*;

import id.ac.siakad.domain.*;
import id.ac.siakad.service.Aturan;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/krs")
public final class KrsServlet extends Web {
    private String mahasiswa(HttpServletRequest r, Pengguna a) {
        return a.getPeran() == MAHASISWA ? a.getId() : param(r, "mahasiswa");
    }

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p)
            throws ServletException, IOException {
        Pengguna a = aktor(r);
        Aturan.izinkan(a, MAHASISWA, PENGURUS_AKADEMIK);
        String id = mahasiswa(r, a), semester = param(r, "semester");
        if (a.getPeran() == PENGURUS_AKADEMIK)
            r.setAttribute(
                    "mahasiswa",
                    pengguna.cari(a, "").stream().filter(x -> x.getPeran() == MAHASISWA).toList());
        if (id != null && !id.isBlank()) r.setAttribute("periode", krs.semester(a, id));
        if (id != null && !id.isBlank() && semester != null && !semester.isBlank()) {
            r.setAttribute("dicari", true);
            r.setAttribute("pemilik", id);
            var hasil = krs.cari(a, id, semester);
            if (hasil.isPresent()) {
                KRS data = hasil.get();
                r.setAttribute("krs", data);
                if (!data.isTerkunci())
                    r.setAttribute(
                            "tersedia",
                            katalog.cari(a, "").stream()
                                    .filter(
                                            m ->
                                                    m.dosenId() != null
                                                            && data.getPilihan().stream()
                                                                    .noneMatch(
                                                                            x ->
                                                                                    x.kode()
                                                                                            .equals(
                                                                                                    m
                                                                                                            .kode())))
                                    .toList());
            }
        }
        tampil(r, p, "krs");
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) {
        Pengguna a = aktor(r);
        Aturan.izinkan(a, MAHASISWA, PENGURUS_AKADEMIK);
        String id = Aturan.teks(mahasiswa(r, a), "Mahasiswa", 48);
        String semester = Aturan.teks(param(r, "semester"), "Semester", 48);
        switch (String.valueOf(param(r, "aksi"))) {
            case "buat" -> krs.buat(a, id, semester);
            case "tambah", "batal" -> {
                KRS data =
                        krs.cari(a, id, semester)
                                .orElseThrow(
                                        () -> new IllegalArgumentException("KRS tidak ditemukan."));
                krs.ubahPilihan(
                        a, data.getId(), param(r, "kode"), "tambah".equals(param(r, "aksi")));
            }
            default -> throw new IllegalArgumentException("Pilih tindakan KRS yang tersedia.");
        }
        kembali(
                r,
                p,
                "/krs?mahasiswa=" + kodeUrl(id) + "&semester=" + kodeUrl(semester),
                "KRS tersimpan.");
    }
}
