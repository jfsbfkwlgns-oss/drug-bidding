package com.drug.dao;

import com.drug.entity.Message;
import com.drug.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * 留言板数据访问对象。
 */
public class MessageDao {

    /**
     * 查询主帖列表（parent_id = 0）。
     *
     * @param tenderId 只看某个招标项目下的留言，null 表示全部
     */
    public List<Message> listMain(Integer tenderId) {
        StringBuilder sql = new StringBuilder(
                "SELECT m.*, u.unit_name, u.role, t.tender_no "
              + "FROM t_message m "
              + "JOIN t_user u ON m.user_id = u.user_id "
              + "LEFT JOIN t_tender t ON m.tender_id = t.tender_id "
              + "WHERE m.parent_id = 0 AND m.status = 1 ");
        if (tenderId != null) {
            sql.append("AND m.tender_id = ? ");
        }
        sql.append("ORDER BY m.msg_time DESC");

        List<Message> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (tenderId != null) {
                ps.setInt(1, tenderId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toMessage(rs, false));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** 查询某条主帖下的全部回复。 */
    public List<Message> listReply(int parentId) {
        String sql = "SELECT m.*, u.unit_name, u.role, t.tender_no, "
                   + "pu.unit_name AS parent_unit "
                   + "FROM t_message m "
                   + "JOIN t_user u ON m.user_id = u.user_id "
                   + "LEFT JOIN t_tender t ON m.tender_id = t.tender_id "
                   + "LEFT JOIN t_message pm ON m.parent_id = pm.msg_id "
                   + "LEFT JOIN t_user pu ON pm.user_id = pu.user_id "
                   + "WHERE m.parent_id = ? AND m.status = 1 ORDER BY m.msg_time ASC";
        List<Message> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, parentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toMessage(rs, true));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 一次查出全部回复（parent_id &gt; 0），由调用方按 parent_id 分组。
     *
     * 相比"每查一条主帖就查一次回复"，这里只发一条 SQL，把 1+N 次查询降为 2 次。
     *
     * @param tenderId 只看某个招标项目下的回复，null 表示全部
     */
    public List<Message> listReplies(Integer tenderId) {
        StringBuilder sql = new StringBuilder(
                "SELECT m.*, u.unit_name, u.role, t.tender_no, "
              + "pu.unit_name AS parent_unit "
              + "FROM t_message m "
              + "JOIN t_user u ON m.user_id = u.user_id "
              + "LEFT JOIN t_tender t ON m.tender_id = t.tender_id "
              + "LEFT JOIN t_message pm ON m.parent_id = pm.msg_id "
              + "LEFT JOIN t_user pu ON pm.user_id = pu.user_id "
              + "WHERE m.parent_id > 0 AND m.status = 1 ");
        if (tenderId != null) {
            sql.append("AND m.tender_id = ? ");
        }
        sql.append("ORDER BY m.msg_time ASC");

        List<Message> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (tenderId != null) {
                ps.setInt(1, tenderId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toMessage(rs, true));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Message findById(int msgId) {
        String sql = "SELECT m.*, u.unit_name, u.role, t.tender_no "
                   + "FROM t_message m "
                   + "JOIN t_user u ON m.user_id = u.user_id "
                   + "LEFT JOIN t_tender t ON m.tender_id = t.tender_id "
                   + "WHERE m.msg_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, msgId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toMessage(rs, false);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** 新增留言或回复，返回主键，失败返回 -1。 */
    public int insert(Message m) {
        String sql = "INSERT INTO t_message (user_id, tender_id, title, content, parent_id, status) "
                   + "VALUES (?,?,?,?,?,1)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getUserId());
            if (m.getTenderId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, m.getTenderId());
            }
            ps.setString(3, m.getTitle());
            ps.setString(4, m.getContent());
            ps.setInt(5, m.getParentId());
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

    /** 管理员屏蔽/恢复留言。 */
    public boolean updateStatus(int msgId, int status) {
        String sql = "UPDATE t_message SET status = ? WHERE msg_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setInt(2, msgId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 管理员删除留言，连同其下回复一起删（先删子再删父，避免外键冲突）。 */
    public boolean deleteWithReplies(int msgId) {
        String sqlChild = "DELETE FROM t_message WHERE parent_id = ?";
        String sqlParent = "DELETE FROM t_message WHERE msg_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);   // 两条删除必须同时成功，否则留言会变成孤儿数据
            try (PreparedStatement ps1 = conn.prepareStatement(sqlChild);
                 PreparedStatement ps2 = conn.prepareStatement(sqlParent)) {
                ps1.setInt(1, msgId);
                ps1.executeUpdate();
                ps2.setInt(1, msgId);
                ps2.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 管理员视图：含已屏蔽的留言，便于恢复。 */
    public List<Message> listAllForAdmin() {
        String sql = "SELECT m.*, u.unit_name, u.role, t.tender_no "
                   + "FROM t_message m "
                   + "JOIN t_user u ON m.user_id = u.user_id "
                   + "LEFT JOIN t_tender t ON m.tender_id = t.tender_id "
                   + "ORDER BY m.msg_time DESC";
        List<Message> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toMessage(rs, false));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM t_message WHERE status = 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Message toMessage(ResultSet rs, boolean withParent) throws SQLException {
        Message m = new Message();
        m.setMsgId(rs.getInt("msg_id"));
        m.setUserId(rs.getInt("user_id"));
        int tid = rs.getInt("tender_id");
        m.setTenderId(rs.wasNull() ? null : tid);
        m.setTitle(rs.getString("title"));
        m.setContent(rs.getString("content"));
        m.setParentId(rs.getInt("parent_id"));
        m.setMsgTime(rs.getTimestamp("msg_time"));
        m.setStatus(rs.getInt("status"));
        m.setUnitName(rs.getString("unit_name"));
        m.setRole(rs.getInt("role"));
        m.setTenderNo(rs.getString("tender_no"));
        if (withParent) {
            m.setParentUnitName(rs.getString("parent_unit"));
        }
        return m;
    }
}
