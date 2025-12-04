import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainForm extends JFrame {
    private JTable taskTable;
    private DefaultTableModel tableModel;

    public MainForm() {
        super("Daftar Tugas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 1) Buat model yang TIDAK bisa di-edit langsung oleh user
        tableModel = new DefaultTableModel(new Object[][]{},
                new String[]{"Judul", "Deskripsi", "Deadline", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Semua sel TIDAK boleh di-edit langsung.
                // Perubahan di tabel hanya melalui method programatik (tableModel.setValueAt(...))
                // mis. oleh tombol "Edit" atau "Tandai Selesai".
                return false;
            }
        };

        taskTable = new JTable(tableModel);

        // 2) Pastikan tidak ada editor cell yang aktif (extra safety)
        taskTable.setDefaultEditor(Object.class, null);

        // 3) Atur mode seleksi / perilaku tabel agar UX konsisten
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowSelectionAllowed(true);
        taskTable.setColumnSelectionAllowed(false);
        // cegah user memindah kolom
        taskTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(taskTable);

        JButton addButton = new JButton("Tambah Tugas");
        JButton editButton = new JButton("Edit Tugas");
        JButton deleteButton = new JButton("Hapus Tugas");
        JButton doneButton = new JButton("Tandai Selesai");

        // -----------------------------
        // Form Tambah (dengan validasi)
        // -----------------------------
        addButton.addActionListener(e -> {
            JTextField tfJudul = new JTextField();
            JTextField tfDeskripsi = new JTextField();

            // Date picker menggunakan JSpinner, format dd-MM-yyyy (angka)
            SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
            JSpinner dateSpinner = new JSpinner(dateModel);
            // tampilkan format dd-MM-yyyy
            JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
            dateSpinner.setEditor(dateEditor);

            Object[] message = {
                    "Judul:", tfJudul,
                    "Deskripsi:", tfDeskripsi,
                    "Deadline (dd-MM-yyyy):", dateSpinner
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Tambah Tugas", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String judul = tfJudul.getText().trim();
                String deskripsi = tfDeskripsi.getText().trim();

                // Validasi judul + deskripsi tidak kosong
                if (judul.isEmpty() || deskripsi.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Judul dan Deskripsi tidak boleh kosong.", "Error", JOptionPane.ERROR_MESSAGE);
                    return; // tidak disimpan
                }

                // Validasi tanggal: commit edit (jika user mengetik manual) dan cek format
                try {
                    // Pastikan editor melakukan parse terhadap teks user
                    ((JSpinner.DefaultEditor) dateSpinner.getEditor()).getTextField().commitEdit();

                    // Ambil nilai Date
                    Date selectedDate = (Date) dateSpinner.getValue();

                    // Validasi format ketat menggunakan SimpleDateFormat
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                    sdf.setLenient(false);
                    String deadlineStr = sdf.format(selectedDate); // ini juga mem-format ulang

                    // Buat object Task (tetap menyimpan deadline sebagai String)
                    Task tugasBaru = new Task(judul, deskripsi, deadlineStr);

                    // Tambah ke tabel (programatik -> diperbolehkan meskipun isCellEditable=false)
                    tableModel.addRow(new Object[]{
                            tugasBaru.getJudul(),
                            tugasBaru.getDescription(),
                            tugasBaru.getDeadline(),
                            tugasBaru.isCompleted() ? "Selesai" : "Belum Selesai"
                    });

                } catch (ParseException pe) {
                    // Terjadi ketika user mengetik tanggal yang tidak sesuai format
                    JOptionPane.showMessageDialog(this, "Format tanggal tidak valid.\nGunakan format: dd-MM-yyyy (contoh: 25-12-2025).", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (ClassCastException cce) {
                    // Safety: jika value bukan Date (jarang terjadi)
                    JOptionPane.showMessageDialog(this, "Kesalahan pembacaan tanggal.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // -----------------------------
        // Edit (dengan validasi)
        // -----------------------------
        editButton.addActionListener(e -> {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow != -1) {

                String oldJudul = String.valueOf(tableModel.getValueAt(selectedRow, 0));
                String oldDeskripsi = String.valueOf(tableModel.getValueAt(selectedRow, 1));
                String oldDeadline = String.valueOf(tableModel.getValueAt(selectedRow, 2));

                JTextField tfJudul = new JTextField(oldJudul);
                JTextField tfDeskripsi = new JTextField(oldDeskripsi);

                // Konversi oldDeadline (String) ke Date, kalau gagal pakai hari ini
                Date defaultDate;
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                    sdf.setLenient(false);
                    defaultDate = sdf.parse(oldDeadline);
                } catch (Exception ex) {
                    defaultDate = new Date();
                }

                SpinnerDateModel dateModel = new SpinnerDateModel(defaultDate, null, null, java.util.Calendar.DAY_OF_MONTH);
                JSpinner dateSpinner = new JSpinner(dateModel);
                JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
                dateSpinner.setEditor(dateEditor);

                Object[] message = {
                        "Judul:", tfJudul,
                        "Deskripsi:", tfDeskripsi,
                        "Deadline (dd-MM-yyyy):", dateSpinner
                };

                int option = JOptionPane.showConfirmDialog(this, message, "Edit Tugas", JOptionPane.OK_CANCEL_OPTION);
                if (option == JOptionPane.OK_OPTION) {
                    String judul = tfJudul.getText().trim();
                    String deskripsi = tfDeskripsi.getText().trim();

                    if (judul.isEmpty() || deskripsi.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Judul dan Deskripsi tidak boleh kosong.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    try {
                        ((JSpinner.DefaultEditor) dateSpinner.getEditor()).getTextField().commitEdit();
                        Date selectedDate = (Date) dateSpinner.getValue();
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                        sdf.setLenient(false);
                        String deadlineStr = sdf.format(selectedDate);

                        // Set secara programatik -> berlaku meskipun cell tidak editable oleh user
                        tableModel.setValueAt(judul, selectedRow, 0);
                        tableModel.setValueAt(deskripsi, selectedRow, 1);
                        tableModel.setValueAt(deadlineStr, selectedRow, 2);
                    } catch (ParseException pe) {
                        JOptionPane.showMessageDialog(this, "Format tanggal tidak valid.\nGunakan format: dd-MM-yyyy (contoh: 25-12-2025).", "Error", JOptionPane.ERROR_MESSAGE);
                    } catch (ClassCastException cce) {
                        JOptionPane.showMessageDialog(this, "Kesalahan pembacaan tanggal.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }

            } else {
                JOptionPane.showMessageDialog(this, "Pilih baris tugas terlebih dahulu.");
            }
        });

        // -----------------------------
        // Hapus & Tandai Selesai
        // -----------------------------
        deleteButton.addActionListener(e -> {
            int row = taskTable.getSelectedRow();
            if (row != -1) {
                tableModel.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(this, "Pilih baris tugas terlebih dahulu.");
            }
        });

        doneButton.addActionListener(e -> {
            int row = taskTable.getSelectedRow();
            if (row != -1) {
                tableModel.setValueAt("Selesai", row, 3);
            } else {
                JOptionPane.showMessageDialog(this, "Pilih baris tugas terlebih dahulu.");
            }
        });

        // -----------------------------
        // Panel tombol & layout
        // -----------------------------
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(doneButton);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        setSize(600, 400); // Ukuran jendela
        setLocationRelativeTo(null); // Posisikan di tengah layar
    }

    public static void main(String[] args) {
        // Jalankan semua Swing UI di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            WelcomeForm welcome = new WelcomeForm();
            welcome.setVisible(true);

            MainForm mainForm = new MainForm();
            mainForm.setVisible(true);
        });
    }
}