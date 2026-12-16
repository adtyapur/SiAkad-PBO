package id.ac.siakad.data;

import java.sql.*;
import java.util.*;

public final class BasisData {
    @FunctionalInterface
    public interface Pekerjaan<T> {
        T jalankan(Connection c) throws SQLException;
    }

    @FunctionalInterface
    public interface Pembaca<T> {
        T baca(ResultSet r) throws SQLException;
    }

    // MySQL JDBC Driver
        static {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                throw new IllegalStateException(
                        "Driver MySQL JDBC tidak ditemukan.", ex);
            }
        }

    private final String url, user, password;

    public BasisData(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static BasisData dariLingkungan() {
      return new BasisData(
              "jdbc:mysql://127.0.0.1:4306/siakad",
              "root",
              "");
  }

    public <T> T transaksi(Pekerjaan<T> tugas) {
        try (Connection c = DriverManager.getConnection(url, user, password)) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T hasil = tugas.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException | RuntimeException ex) {
                try {
                    c.rollback();
                } catch (SQLException rollback) {
                    ex.addSuppressed(rollback);
                }
                throw ex;
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062)
                throw new IllegalArgumentException(
                        "Data sudah terdaftar. Periksa identitas atau pilihan yang sama.", ex);
            if (ex.getErrorCode() == 1451 || ex.getErrorCode() == 1452)
                throw new IllegalArgumentException(
                        "Perubahan ditolak karena data terhubung dengan catatan akademik.", ex);
            if (ex.getErrorCode() == 1205 || ex.getErrorCode() == 1213)
                throw new IllegalArgumentException(
                        "Data sedang diubah. Muat ulang dan coba lagi.", ex);
            throw new IllegalStateException("Operasi basis data gagal.", ex);
        }
    }

    private static void isi(PreparedStatement s, Object... nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) s.setObject(i + 1, nilai[i]);
    }

    public static int ubah(Connection c, String sql, Object... nilai) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            isi(s, nilai);
            return s.executeUpdate();
        }
    }

    public static <T> List<T> daftar(Connection c, String sql, Pembaca<T> pembaca, Object... nilai)
            throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            isi(s, nilai);
            try (ResultSet r = s.executeQuery()) {
                List<T> hasil = new ArrayList<>();
                while (r.next()) hasil.add(pembaca.baca(r));
                return hasil;
            }
        }
    }

    public static <T> Optional<T> satu(
            Connection c, String sql, Pembaca<T> pembaca, Object... nilai) throws SQLException {
        return daftar(c, sql, pembaca, nilai).stream().findFirst();
    }

    public static boolean ada(Connection c, String sql, Object... nilai) throws SQLException {
        return satu(c, sql, r -> true, nilai).isPresent();
    }
}
