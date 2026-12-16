package id.ac.siakad.domain;

public final class Mahasiswa extends Pengguna {
    private final String programStudi;

    public Mahasiswa(String id, String nama, String email, String nim, String programStudi) {
        super(id, nama, email, nim);
        this.programStudi = programStudi;
    }

    public String getNim() {
        return getNomor();
    }

    @Override
    public String getProgramStudi() {
        return programStudi;
    }

    @Override
    public Peran getPeran() {
        return Peran.MAHASISWA;
    }
}
