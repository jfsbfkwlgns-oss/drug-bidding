package com.drug.dao;

import com.drug.entity.Log;
import com.drug.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志 DAO。
 *
 * 写日志失败绝不能影响主业务：用户投标成功但日志表写入失败时，
 * 不能反过来给用户报错。因此 insert 内部吞掉异常，只打印堆栈。
 */
public class LogDao {

    /** 记录一条操作日志。失败只打印，不抛出。 */
    public void insert(Integer userId, String action, String target, String ip) {
        String sql = "INSERT INTO t_log (user_id, action, target, ip) VALUES (?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, userId);
            }
            ps.setString(2, action);
            ps.setString(3, target);
            ps.setString(4, ip);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[日志写入失败] action=" + action + " target=" + target);
            e.printStackTrace();
        }
    }

    /** 最近 N 条日志，供管理员首页展示。 */
    public List<Log> recent(int limit) {
        String sql = "SELECT l.*, u.unit_name FROM t_log l "
                   + "LEFT JOIN t_user u ON l.user_id = u.user_id "
                   + "ORDER BY l.log_time DESC LIMIT ?";
        List<Log> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Log log = new Log();
                    log.setLogId(rs.getInt("log_id"));
                    int uid = rs.getInt("user_id");
                    log.setUserId(rs.wasNull() ? null : uid);
                    log.setAction(rs.getString("action"));
                    log.setTarget(rs.getString("target"));
                    log.setIp(rs.getString("ip"));
                    log.setLogTime(rs.getTimestamp("log_time"));
                    log.setUnitName(rs.getString("unit_name"));
                    list.add(log);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
