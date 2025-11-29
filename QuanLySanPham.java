package com.mycompany.sanpham;

import java.io.*;
import java.util.ArrayList;

public class QuanLySanPham {
    private ArrayList<SanPham> list = new ArrayList<>();
    private static final String FILE_NAME = "sanpham.dat";

    public void them(SanPham sp) {
        list.add(sp);
    }

    public void xoa(int index) {
        if (index >= 0 && index < list.size()) {
            list.remove(index);
        }
    }

    public void sua(int index, SanPham sp) {
        if (index >= 0 && index < list.size()) {
            list.set(index, sp);
        }
    }

    public ArrayList<SanPham> getList() {
        return list;
    }

    public ArrayList<SanPham> timKiem(String key) {
        ArrayList<SanPham> result = new ArrayList<>();
        key = key.toLowerCase();
        for (SanPham sp : list) {
            if (sp.getMaSP().toLowerCase().contains(key) || 
                sp.getTenSp().toLowerCase().contains(key) ||
                sp.getLoai().toLowerCase().contains(key)) {
                result.add(sp);
            }
        }
        return result;
    }
    
    public void luuDuLieu() {
        try (FileOutputStream fos = new FileOutputStream(FILE_NAME);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu dữ liệu. Kiểm tra quyền ghi file.");
            e.printStackTrace();
        }
    }

    public void taiDuLieu() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file);
                 ObjectInputStream ois = new ObjectInputStream(fis)) {
                list = (ArrayList<SanPham>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Lỗi khi tải dữ liệu. File có thể bị hỏng hoặc không tồn tại.");
                e.printStackTrace();
                list = new ArrayList<>(); 
            }
        }
    }
}