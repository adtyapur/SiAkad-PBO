package id.ac.siakad.domain;

public final class PengurusAkademik extends Pengguna {
    public PengurusAkademik(String id, String nama, String email, String nomorPetugas) {
        super(id, nama, email, nomorPetugas);
    }

    public String getNomorPetugas() {
        return getNomor();
    }

    @Override
    public Peran getPeran() {
        return Peran.PENGURUS_AKADEMIK;
    }
}
