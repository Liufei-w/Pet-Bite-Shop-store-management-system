package view;

import dao.KhachHang_DAO;
import dao.PetData;
import entity.KhachHang;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class CustomerManagementPanel extends JPanel {

    private final KhachHang_DAO dao = new KhachHang_DAO();

    private final ArrayList<KhachHang> danhSach = new ArrayList<>();
    private final ArrayList<KhachHang> hienThi = new ArrayList<>();

    private final JTextField txtSearch = new JTextField(21);

    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[]{
                    "Tất cả trạng thái",
                    "Hoạt động",
                    "Ngừng hoạt động"
            }
    );

    private final JComboBox<String> cbSort = new JComboBox<>(
            new String[]{
                    "Mới nhất",
                    "Cũ nhất",
                    "Tên A-Z"
            }
    );

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "Mã KH",
                    "Họ và tên",
                    "Giới tính",
                    "SĐT",
                    "Địa chỉ",
                    "Trạng thái"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    private final JLabel lblCount = new JLabel("Chưa tải dữ liệu");

    private final JButton btnAdd = button("+ Thêm khách hàng", true);
    private final JButton btnEdit = button("Sửa", false);
    private final JButton btnStatus = button("Đổi trạng thái", false);
    private final JButton btnDelete = button("Xóa", false);
    private final JButton btnRefresh = button("Làm mới", false);

    private boolean busy;

    public CustomerManagementPanel() {
        khoiTaoGiaoDien();
        dangKySuKien();
        updateButtons();
    }

    // ==================== GIAO DIỆN ====================

    private void khoiTaoGiaoDien() {
        setBackground(AppTheme.MAIN_BG);
        setLayout(new BorderLayout(0, 14));

        setBorder(BorderFactory.createEmptyBorder(
                25, 25, 25, 25
        ));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        top.add(taoPanelTieuDe(), BorderLayout.NORTH);
        top.add(taoPanelTimKiem(), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(taoPanelBang(), BorderLayout.CENTER);
        add(taoPanelThaoTac(), BorderLayout.SOUTH);
    }

    private JPanel taoPanelTieuDe() {
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);

        JLabel title = new JLabel("QUẢN LÝ KHÁCH HÀNG");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.SIDEBAR_BG);

        JLabel desc = new JLabel(
                "Tra cứu, thêm, cập nhật và quản lý trạng thái khách hàng"
        );

        desc.setForeground(new Color(100, 116, 139));
        desc.setFont(AppTheme.FONT_PLAIN);

        titles.add(title);
        titles.add(desc);

        return titles;
    }

    private JPanel taoPanelTimKiem() {
        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 6)
        );

        filters.setOpaque(false);

        txtSearch.setToolTipText(
                "Tìm theo mã, họ tên hoặc số điện thoại"
        );

        txtSearch.setFont(AppTheme.FONT_PLAIN);

        filters.add(new JLabel("Tìm kiếm:"));
        filters.add(txtSearch);
        filters.add(cbStatus);
        filters.add(cbSort);
        filters.add(btnRefresh);
        filters.add(btnAdd);

        return filters;
    }

    private JScrollPane taoPanelBang() {
        table.setFont(AppTheme.FONT_PLAIN);
        table.setRowHeight(42);
        table.setFillsViewportHeight(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setGridColor(AppTheme.BORDER);
        table.setShowVerticalLines(false);

        table.getTableHeader().setFont(AppTheme.FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(230);

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER)
        );

        return scroll;
    }

    private JPanel taoPanelThaoTac() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        bottom.add(lblCount, BorderLayout.WEST);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        actions.setOpaque(false);

        actions.add(btnEdit);
        actions.add(btnStatus);
        actions.add(btnDelete);

        bottom.add(actions, BorderLayout.EAST);

        return bottom;
    }

    private static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);

        b.setFont(AppTheme.FONT_BOLD);
        b.setFocusPainted(false);

        b.setBackground(
                primary ? AppTheme.PRIMARY : Color.WHITE
        );

        b.setForeground(AppTheme.SIDEBAR_BG);

        b.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return b;
    }

    // ==================== SỰ KIỆN ====================

    private void dangKySuKien() {
        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filter();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filter();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filter();
                    }
                }
        );

        cbStatus.addActionListener(e -> filter());

        cbSort.addActionListener(e -> filter());

        btnRefresh.addActionListener(e -> reload());

        btnAdd.addActionListener(e -> edit(null));

        btnEdit.addActionListener(e -> {
            KhachHang k = selected();

            if (editable(k)) {
                edit(k);
            }
        });

        btnStatus.addActionListener(e -> changeStatus());

        btnDelete.addActionListener(e -> delete());

        table.getSelectionModel().addListSelectionListener(
                e -> updateButtons()
        );

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                reload();
            }
        });
    }

    // ==================== DỮ LIỆU ====================

    public void reload() {
        if (busy) return;
        busy = true; updateButtons(); lblCount.setText("Đang tải dữ liệu...");

        new SwingWorker<ArrayList<KhachHang>, Void>() {
            @Override protected ArrayList<KhachHang> doInBackground() {
                return dao.getAllKhachHang();
            }

            @Override protected void done() {
                try {
                    danhSach.clear(); danhSach.addAll(get()); filter();
                }
                catch (Exception ex) {
                    danhSach.clear(); filter(); lblCount.setText("Không tải được dữ liệu"); error(ex);
                }
                finally {
                    busy = false; updateButtons();
                }
            }
        }.execute();
    }

    private void filter() {
        String key = txtSearch.getText().trim().toLowerCase(Locale.ROOT); int status = cbStatus.getSelectedIndex();

        hienThi.clear();

        for (KhachHang k : danhSach) {
            if (status == 1 && !k.isTrangThai() || status == 2 && k.isTrangThai()) continue;

            String text = (k.getMaKH()+" "+k.getHoTen()+" "+k.getSoDienThoai()).toLowerCase(Locale.ROOT);

            if (text.contains(key)) hienThi.add(k);
        }

        Comparator<KhachHang> byId = Comparator.comparing(KhachHang::getMaKH);

        if (cbSort.getSelectedIndex() == 1) hienThi.sort(byId);
        else if (cbSort.getSelectedIndex() == 2) hienThi.sort(Comparator.comparing(KhachHang::getHoTen, java.text.Collator.getInstance(Locale.forLanguageTag("vi-VN"))).thenComparing(byId));
        else hienThi.sort(byId.reversed());

        model.setRowCount(0);

        for (KhachHang k : hienThi) model.addRow(new Object[]{k.getMaKH(), k.getHoTen(), k.getGioiTinh(), k.getSoDienThoai(), k.getDiaChi(), k.isTrangThai()?"Hoạt động":"Ngừng hoạt động"});

        lblCount.setText("Hiển thị " + hienThi.size() + " / " + danhSach.size() + " khách hàng"); updateButtons();
    }

    private KhachHang selected() { int r=table.getSelectedRow(); int i=r<0?-1:table.convertRowIndexToModel(r); return i<0||i>=hienThi.size()?null:hienThi.get(i); }

    private boolean editable(KhachHang k) { return k!=null && !"KH000000000".equals(k.getMaKH()); }

    private void updateButtons() { boolean ok=!busy && editable(selected()); btnEdit.setEnabled(ok); btnStatus.setEnabled(ok); btnDelete.setEnabled(ok); btnAdd.setEnabled(!busy); btnRefresh.setEnabled(!busy); }

    // ==================== THÊM VÀ SỬA ====================

    private void edit(KhachHang old) {
        JTextField name=new JTextField(old==null?"":old.getHoTen(),24), phone=new JTextField(old==null?"":old.getSoDienThoai());

        JTextField address=new JTextField(old==null?"":old.getDiaChi());

        JComboBox<String> gender=new JComboBox<>(new String[]{"", "Nam", "Nữ", "Khác"}); if(old!=null && old.getGioiTinh()!=null) gender.setSelectedItem(old.getGioiTinh());

        JPanel form=new JPanel(new GridLayout(0,2,8,8));

        form.add(new JLabel("Mã khách hàng")); form.add(new JLabel(old==null?"Tự động khi lưu":old.getMaKH()));
        form.add(new JLabel("Họ tên *")); form.add(name); form.add(new JLabel("Số điện thoại *")); form.add(phone);
        form.add(new JLabel("Giới tính")); form.add(gender); form.add(new JLabel("Địa chỉ")); form.add(address);

        while(JOptionPane.showConfirmDialog(this,form,old==null?"Thêm khách hàng":"Sửa khách hàng",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try {
                String n=PetData.text(name.getText(),50,true), p=phone.getText().trim(), a=PetData.text(address.getText(),200,false);

                String g=PetData.text((String)gender.getSelectedItem(),10,false);

                if(!p.matches("0[35789]\\d{8}")) throw new IllegalArgumentException("Số điện thoại gồm 10 số, bắt đầu 03, 05, 07, 08 hoặc 09.");

                if(old==null) dao.themKhachHang(n,p,g,a);
                else if(!dao.capNhatKhachHang(new KhachHang(old.getMaKH(),n,p,g,a,old.isTrangThai()))) throw new IllegalStateException("Không tìm thấy khách hàng.");

                JOptionPane.showMessageDialog(this,"Lưu thành công."); reload(); return;

            } catch(RuntimeException ex) {
                error(ex);
            }
        }
    }

    // ==================== ĐỔI TRẠNG THÁI ====================

    private void changeStatus() {
        KhachHang k=selected(); if(!editable(k)) return;

        boolean active=!k.isTrangThai();

        if(JOptionPane.showConfirmDialog(this,active?"Kích hoạt lại khách hàng?":"Ngừng hoạt động khách hàng?", "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;

        try { KhachHang copy=new KhachHang(k); copy.setTrangThai(active); if(!dao.capNhatKhachHang(copy)) throw new IllegalStateException("Không tìm thấy khách hàng."); reload(); } catch(RuntimeException ex){error(ex);}
    }

    // ==================== XÓA KHÁCH HÀNG ====================

    private void delete() {
        KhachHang k=selected(); if(!editable(k))return;

        if(JOptionPane.showConfirmDialog(this,"Xóa khách hàng "+k.getMaKH()+"? Chỉ xóa được nếu chưa có dữ liệu liên kết.","Xác nhận xóa",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION)return;

        try { if(!dao.deleteKhachHang(k.getMaKH())) throw new IllegalStateException("Không tìm thấy khách hàng."); reload(); }catch(RuntimeException ex){error(ex);}
    }

    private void error(Throwable ex) { Throwable t=ex instanceof java.util.concurrent.ExecutionException && ex.getCause()!=null?ex.getCause():ex; JOptionPane.showMessageDialog(this,t.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE); }
}