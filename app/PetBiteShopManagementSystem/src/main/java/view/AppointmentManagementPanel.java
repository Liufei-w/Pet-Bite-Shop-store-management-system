package view;

import dao.LichHen_DAO;
import dao.PetData;
import entity.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import static dao.LichHen_DAO.*;

public class AppointmentManagementPanel extends JPanel {
    private final LichHen_DAO dao = new LichHen_DAO();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private final ArrayList<LichHen> data = new ArrayList<>();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Mã LH","Ngày giờ hẹn","Khách hàng","Thú cưng","Nhân viên","Dịch vụ","Phút dự kiến","Trạng thái","Hoàn thành lúc"},0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField search = new JTextField(20);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Tất cả",DA_DAT,DANG_THUC_HIEN,HOAN_THANH,DA_HUY});
    private final JLabel count = new JLabel("Chưa tải dữ liệu");
    private final JButton add = button("+ Tạo lịch hẹn"), edit = button("Sửa"), detail = button("Chi tiết"), start = button("Bắt đầu"), finish = button("Hoàn thành"), cancel = button("Hủy lịch"), delete = button("Xóa"), refresh = button("Làm mới");
    private boolean busy;

    public AppointmentManagementPanel(){
        setLayout(new BorderLayout(0,12)); setBackground(AppTheme.MAIN_BG); setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
        JPanel top=new JPanel(new BorderLayout(0,10)); top.setOpaque(false);
        JLabel title=new JLabel("QUẢN LÝ LỊCH HẸN"); title.setFont(AppTheme.FONT_TITLE); title.setForeground(AppTheme.SIDEBAR_BG); top.add(title,BorderLayout.NORTH);
        JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT)); tools.setOpaque(false); tools.add(new JLabel("Tìm kiếm:")); tools.add(search); tools.add(status); tools.add(refresh); tools.add(add); top.add(tools); add(top,BorderLayout.NORTH);
        table.setRowSorter(sorter); table.setRowHeight(38); table.setFont(AppTheme.FONT_PLAIN); table.setFillsViewportHeight(true); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.getTableHeader().setReorderingAllowed(false); table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths={120,145,180,130,180,260,100,140,145}; for(int i=0;i<widths.length;i++)table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout()); bottom.setOpaque(false); bottom.add(count,BorderLayout.WEST); JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.setOpaque(false); for(JButton b:new JButton[]{detail,edit,start,finish,cancel,delete})actions.add(b); bottom.add(actions,BorderLayout.CENTER); add(bottom,BorderLayout.SOUTH);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){filter();} public void removeUpdate(javax.swing.event.DocumentEvent e){filter();} public void changedUpdate(javax.swing.event.DocumentEvent e){filter();}});
        status.addActionListener(e->filter()); refresh.addActionListener(e->reload()); add.addActionListener(e->run(()->booking(null))); edit.addActionListener(e->run(()->booking(selected()))); detail.addActionListener(e->run(this::showDetail));
        start.addActionListener(e->run(()->transition(DANG_THUC_HIEN))); cancel.addActionListener(e->run(()->transition(DA_HUY))); finish.addActionListener(e->run(this::complete)); delete.addActionListener(e->run(this::remove));
        table.getSelectionModel().addListSelectionListener(e->buttons()); addComponentListener(new ComponentAdapter(){@Override public void componentShown(ComponentEvent e){reload();}}); buttons();
    }
    private static JButton button(String s){JButton b=new JButton(s);b.setFont(AppTheme.FONT_BOLD);b.setForeground(AppTheme.SIDEBAR_BG);b.setFocusPainted(false);return b;}
    private String date(LocalDateTime t){return t==null?"":fmt.format(t);}
    private String services(LichHen h){return h.getDsChiTietLichHen().stream().map(x->x.getDichVu().getTenDV()).collect(java.util.stream.Collectors.joining(", "));}
    public void reload(){if(busy)return;busy=true;buttons();count.setText("Đang tải...");new SwingWorker<ArrayList<LichHen>,Void>(){
        protected ArrayList<LichHen> doInBackground(){return dao.getAllLichHen();}
        protected void done(){try{data.clear();data.addAll(get());model.setRowCount(0);for(LichHen h:data)model.addRow(new Object[]{h.getMaLichHen(),date(h.getNgayGioHen()),h.getKhachHang().getHoTen(),h.getThuCung().getTenThuCung(),h.getNhanVien().getHoTen(),services(h),h.getTongThoiGianDuKien(),h.getTrangThai(),date(h.getThoiDiemHoanThanh())});filter();}catch(Exception e){data.clear();model.setRowCount(0);count.setText("Lỗi tải dữ liệu");error(e);}finally{busy=false;buttons();}}
    }.execute();}
    private void filter(){String q=search.getText().trim().toLowerCase(Locale.ROOT);String s=(String)status.getSelectedItem();sorter.setRowFilter(new RowFilter<DefaultTableModel,Integer>(){public boolean include(Entry<? extends DefaultTableModel,? extends Integer> e){if(!"Tất cả".equals(s)&&!s.equals(e.getStringValue(7)))return false;for(int i=0;i<e.getValueCount();i++)if(e.getStringValue(i).toLowerCase(Locale.ROOT).contains(q))return true;return false;}});count.setText("Hiển thị "+table.getRowCount()+" / "+data.size());buttons();}
    private LichHen selected(){int r=table.getSelectedRow();return r<0?null:data.get(table.convertRowIndexToModel(r));}
    private void buttons(){LichHen h=selected();boolean ok=!busy&&h!=null;String s=ok?h.getTrangThai():"";boolean paid=ok&&h.getDsChiTietLichHen().stream().anyMatch(ChiTietLichHen::isTrangThaiThanhToan);add.setEnabled(!busy);refresh.setEnabled(!busy);detail.setEnabled(ok);edit.setEnabled(ok&&!paid&&DA_DAT.equals(s));start.setEnabled(ok&&DA_DAT.equals(s));finish.setEnabled(ok&&DANG_THUC_HIEN.equals(s));cancel.setEnabled(ok&&!paid&&(DA_DAT.equals(s)||DANG_THUC_HIEN.equals(s)));delete.setEnabled(ok&&!paid&&(DA_DAT.equals(s)||DA_HUY.equals(s)));}
    private void error(Throwable e){while(e.getCause()!=null&&e instanceof java.util.concurrent.ExecutionException)e=e.getCause();JOptionPane.showMessageDialog(this,e.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);}
    private void run(Runnable r){try{r.run();}catch(RuntimeException e){error(e);}}
    private boolean confirm(String s){return JOptionPane.showConfirmDialog(this,s,"Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    private void transition(String s){LichHen h=selected();if(h!=null&&confirm("Chuyển lịch "+h.getMaLichHen()+" sang "+s+"?")){PetData.require(dao.updateTrangThai(h.getMaLichHen(),s),"Không cập nhật được lịch.");reload();}}
    private void remove(){LichHen h=selected();if(h!=null&&confirm("Xóa lịch "+h.getMaLichHen()+"?")){PetData.require(dao.deleteLichHen(h.getMaLichHen()),"Không xóa được lịch.");reload();}}
    private void complete(){LichHen h=selected();if(h==null)return;JTextField weight=new JTextField(15);JTextArea note=new JTextArea(4,25);JPanel p=new JPanel(new GridLayout(0,1,4,4));p.add(new JLabel("Cân nặng thực tế (kg) *"));p.add(weight);p.add(new JLabel("Ghi chú chăm sóc"));p.add(new JScrollPane(note));while(JOptionPane.showConfirmDialog(this,p,"Hoàn thành lịch hẹn",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{String id=dao.hoanThanhLichHen(h.getMaLichHen(),PetData.weight(weight.getText(),true),note.getText());JOptionPane.showMessageDialog(this,"Đã hoàn thành. Mã lịch sử: "+id);reload();return;}catch(RuntimeException e){error(e);}}}
    private void showDetail(){LichHen h=selected();if(h==null)return;StringBuilder s=new StringBuilder(h.getMaLichHen()+" | "+date(h.getNgayGioHen())+"\n");for(ChiTietLichHen ct:h.getDsChiTietLichHen())s.append(ct.getDichVu().getTenDV()).append(" | ").append(ct.getThoiGianDuKien()).append(" phút | ").append(ct.isTrangThaiThanhToan()?"Đã thanh toán":"Chưa thanh toán").append("\nGhi chú: ").append(ct.getGhiChuRieng()==null?"":ct.getGhiChuRieng()).append('\n');JTextArea a=new JTextArea(s.toString(),12,45);a.setEditable(false);JOptionPane.showMessageDialog(this,new JScrollPane(a),"Chi tiết lịch hẹn",JOptionPane.INFORMATION_MESSAGE);}
    private static <T> void renderer(JComboBox<T> box,Function<T,String> label){box.setRenderer(new DefaultListCellRenderer(){@SuppressWarnings("unchecked") public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);setText(v==null?"":label.apply((T)v));return this;}});}
    private void booking(LichHen old){
        ArrayList<KhachHang> khachHang = dao.getAllKhachHang();
        JComboBox<KhachHang> kh=new JComboBox<>(khachHang.toArray(new KhachHang[0]));
        renderer(kh,k->k.getMaKH()+" - "+k.getHoTen()+" - "+k.getSoDienThoai());
        kh.setMaximumRowCount(8);
        JComboBox<ThuCung> tc=new JComboBox<>();renderer(tc,t->t.getMaThuCung()+" - "+t.getTenThuCung());
        JComboBox<NhanVien> nv=new JComboBox<>(dao.getNhanVienChamSoc().toArray(new NhanVien[0]));renderer(nv,n->n.getMaNV()+" - "+n.getHoTen());
        Runnable pets=()->{tc.removeAllItems();KhachHang k=(KhachHang)kh.getSelectedItem();if(k!=null)for(ThuCung t:dao.getThuCungByKhachHang(k.getMaKH()))tc.addItem(t);};kh.addActionListener(e->run(pets));pets.run();
        JTextField txtSDT = new JTextField(15);
        JButton btnTimKH = new JButton("Tìm");
        JPanel timKH = new JPanel(new BorderLayout(5, 0));
        timKH.add(txtSDT, BorderLayout.CENTER);
        timKH.add(btnTimKH, BorderLayout.EAST);
        JLabel lblKetQua = new JLabel("Nhập vài số đầu để tìm khách hàng");
        timKH.add(lblKetQua, BorderLayout.SOUTH);

        Runnable locKhach = () -> {
            String sdt = txtSDT.getText().trim();
            DefaultComboBoxModel<KhachHang> ketQua = new DefaultComboBoxModel<>();
            for (KhachHang k : khachHang) {
                if (sdt.isEmpty() || (k.getSoDienThoai() != null
                        && k.getSoDienThoai().startsWith(sdt))) {
                    ketQua.addElement(k);
                }
            }
            ketQua.setSelectedItem(null);
            kh.setModel(ketQua);
            tc.removeAllItems();
            lblKetQua.setText("Tìm thấy " + ketQua.getSize() + " khách hàng");
        };
        txtSDT.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { locKhach.run(); }
            public void removeUpdate(DocumentEvent e) { locKhach.run(); }
            public void changedUpdate(DocumentEvent e) { locKhach.run(); }
        });
        btnTimKH.addActionListener(e -> {
            if (kh.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy khách hàng.");
            } else if (kh.getItemCount() == 1) {
                kh.setSelectedIndex(0);
            } else {
                kh.showPopup();
            }
        });
        txtSDT.addActionListener(e -> btnTimKH.doClick());

        LocalDateTime ngayGio = old == null ? LocalDateTime.now().plusHours(1) : old.getNgayGioHen();
        JSpinner ngayHen = new JSpinner(new SpinnerDateModel(
                java.sql.Timestamp.valueOf(ngayGio), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor oNgay = new JSpinner.DateEditor(ngayHen, "dd/MM/yyyy");
        oNgay.getFormat().setLenient(false);
        ngayHen.setEditor(oNgay);
        JTextField time = new JTextField(ngayGio.format(DateTimeFormatter.ofPattern("HH:mm")), 8);
        ArrayList<DichVu> choices=dao.getDichVuDangCungCap();JPanel servicePanel=new JPanel(new GridLayout(0,1));ArrayList<JCheckBox> checks=new ArrayList<>();ArrayList<JTextField> notes=new ArrayList<>();ArrayList<JSpinner> minutes=new ArrayList<>();
        for(DichVu d:choices){ChiTietLichHen existing=null;if(old!=null)for(ChiTietLichHen ct:old.getDsChiTietLichHen())if(d.getMaDV().equals(ct.getDichVu().getMaDV()))existing=ct;JCheckBox cb=new JCheckBox(d.getTenDV(),existing!=null);JSpinner min=new JSpinner(new SpinnerNumberModel(existing==null?d.getThoiGianThucHien():existing.getThoiGianDuKien(),1,Integer.MAX_VALUE,1));JTextField note=new JTextField(existing==null?"":existing.getGhiChuRieng(),15);checks.add(cb);minutes.add(min);notes.add(note);JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT));row.add(cb);row.add(min);row.add(new JLabel("phút, ghi chú:"));row.add(note);servicePanel.add(row);}
        if(old!=null){for(int i=0;i<kh.getItemCount();i++)if(kh.getItemAt(i).getMaKH().equals(old.getKhachHang().getMaKH()))kh.setSelectedIndex(i);for(int i=0;i<tc.getItemCount();i++)if(tc.getItemAt(i).getMaThuCung().equals(old.getThuCung().getMaThuCung()))tc.setSelectedIndex(i);for(int i=0;i<nv.getItemCount();i++)if(nv.getItemAt(i).getMaNV().equals(old.getNhanVien().getMaNV()))nv.setSelectedIndex(i);}
        JPanel form=new JPanel(new BorderLayout(0,8));JPanel fields=new JPanel(new GridLayout(0,2,6,6));fields.add(new JLabel("Tìm theo SĐT"));fields.add(timKH);fields.add(new JLabel("Khách hàng"));fields.add(kh);fields.add(new JLabel("Thú cưng"));fields.add(tc);fields.add(new JLabel("Nhân viên"));fields.add(nv);fields.add(new JLabel("Ngày hẹn (dd/MM/yyyy)"));fields.add(ngayHen);fields.add(new JLabel("Giờ hẹn (HH:mm)"));fields.add(time);form.add(fields,BorderLayout.NORTH);JScrollPane sc=new JScrollPane(servicePanel);sc.setPreferredSize(new Dimension(640,230));form.add(sc,BorderLayout.CENTER);
        while(JOptionPane.showConfirmDialog(this,form,old==null?"Tạo lịch hẹn":"Sửa lịch hẹn",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{KhachHang k=(KhachHang)kh.getSelectedItem();ThuCung t=(ThuCung)tc.getSelectedItem();NhanVien n=(NhanVien)nv.getSelectedItem();PetData.require(k!=null&&t!=null&&n!=null,"Chọn khách hàng, thú cưng và nhân viên.");ArrayList<ChiTietLichHen> ds=new ArrayList<>();for(int i=0;i<choices.size();i++)if(checks.get(i).isSelected()){minutes.get(i).commitEdit();ds.add(new ChiTietLichHen(notes.get(i).getText(),(Integer)minutes.get(i).getValue(),null,choices.get(i)));}ngayHen.commitEdit();LocalDateTime dt=LocalDateTime.parse(oNgay.getFormat().format(ngayHen.getValue())+" "+time.getText().trim(),fmt);if(old==null)dao.themLichHen(dt,k.getMaKH(),t.getMaThuCung(),n.getMaNV(),ds);else PetData.require(dao.capNhatLichHen(old.getMaLichHen(),dt,k.getMaKH(),t.getMaThuCung(),n.getMaNV(),ds),"Không cập nhật được lịch.");reload();return;}catch(Exception e){error(e);}}
    }
}
