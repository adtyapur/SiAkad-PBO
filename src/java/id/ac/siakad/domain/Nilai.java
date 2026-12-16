package id.ac.siakad.domain;

public record Nilai(String kode, String nama, int sks, double angka) {
    public Nilai {
        validasi(angka);
    }

    public static void validasi(double angka) {
        if (!Double.isFinite(angka) || angka < 0 || angka > 100) {
            throw new IllegalArgumentException("Nilai harus berupa angka antara 0 dan 100.");
        }
    }

    public int getBobot() {
        if (angka >= 80) return 4;
        if (angka >= 70) return 3;
        if (angka >= 60) return 2;
        if (angka >= 50) return 1;
        return 0;
    }

    public String getNilaiHuruf() {
        return HURUF[getBobot()];
    }

    private static final String[] HURUF = {"E", "D", "C", "B", "A"};
}
