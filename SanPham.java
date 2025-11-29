package com.mycompany.sanpham;

import java.io.Serializable;

public class SanPham implements Serializable {
    private String MaSP;
    private String TenSp;
    private double Gia;
    private int SoLuong;
    private String Loai;

    public SanPham(String MaSP, String TenSp, double Gia, int SoLuong, String Loai) {
        this.MaSP = MaSP;
        this.TenSp = TenSp;
        this.Gia = Gia;
        this.SoLuong = SoLuong;
        this.Loai = Loai;
    }

    public String getMaSP() {
        return MaSP;
    }

    public void setMaSP(String MaSP) {
        this.MaSP = MaSP;
    }

    public String getTenSp() {
        return TenSp;
    }

    public void setTenSp(String TenSp) {
        this.TenSp = TenSp;
    }

    public double getGia() {
        return Gia;
    }

    public void setGia(double Gia) {
        this.Gia = Gia;
    }

    public int getSoLuong() {
        return SoLuong;
    }

    public void setSoLuong(int SoLuong) {
        this.SoLuong = SoLuong;
    }

    public String getLoai() {
        return Loai;
    }

    public void setLoai(String Loai) {
        this.Loai = Loai;
    }
}