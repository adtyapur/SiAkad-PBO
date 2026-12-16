package id.ac.siakad.service;

import static id.ac.siakad.data.BasisData.*;
import static id.ac.siakad.domain.Peran.PENGURUS_AKADEMIK;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;

import java.sql.*;
import java.util.*;

public final class DirektoriPengguna {
    private final BasisData db;

    public DirektoriPengguna(BasisData db) {
        this.db = db;
    }

    public static Pengguna baca(ResultSet r) throws SQLException {
        String id = r.getString("id"),
                nama = r.getString("nama"),
                email = r.getString("email"),
                nomor = r.getString("nomor");
        return switch (Peran.valueOf(r.getString("peran"))) {
            case MAHASISWA -> new Mahasiswa(id, nama, email, nomor, r.getString("prodi"));
            case DOSEN -> new Dosen(id, nama, email, nomor);
            case PENGURUS_AKADEMIK -> new PengurusAkademik(id, nama, email, nomor);
        };
    }

    public Optional<Pengguna> pemilikAkun(String id, long akunId) {
        return db.transaksi(
                c ->
                        satu(
                                c,
                                "SELECT p.* FROM profil p JOIN akun a ON a.profil_id=p.id WHERE"
                                    + " p.id=? AND a.id=?",
                                DirektoriPengguna::baca,
                                id,
                                akunId));
    }

    public List<Pengguna> cari(Pengguna aktor, String cari) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK);
        String q = "%" + Objects.toString(cari, "").strip() + "%";
        return db.transaksi(
                c ->
                        daftar(
                                c,
                                "SELECT * FROM profil WHERE nama LIKE ? OR id LIKE ? OR nomor LIKE"
                                    + " ? OR email LIKE ? ORDER BY nama,id",
                                DirektoriPengguna::baca,
                                q,
                                q,
                                q,
                                q));
    }

    public void tambah(
            Pengguna aktor,
            String id,
            String nama,
            String email,
            Peran peran,
            String nomor,
            String prodi) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK);
        db.transaksi(
                c ->
                        ubah(
                                c,
                                "INSERT INTO profil(id,nama,email,peran,nomor,prodi)"
                                    + " VALUES(?,?,?,?,?,?)",
                                Aturan.teks(id, "ID profil", 48),
                                Aturan.teks(nama, "Nama", 120),
                                Aturan.email(email),
                                peran.name(),
                                Aturan.teks(nomor, "Nomor identitas", 48),
                                peran == Peran.MAHASISWA
                                        ? Aturan.teks(prodi, "Program studi", 120)
                                        : null));
    }

    public void edit(Pengguna aktor, String id, String nama, String email) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK);
        db.transaksi(
                c -> {
                    if (!ada(c, "SELECT 1 FROM profil WHERE id=? FOR UPDATE", id))
                        throw new IllegalArgumentException("Profil tidak ditemukan.");
                    return ubah(
                            c,
                            "UPDATE profil SET nama=?,email=? WHERE id=?",
                            Aturan.teks(nama, "Nama", 120),
                            Aturan.email(email),
                            id);
                });
    }

    public void hapus(Pengguna aktor, String id) {
        Aturan.izinkan(aktor, PENGURUS_AKADEMIK);
        if (aktor.getId().equalsIgnoreCase(id))
            throw new IllegalArgumentException("Akun yang sedang digunakan tidak dapat dihapus.");
        db.transaksi(
                c -> {
                    if (ubah(c, "DELETE FROM profil WHERE id=?", id) == 0)
                        throw new IllegalArgumentException("Profil tidak ditemukan.");
                    return null;
                });
    }
}
