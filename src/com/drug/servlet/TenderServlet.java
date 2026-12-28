package com.drug.servlet;

import com.drug.dao.BidDao;
import com.drug.dao.LogDao;
import com.drug.dao.MessageDao;
import com.drug.dao.TenderDao;
import com.drug.entity.Bid;
import com.drug.entity.Message;
import com.drug.entity.Tender;
import com.drug.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * 招标信息控制器。
 *
 * 支持的动作：
 *   list    招标列表（默认）
 *   detail  招标详情
 *   form    新增/修改表单（仅招标单位）
 *   save    保存（仅招标单位）
 *   delete  删除（仅招标单位本人或管理员）
 *   status  改状态：0 招标中 / 1 已截止 / 2 已开标
 */
public class TenderServlet extends HttpServlet {

    private final TenderDao tenderDao = new TenderDao();
    private final BidDao bidDao = new BidDao();
    private final MessageDao messageDao = new MessageDao();
    private final LogDao logDao = new LogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    private void process(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = Web.param(req, "action", "list");
        User me = Web.me(req);

        switch (action) {
            case "detail":
                detail(req, resp, me);
                break;
            case "form":
                form(req, resp, me);
                break;
            case "save":
                save(req, resp, me);
                break;
            case "delete":
                delete(req, resp, me);
                break;
            case "status":
                status(req, resp, me);
                break;
            default:
                list(req, resp, me);
        }
    }

    /** 列表：管理员看全部，招标单位默认只看自己发布的，投标单位看全部招标中的。 */
    private void list(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        String keyword = Web.param(req, "keyword", "");
        int status = Web.intParam(req, "status", -1);
        String scope = Web.param(req, "scope", "mine");

        int pubUserId = 0;
        if (Web.isPublisher(me) && !"all".equals(scope)) {
            pubUserId = me.getUserId();
        }

        List<Tender> tenders = tenderDao.list(keyword, status, pubUserId);

        // 投标单位要标出"哪些已经投过"，避免点进去才发现重复
        if (Web.isBidder(me)) {
            List<Integer> bidded = new ArrayList<>();
            for (Bid b : bidDao.listByUser(me.getUserId())) {
                bidded.add(b.getTenderId());
            }
            req.setAttribute("biddedIds", bidded);
        }

        req.setAttribute("tenders", tenders);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        req.setAttribute("scope", scope);
        Web.forward(req, resp, "tender_list.jsp");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int id = Web.intParam(req, "id", 0);
        Tender t = tenderDao.findById(id);
        if (t == null) {
            req.setAttribute("errorTitle", "招标项目不存在");
            req.setAttribute("errorText", "该项目可能已被发布单位删除");
            Web.forward(req, resp, "error.jsp");
            return;
        }

        boolean owner = Web.isPublisher(me) && t.getPubUserId() == me.getUserId();

        // 投标情况只对发布单位本人和管理员开放，投标单位只能看到自己那一份
        if (owner || Web.isAdmin(me)) {
            req.setAttribute("bids", bidDao.listByTender(id));
        } else if (Web.isBidder(me)) {
            for (Bid b : bidDao.listByUser(me.getUserId())) {
                if (b.getTenderId() == id) {
                    req.setAttribute("myBid", b);
                    break;
                }
            }
        }

        req.setAttribute("tender", t);
        req.setAttribute("isOwner", owner);
        req.setAttribute("messages", messageDao.listMain(id));
        Web.forward(req, resp, "tender_detail.jsp");
    }

    private void form(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        if (!Web.isPublisher(me)) {
            deny(req, resp, "只有招标单位才能发布招标信息");
            return;
        }
        int id = Web.intParam(req, "id", 0);
        if (id > 0) {
            Tender t = tenderDao.findById(id);
            if (t == null || t.getPubUserId() != me.getUserId()) {
                deny(req, resp, "无权修改他人的招标信息");
                return;
            }
            req.setAttribute("tender", t);
        }
        Web.forward(req, resp, "tender_form.jsp");
    }

