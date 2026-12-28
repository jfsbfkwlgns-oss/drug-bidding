package com.drug.dao;

import com.drug.entity.Tender;
import com.drug.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 招标信息数据访问对象。
 */
public class TenderDao {

    /**
     * 条件查询招标列表。
     *
     * @param keyword    药品名称或项目编号关键词，可为空
     * @param status     状态筛选，-1 表示全部
     * @param pubUserId  只看某个招标单位发布的，0 表示不限
     */
    public List<Tender> list(String keyword, int status, int pubUserId) {
        List<Tender> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT t.*, u.unit_name AS pub_unit, "
              + "(SELECT COUNT(*) FROM t_bid b WHERE b.tender_id = t.tender_id) AS bid_count "
              + "FROM t_tender t JOIN t_user u ON t.pub_user_id = u.user_id WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (t.drug_name LIKE ? OR t.tender_no LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (status >= 0) {
            sql.append("AND t.status = ? ");
            params.add(status);
        }
        if (pubUserId > 0) {
            sql.append("AND t.pub_user_id = ? ");
            params.add(pubUserId);
        }
        // 招标中的排前面，再按截止日期升序，符合使用者"先看快要截止的"的习惯
        sql.append("ORDER BY t.status ASC, t.deadline ASC");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toTender(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Tender findById(int tenderId) {
        String sql = "SELECT t.*, u.unit_name AS pub_unit, "
                   + "(SELECT COUNT(*) FROM t_bid b WHERE b.tender_id = t.tender_id) AS bid_count "
                   + "FROM t_tender t JOIN t_user u ON t.pub_user_id = u.user_id "
                   + "WHERE t.tender_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toTender(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** 新增招标信息，返回主键，失败返回 -1。 */
    public int insert(Tender t) {
        String sql = "INSERT INTO t_tender (tender_no, drug_name, maker, pack_req, total_qty, "
                   + "deadline, deposit, pub_user_id, status, remark) VALUES (?,?,?,?,?,?,?,?,0,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getTenderNo());
            ps.setString(2, t.getDrugName());
            ps.setString(3, t.getMaker());
            ps.setString(4, t.getPackReq());
            if (t.getTotalQty() == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, t.getTotalQty());
            }
            ps.setDate(6, new java.sql.Date(t.getDeadline().getTime()));
            ps.setBigDecimal(7, t.getDeposit());
            ps.setInt(8, t.getPubUserId());
            ps.setString(9, t.getRemark());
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

    public boolean update(Tender t) {
        String sql = "UPDATE t_tender SET drug_name=?, maker=?, pack_req=?, total_qty=?, "
                   + "deadline=?, deposit=?, remark=? WHERE tender_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getDrugName());
            ps.setString(2, t.getMaker());
            ps.setString(3, t.getPackReq());
            if (t.getTotalQty() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, t.getTotalQty());
            }
            ps.setDate(5, new java.sql.Date(t.getDeadline().getTime()));
            ps.setBigDecimal(6, t.getDeposit());
            ps.setString(7, t.getRemark());
            ps.setInt(8, t.getTenderId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 只有还没人投标的招标信息才允许删除，由 Service 层先做校验。 */
    public boolean delete(int tenderId) {
        String sql = "DELETE FROM t_tender WHERE tender_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int tenderId, int status) {
        String sql = "UPDATE t_tender SET status = ? WHERE tender_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setInt(2, tenderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 项目编号是否已存在，新增前查重。 */
    public boolean existsNo(String tenderNo) {
        String sql = "SELECT 1 FROM t_tender WHERE tender_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenderNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByStatus(int status) {
        String sql = status < 0 ? "SELECT COUNT(*) FROM t_tender"
                                : "SELECT COUNT(*) FROM t_tender WHERE status = ?";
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

    private Tender toTender(ResultSet rs) throws SQLException {
        Tender t = new Tender();
        t.setTenderId(rs.getInt("tender_id"));
        t.setTenderNo(rs.getString("tender_no"));
        t.setDrugName(rs.getString("drug_name"));
        t.setMaker(rs.getString("maker"));
        t.setPackReq(rs.getString("pack_req"));
        int qty = rs.getInt("total_qty");
        t.setTotalQty(rs.wasNull() ? null : qty);
        t.setDeadline(rs.getDate("deadline"));
        t.setDeposit(rs.getBigDecimal("deposit"));
        t.setPubUserId(rs.getInt("pub_user_id"));
        t.setPubTime(rs.getTimestamp("pub_time"));
        t.setStatus(rs.getInt("status"));
        t.setRemark(rs.getString("remark"));
        t.setPubUnitName(rs.getString("pub_unit"));
        t.setBidCount(rs.getInt("bid_count"));
        return t;
    }
}
