package id.ac.siakad.service;

import static id.ac.siakad.data.BasisData.*;
import static id.ac.siakad.domain.Peran.*;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;

import java.sql.*;
import java.util.*;

public final class PengelolaMataKuliah {
    static final String SELECT =
            "SELECT m.kode,m.nama,m.sks,m.dosen_id,p.nama AS dosen_nama FROM mata_kuliah m LEFT"
                + " JOIN profil p ON p.id=m.dosen_id ";
    private final BasisData db;

    public PengelolaMataKuliah(BasisData db) {
        this.db = db;
    }

    static MataKuliah baca(ResultSet r) throws SQLException {
        return new MataKuliah(
                r.getString("kode"),
                r.getString("nama"),
                r.getInt("sks"),
                r.getString("dosen_id"),
                r.getString("dosen_nama"));
    }

    public List<MataKuliah> cari(Pengguna aktor, String kata) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK, MAHASISWA, DOSEN);
        String q = "%" + Objects.toString(kata, "").strip() + "%";
        return db.transaksi(
                c -> {
                    if (aktor.getPeran() == DOSEN)
                        return daftar(
                                c,
                                SELECT
                                        + "WHERE m.dosen_id=? AND (m.kode LIKE ? OR m.nama LIKE ?)"
                                        + " ORDER BY m.kode",
                                PengelolaMataKuliah::baca,
                                aktor.getId(),
                                q,
                                q);
                    String filter =
                            aktor.getPeran() == MAHASISWA ? "m.dosen_id IS NOT NULL AND " : "";
                    return daftar(
                            c,
                            SELECT
                                    + "WHERE "
                                    + filter
                                    + "(m.kode LIKE ? OR m.nama LIKE ?) ORDER BY m.kode",
                            PengelolaMataKuliah::baca,
                            q,
                            q);
                });
    }

    public void simpan(
            Pengguna aktor,
            boolean baru,
            String kodeInput,
            String namaInput,
            int sks,
            String dosenInput) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK);
        String kode = Aturan.teks(kodeInput, "Kode mata kuliah", 48);
        String nama = Aturan.teks(namaInput, "Nama mata kuliah", 120);
        String dosen = dosenInput == null || dosenInput.isBlank() ? null : dosenInput.strip();
        if (sks <= 0)
            throw new IllegalArgumentException("SKS harus berupa bilangan bulat positif.");
        db.transaksi(
                c -> {
                    if (dosen != null
                            && !ada(c, "SELECT 1 FROM profil WHERE id=? AND peran='DOSEN'", dosen))
                        throw new IllegalArgumentException("Pengampu harus memiliki profil dosen.");
                    if (baru)
                        return ubah(
                                c,
                                "INSERT INTO mata_kuliah(kode,nama,sks,dosen_id) VALUES(?,?,?,?)",
                                kode,
                                nama,
                                sks,
                                dosen);
                    var lama =
                            satu(
                                            c,
                                            SELECT + "WHERE m.kode=? FOR UPDATE",
                                            PengelolaMataKuliah::baca,
                                            kode)
                                    .orElseThrow(
                                            () ->
                                                    new IllegalArgumentException(
                                                            "Mata kuliah tidak ditemukan."));
                    if ((lama.sks() != sks || !Objects.equals(lama.dosenId(), dosen))
                            && ada(c, "SELECT 1 FROM krs_item WHERE kode_mk=? LIMIT 1", kode))
                        throw new IllegalArgumentException(
                                "Mata kuliah sudah ada di KRS. Hanya nama yang bisa diubah.");
                    return ubah(
                            c,
                            "UPDATE mata_kuliah SET nama=?,sks=?,dosen_id=? WHERE kode=?",
                            nama,
                            sks,
                            dosen,
                            kode);
                });
    }

    public void hapus(Pengguna aktor, String kode) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK);
        db.transaksi(
                c -> {
                    if (ubah(c, "DELETE FROM mata_kuliah WHERE kode=?", kode) == 0)
                        throw new IllegalArgumentException("Mata kuliah tidak ditemukan.");
                    return null;
                });
    }
}
