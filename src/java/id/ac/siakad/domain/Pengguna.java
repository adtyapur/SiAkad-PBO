package id.ac.siakad.domain;

public abstract class Pengguna {
    private final String id, nama, email, nomor;

    protected Pengguna(String id, String nama, String email, String nomor) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.nomor = nomor;
    }

    public abstract Peran getPeran();

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public String getNomor() {
        return nomor;
    }

    public String getProgramStudi() {
        return "";
    }
}
