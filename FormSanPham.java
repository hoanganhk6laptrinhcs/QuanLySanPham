package com.mycompany.sanpham;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;
import java.awt.*;
import java.util.ArrayList;
import java.text.DecimalFormat; 
import java.text.DecimalFormatSymbols; 
import java.util.Locale; 
import java.io.*;

public class FormSanPham extends JFrame {

    private JTextField txtMa;
    private JTextField txtTen;
    private JTextField txtGia;
    private JComboBox<String> cboLoaiSP;
    private JTextField txtSoLuong;
    private JTextField txtTimKiem;
    private JTable table;
    private DefaultTableModel model;
    
    private JButton btnThem; 
    private JButton btnXoa;  
    private JButton btnSua;  
    private JButton btnTimKiem; 

    private QuanLySanPham ql = new QuanLySanPham();
    
    private final Color PRIMARY_COLOR = new Color(30, 144, 255); 
    private final Color ACCENT_COLOR = new Color(173, 216, 230); 
    
    private final DecimalFormat priceFormatter; 
    private static final String CONFIG_FILE = "column_config.dat"; 

    public FormSanPham() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("vi", "VN"));
        symbols.setGroupingSeparator('.'); 
        symbols.setDecimalSeparator(','); 
        this.priceFormatter = new DecimalFormat("#,##0.##", symbols);
         setTitle("QUẢN LÝ HỆ THỐNG YẾN - HỆ THỐNG");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 240, 240));
        txtMa = new JTextField(18);
        txtTen = new JTextField(18);
        txtGia = new JTextField(18);
        txtSoLuong = new JTextField(18);
        txtTimKiem = new JTextField(15);
        String[] loaiOptions = {"Tổ Yến Tự Nhiên","Nước Yến", "Yến Sào"}; 
        cboLoaiSP = new JComboBox<>(loaiOptions); 
        ql.taiDuLieu();
        if (ql.getList().isEmpty()) {
            ql.them(new SanPham("TY001", "Tổ Yến", 150000.0, 1, "Tổ Yến Tự Nhiên"));
            ql.them(new SanPham("NY001", "Nước Yến Có Đường Phèn", 250000.0, 10, "Nước Yến"));
            ql.them(new SanPham("YS001", "Yến Sào Nha Trang Khánh Hòa", 350000.0, 10, "Yến Sào"));
        }

        JLabel header = new JLabel("QUẢN LÝ SẢN PHẨM YẾN", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 30));
        header.setForeground(PRIMARY_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(header, BorderLayout.NORTH);

        JPanel left = createInputPanel();
        add(left, BorderLayout.WEST);

        JPanel center = createTablePanel();
        add(center, BorderLayout.CENTER);
        
        hienThiTable(ql.getList());
        taiCauHinhBang();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                hienThiChiTiet(table.getSelectedRow());
            }
        });
        
        btnThem.addActionListener(e -> {
            themSanPham();
            ql.luuDuLieu();
        });
        
        btnSua.addActionListener(e -> {
            suaSanPham();
            ql.luuDuLieu();
        });
        
        btnTimKiem.addActionListener(e -> timKiemSanPham());
        
        btnXoa.addActionListener(e -> {
            xoaSanPham();
            ql.luuDuLieu();
        }); 

        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                luuCauHinhBang();
                ql.luuDuLieu();
                System.exit(0);
            }
        });

        setVisible(true);
    }
    
    private void luuCauHinhBang() {
        int columnCount = table.getColumnModel().getColumnCount();
        int[] widths = new int[columnCount];
        for (int i = 0; i < columnCount; i++) {
            widths[i] = table.getColumnModel().getColumn(i).getWidth();
        }
        
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(widths);
        } catch (IOException e) {
            
        }
    }
    
    private void taiCauHinhBang() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file);
                 ObjectInputStream ois = new ObjectInputStream(fis)) {
                int[] widths = (int[]) ois.readObject();
                
                if (widths.length == table.getColumnModel().getColumnCount()) {
                    for (int i = 0; i < widths.length; i++) {
                        TableColumn column = table.getColumnModel().getColumn(i);
                        column.setPreferredWidth(widths[i]);
                        column.setWidth(widths[i]);
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                
            }
        }
    }

    private void hienThiChiTiet(int index) {
        if (index == -1) return;
        
        int modelIndex = table.convertRowIndexToModel(index); 
        
        if (modelIndex >= 0 && modelIndex < ql.getList().size()) {
            SanPham sp = ql.getList().get(modelIndex); 
            txtMa.setText(sp.getMaSP());
            txtTen.setText(sp.getTenSp());
            txtGia.setText(priceFormatter.format(sp.getGia())); 
            txtSoLuong.setText(String.valueOf(sp.getSoLuong()));
            cboLoaiSP.setSelectedItem(sp.getLoai());
            txtMa.setEnabled(false); 
        }
    }
    
    public void suaSanPham() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa.", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow); 

        try {
            String MaSP = txtMa.getText().trim();
            String TenSp = txtTen.getText().trim();
            
            String rawGia = txtGia.getText().trim().replace(".", ""); 
            rawGia = rawGia.replace(",", "."); 
            double Gia = Double.parseDouble(rawGia);

            int SoLuong = Integer.parseInt(txtSoLuong.getText().trim());
            String Loai = (String) cboLoaiSP.getSelectedItem(); 

            if (TenSp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên sản phẩm không được để trống.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }

            SanPham spMoi = new SanPham(MaSP, TenSp, Gia, SoLuong, Loai);
            ql.sua(modelRow, spMoi); 
            hienThiTable(ql.getList());
            xoaTrangForm(); 
            JOptionPane.showMessageDialog(this, "Sửa sản phẩm thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá và Số lượng phải là số hợp lệ.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void xoaSanPham() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa.", "Lỗi thao tác", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa sản phẩm này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int modelRow = table.convertRowIndexToModel(selectedRow); 
            ql.xoa(modelRow); 
            hienThiTable(ql.getList());
            xoaTrangForm(); 
            JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private JPanel createInputPanel() {
        JPanel left = new JPanel(new GridBagLayout());
        left.setPreferredSize(new Dimension(350, 0));
        left.setBackground(Color.WHITE); 
        
        left.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR), 
            "NHẬP THÔNG TIN SẢN PHẨM", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            new Font("Segoe UI", Font.BOLD, 14), 
            Color.BLACK)); 

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel lblMa = new JLabel("Mã SP:"); lblMa.setForeground(Color.BLACK);
        JLabel lblTen = new JLabel("Tên SP:"); lblTen.setForeground(Color.BLACK);
        JLabel lblGia = new JLabel("Giá (VND):"); lblGia.setForeground(Color.BLACK);
        JLabel lblSL = new JLabel("Số lượng:"); lblSL.setForeground(Color.BLACK);
        JLabel lblLoai = new JLabel("Loại SP:"); lblLoai.setForeground(Color.BLACK);

        gbc.gridx = 0; gbc.gridy = 0; left.add(lblMa, gbc);
        gbc.gridx = 1; left.add(txtMa, gbc);

        gbc.gridx = 0; gbc.gridy = 1; left.add(lblTen, gbc);
        gbc.gridx = 1; left.add(txtTen, gbc);

        gbc.gridx = 0; gbc.gridy = 2; left.add(lblGia, gbc);
        gbc.gridx = 1; left.add(txtGia, gbc);

        gbc.gridx = 0; gbc.gridy = 3; left.add(lblSL, gbc);
        gbc.gridx = 1; left.add(txtSoLuong, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; left.add(lblLoai, gbc);
        gbc.gridx = 1; 
        cboLoaiSP.setBackground(Color.WHITE);
        left.add(cboLoaiSP, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20)); 
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setOpaque(true); 
        
        btnThem = createStyledButton("Thêm");
        btnXoa = createStyledButton("Xóa");
        btnSua = createStyledButton("Sửa");
        
        buttonPanel.add(btnThem);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnSua);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; left.add(buttonPanel, gbc);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setOpaque(true); 

        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtTimKiem.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        btnTimKiem = createStyledButton("Tìm Kiếm");
        
        JLabel lblTimKiem = new JLabel("Tìm kiếm: "); lblTimKiem.setForeground(Color.BLACK);
        searchPanel.add(lblTimKiem);
        searchPanel.add(txtTimKiem);
        searchPanel.add(Box.createHorizontalStrut(5));
        searchPanel.add(btnTimKiem);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(20, 10, 8, 10);
        left.add(searchPanel, gbc);
        
        return left;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }
    
    private JPanel createTablePanel() {
        String[] columnNames = {"Mã SP", "Tên SP", "Giá", "Số lượng", "Loại"};
        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);
        
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(ACCENT_COLOR); 
        table.getTableHeader().setForeground(Color.BLACK); 
        table.getTableHeader().setReorderingAllowed(false);
        
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setForeground(Color.BLACK); 
                label.setBackground(ACCENT_COLOR); 
                return label;
            }
        };
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(ACCENT_COLOR);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        table.getColumnModel().getColumn(0).setPreferredWidth(80); 
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);

        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        ArrayList<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(4, SortOrder.ASCENDING)); 
        sortKeys.add(new RowSorter.SortKey(0, SortOrder.ASCENDING)); 
        
        sorter.setSortKeys(sortKeys);
        sorter.sort();
        
        return panel;
    }


    public void themSanPham() {
        try {
            String MaSP = txtMa.getText().trim();
            String TenSp = txtTen.getText().trim();
            
            String rawGia = txtGia.getText().trim().replace(".", ""); 
            rawGia = rawGia.replace(",", "."); 
            double Gia = Double.parseDouble(rawGia);
            
            int SoLuong = Integer.parseInt(txtSoLuong.getText().trim());
            String Loai = (String) cboLoaiSP.getSelectedItem(); 

            if (MaSP.isEmpty() || TenSp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Mã và Tên sản phẩm không được để trống.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            for (SanPham sp : ql.getList()) {
                if (sp.getMaSP().equalsIgnoreCase(MaSP)) {
                    JOptionPane.showMessageDialog(this, "Mã SP đã tồn tại. Vui lòng sử dụng chức năng SỬA.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            SanPham spMoi = new SanPham(MaSP, TenSp, Gia, SoLuong, Loai);
            ql.them(spMoi);
            hienThiTable(ql.getList());
            xoaTrangForm(); 
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá và Số lượng phải là số hợp lệ.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void timKiemSanPham() {
        String keyword = txtTimKiem.getText().trim();

        if (keyword.isEmpty()) {
            hienThiTable(ql.getList());
            JOptionPane.showMessageDialog(this, "Hiển thị toàn bộ danh sách.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ArrayList<SanPham> ketQua = ql.timKiem(keyword);
        hienThiTable(ketQua);
        
        JOptionPane.showMessageDialog(this, "Tìm thấy " + ketQua.size() + " sản phẩm.", "Kết quả tìm kiếm", JOptionPane.INFORMATION_MESSAGE);
    }

    public void xoaTrangForm() {
        txtMa.setText("");
        txtTen.setText("");
        txtGia.setText("");
        txtSoLuong.setText("");
        cboLoaiSP.setSelectedIndex(0); 
        txtTimKiem.setText("");
        txtMa.setEnabled(true); 
        txtMa.requestFocus();
    }

    public void hienThiTable(ArrayList<SanPham> list) {
        model.setRowCount(0); 

        for (SanPham sp : list) {
            model.addRow(new Object[]{
                sp.getMaSP(),
                sp.getTenSp(), 
                priceFormatter.format(sp.getGia()), 
                sp.getSoLuong(), 
                sp.getLoai()
            });
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            
        }
        SwingUtilities.invokeLater(() -> new FormSanPham());
    }
}