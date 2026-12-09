import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** GUI. Pola: klik tombol -> disable tombol + label "Saving..." -> DB di thread -> invokeLater -> update UI. */
public class AppBarcelona {

    // Delay buatan supaya label "Saving..." terlihat saat screenshot. Set 0 kalau tidak perlu.
    private static final int DELAY_DEMO_MS = 800;

    private final PemainDAO dao = new PemainDAO();

    private final JFrame frame = new JFrame("Database Pemain FC Barcelona");
    private final JTextField txtNo = new JTextField(4);
    private final JTextField txtNama = new JTextField(12);
    private final JComboBox<String> cbPosisi = new JComboBox<>(
            new String[] { "Kiper", "Bek", "Gelandang", "Penyerang" });
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblStatus = new JLabel("Siap");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "No Punggung", "Nama", "Posisi" }, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    private interface DbTask { void jalankan() throws SQLException; }

    public AppBarcelona() {
        JPanel atas = new JPanel();
        atas.add(new JLabel("No:"));   atas.add(txtNo);
        atas.add(new JLabel("Nama:")); atas.add(txtNama);
        atas.add(cbPosisi);
        atas.add(btnTambah); atas.add(btnUbah); atas.add(btnHapus); atas.add(btnRefresh);

        JPanel bawah = new JPanel();
        bawah.add(lblStatus);

        frame.add(atas, BorderLayout.NORTH);
        frame.add(new JScrollPane(tabel), BorderLayout.CENTER);
        frame.add(bawah, BorderLayout.SOUTH);

        // klik baris tabel -> isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int row = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                txtNo.setText(String.valueOf(model.getValueAt(row, 0)));
                txtNama.setText((String) model.getValueAt(row, 1));
                cbPosisi.setSelectedItem(model.getValueAt(row, 2));
            }
        });

        btnTambah.addActionListener(e -> {
            Pemain p = bacaForm();
            if (p != null) simpan("Saving...", () -> dao.insert(p));
        });
        btnUbah.addActionListener(e -> {
            Pemain p = bacaForm();
            if (p != null) simpan("Updating...", () -> dao.update(p));
        });
        btnHapus.addActionListener(e -> {
            Pemain p = bacaForm();
            if (p == null) return;
            int ok = JOptionPane.showConfirmDialog(frame,
                    "Hapus pemain no " + p.noPunggung() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) simpan("Deleting...", () -> dao.delete(p.noPunggung()));
        });
        btnRefresh.addActionListener(e -> muatData());

        frame.setSize(700, 340);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        muatData();
    }

    /** Ambil & validasi input form. Return null kalau tidak valid. */
    private Pemain bacaForm() {
        try {
            int no = Integer.parseInt(txtNo.getText().trim());
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Nama tidak boleh kosong!");
                return null;
            }
            return new Pemain(no, nama, (String) cbPosisi.getSelectedItem());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "No punggung harus angka!");
            return null;
        }
    }

    /** Atur kondisi sibuk: disable semua tombol + tampilkan teks status. */
    private void setSibuk(boolean sibuk, String pesan) {
        btnTambah.setEnabled(!sibuk);
        btnUbah.setEnabled(!sibuk);
        btnHapus.setEnabled(!sibuk);
        btnRefresh.setEnabled(!sibuk);
        lblStatus.setText(pesan);
    }

    /** Tulis ke DB (insert/update/delete) di thread terpisah, lalu refresh tabel. */
    private void simpan(String pesanSibuk, DbTask tugas) {
        setSibuk(true, pesanSibuk);                       // 1. disable tombol + label
        new Thread(() -> {                                // 2. DB di thread
            try {
                if (DELAY_DEMO_MS > 0) Thread.sleep(DELAY_DEMO_MS);
                tugas.jalankan();
                SwingUtilities.invokeLater(() -> {        // 3. update UI via invokeLater
                    txtNo.setText("");
                    txtNama.setText("");
                    muatData();
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    setSibuk(false, "Gagal");
                    JOptionPane.showMessageDialog(frame, "Gagal: " + ex.getMessage());
                });
            }
        }).start();
    }

    /** Baca data dari DB di thread terpisah, lalu isi JTable. */
    private void muatData() {
        setSibuk(true, "Loading...");
        new Thread(() -> {
            try {
                List<Pemain> daftar = dao.findAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Pemain p : daftar) {
                        model.addRow(new Object[] { p.noPunggung(), p.nama(), p.posisi() });
                    }
                    setSibuk(false, "Siap (" + daftar.size() + " pemain)");
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setSibuk(false, "Gagal memuat data");
                    JOptionPane.showMessageDialog(frame, "Gagal ambil data: " + ex.getMessage());
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AppBarcelona::new);
    }
}
