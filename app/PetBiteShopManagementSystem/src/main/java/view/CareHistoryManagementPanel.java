
package view;

import dao.LichSuChamSoc_DAO;
import dao.ChiTietLichHen_DAO;
import dao.PetData;

import entity.ChiTietLichHen;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class CareHistoryManagementPanel extends JPanel {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final LichSuChamSoc_DAO dao = new LichSuChamSoc_DAO();
    private final ChiTietLichHen_DAO details = new ChiTietLichHen_DAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Mã LS", "Mã LH", "Hoàn thành lúc",
                "Mã TC", "Thú cưng", "Mã KH",
                "Khách hàng", "Mã NV", "Nhân viên",
                "Cân nặng (kg)", "Ghi chú", "Trạng thái", "Dịch vụ"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

    private final JTextField search = new JTextField(24);

    private final JLabel count = new JLabel("Chưa tải dữ liệu");

    private final JButton refresh = new JButton("Làm mới");
    private final JButton edit = new JButton("Sửa ghi chú");
    private final JButton add = new JButton("Bổ sung lịch sử thiếu");
    private final JButton view = new JButton("Xem chi tiết");

    private boolean busy;

    // ===== KHỞI TẠO GIAO DIỆN =====

    public CareHistoryManagementPanel() {

        setBackground(AppTheme.MAIN_BG);
        setLayout(new BorderLayout(0, 12));
        setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        // ===== KHU VỰC PHÍA TRÊN =====

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);

        JLabel title = new JLabel("LỊCH SỬ CHĂM SÓC");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.SIDEBAR_BG);

        top.add(title, BorderLayout.NORTH);

        JPanel tools = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );
        tools.setOpaque(false);

        tools.add(new JLabel("Tìm kiếm:"));
        tools.add(search);
        tools.add(refresh);
        tools.add(add);

        top.add(tools);

        add(top, BorderLayout.NORTH);

        // ===== BẢNG DỮ LIỆU =====

        table.setRowSorter(sorter);
        table.setRowHeight(38);
        table.setFont(AppTheme.FONT_PLAIN);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        int[] widths = {
            120, 120, 155, 120, 130, 120, 170,
            120, 170, 110, 250, 130, 240
        };

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        add(new JScrollPane(table));

        // ===== KHU VỰC PHÍA DƯỚI =====

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        bottom.add(count, BorderLayout.WEST);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        actions.setOpaque(false);

        actions.add(view);
        actions.add(edit);

        bottom.add(actions, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);

        // ===== SỰ KIỆN TÌM KIẾM =====

        search.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            public void insertUpdate(
                    javax.swing.event.DocumentEvent e
            ) {
                filter();
            }

            public void removeUpdate(
                    javax.swing.event.DocumentEvent e
            ) {
                filter();
            }

            public void changedUpdate(
                    javax.swing.event.DocumentEvent e
            ) {
                filter();
            }
        });

        // ===== GÁN SỰ KIỆN NÚT =====

        refresh.addActionListener(e -> reload());

        edit.addActionListener(e -> run(this::editNote));

        add.addActionListener(e -> run(this::supplement));

        view.addActionListener(e -> run(this::showDetail));

        table.getSelectionModel().addListSelectionListener(
                e -> buttons()
        );

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                reload();
            }
        });

        buttons();
    }

    // ===== TẢI DỮ LIỆU =====

    public void reload() {

        if (busy) {
            return;
        }

        busy = true;
        buttons();
        count.setText("Đang tải...");

        new SwingWorker<ArrayList<Object[]>, Void>() {

            @Override
            protected ArrayList<Object[]> doInBackground() {

                ArrayList<Object[]> result = new ArrayList<>();

                for (Object[] r : dao.getAllLichSuChamSoc()) {

                    Object[] row = java.util.Arrays.copyOf(r, 13);

                    row[12] = details.getChiTietTheoLichHen(
                            String.valueOf(r[1])
                    )
                            .stream()
                            .map(x -> x.getDichVu().getTenDV())
                            .collect(
                                    java.util.stream.Collectors.joining(", ")
                            );

                    result.add(row);
                }

                return result;
            }

            @Override
            protected void done() {

                try {

                    ArrayList<Object[]> rows = get();

                    model.setRowCount(0);

                    for (Object[] r : rows) {
                        model.addRow(r);
                    }

                    filter();

                } catch (Exception e) {

                    model.setRowCount(0);
                    count.setText("Lỗi tải dữ liệu");

                    error(e);

                } finally {

                    busy = false;
                    buttons();
                }
            }

        }.execute();
    }

    // ===== TÌM KIẾM VÀ LỌC DỮ LIỆU =====

    private void filter() {

        String q = search.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        sorter.setRowFilter(
                new RowFilter<DefaultTableModel, Integer>() {

            @Override
            public boolean include(
                    Entry<? extends DefaultTableModel, ? extends Integer> e
            ) {

                for (int i = 0; i < e.getValueCount(); i++) {

                    if (e.getStringValue(i)
                            .toLowerCase(Locale.ROOT)
                            .contains(q)) {
                        return true;
                    }
                }

                return false;
            }
        });

        count.setText(
                "Hiển thị " + table.getRowCount()
                + " / " + model.getRowCount()
        );

        buttons();
    }

    // ===== LẤY DÒNG ĐƯỢC CHỌN =====

    private int selected() {

        int r = table.getSelectedRow();

        return r < 0
                ? -1
                : table.convertRowIndexToModel(r);
    }

    // ===== ĐIỀU KHIỂN TRẠNG THÁI NÚT =====

    private void buttons() {

        refresh.setEnabled(!busy);
        add.setEnabled(!busy);

        edit.setEnabled(!busy && selected() >= 0);
        view.setEnabled(!busy && selected() >= 0);
    }

    // ===== XỬ LÝ LỖI =====

    private void error(Throwable e) {

        while (e instanceof java.util.concurrent.ExecutionException
                && e.getCause() != null) {

            e = e.getCause();
        }

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void run(Runnable r) {

        try {
            r.run();

        } catch (RuntimeException e) {
            error(e);
        }
    }

    // ===== CHỈNH SỬA GHI CHÚ =====

    private void editNote() {

        int r = selected();

        if (r < 0) {
            return;
        }

        String id = String.valueOf(model.getValueAt(r, 0));

        Object old = model.getValueAt(r, 10);

        JTextArea note = new JTextArea(
                old == null ? "" : old.toString(),
                5,
                32
        );

        while (JOptionPane.showConfirmDialog(
                this,
                new JScrollPane(note),
                "Sửa ghi chú " + id,
                JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            try {

                PetData.require(
                        dao.capNhatGhiChu(id, note.getText()),
                        "Không tìm thấy lịch sử."
                );

                reload();
                return;

            } catch (RuntimeException e) {
                error(e);
            }
        }
    }

    // ===== XEM CHI TIẾT CHĂM SÓC =====

    private void showDetail() {

        int r = selected();

        if (r < 0) {
            return;
        }

        StringBuilder s = new StringBuilder();

        for (int i = 0; i < model.getColumnCount(); i++) {

            s.append(model.getColumnName(i))
                    .append(": ")
                    .append(
                            model.getValueAt(r, i) == null
                                    ? ""
                                    : model.getValueAt(r, i)
                    )
                    .append('\n');
        }

        for (ChiTietLichHen ct : details.getChiTietTheoLichHen(
                String.valueOf(model.getValueAt(r, 1))
        )) {

            s.append(ct.getDichVu().getTenDV())
                    .append(" | ")
                    .append(ct.getThoiGianDuKien())
                    .append(" phút | ")
                    .append(
                            ct.getGhiChuRieng() == null
                                    ? ""
                                    : ct.getGhiChuRieng()
                    )
                    .append('\n');
        }

        JTextArea a = new JTextArea(
                s.toString(),
                16,
                50
        );

        a.setEditable(false);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(a),
                "Chi tiết chăm sóc",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ===== BỔ SUNG LỊCH SỬ CHĂM SÓC =====

    private void supplement() {

        ArrayList<Object[]> rows = dao.getLichHenThieuLichSu();

        if (rows.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không có lịch hoàn thành thiếu lịch sử."
            );

            return;
        }

        String[] labels = rows.stream()
                .map(r -> r[0] + " | " + r[1] + " | " + r[2] + " | " + r[3])
                .toArray(String[]::new);

        JComboBox<String> choices = new JComboBox<>(labels);

        JTextField weight = new JTextField();

        JTextArea note = new JTextArea(4, 28);

        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));

        p.add(new JLabel("Lịch đã hoàn thành thiếu lịch sử"));
        p.add(choices);

        p.add(new JLabel("Cân nặng thực tế (kg) *"));
        p.add(weight);

        p.add(new JLabel("Ghi chú"));
        p.add(new JScrollPane(note));

        while (JOptionPane.showConfirmDialog(
                this,
                p,
                "Bổ sung lịch sử",
                JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            try {

                String id = dao.boSungLichSu(
                        String.valueOf(
                                rows.get(choices.getSelectedIndex())[0]
                        ),
                        PetData.weight(weight.getText(), true),
                        note.getText()
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Đã bổ sung " + id
                );

                reload();
                return;

            } catch (RuntimeException e) {
                error(e);
            }
        }
    }
}

