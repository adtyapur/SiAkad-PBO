package id.ac.siakad.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public record Transkrip(String mahasiswaId, String semester, List<Nilai> daftarNilai) {
    public Transkrip {
        daftarNilai = List.copyOf(daftarNilai);
    }

    public long hitungTotalSKS() {
        return daftarNilai.stream().mapToLong(Nilai::sks).sum();
    }

    public Optional<BigDecimal> hitungIPS() {
        long sks = hitungTotalSKS();
        if (sks == 0) return Optional.empty();
        long jumlah = daftarNilai.stream().mapToLong(n -> (long) n.sks() * n.getBobot()).sum();
        return Optional.of(
                BigDecimal.valueOf(jumlah)
                        .divide(BigDecimal.valueOf(sks), 2, RoundingMode.HALF_UP));
    }

    public String getIpsTampil() {
        return hitungIPS()
                .map(x -> x.toPlainString().replace('.', ','))
                .orElse("IPS belum tersedia");
    }
}
