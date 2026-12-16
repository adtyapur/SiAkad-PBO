package id.ac.siakad.domain;

public final class Dosen extends Pengguna {
    public Dosen(String id, String nama, String email, String nidn) {
        super(id, nama, email, nidn);
    }

    public String getNidn() {
        return getNomor();
    }

    @Override
    public Peran getPeran() {
        return Peran.DOSEN;
    }
}
