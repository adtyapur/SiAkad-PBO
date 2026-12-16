package id.ac.siakad.domain;

import java.util.List;

public final class KRS {
    private final long id;
    private final String mahasiswaId, semester;
    private final List<MataKuliah> pilihan;
    private boolean terkunci;

    public KRS(
            long id,
            String mahasiswaId,
            String semester,
            boolean terkunci,
            List<MataKuliah> pilihan) {
        this.id = id;
        this.mahasiswaId = mahasiswaId;
        this.semester = semester;
        this.terkunci = terkunci;
        this.pilihan = List.copyOf(pilihan);
    }

    public long getId() {
        return id;
    }

    public String getMahasiswaId() {
        return mahasiswaId;
    }

    public String getSemester() {
        return semester;
    }

    public boolean isTerkunci() {
        return terkunci;
    }

    public void kunci() {
        terkunci = true;
    }

    public List<MataKuliah> getPilihan() {
        return pilihan;
    }

    public long hitungTotalSKS() {
        return pilihan.stream().mapToLong(MataKuliah::sks).sum();
    }
}
