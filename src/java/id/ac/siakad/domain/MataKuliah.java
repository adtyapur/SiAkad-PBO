package id.ac.siakad.domain;

public record MataKuliah(String kode, String nama, int sks, String dosenId, String dosenNama) {
    public MataKuliah {
        if (sks <= 0)
            throw new IllegalArgumentException("SKS harus berupa bilangan bulat positif.");
    }
}
