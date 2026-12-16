package id.ac.siakad.service;

import static id.ac.siakad.data.BasisData.*;
import static id.ac.siakad.domain.Peran.*;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;

import java.sql.*;
import java.util.*;

public final class LayananKrs {
    private final BasisData db;

    public LayananKrs(BasisData db) {
        this.db = db;
    }

    private static void akses(Pengguna aktor, String mahasiswa) {
        Aturan.izinkan(aktor, MAHASISWA, PENGURUS_AKADEMIK);
        if (aktor.getPeran() == MAHASISWA && !aktor.getId().equals(mahasiswa))
            throw new SecurityException("Mahasiswa hanya dapat membuka KRS sendiri.");
    }

    private static List<MataKuliah> pilihan(Connection c, long id) throws SQLException {
        return daftar(
                c,
                PengelolaMataKuliah.SELECT
                        + "JOIN krs_item i ON i.kode_mk=m.kode WHERE i.krs_id=? ORDER BY m.kode",
                PengelolaMataKuliah::baca,
                id);
    }

    static KRS muat(Connection c, long id, boolean kunciBaris) throws SQLException {
        String sql =
                "SELECT id,mahasiswa_id,semester,terkunci FROM krs WHERE id=?"
                        + (kunciBaris ? " FOR UPDATE" : "");
        var k =
                satu(
                                c,
                                sql,
                                r ->
                                        new KRS(
                                                r.getLong("id"),
                                                r.getString("mahasiswa_id"),
                                                r.getString("semester"),
                                                r.getBoolean("terkunci"),
                                                List.of()),
                                id)
                        .orElseThrow(() -> new IllegalArgumentException("KRS tidak ditemukan."));
        return new KRS(
                k.getId(), k.getMahasiswaId(), k.getSemester(), k.isTerkunci(), pilihan(c, id));
    }

    public Optional<KRS> cari(Pengguna aktor, String mahasiswa, String semesterInput) {
        akses(aktor, mahasiswa);
        String semester = Aturan.teks(semesterInput, "Semester", 48);
        return db.transaksi(
                c -> {
                    var id =
                            satu(
                                    c,
                                    "SELECT id FROM krs WHERE mahasiswa_id=? AND semester=?",
                                    r -> r.getLong(1),
                                    mahasiswa,
                                    semester);
                    return id.isEmpty() ? Optional.empty() : Optional.of(muat(c, id.get(), false));
                });
    }

    public void buat(Pengguna aktor, String mahasiswa, String semester) {
        akses(aktor, mahasiswa);
        db.transaksi(
                c -> {
                    if (!ada(c, "SELECT 1 FROM profil WHERE id=? AND peran='MAHASISWA'", mahasiswa))
                        throw new IllegalArgumentException("Pilih profil mahasiswa.");
                    return ubah(
                            c,
                            "INSERT INTO krs(mahasiswa_id,semester) VALUES(?,?)",
                            mahasiswa,
                            Aturan.teks(semester, "Semester", 48));
                });
    }

    public void ubahPilihan(Pengguna aktor, long id, String kode, boolean tambah) {
        Aturan.izinkan(aktor, MAHASISWA, PENGURUS_AKADEMIK);
        db.transaksi(
                c -> {
                    KRS krs = muat(c, id, true);
                    akses(aktor, krs.getMahasiswaId());
                    if (krs.isTerkunci())
                        throw new IllegalArgumentException(
                                "KRS sudah terkunci karena nilai pertama telah tersimpan.");
                    if (tambah) {
                        if (!ada(
                                c,
                                "SELECT 1 FROM mata_kuliah WHERE kode=? AND dosen_id IS NOT NULL"
                                    + " FOR UPDATE",
                                kode))
                            throw new IllegalArgumentException(
                                    "Pilih mata kuliah yang sudah mempunyai pengampu.");
                        ubah(c, "INSERT INTO krs_item(krs_id,kode_mk) VALUES(?,?)", id, kode);
                    } else if (ubah(
                                    c,
                                    "DELETE FROM krs_item WHERE krs_id=? AND kode_mk=?",
                                    id,
                                    kode)
                            == 0) {
                        throw new IllegalArgumentException("Mata kuliah ini belum ada dalam KRS.");
                    }
                    return null;
                });
    }

    public List<String> semester(Pengguna aktor, String mahasiswa) {
        akses(aktor, mahasiswa);
        return db.transaksi(
                c ->
                        daftar(
                                c,
                                "SELECT semester FROM krs WHERE mahasiswa_id=? ORDER BY semester"
                                    + " DESC",
                                r -> r.getString(1),
                                mahasiswa));
    }
}
