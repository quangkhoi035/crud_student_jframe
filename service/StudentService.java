package service;

import model.Student;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class StudentService {

    private static final String EMAIL_PATTERN = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";

    private String validateInput(String name, String ageStr, String email, String address) {

        if (name == null || name.trim().isEmpty()) {
            return "Lỗi: Tên không được để trống!";
        }

        if (ageStr == null || ageStr.trim().isEmpty()) {
            return "Lỗi: Tuổi không được để trống!";
        }
        try {
            int age = Integer.parseInt(ageStr);
            if (age < 4) {
                return "Lỗi: Tuổi phải từ 4!";
            }
        } catch (NumberFormatException e) {
            return "Lỗi: Tuổi phải là một số nguyên hợp lệ!";
        }

        if (email == null || email.trim().isEmpty()) {
            return "Lỗi: Email không được để trống!";
        }
        if (!Pattern.matches(EMAIL_PATTERN, email)) {
            return "Lỗi: Email không đúng định dạng (ví dụ: abc@gmail.com)!";
        }

        if (address == null || address.trim().isEmpty()) {
            return "Lỗi: Địa chỉ không được để trống!";
        }

        return "OK";
    }

    // các hàm mở connection đều dùng try-with-resources nên không cần finally để close connection thầy ạ
    public List<Student> getAll() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM student";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("email"),
                        rs.getString("address")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public String add(String name, String ageStr, String email, String address) {
        // Bước 1: Gọi hàm validate trước khi xử lý
        String check = validateInput(name, ageStr, email, address);
        if (!check.equals("OK")) {
            return check;
        }

        String sql = "INSERT INTO student (name, age, email, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, Integer.parseInt(ageStr));
            ps.setString(3, email);
            ps.setString(4, address);
            return ps.executeUpdate() > 0 ? "Thêm thành công!" : "Thêm thất bại!";
        } catch (Exception e) { return "Lỗi DB: " + e.getMessage(); }
    }

    public String update(String idStr, String name, String ageStr, String email, String address) {
        if (idStr == null || idStr.trim().isEmpty()) {
            return "Lỗi: Chưa chọn sinh viên để sửa!";
        }

        String check = validateInput(name, ageStr, email, address);
        if (!check.equals("OK")) {
            return check;
        }

        try {
            String sql = "UPDATE student SET name=?, age=?, email=?, address=? WHERE id=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setInt(2, Integer.parseInt(ageStr));
                ps.setString(3, email);
                ps.setString(4, address);
                ps.setInt(5, Integer.parseInt(idStr));
                return ps.executeUpdate() > 0 ? "Cập nhật thành công!" : "Không tìm thấy ID để sửa!";
            }
        } catch (Exception e) { return "Lỗi DB: " + e.getMessage(); }
    }

    public String delete(String idStr) {
        if (idStr == null || idStr.trim().isEmpty()) {
            return "Lỗi: Chưa chọn sinh viên để xóa!";
        }
        try {
            String sql = "DELETE FROM student WHERE id=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(idStr));
                return ps.executeUpdate() > 0 ? "Xóa thành công!" : "Không tìm thấy ID để xóa!";
            }
        } catch (Exception e) { return "Lỗi DB: " + e.getMessage(); }
    }
}