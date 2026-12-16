package id.ac.siakad.domain;

public final class Sesi {
    private final String pemilikId;
    private final long akunId;
    private volatile boolean aktif = true;

    public Sesi(Akun akun) {
        this.pemilikId = akun.pemilik().getId();
        this.akunId = akun.id();
    }

    public String getPemilikId() {
        return pemilikId;
    }

    public long getAkunId() {
        return akunId;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void akhiri() {
        aktif = false;
    }
}
