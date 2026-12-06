package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import connectDB.ConnectDB;

public class Dashboard_DAO {
	
	public Dashboard_DAO() {}
	
	public BigDecimal getDoanhThuThuan(LocalDate tu, LocalDate den, String maNV) {
		if(tu == null || den == null || tu.isAfter(den)) {
			return BigDecimal.ZERO;
		}
		ConnectDB.getInstance();
		Connection con = ConnectDB.getConnection();
		if(con==null) {
			return BigDecimal.ZERO;
		}
		try {
			BigDecimal tongBan = tinhTongBan(con, tu, den, maNV);
			BigDecimal tongTienHoan = tinhTongHoanTra(con, tu, den, maNV);
			return tongBan.subtract(tongTienHoan);
		}catch (SQLException e) {
			e.printStackTrace();
			return BigDecimal.ZERO;
		}
		
		
	}
	
	private BigDecimal tinhTongBan(Connection con, LocalDate tu, LocalDate den, String maNV) throws SQLException{
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COALESCE(SUM(h.tongTien), 0) AS tong FROM HoaDon h WHERE CAST(h.ngayLap AS DATE) BETWEEN ? AND ? ");
		
		if(maNV != null && !maNV.trim().isEmpty()) {
			sql.append("AND h.maNV = ?");
		}
		
		PreparedStatement ps = con.prepareStatement(sql.toString());
		
		try {
			ps.setDate(1, Date.valueOf(tu));
			ps.setDate(2, Date.valueOf(den));
			if (maNV != null && !maNV.trim().isEmpty()) {
	            ps.setString(3, maNV.trim());
	        }

			ResultSet rs = ps.executeQuery();
			try {
				if(rs.next()) {
					BigDecimal kq = rs.getBigDecimal("tong");
					return kq!=null ? kq:BigDecimal.ZERO;
				}
			}finally {
				rs.close();
			}
		}finally {
			ps.close();
		}
		return BigDecimal.ZERO;
	}
	
	private BigDecimal tinhTongHoanTra(Connection con, LocalDate tu, LocalDate den, String maNV) throws SQLException {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ISNULL(SUM(ISNULL(p.soTienThucTra, 0) * (1 + ISNULL(h.thueSuat, 0.10))), 0) AS tong ");
		sql.append("FROM PhieuTraHang p ");
		sql.append("LEFT JOIN HoaDon h ON p.maHD = h.maHD ");
		sql.append("WHERE p.trangThai = N'Đã hoàn tất' ");
		sql.append("AND p.thoiDiemHoanTat IS NOT NULL ");
		sql.append("AND CAST(p.thoiDiemHoanTat AS DATE) BETWEEN ? AND ? ");
		
		if(maNV!=null && !maNV.trim().isEmpty()) {
			sql.append("AND h.maNV = ? ");
		}
		
		PreparedStatement ps = con.prepareStatement(sql.toString());
		try {
			ps.setDate(1, Date.valueOf(tu));
			ps.setDate(2, Date.valueOf(den));
			if(maNV!=null && !maNV.trim().isEmpty()) {
				ps.setString(3, maNV.trim());
			}
			ResultSet rs = ps.executeQuery();
			try {
				if(rs.next()) {
					BigDecimal kq = rs.getBigDecimal("tong");
					return kq!=null ? kq:BigDecimal.ZERO;
				}
			}finally {
				rs.close();
			}
		}finally {
			ps.close();
		}
		return BigDecimal.ZERO;
	}
}
