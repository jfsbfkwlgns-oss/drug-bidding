package com.drug.servlet;

import com.drug.dao.BidDao;
import com.drug.dao.LogDao;
import com.drug.dao.TenderDao;
import com.drug.entity.Bid;
import com.drug.entity.Tender;
import com.drug.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

/**
 * 投标控制器。
 *
 * 动作：
 *   add     投标表单（GET）/ 提交投标（POST）—— 仅投标单位
 *   mine    我的投标记录 —— 仅投标单位
 *   review  某项目的投标一览与评标 —— 仅发布该项目的招标单位，管理员可看
 *   award   定标：1=中标 2=未中标
 *
 * 业务规则（写进需求规格说明书的"业务规则"一节，代码里必须真做）：
 *   BR-01 只有"招标中"且未过截止日期的项目可以投标；
 *   BR-02 同一单位对同一项目只能投一次（数据库唯一索引兜底）；
 *   BR-03 投标总金额必须大于 0；
 *   BR-04 一个项目只能有一个中标单位，定标时自动把其他投标置为未中标。
 */
public class BidServlet extends HttpServlet {

    private final BidDao bidDao = new BidDao();
    private final TenderDao tenderDao = new TenderDao();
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
        String action = Web.param(req, "action", "mine");
        User me = Web.me(req);