    private void save(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        if (!Web.isPublisher(me)) {
            deny(req, resp, "只有招标单位才能发布招标信息");
            return;
        }

        int id = Web.intParam(req, "tenderId", 0);
        String tenderNo = Web.param(req, "tenderNo");
        String drugName = Web.param(req, "drugName");
        String maker = Web.param(req, "maker");
        String packReq = Web.param(req, "packReq");
        String totalQtyStr = Web.param(req, "totalQty");
        String deadlineStr = Web.param(req, "deadline");
        String depositStr = Web.param(req, "deposit", "0");
        String remark = Web.param(req, "remark");

        Tender t = new Tender();
        t.setTenderId(id);
        t.setTenderNo(tenderNo);
        t.setDrugName(drugName);
        t.setMaker(maker);
        t.setPackReq(packReq);
        t.setDeadline(deadlineStr.isEmpty() ? null : Date.valueOf(deadlineStr));
        t.setDeposit(new BigDecimal(depositStr.isEmpty() ? "0" : depositStr));
        t.setRemark(remark);
        t.setTotalQty(parseInt(totalQtyStr));
        t.setPubUserId(me.getUserId());

        req.setAttribute("tender", t);

        String error = validate(t);
        if (error == null && id == 0 && tenderDao.existsNo(tenderNo)) {
            error = "招标项目编号「" + tenderNo + "」已存在";
        }
        if (error != null) {
            req.setAttribute("error", error);
            Web.forward(req, resp, "tender_form.jsp");
            return;
        }

        if (id == 0) {
            int newId = tenderDao.insert(t);
            if (newId <= 0) {
                req.setAttribute("error", "保存失败，请检查数据库连接");
                Web.forward(req, resp, "tender_form.jsp");
                return;
            }
            logDao.insert(me.getUserId(), "新增招标", tenderNo + " " + drugName, Web.ip(req));
            Web.flash(req, "招标信息发布成功");
            Web.redirect(req, resp, "/tender?action=detail&id=" + newId);
        } else {
            // 修改时先确认这条确实是自己的，防止改 id 参数越权
            Tender db = tenderDao.findById(id);
            if (db == null || db.getPubUserId() != me.getUserId()) {
                deny(req, resp, "无权修改他人的招标信息");
                return;
            }
            if (tenderDao.update(t)) {
                logDao.insert(me.getUserId(), "修改招标", tenderNo + " " + drugName, Web.ip(req));
                Web.flash(req, "招标信息已更新");
                Web.redirect(req, resp, "/tender?action=detail&id=" + id);
            } else {
                req.setAttribute("error", "更新失败，请稍后重试");
                Web.forward(req, resp, "tender_form.jsp");
            }
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int id = Web.intParam(req, "id", 0);
        Tender t = tenderDao.findById(id);
        if (t == null) {
            deny(req, resp, "招标项目不存在");
            return;
        }
        boolean owner = Web.isPublisher(me) && t.getPubUserId() == me.getUserId();
        if (!owner && !Web.isAdmin(me)) {
            deny(req, resp, "无权删除他人的招标信息");
            return;
        }
        // 已经有投标记录的项目不允许删除：t_bid 上有外键，直接删会抛 SQLException
        if (t.getBidCount() > 0) {
            Web.flash(req, "该项目已有 " + t.getBidCount() + " 份投标，不能删除。可改为「已截止」", "err");
            Web.redirect(req, resp, "/tender?action=detail&id=" + id);
            return;
        }
        if (tenderDao.delete(id)) {
            logDao.insert(me.getUserId(), "删除招标", t.getTenderNo() + " " + t.getDrugName(), Web.ip(req));
            Web.flash(req, "招标项目已删除");
        } else {
            Web.flash(req, "删除失败，请稍后重试", "err");
        }
        Web.redirect(req, resp, "/tender?action=list&scope=all");
    }

    private void status(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int id = Web.intParam(req, "id", 0);
        int st = Web.intParam(req, "st", 0);
        if (st < 0 || st > 2) {
            deny(req, resp, "非法的状态值");
            return;
        }
        Tender t = tenderDao.findById(id);
        if (t == null) {
            deny(req, resp, "招标项目不存在");
            return;
        }
        boolean owner = Web.isPublisher(me) && t.getPubUserId() == me.getUserId();
        if (!owner && !Web.isAdmin(me)) {
            deny(req, resp, "无权修改该项目的状态");
            return;
        }
        if (tenderDao.updateStatus(id, st)) {
            String[] names = {"招标中", "已截止", "已开标"};
            logDao.insert(me.getUserId(), "变更招标状态", t.getTenderNo() + " -> " + names[st], Web.ip(req));
            Web.flash(req, "项目状态已改为「" + names[st] + "」");
        } else {
            Web.flash(req, "状态修改失败", "err");
        }
        Web.redirect(req, resp, "/tender?action=detail&id=" + id);
    }

    private String validate(Tender t) {
        if (t.getTenderNo() == null || t.getTenderNo().isEmpty()) {
            return "招标项目编号不能为空";
        }
        if (!t.getTenderNo().matches("^[A-Za-z0-9\\-]{3,40}$")) {
            return "招标项目编号只能包含字母、数字和短横线，长度 3~40";
        }
        if (t.getDrugName() == null || t.getDrugName().isEmpty()) {
            return "药品名称不能为空";
        }
        if (t.getDeadline() == null) {
            return "招标截止日期不能为空";
        }
        if (t.getTotalQty() == null || t.getTotalQty() <= 0) {
            return "招标总量必须是大于 0 的整数";
        }
        if (t.getDeposit() == null || t.getDeposit().compareTo(BigDecimal.ZERO) < 0) {
            return "投标保证金不能为负数";
        }
        return null;
    }

    private Integer parseInt(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 统一的拒绝提示：不用 500，给用户看得懂的话。 */
    private void deny(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws ServletException, IOException {
        req.setAttribute("errorTitle", "操作被拒绝");
        req.setAttribute("errorText", msg);
        resp.setStatus(403);
        Web.forward(req, resp, "error.jsp");
    }
}
