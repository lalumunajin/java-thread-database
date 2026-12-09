import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO: semua akses database ada di sini (connection, PreparedStatement, transaction, ResultSet). */
public class PemainDAO {

    private static final String URL  = "jdbc:mysql://localhost:3306/db_barcelona";
    private static final String USER = "root";
    private static final String PASS = "";

    private Connection koneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // READ
    public List<Pemain> findAll() throws SQLException {
        List<Pemain> hasil = new ArrayList<>();
        String sql = "SELECT no_punggung, nama, posisi FROM pemain ORDER BY no_punggung";
        try (Connection c = koneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pemain(rs.getInt("no_punggung"),
                        rs.getString("nama"), rs.getString("posisi")));
            }
        }
        return hasil;
    }

    // CREATE
    public void insert(Pemain p) throws SQLException {
        eksekusiTransaksi("INSERT INTO pemain (no_punggung, nama, posisi) VALUES (?, ?, ?)",
                ps -> {
                    ps.setInt(1, p.noPunggung());
                    ps.setString(2, p.nama());
                    ps.setString(3, p.posisi());
                });
    }

    // UPDATE
    public void update(Pemain p) throws SQLException {
        eksekusiTransaksi("UPDATE pemain SET nama = ?, posisi = ? WHERE no_punggung = ?",
                ps -> {
                    ps.setString(1, p.nama());
                    ps.setString(2, p.posisi());
                    ps.setInt(3, p.noPunggung());
                });
    }

    // DELETE
    public void delete(int noPunggung) throws SQLException {
        eksekusiTransaksi("DELETE FROM pemain WHERE no_punggung = ?",
                ps -> ps.setInt(1, noPunggung));
    }

    // ---- helper transaction: commit kalau sukses, rollback kalau gagal ----
    private interface ParamSetter { void set(PreparedStatement ps) throws SQLException; }

    private void eksekusiTransaksi(String sql, ParamSetter setter) throws SQLException {
        try (Connection c = koneksi()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                setter.set(ps);
                ps.executeUpdate();
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }
}
