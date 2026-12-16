package id.ac.siakad.domain;

import java.security.*;
import java.util.*;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public record Akun(long id, Pengguna pemilik, String hashKataSandi) {
    private static final SecureRandom ACAK = new SecureRandom();
    private static final int PUTARAN = 600_000;

    public static String hash(String sandi) {
        if (sandi == null || sandi.length() < 8 || sandi.length() > 128)
            throw new IllegalArgumentException(
                    "Gunakan kata sandi sepanjang 8 sampai 128 karakter.");
        byte[] garam = new byte[16];
        ACAK.nextBytes(garam);
        return PUTARAN
                + ":"
                + Base64.getEncoder().encodeToString(garam)
                + ":"
                + Base64.getEncoder().encodeToString(hitung(sandi, garam, PUTARAN));
    }

    private static byte[] hitung(String sandi, byte[] garam, int putaran) {
        PBEKeySpec kunci = new PBEKeySpec(sandi.toCharArray(), garam, putaran, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(kunci)
                    .getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        } finally {
            kunci.clearPassword();
        }
    }

    public boolean cekSandi(String sandi) {
        if (sandi == null || sandi.length() > 128) return false;
        String[] bagian = hashKataSandi.split(":");
        var decoder = Base64.getDecoder();
        return MessageDigest.isEqual(
                decoder.decode(bagian[2]),
                hitung(sandi, decoder.decode(bagian[1]), Integer.parseInt(bagian[0])));
    }
}
