package com.drug.dao;

import com.drug.entity.User;
import com.drug.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问对象。
 * 全部使用 PreparedStatement：既避免 SQL 注入，也省去拼接引号的麻烦。
 */
public class UserDao {

    /** 按登录账号查询，登录与账号查重都用它。 */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM t_user WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findById(int userId) {
        String sql = "SELECT * FROM t_user WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** 注册：返回新生成的主键，失败返回 -1。 */
    public int insert(User u) {
        String sql = "INSERT INTO t_user (username, password, salt, role, unit_name, "
                   + "legal_person, phone, email, address, status) VALUES (?,?,?,?,?,?,?,?,?,1)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getSalt());
            ps.setInt(4, u.getRole());
            ps.setString(5, u.getUnitName());
            ps.setString(6, u.getLegalPerson());
            ps.setString(7, u.getPhone());
            ps.setString(8, u.getEmail());
            ps.setString(9, u.getAddress());
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** 修改单位资料（不改密码，改密码走 updatePassword）。 */
    public boolean update(User u) {
        String sql = "UPDATE t_user SET unit_name=?, legal_person=?, phone=?, email=?, address=? "
                   + "WHERE user_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUnitName());
            ps.setString(2, u.getLegalPerson());
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getAddress());
            ps.setInt(6, u.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePassword(int userId, String hash, String salt) {
        String sql = "UPDATE t_user SET password=?, salt=? WHERE user_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 管理员启用/禁用账号。 */
    public boolean updateStatus(int userId, int status) {
        String sql = "UPDATE t_user SET status=? WHERE user_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 管理员查看单位列表。role 传 0 表示查全部。 */
    public List<User> listByRole(int role) {
        List<User> list = new ArrayList<>();
        // 管理员账号单独存放，单位列表里排除掉 role=9
        String sql = role == 0
                ? "SELECT * FROM t_user WHERE role <> 9 ORDER BY reg_time DESC"
                : "SELECT * FROM t_user WHERE role = ? ORDER BY reg_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (role != 0) {
                ps.setInt(1, role);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toUser(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countByRole(int role) {
        String sql = role == 0 ? "SELECT COUNT(*) FROM t_user WHERE role <> 9"
                               : "SELECT COUNT(*) FROM t_user WHERE role = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (role != 0) {
                ps.setInt(1, role);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** 结果集转实体，集中一处便于字段增减时只改一行。 */
    private User toUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setSalt(rs.getString("salt"));
        u.setRole(rs.getInt("role"));
        u.setUnitName(rs.getString("unit_name"));
        u.setLegalPerson(rs.getString("legal_person"));
        u.setPhone(rs.getString("phone"));
        u.setEmail(rs.getString("email"));
        u.setAddress(rs.getString("address"));
        u.setStatus(rs.getInt("status"));
        u.setRegTime(rs.getTimestamp("reg_time"));
        return u;
    }
}
