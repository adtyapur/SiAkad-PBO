package id.ac.siakad.service;

import id.ac.siakad.domain.*;

import java.util.Locale;

public final class Aturan {
    private Aturan() {}

    public static String teks(String value, String label, int batas) {
        if (value == null || value.isBlank() || value.strip().length() > batas)
            throw new IllegalArgumentException(
                    label + " wajib diisi, maksimal " + batas + " karakter.");
        return value.strip();
    }

    public static String email(String value) {
        String e = teks(value, "Email", 190).toLowerCase(Locale.ROOT);
        if (!e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Format email belum sesuai.");
        return e;
    }

    public static void izinkan(Pengguna pengguna, Peran... peran) {
        if (pengguna != null) for (Peran p : peran) if (pengguna.getPeran() == p) return;
        throw new SecurityException("Menu ini tidak tersedia untuk akun Anda.");
    }
}
