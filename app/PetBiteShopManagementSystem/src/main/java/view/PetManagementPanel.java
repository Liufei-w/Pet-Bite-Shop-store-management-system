package view;

import app.UserSession;
import dao.ThuCung_DAO;
import dao.KhachHang_DAO;
import dao.PetData;
import entity.KhachHang;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Locale;
import java.util.TreeMap;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class PetManagementPanel extends JPanel {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final ThuCung_DAO dao=new ThuCung_DAO();
    private final KhachHang_DAO customerDAO=new KhachHang_DAO();
    private final ArrayList<Object[]> danhSach=new ArrayList<>(), hienThi=new ArrayList<>();
    private final JTextField oNhapTimKiem=new JTextField(21);
    private final JComboBox<String> hopChonTrangThai=new JComboBox<>(new String[]{"Tất cả trạng thái","Đang quản lý","Ngừng quản lý"});
    private final JComboBox<String> hopChonChuNuoi = new JComboBox<>(new String[]{"Tất cả chủ nuôi"});
    private final DefaultTableModel moHinhBang=new DefaultTableModel(new String[]{"Mã thú cưng","Tên thú cưng","Loài","Giống","Giới tính","Ngày sinh","Cân nặng (kg)","Mã KH","Chủ sở hữu","SĐT","Trạng thái"},0){
        @Override public boolean isCellEditable(int row,int column){return false;}
    };
    private final JTable bangThuCung=new JTable(moHinhBang);
    private final JLabel count=new JLabel("Chưa tải dữ liệu");
    private final JLabel lblTong = new JLabel("--");
    private final JLabel lblDangQuanLy = new JLabel("--");
    private final JLabel lblNgungQuanLy = new JLabel("--");
    private final JButton nutThemThuCung=button("+ Thêm thú cưng",true), nutSua=button("Sửa",false), nutTrangThai=button("Đổi trạng thái",false), nutXoa=button("Xóa",false), nutLamMoi=button("Làm mới",false);
    private final JButton nutBoLoc = button("Bỏ lọc", false);
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private boolean busy;

    public PetManagementPanel(){
        setBackground(AppTheme.MAIN_BG); setLayout(new BorderLayout(0,16)); setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JPanel top=new JPanel(new BorderLayout(0,12)); top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(14,16,8,16)));
        JPanel titles=new JPanel(new GridLayout(2,1,0,4)); titles.setOpaque(false);
        JLabel title=new JLabel("Danh sách thú cưng"); title.setFont(AppTheme.FONT_TITLE.deriveFont(Font.BOLD,20f)); title.setForeground(AppTheme.SIDEBAR_BG);
        JLabel desc=new JLabel("Theo dõi hồ sơ thú cưng, chủ sở hữu và thông tin chăm sóc"); desc.setFont(AppTheme.FONT_PLAIN); desc.setForeground(new Color(100,116,139)); titles.add(title); titles.add(desc); top.add(titles,BorderLayout.NORTH);
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); filters.setOpaque(false);
        oNhapTimKiem.setFont(AppTheme.FONT_PLAIN);
        oNhapTimKiem.setPreferredSize(new Dimension(250,35));
        hopChonTrangThai.setFont(AppTheme.FONT_PLAIN);
        hopChonTrangThai.setPreferredSize(new Dimension(155,35));
        oNhapTimKiem.setToolTipText("Tìm mã, tên thú cưng, mã KH, tên chủ hoặc SĐT"); filters.add(new JLabel("Tìm kiếm:")); filters.add(oNhapTimKiem); filters.add(hopChonTrangThai); filters.add(nutLamMoi); filters.add(nutThemThuCung);
        JPanel locChuNuoi = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        locChuNuoi.setOpaque(false);
        hopChonChuNuoi.setFont(AppTheme.FONT_PLAIN);
        hopChonChuNuoi.setPreferredSize(new Dimension(300,35));
        locChuNuoi.add(new JLabel("Chủ nuôi:"));
        locChuNuoi.add(hopChonChuNuoi);
        locChuNuoi.add(nutBoLoc);
        JPanel panelLoc = new JPanel(new GridLayout(2,1));
        panelLoc.setOpaque(false);
        panelLoc.add(filters);
        panelLoc.add(locChuNuoi);
        top.add(panelLoc,BorderLayout.CENTER);
        JPanel panelTren = new JPanel(new BorderLayout(0,12));
        panelTren.setOpaque(false);
        panelTren.add(taoThongKe(), BorderLayout.NORTH);
        panelTren.add(top, BorderLayout.CENTER);
        add(panelTren, BorderLayout.NORTH);
        chinhBang();
        JScrollPane scroll=new JScrollPane(bangThuCung); scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER)); add(scroll,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout()); bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createEmptyBorder(5,12,5,12));
        count.setFont(AppTheme.FONT_PLAIN); bottom.add(count,BorderLayout.WEST); JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.setOpaque(false); actions.add(nutSua); actions.add(nutTrangThai); actions.add(nutXoa); bottom.add(actions,BorderLayout.EAST); add(bottom,BorderLayout.SOUTH);
        oNhapTimKiem.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter();} public void removeUpdate(DocumentEvent e){filter();} public void changedUpdate(DocumentEvent e){filter();}});
        hopChonChuNuoi.addActionListener(e->filter());
        nutBoLoc.addActionListener(e -> boLoc());
        hopChonTrangThai.addActionListener(e->filter()); nutLamMoi.addActionListener(e->reload()); nutThemThuCung.addActionListener(e->edit(null)); nutSua.addActionListener(e->{Object[] r=selected();if(r!=null)edit(r);}); nutTrangThai.addActionListener(e->changeStatus()); nutXoa.addActionListener(e->delete());
        bangThuCung.getSelectionModel().addListSelectionListener(e->updateButtons()); addComponentListener(new ComponentAdapter(){@Override public void componentShown(ComponentEvent e){reload();}}); apDungPhanQuyen(); updateButtons();
    }

    private boolean laThuNgan() {
        return UserSession.getInstance().laThuNgan();
    }

    private void apDungPhanQuyen() {
        boolean chiXem = laThuNgan();
        nutThemThuCung.setVisible(!chiXem);
        nutSua.setVisible(!chiXem);
        nutTrangThai.setVisible(!chiXem);
        nutXoa.setVisible(!chiXem);
    }
    private void chinhBang() {
        bangThuCung.setFont(AppTheme.FONT_PLAIN);
        bangThuCung.setRowHeight(40);
        bangThuCung.setFillsViewportHeight(true);
        bangThuCung.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bangThuCung.setGridColor(AppTheme.BORDER);
        bangThuCung.setShowVerticalLines(false);
        bangThuCung.setSelectionBackground(new Color(219,234,254));
        bangThuCung.setSelectionForeground(AppTheme.SIDEBAR_BG);
        bangThuCung.getTableHeader().setFont(AppTheme.FONT_BOLD);
        bangThuCung.getTableHeader().setBackground(new Color(237,242,247));
        bangThuCung.getTableHeader().setForeground(AppTheme.SIDEBAR_BG);
        bangThuCung.getTableHeader().setPreferredSize(new Dimension(0,36));
        bangThuCung.getTableHeader().setReorderingAllowed(false);
        bangThuCung.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {125,125,80,110,85,110,115,115,160,115,140};
        for (int i = 0; i < widths.length; i++) {
            bangThuCung.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        bangThuCung.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setHorizontalAlignment(column == 1 || column == 3 || column == 8
                        ? SwingConstants.LEFT : SwingConstants.CENTER);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(248,250,252));
                    setForeground(AppTheme.SIDEBAR_BG);
                }
                if (column == 10) {
                    setForeground("Đang quản lý".equals(value)
                            ? new Color(21,128,61) : new Color(100,116,139));
                }
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        });
    }

    private JPanel taoThongKe() {
        JPanel panel = new JPanel(new GridLayout(1,3,12,0));
        panel.setOpaque(false);
        panel.add(taoThe("Tổng thú cưng", lblTong, AppTheme.SIDEBAR_BG));
        panel.add(taoThe("Đang quản lý", lblDangQuanLy, new Color(21,128,61)));
        panel.add(taoThe("Ngừng quản lý", lblNgungQuanLy, new Color(180,83,9)));
        return panel;
    }

    private JPanel taoThe(String tieuDe, JLabel soLuong, Color mauChu) {
        JPanel panel = new JPanel(new GridLayout(2,1,0,5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(12,16,12,16)));
        JLabel label = new JLabel(tieuDe);
        label.setFont(AppTheme.FONT_PLAIN);
        label.setForeground(new Color(100,116,139));
        soLuong.setFont(AppTheme.FONT_TITLE.deriveFont(Font.BOLD,28f));
        soLuong.setForeground(mauChu);
        panel.add(label);
        panel.add(soLuong);
        return panel;
    }

    private void capNhatThongKe() {
        int dangQuanLy = 0;
        for (Object[] r : danhSach) {
            if (active(r)) dangQuanLy++;
        }
        lblTong.setText(String.valueOf(danhSach.size()));
        lblDangQuanLy.setText(String.valueOf(dangQuanLy));
        lblNgungQuanLy.setText(String.valueOf(danhSach.size() - dangQuanLy));
    }

    private void datLaiThongKe() {
        lblTong.setText("--");
        lblDangQuanLy.setText("--");
        lblNgungQuanLy.setText("--");
    }

    private static JButton button(String text,boolean primary){JButton b=new JButton(text);b.setFont(AppTheme.FONT_BOLD);b.setFocusPainted(false);b.setForeground(AppTheme.SIDEBAR_BG);b.setBackground(primary?AppTheme.PRIMARY:Color.WHITE);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width,35));
        return b;}
    public void reload(){
        if(busy)return;busy=true;updateButtons();count.setText("Đang tải dữ liệu...");
        datLaiThongKe();
        new SwingWorker<ArrayList<Object[]>,Void>(){
            @Override protected ArrayList<Object[]> doInBackground(){return dao.getAllThuCung();}
            @Override protected void done(){try{danhSach.clear();danhSach.addAll(get());capNhatThongKe();capNhatChuNuoi();filter();}catch(Exception ex){danhSach.clear();datLaiThongKe();capNhatChuNuoi();filter();count.setText("Không tải được dữ liệu");error(ex);}finally{busy=false;updateButtons();}}
        }.execute();
    }
    private static String str(Object o){return o==null?"":o.toString();}
    private static String birthText(Object o){return o==null?"":LocalDate.parse(o.toString()).format(DATE);}
    private static boolean active(Object[] r){return Boolean.TRUE.equals(r[10]);}
    private String khongDau(String chuoi) {
        chuoi = chuoi.trim().toLowerCase(Locale.ROOT);
        chuoi = Normalizer.normalize(chuoi, Normalizer.Form.NFD);
        return chuoi.replaceAll("\\p{M}+", "").replace('đ', 'd');
    }

    private void capNhatChuNuoi() {
        Object daChon = hopChonChuNuoi.getSelectedItem();
        TreeMap<String, String> chuNuoi = new TreeMap<>();
        for (Object[] r : danhSach) {
            chuNuoi.put(str(r[7]), str(r[8]));
        }
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Tất cả chủ nuôi");
        for (String ma : chuNuoi.keySet()) {
            model.addElement(ma + " - " + chuNuoi.get(ma));
        }
        hopChonChuNuoi.setModel(model);
        if (daChon != null) hopChonChuNuoi.setSelectedItem(daChon);
    }

    private void boLoc() {
        oNhapTimKiem.setText("");
        hopChonTrangThai.setSelectedIndex(0);
        hopChonChuNuoi.setSelectedIndex(0);
        oNhapTimKiem.requestFocusInWindow();
    }

    private void filter(){
        String key=khongDau(oNhapTimKiem.getText());int status=hopChonTrangThai.getSelectedIndex();hienThi.clear();moHinhBang.setRowCount(0);
        String chuNuoi = str(hopChonChuNuoi.getSelectedItem());
        for(Object[] r:danhSach){
            if (hopChonChuNuoi.getSelectedIndex() > 0
                    && !chuNuoi.startsWith(str(r[7]) + " - ")) continue;
            if(status==1&&!active(r)||status==2&&active(r))continue;String s=khongDau(str(r[0])+" "+str(r[1])+" "+str(r[7])+" "+str(r[8])+" "+str(r[9]));if(!s.contains(key))continue;hienThi.add(r);moHinhBang.addRow(new Object[]{r[0],r[1],r[2],r[3],r[4],birthText(r[5]),r[6],r[7],r[8],r[9],active(r)?"Đang quản lý":"Ngừng quản lý"});}
        count.setText("Hiển thị "+hienThi.size()+" / "+danhSach.size()+" thú cưng");updateButtons();
    }
    private Object[] selected(){int row=bangThuCung.getSelectedRow();int i=row<0?-1:bangThuCung.convertRowIndexToModel(row);return i<0||i>=hienThi.size()?null:hienThi.get(i);}
    private void updateButtons(){boolean chiXem=laThuNgan();boolean ok=!chiXem&&!busy&&selected()!=null;nutSua.setEnabled(ok);nutTrangThai.setEnabled(ok);nutXoa.setEnabled(ok);nutThemThuCung.setEnabled(!chiXem&&!busy);nutLamMoi.setEnabled(!busy);}
    private static class Owner {
        final KhachHang k; Owner(KhachHang k){this.k=k;}
        @Override public String toString(){return k.getHoTen()+" - "+k.getSoDienThoai()+" ("+k.getMaKH()+")"+(k.isTrangThai()?"":" [Ngừng hoạt động]");}
    }
    private void edit(Object[] old){
        if (laThuNgan()) return;
        try{
            JComboBox<Owner> owner=new JComboBox<>();
            for(KhachHang k:customerDAO.getAllKhachHang()){
                if("KH000000000".equals(k.getMaKH()))continue;
                if(k.isTrangThai()||old!=null&&k.getMaKH().equals(old[7])){Owner item=new Owner(k);owner.addItem(item);if(old!=null&&k.getMaKH().equals(old[7]))owner.setSelectedItem(item);}
            }
            if(owner.getItemCount()==0){JOptionPane.showMessageDialog(this,"Hãy thêm khách hàng đang hoạt động trước.");return;}
            JTextField name = new JTextField(old == null ? "" : str(old[1]), 24);
            JTextField type = new JTextField(old == null ? "" : str(old[2]));
            JTextField breed = new JTextField(old == null ? "" : str(old[3]));
            LocalDate ngayCu = old == null ? null : parseBirth(birthText(old[5]));
            java.util.Date homNay = java.sql.Date.valueOf(LocalDate.now());
            JSpinner birth = new JSpinner(new SpinnerDateModel(
                    ngayCu == null ? homNay : java.sql.Date.valueOf(ngayCu),
                    null, homNay, java.util.Calendar.DAY_OF_MONTH));
            JSpinner.DateEditor oNgay = new JSpinner.DateEditor(birth, "dd/MM/yyyy");
            oNgay.getFormat().setLenient(false);
            birth.setEditor(oNgay);
            JCheckBox coNgaySinh = new JCheckBox("Có ngày sinh", ngayCu != null);
            birth.setEnabled(coNgaySinh.isSelected());
            coNgaySinh.addActionListener(e -> birth.setEnabled(coNgaySinh.isSelected()));
            JPanel chonNgay = new JPanel(new BorderLayout(5, 0));
            chonNgay.add(birth, BorderLayout.CENTER);
            chonNgay.add(coNgaySinh, BorderLayout.EAST);
            JTextField weight = new JTextField(old == null ? "" : str(old[6]));
            JComboBox<String> gender = new JComboBox<>(new String[]{"", "Đực", "Cái", "Khác"});
            if (old != null) gender.setSelectedItem(str(old[4]));

            weight.setToolTipText("Ví dụ: 4.5");
            JPanel form = new JPanel(new GridLayout(0, 2, 12, 8));
            form.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            themDongNhap(form, "Mã thú cưng", new JLabel(old == null ? "Tự động khi lưu" : str(old[0])));
            themDongNhap(form, "Tên thú cưng *", name);
            themDongNhap(form, "Loài *", type);
            themDongNhap(form, "Giống", breed);
            themDongNhap(form, "Giới tính", gender);
            themDongNhap(form, "Ngày sinh", chonNgay);
            themDongNhap(form, "Cân nặng (kg)", weight);
            themDongNhap(form, "Chủ sở hữu *", owner);
            form.add(new JLabel("(*) Thông tin bắt buộc"));
            form.add(new JLabel(""));

            String tieuDe = old == null ? "Thêm thú cưng" : "Sửa thú cưng";
            Object[] nut = {old == null ? "Thêm thú cưng" : "Lưu thay đổi", "Hủy"};
            while (JOptionPane.showOptionDialog(this, form, tieuDe,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, nut, nut[0]) == 0) {
                try{
                    Owner chosen=(Owner)owner.getSelectedItem();if(chosen==null)throw new IllegalArgumentException("Chưa chọn chủ sở hữu.");
                    String ten = name.getText().trim();
                    String loai = type.getText().trim();
                    String giong = breed.getText().trim();
                    kiemTraThongTin(ten, loai, giong);
                    LocalDate date = null;
                    if (coNgaySinh.isSelected()) {
                        try {
                            birth.commitEdit();
                        } catch (java.text.ParseException ex) {
                            throw new IllegalArgumentException("Ngày sinh không hợp lệ.");
                        }
                        date = parseBirth(oNgay.getFormat().format(birth.getValue()));
                    }
                    BigDecimal w = PetData.weight(weight.getText(), false);
                    dao.save(old == null ? null : str(old[0]), ten, loai, giong,
                            PetData.text((String) gender.getSelectedItem(), 10, false),
                            date, w, chosen.k.getMaKH(), old == null || active(old));
                    JOptionPane.showMessageDialog(this,"Lưu thành công.");reload();return;
                }catch(RuntimeException ex){error(ex);}
            }
        }catch(RuntimeException ex){error(ex);}
    }
    private void kiemTraThongTin(String ten, String loai, String giong) {
        if (ten.isEmpty()) throw new IllegalArgumentException("Chưa nhập tên thú cưng.");
        if (loai.isEmpty()) throw new IllegalArgumentException("Chưa nhập loài thú cưng.");
        if (ten.length() > 50) throw new IllegalArgumentException("Tên thú cưng tối đa 50 ký tự.");
        if (loai.length() > 50) throw new IllegalArgumentException("Loài tối đa 50 ký tự.");
        if (giong.length() > 50) throw new IllegalArgumentException("Giống tối đa 50 ký tự.");
    }

    private void themDongNhap(JPanel form, String tieuDe, JComponent input) {
        JLabel label = new JLabel(tieuDe);
        label.setFont(AppTheme.FONT_PLAIN);
        label.setLabelFor(input);
        input.setFont(AppTheme.FONT_PLAIN);
        input.setPreferredSize(new Dimension(320, 32));
        form.add(label);
        form.add(input);
    }

    private static LocalDate parseBirth(String s){if(s.trim().isEmpty())return null;try{LocalDate date=LocalDate.parse(s.trim(),DATE);if(date.isAfter(LocalDate.now()))throw new IllegalArgumentException("Ngày sinh không được ở tương lai.");return date;}catch(java.time.format.DateTimeParseException ex){throw new IllegalArgumentException("Ngày sinh không hợp lệ. Nhập dd/MM/yyyy.");}}
    private void changeStatus(){if(laThuNgan())return;Object[] r=selected();if(r==null)return;boolean target=!active(r);if(JOptionPane.showConfirmDialog(this,target?"Quản lý lại thú cưng?":"Ngừng quản lý thú cưng?","Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{dao.save(str(r[0]),str(r[1]),str(r[2]),str(r[3]),r[4]==null?null:str(r[4]),r[5]==null?null:LocalDate.parse(r[5].toString()),r[6]==null?null:new BigDecimal(r[6].toString()),str(r[7]),target);reload();}catch(RuntimeException ex){error(ex);}}
    private void delete(){if(laThuNgan())return;Object[] r=selected();if(r==null)return;if(JOptionPane.showConfirmDialog(this,"Xóa thú cưng "+r[0]+"? Chỉ xóa được nếu chưa có lịch hẹn.","Xác nhận xóa",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION)return;try{if(!dao.deleteThuCung(str(r[0])))throw new IllegalStateException("Không tìm thấy thú cưng.");reload();}catch(RuntimeException ex){error(ex);}}
    private void error(Throwable ex){Throwable t=ex instanceof java.util.concurrent.ExecutionException&&ex.getCause()!=null?ex.getCause():ex;JOptionPane.showMessageDialog(this,t.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);}
}

