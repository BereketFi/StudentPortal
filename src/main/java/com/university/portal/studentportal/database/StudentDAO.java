package com.university.portal.studentportal.database;

import com.university.portal.studentportal.models.Student;
import com.university.portal.studentportal.security.PasswordUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    /**
     * Return all students from DB.
     */
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, user_id, full_name, email, phone, address, department, year FROM students ORDER BY student_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Student s = new Student(
                        rs.getInt("student_id"),
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("department"),
                        rs.getObject("year") == null ? null : rs.getInt("year")
                );
                list.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Add a new user + student profile.
     * Returns true on success.
     *
     * Requires: username, plainPassword, and a Student object (fullName, email, etc).
     */
    public boolean addStudentWithUser(String username, String plainPassword, Student student) {
        String insertUserSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'STUDENT')";
        String insertStudentSql = "INSERT INTO students (user_id, full_name, email, phone, address, department, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Create user
            try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                String hash = PasswordUtils.hash(plainPassword);
                psUser.setString(1, username);
                psUser.setString(2, hash);
                psUser.executeUpdate();

                try (ResultSet keys = psUser.getGeneratedKeys()) {
                    if (keys.next()) {
                        int userId = keys.getInt(1);

                        // Insert student profile linked to user
                        try (PreparedStatement psStudent = conn.prepareStatement(insertStudentSql)) {
                            psStudent.setInt(1, userId);
                            psStudent.setString(2, student.getFullName());
                            psStudent.setString(3, student.getEmail());
                            psStudent.setString(4, student.getPhone());
                            psStudent.setString(5, student.getAddress());
                            psStudent.setString(6, student.getDepartment());
                            if (student.getYear() == null) {
                                psStudent.setNull(7, Types.INTEGER);
                            } else {
                                psStudent.setInt(7, student.getYear());
                            }
                            psStudent.executeUpdate();
                        }

                        conn.commit();
                        return true;
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    /**
     * Update student profile only (not the linked users table).
     */
    public boolean updateStudentProfile(Student student) {
        String sql = "UPDATE students SET full_name=?, email=?, phone=?, address=?, department=?, year=? WHERE student_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getFullName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getAddress());
            ps.setString(5, student.getDepartment());
            if (student.getYear() == null) ps.setNull(6, Types.INTEGER); else ps.setInt(6, student.getYear());
            ps.setInt(7, student.getStudentId());

            int updated = ps.executeUpdate();
            return updated > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete both student row and the linked user optionally.
     * If deleteUser is true then delete from users table too.
     */
    public boolean deleteStudent(int studentId, boolean deleteUser) {
        String getUserSql = "SELECT user_id FROM students WHERE student_id = ?";
        String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";
        String deleteUserSql = "DELETE FROM users WHERE user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Integer userId = null;
            try (PreparedStatement ps = conn.prepareStatement(getUserSql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) userId = rs.getInt("user_id");
                }
            }

            try (PreparedStatement psDelStudent = conn.prepareStatement(deleteStudentSql)) {
                psDelStudent.setInt(1, studentId);
                psDelStudent.executeUpdate();
            }

            if (deleteUser && userId != null) {
                try (PreparedStatement psDelUser = conn.prepareStatement(deleteUserSql)) {
                    psDelUser.setInt(1, userId);
                    psDelUser.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    /**
     * Find a student profile by user_id.
     * Returns Student or null if not found.
     */
    public Student getStudentByUserId(int userId) {
        String sql = "SELECT student_id, user_id, full_name, email, phone, address, department, year FROM students WHERE user_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("student_id"),
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("address"),
                            rs.getString("department"),
                            rs.getObject("year") == null ? null : rs.getInt("year")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Create a student profile for an existing user (user_id must exist).
     */
    public boolean createStudentForUser(int userId, Student student) {
        String sql = "INSERT INTO students (user_id, full_name, email, phone, address, department, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getAddress());
            ps.setString(6, student.getDepartment());
            if (student.getYear() == null) ps.setNull(7, java.sql.Types.INTEGER); else ps.setInt(7, student.getYear());
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