        switch (action) {
            case "add":
                add(req, resp, me);
                break;
            case "review":
                review(req, resp, me);
                break;
            case "award":
                award(req, resp, me);
                break;
            default:
                mine(req, resp, me);
        }
    }

    private void add(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        if (!Web.isBidder(me)) {
            deny(req, resp, "只有投标单位才能参与投标");
            return;
        }

        int tenderId = Web.intParam(req, "tenderId", 0);
        Tender t = tenderDao.findById(tenderId);
        if (t == null) {
            deny(req, resp, "招标项目不存在");
            return;
        }

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            submit(req, resp, me, t);
            return;
        }

        // 前置校验：把"不能投"的原因在进表单之前就说清楚
        String block = checkBiddable(t, me);
        if (block != null) {
            Web.flash(req, block, "err");
            Web.redirect(req, resp, "/tender?action=detail&id=" + tenderId);
            return;
        }

        req.setAttribute("tender", t);
        req.setAttribute("legalPerson", me.getLegalPerson());
        req.setAttribute("phone", me.getPhone());
        Web.forward(req, resp, "bid_add.jsp");
    }

    private void submit(HttpServletRequest req, HttpServletResponse resp, User me, Tender t)
            throws ServletException, IOException {
        String legalPerson = Web.param(req, "legalPerson");
        String phone = Web.param(req, "phone");
        String batchNo = Web.param(req, "batchNo");
        String produceStr = Web.param(req, "produceDate");
        String validStr = Web.param(req, "validDate");
        String amountStr = Web.param(req, "totalAmount");
        String payStr = Web.param(req, "depositPayDate");
        String remark = Web.param(req, "remark");

        Bid b = new Bid();
        b.setTenderId(t.getTenderId());
        b.setBidUserId(me.getUserId());
        b.setBidDate(new Date(System.currentTimeMillis()));
        b.setLegalPerson(legalPerson);
        b.setPhone(phone);
        b.setBatchNo(batchNo);
        b.setProduceDate(produceStr.isEmpty() ? null : Date.valueOf(produceStr));
        b.setValidDate(validStr.isEmpty() ? null : Date.valueOf(validStr));
        b.setTotalAmount(parseAmount(amountStr));
        b.setDepositPayDate(payStr.isEmpty() ? null : Date.valueOf(payStr));
        b.setRemark(remark);

        req.setAttribute("tender", t);
        req.setAttribute("bid", b);

        String block = checkBiddable(t, me);
        if (block == null && bidDao.exists(t.getTenderId(), me.getUserId())) {
            block = "您已经投过这个项目，不能重复投标";
        }
        if (block == null) {
            block = validate(b, t);
        }
        if (block != null) {
            req.setAttribute("error", block);
            Web.forward(req, resp, "bid_add.jsp");
            return;
        }

        int id = bidDao.insert(b);
        if (id <= 0) {
            req.setAttribute("error", "投标提交失败。若提示重复，请到「我的投标」查看已有记录");
            Web.forward(req, resp, "bid_add.jsp");
            return;
        }

        logDao.insert(me.getUserId(), "投标", t.getTenderNo() + " 金额 " + b.getTotalAmount(), Web.ip(req));
        Web.flash(req, "投标提交成功，等待招标单位评标");
        Web.redirect(req, resp, "/bid?action=mine");
    }

    private void mine(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        if (!Web.isBidder(me)) {
            // 招标单位点了"我的投标"时，引导到它真正该看的评标页
            Web.redirect(req, resp, "/tender?action=list");
            return;
        }
        req.setAttribute("bids", bidDao.listByUser(me.getUserId()));
        Web.forward(req, resp, "bid_mine.jsp");
    }

    private void review(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int tenderId = Web.intParam(req, "tenderId", 0);
        Tender t = tenderDao.findById(tenderId);
        if (t == null) {
            deny(req, resp, "招标项目不存在");
            return;
        }
        boolean owner = Web.isPublisher(me) && t.getPubUserId() == me.getUserId();
        if (!owner && !Web.isAdmin(me)) {
            deny(req, resp, "只有发布该项目的招标单位才能查看投标情况");
            return;
        }
        req.setAttribute("tender", t);
        req.setAttribute("bids", bidDao.listByTender(tenderId));
        req.setAttribute("isOwner", owner);
        Web.forward(req, resp, "bid_review.jsp");
    }

    private void award(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int bidId = Web.intParam(req, "bidId", 0);
        int st = Web.intParam(req, "st", 1);
        if (st != 1 && st != 2) {
            deny(req, resp, "非法的评标结果");
            return;
        }

        Bid b = bidDao.findById(bidId);
        if (b == null) {
            deny(req, resp, "投标记录不存在");
            return;
        }
        Tender t = tenderDao.findById(b.getTenderId());
        boolean owner = t != null && Web.isPublisher(me) && t.getPubUserId() == me.getUserId();
        if (!owner && !Web.isAdmin(me)) {
            deny(req, resp, "无权对该投标作出评标");
            return;
        }

        // BR-04：确定中标时，同项目其他投标自动置为未中标
        if (st == 1) {
            List<Bid> all = bidDao.listByTender(b.getTenderId());
            for (Bid other : all) {
                if (other.getBidId() != bidId && other.getStatus() != 2) {
                    bidDao.updateStatus(other.getBidId(), 2);
                }
            }
        }

        if (bidDao.updateStatus(bidId, st)) {
            // 定标后项目进入"已开标"（status=2），否则列表仍显示"招标中"，
            // 其他单位还能继续投标，与"已定标"的事实矛盾
            if (st == 1) {
                tenderDao.updateStatus(t.getTenderId(), 2);
            }
            String[] names = {"待审", "中标", "未中标"};
            logDao.insert(me.getUserId(), "评标", t.getTenderNo() + " -> " + b.getUnitName() + " " + names[st],
                    Web.ip(req));
            Web.flash(req, "评标结果已保存：" + b.getUnitName() + " " + names[st]);
        } else {
            Web.flash(req, "评标失败，请稍后重试", "err");
        }
        Web.redirect(req, resp, "/bid?action=review&tenderId=" + b.getTenderId());
    }

    /** 返回 null 表示可以投标，否则返回不能投的原因。 */
    private String checkBiddable(Tender t, User me) {
        if (t.getStatus() != 0) {
            return "该项目已" + (t.getStatus() == 1 ? "截止" : "开标") + "，不能再投标";
        }
        Date today = new Date(System.currentTimeMillis());
        if (t.getDeadline() != null && t.getDeadline().before(today)) {
            return "该项目已于 " + t.getDeadline() + " 截止，不能再投标";
        }
        if (bidDao.exists(t.getTenderId(), me.getUserId())) {
            return "您已经投过这个项目，不能重复投标";
        }
        return null;
    }

    private String validate(Bid b, Tender t) {
        if (b.getLegalPerson() == null || b.getLegalPerson().isEmpty()) {
            return "法人姓名不能为空";
        }
        if (b.getPhone() == null || !b.getPhone().matches("^[0-9\\-]{7,20}$")) {
            return "联系电话格式不正确";
        }
        if (b.getBatchNo() == null || b.getBatchNo().isEmpty()) {
            return "产品批号不能为空";
        }
        if (b.getTotalAmount() == null || b.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "投标总金额必须大于 0";
        }
        if (b.getProduceDate() != null && b.getValidDate() != null
                && !b.getValidDate().after(b.getProduceDate())) {
            return "有效期必须晚于生产日期";
        }
        if (b.getProduceDate() != null && b.getProduceDate().after(new Date(System.currentTimeMillis()))) {
            return "生产日期不能晚于今天";
        }
        if (t.getDeposit() != null && t.getDeposit().compareTo(BigDecimal.ZERO) > 0
                && b.getDepositPayDate() == null) {
            return "该项目要求缴纳投标保证金，请填写缴款日期";
        }
        return null;
    }

    private BigDecimal parseAmount(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void deny(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws ServletException, IOException {
        req.setAttribute("errorTitle", "操作被拒绝");
        req.setAttribute("errorText", msg);
        resp.setStatus(403);
        Web.forward(req, resp, "error.jsp");
    }
}
