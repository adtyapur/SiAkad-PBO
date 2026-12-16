package id.ac.siakad.domain;

public enum Peran {
    MAHASISWA("Mahasiswa"),
    DOSEN("Dosen"),
    PENGURUS_AKADEMIK("Pengurus Akademik");
    private final String label;

    Peran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
