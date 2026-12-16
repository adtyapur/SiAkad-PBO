package id.ac.siakad.service;

import static id.ac.siakad.data.BasisData.*;
import static id.ac.siakad.domain.Peran.*;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;

import java.util.*;

public final class PengelolaNilai {
    public record Peserta(
            long krsId,
            String mahasiswa,
            String nim,
            String semester,
            String kode,
            String mataKuliah,
            Double angka) {}

    private final BasisData db;

    public PengelolaNilai(BasisData db) {
        this.db = db;
    }

    public List<Peserta> peserta(Pengguna aktor) {
        Aturan.izinkan(aktor, DOSEN);
        return db.transaksi(
                c ->
                        daftar(
                                c,
                                """
SELECT k.id,p.nama,p.nomor,k.semester,m.kode,m.nama,n.angka
FROM krs_item i JOIN krs k ON k.id=i.krs_id JOIN profil p ON p.id=k.mahasiswa_id
JOIN mata_kuliah m ON m.kode=i.kode_mk LEFT JOIN nilai n ON n.krs_id=i.krs_id AND n.kode_mk=i.kode_mk
WHERE m.dosen_id=? ORDER BY k.semester DESC,m.kode,p.nama,k.id
""",
                                r ->
                                        new Peserta(
                                                r.getLong(1),
                                                r.getString(2),
                                                r.getString(3),
                                                r.getString(4),
                                                r.getString(5),
                                                r.getString(6),
                                                r.getObject(7, Double.class)),
                                aktor.getId()));
    }

    public void simpan(Pengguna aktor, long krsId, String kode, double angka, boolean koreksi) {
        Aturan.izinkan(aktor, DOSEN);
        Nilai.validasi(angka);
        db.transaksi(
                c -> {
                    KRS krs = LayananKrs.muat(c, krsId, true);
                    if (!ada(
                            c,
                            "SELECT 1 FROM krs_item i JOIN mata_kuliah m ON m.kode=i.kode_mk WHERE"
                                + " i.krs_id=? AND m.kode=? AND m.dosen_id=?",
                            krsId,
                            kode,
                            aktor.getId()))
                        throw new IllegalArgumentException(
                                "Hanya pengampu dapat menilai peserta yang mengambil mata kuliah"
                                    + " ini.");
                    boolean sudah =
                            ada(c, "SELECT 1 FROM nilai WHERE krs_id=? AND kode_mk=?", krsId, kode);
                    if (koreksi != sudah)
                        throw new IllegalArgumentException(
                                sudah
                                        ? "Nilai sudah ada. Gunakan koreksi."
                                        : "Belum ada nilai untuk dikoreksi.");
                    if (koreksi)
                        ubah(
                                c,
                                "UPDATE nilai SET angka=? WHERE krs_id=? AND kode_mk=?",
                                angka,
                                krsId,
                                kode);
                    else
                        ubah(
                                c,
                                "INSERT INTO nilai(krs_id,kode_mk,angka) VALUES(?,?,?)",
                                krsId,
                                kode,
                                angka);
                    if (!krs.isTerkunci()) {
                        krs.kunci();
                        ubah(c, "UPDATE krs SET terkunci=? WHERE id=?", krs.isTerkunci(), krsId);
                    }
                    return null;
                });
    }

    public Transkrip susunTranskrip(Pengguna aktor, String semesterInput) {
        Aturan.izinkan(aktor, MAHASISWA);
        String semester = Aturan.teks(semesterInput, "Semester", 48);
        return db.transaksi(
                c ->
                        new Transkrip(
                                aktor.getId(),
                                semester,
                                daftar(
                                        c,
                                        """
SELECT m.kode,m.nama,m.sks,n.angka FROM krs k JOIN nilai n ON n.krs_id=k.id
JOIN mata_kuliah m ON m.kode=n.kode_mk WHERE k.mahasiswa_id=? AND k.semester=? ORDER BY m.kode
""",
                                        r ->
                                                new Nilai(
                                                        r.getString(1),
                                                        r.getString(2),
                                                        r.getInt(3),
                                                        r.getDouble(4)),
                                        aktor.getId(),
                                        semester)));
    }
}
