package com.drug.dao;

import com.drug.entity.Bid;
import com.drug.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 投标信息数据访问对象。
 */
public class BidDao {

    /** 查某个招标项目下的全部投标（招标单位看别家报价用）。 */
    public List<Bid> listByTender(int tenderId) {
        String sql = "SELECT b.*, t.tender_no, t.drug_name, u.unit_name "
                   + "FROM t_bid b "
                   + "JOIN t_tender t ON b.tender_id = t.tender_id "
                   + "JOIN t_user u ON b.bid_user_id = u.user_id "
                   + "WHERE b.tender_id = ? ORDER BY b.total_amount ASC";
        return query(sql, tenderId);
    }

    /** 查某个投标单位投过的全部项目（投标单位看自己的投标记录用）。 */
    public List<Bid> listByUser(int userId) {
        String sql = "SELECT b.*, t.tender_no, t.drug_name, u.unit_name "
                   + "FROM t_bid b "
                   + "JOIN t_tender t ON b.tender_id = t.tender_id "
                   + "JOIN t_user u ON b.bid_user_id = u.user_id "
                   + "WHERE b.bid_user_id = ? ORDER BY b.bid_date DESC";
        return query(sql, userId);
    }

    /** 管理员看全部投标，可按状态筛选，-1 表示不限。 */
    public List<Bid> listAll(int status) {
        String sql = "SELECT b.*, t.tender_no, t.drug_name, u.unit_name "
                   + "FROM t_bid b "
                   + "JOIN t_tender t ON b.tender_id = t.tender_id "
                   + "JOIN t_user u ON b.bid_user_id = u.user_id "
                   + (status >= 0 ? "WHERE b.status = ? " : "")
                   + "ORDER BY b.bid_date DESC";
        return query(sql, status >= 0 ? Integer.valueOf(status) : null);
    }

    public Bid findById(int bidId) {
        String sql = "SELECT b.*, t.tender_no, t.drug_name, u.unit_name "
                   + "FROM t_bid b "
                   + "JOIN t_tender t ON b.tender_id = t.tender_id "
                   + "JOIN t_user u ON b.bid_user_id = u.user_id "
                   + "WHERE b.bid_id = ?";
        List<Bid> l = query(sql, bidId);
        return l.isEmpty() ? null : l.get(0);
    }

    /** 新增投标。返回主键，失败返回 -1。 */
    public int insert(Bid b) {
        String sql = "INSERT INTO t_bid (tender_id, bid_user_id, bid_date, legal_person, phone, "
                   + "batch_no, produce_date, valid_date, total_amount, deposit_pay_date, status, remark) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,0,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getTenderId());
            ps.setInt(2, b.getBidUserId());
            ps.setDate(3, toSqlDate(b.getBidDate()));
            ps.setString(4, b.getLegalPerson());
            ps.setString(5, b.getPhone());
            ps.setString(6, b.getBatchNo());
            ps.setDate(7, toSqlDate(b.getProduceDate()));
            ps.setDate(8, toSqlDate(b.getValidDate()));
            ps.setBigDecimal(9, b.getTotalAmount());
            ps.setDate(10, toSqlDate(b.getDepositPayDate()));
            ps.setString(11, b.getRemark());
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

    /** 评标：0=待审 1=中标 2=未中标。 */
    public boolean updateStatus(int bidId, int status) {
        String sql = "UPDATE t_bid SET status = ? WHERE bid_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setInt(2, bidId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 是否已经投过这个项目，避免重复投标。 */
    public boolean exists(int tenderId, int userId) {
        String sql = "SELECT 1 FROM t_bid WHERE tender_id = ? AND bid_user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenderId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByStatus(int status) {
        String sql = status < 0 ? "SELECT COUNT(*) FROM t_bid"
                                : "SELECT COUNT(*) FROM t_bid WHERE status = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (status >= 0) {
                ps.setInt(1, status);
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

    /** 公共查询实现：参数为 null 时不绑定，供上面几个方法复用。 */
    private List<Bid> query(String sql, Integer param) {
        List<Bid> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toBid(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private java.sql.Date toSqlDate(java.util.Date d) {
        return d == null ? null : new java.sql.Date(d.getTime());
    }

    private Bid toBid(ResultSet rs) throws SQLException {
        Bid b = new Bid();
        b.setBidId(rs.getInt("bid_id"));
        b.setTenderId(rs.getInt("tender_id"));
        b.setBidUserId(rs.getInt("bid_user_id"));
        b.setBidDate(rs.getDate("bid_date"));
        b.setLegalPerson(rs.getString("legal_person"));
        b.setPhone(rs.getString("phone"));
        b.setBatchNo(rs.getString("batch_no"));
        b.setProduceDate(rs.getDate("produce_date"));
        b.setValidDate(rs.getDate("valid_date"));
        b.setTotalAmount(rs.getBigDecimal("total_amount"));
        b.setDepositPayDate(rs.getDate("deposit_pay_date"));
        b.setStatus(rs.getInt("status"));
        b.setRemark(rs.getString("remark"));
        b.setTenderNo(rs.getString("tender_no"));
        b.setDrugName(rs.getString("drug_name"));
        b.setUnitName(rs.getString("unit_name"));
        return b;
    }
}
