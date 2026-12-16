package id.ac.siakad.service;

import static id.ac.siakad.data.BasisData.*;

import id.ac.siakad.data.BasisData;
import id.ac.siakad.domain.*;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.sql.*;
import java.util.*;

public final class LayananAutentikasi implements Autentikasi {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final BasisData db;

    public LayananAutentikasi(BasisData db) {
        this.db = db;
    }

    public static String token() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String ringkas(String kode) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(kode.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public String terbitkanKode(Pengguna aktor, String id) {
        Aturan.izinkan(aktor, Peran.PENGURUS_AKADEMIK);
        return db.transaksi(c -> buatKode(c, id));
    }

    private String buatKode(Connection c, String id) throws SQLException {
        if (!ada(c, "SELECT 1 FROM profil WHERE id=? FOR UPDATE", id))
            throw new IllegalArgumentException("Profil tidak ditemukan.");
        if (ada(c, "SELECT 1 FROM akun WHERE profil_id=?", id))
            throw new IllegalArgumentException("Profil ini sudah memiliki akun.");
        String kode = token();
        ubah(
                c,
                "INSERT INTO kode_aktivasi(profil_id,kode_hash) VALUES(?,?) ON DUPLICATE KEY UPDATE"
                    + " kode_hash=VALUES(kode_hash)",
                id,
                ringkas(kode));
        return kode;
    }

    public String siapkanPengurusPertama(String alamat) {
        String email = Aturan.email(alamat);
        return db.transaksi(
                c -> {
                    String id = "P-AWAL";
                    ubah(
                            c,
                            "INSERT INTO profil(id,nama,email,peran,nomor)"
                                + " VALUES(?,?,?,'PENGURUS_AKADEMIK',?) ON DUPLICATE KEY UPDATE"
                                + " id=id",
                            id,
                            "Pengurus Awal",
                            email,
                            "PET-AWAL");
                    if (!ada(
                            c,
                            "SELECT 1 FROM profil WHERE id=? AND email=? AND"
                                + " peran='PENGURUS_AKADEMIK' FOR UPDATE",
                            id,
                            email))
                        throw new IllegalArgumentException(
                                "Email pengurus awal berbeda atau sudah digunakan.");
                    return buatKode(c, id);
                });
    }

    public Optional<Akun> registrasi(String alamat, String sandi, Peran peran, String kode) {
        String email = Aturan.email(alamat);
        if (kode == null || kode.isBlank() || kode.length() > 128) return Optional.empty();
        return db.transaksi(
                c -> {
                    var pemilik =
                            satu(
                                    c,
                                    "SELECT * FROM profil WHERE email=? FOR UPDATE",
                                    DirektoriPengguna::baca,
                                    email);
                    if (pemilik.isEmpty() || pemilik.get().getPeran() != peran)
                        return Optional.empty();
                    String id = pemilik.get().getId();
                    if (ada(c, "SELECT 1 FROM akun WHERE profil_id=?", id)) return Optional.empty();
                    if (ubah(
                                    c,
                                    "DELETE FROM kode_aktivasi WHERE profil_id=? AND kode_hash=?",
                                    id,
                                    ringkas(kode.strip()))
                            != 1) return Optional.empty();
                    String hash = Akun.hash(sandi);
                    ubah(c, "INSERT INTO akun(profil_id,sandi_hash) VALUES(?,?)", id, hash);
                    long akunId =
                            satu(c, "SELECT id FROM akun WHERE profil_id=?", r -> r.getLong(1), id)
                                    .orElseThrow();
                    return Optional.of(new Akun(akunId, pemilik.get(), hash));
                });
    }

    @Override
    public Optional<Sesi> login(String alamat, String sandi) {
        String email = Aturan.email(alamat);
        Optional<Akun> akun =
                db.transaksi(
                        c ->
                                satu(
                                        c,
                                        "SELECT p.*,a.id AS akun_id,a.sandi_hash FROM profil p JOIN"
                                            + " akun a ON a.profil_id=p.id WHERE p.email=?",
                                        r ->
                                                new Akun(
                                                        r.getLong("akun_id"),
                                                        DirektoriPengguna.baca(r),
                                                        r.getString("sandi_hash")),
                                        email));
        return akun.filter(a -> a.cekSandi(sandi)).map(Sesi::new);
    }

    @Override
    public void logout(Sesi sesi) {
        if (sesi != null) sesi.akhiri();
    }
}
