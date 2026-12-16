package id.ac.siakad.service;

import id.ac.siakad.data.BasisData;

public final class SiapkanPengurus {
    public static void main(String[] args) {
        String email = System.getenv().getOrDefault("SIAKAD_ADMIN_EMAIL", "pengurus@siakad.test");
        String kode =
                new LayananAutentikasi(BasisData.dariLingkungan()).siapkanPengurusPertama(email);
        System.out.println(
                "Daftarkan "
                        + email
                        + " sebagai Pengurus Akademik dengan kode sekali pakai berikut.");
        System.out.println(kode);
    }
}
