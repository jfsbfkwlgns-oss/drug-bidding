package com.drug.servlet;

import com.drug.dao.LogDao;
import com.drug.dao.MessageDao;
import com.drug.dao.TenderDao;
import com.drug.entity.Message;
import com.drug.entity.Tender;
import com.drug.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 留言板控制器。
 *
 * 动作：
 *   list   留言列表（可按招标项目筛选）
 *   post   发主帖
 *   reply  回复某个主帖
 *   delete 删除（本人或管理员，连同其下回复一起删）
 *   block  屏蔽/恢复（仅管理员）
 *
 * 实现说明：回复不做无限层级，只支持"主帖 + 一层回复"。
 * 理由是招标问答场景不需要盖楼，两层结构在页面上更好读，也避免了递归查询。
 */
public class MessageServlet extends HttpServlet {

    private final MessageDao messageDao = new MessageDao();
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
        String action = Web.param(req, "action", "list");
        User me = Web.me(req);

        switch (action) {
            case "post":
                post(req, resp, me);
                break;
            case "reply":
                reply(req, resp, me);
                break;
            case "delete":
                delete(req, resp, me);
                break;
            case "block":
                block(req, resp, me);
                break;
            default:
                list(req, resp, me);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int tenderId = Web.intParam(req, "tenderId", 0);

        List<Message> mains = messageDao.listMain(tenderId > 0 ? Integer.valueOf(tenderId) : null);

        // 回复用一条 SQL 一次查出，再按 parent_id 分组；不在 JSP 里循环查库，
        // 也不在主帖之间逐条查（那是 1+N 次查询）
        Map<Integer, List<Message>> replies = new HashMap<>();
        for (Message r : messageDao.listReplies(tenderId > 0 ? Integer.valueOf(tenderId) : null)) {
            List<Message> rs = replies.get(r.getParentId());
            if (rs == null) {
                rs = new ArrayList<>();
                replies.put(r.getParentId(), rs);
            }
            rs.add(r);
        }

        if (tenderId > 0) {
            req.setAttribute("tender", tenderDao.findById(tenderId));
        }
        req.setAttribute("mains", mains);
        req.setAttribute("replies", replies);
        req.setAttribute("tenderId", tenderId);
        req.setAttribute("recentTenders", tenderDao.list(null, -1, 0));
        Web.forward(req, resp, "message_list.jsp");
    }

    private void post(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        String title = Web.param(req, "title");
        String content = Web.param(req, "content");
        int tenderId = Web.intParam(req, "tenderId", 0);

        String error = validate(title, content);
        if (error != null) {
            Web.flash(req, error, "err");
            Web.redirect(req, resp, "/message?tenderId=" + tenderId);
            return;
        }

        Message m = new Message();
        m.setUserId(me.getUserId());
        m.setTenderId(tenderId > 0 ? Integer.valueOf(tenderId) : null);
        m.setTitle(title.isEmpty() ? "无标题" : title);
        m.setContent(content);
        m.setParentId(0);

        if (messageDao.insert(m) > 0) {
            logDao.insert(me.getUserId(), "发布留言", title, Web.ip(req));
            Web.flash(req, "留言发布成功");
        } else {
            Web.flash(req, "留言发布失败，请稍后重试", "err");
        }
        Web.redirect(req, resp, "/message?tenderId=" + tenderId);
    }

    private void reply(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int parentId = Web.intParam(req, "parentId", 0);
        String content = Web.param(req, "content");

        Message parent = messageDao.findById(parentId);
        if (parent == null) {
            Web.flash(req, "要回复的留言不存在", "err");
            Web.redirect(req, resp, "/message");
            return;
        }
        // 只允许回复主帖，防止三层以上嵌套导致页面展示混乱
        if (parent.getParentId() != 0) {
            parentId = parent.getParentId();
            parent = messageDao.findById(parentId);
        }
        if (content.isEmpty()) {
            Web.flash(req, "回复内容不能为空", "err");
            Web.redirect(req, resp, "/message?tenderId=" + (parent.getTenderId() == null ? 0 : parent.getTenderId()));
            return;
        }
        if (content.length() > 1000) {
            Web.flash(req, "回复内容不能超过 1000 字", "err");
            Web.redirect(req, resp, "/message?tenderId=" + (parent.getTenderId() == null ? 0 : parent.getTenderId()));
            return;
        }

        Message m = new Message();
        m.setUserId(me.getUserId());
        m.setTenderId(parent.getTenderId());
        m.setTitle("回复：" + (parent.getTitle() == null ? "留言" : parent.getTitle()));
        m.setContent(content);
        m.setParentId(parentId);

        if (messageDao.insert(m) > 0) {
            logDao.insert(me.getUserId(), "回复留言", "回复 #" + parentId, Web.ip(req));
            Web.flash(req, "回复成功");
        } else {
            Web.flash(req, "回复失败，请稍后重试", "err");
        }
        int back = parent.getTenderId() == null ? 0 : parent.getTenderId();
        Web.redirect(req, resp, "/message?tenderId=" + back);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        int msgId = Web.intParam(req, "msgId", 0);
        Message m = messageDao.findById(msgId);
        if (m == null) {
            Web.flash(req, "留言不存在", "err");
            Web.redirect(req, resp, "/message");
            return;
        }
        if (m.getUserId() != me.getUserId() && !Web.isAdmin(me)) {
            req.setAttribute("errorTitle", "操作被拒绝");
            req.setAttribute("errorText", "只能删除自己发布的留言");
            resp.setStatus(403);
            Web.forward(req, resp, "error.jsp");
            return;
        }
        if (messageDao.deleteWithReplies(msgId)) {
            logDao.insert(me.getUserId(), "删除留言", "#" + msgId, Web.ip(req));
            Web.flash(req, "留言已删除");
        } else {
            Web.flash(req, "删除失败", "err");
        }
        int back = m.getTenderId() == null ? 0 : m.getTenderId();
        Web.redirect(req, resp, "/message?tenderId=" + back);
    }

    private void block(HttpServletRequest req, HttpServletResponse resp, User me)
            throws ServletException, IOException {
        if (!Web.isAdmin(me)) {
            req.setAttribute("errorTitle", "操作被拒绝");
            req.setAttribute("errorText", "只有系统管理员才能屏蔽留言");
            resp.setStatus(403);
            Web.forward(req, resp, "error.jsp");
            return;
        }
        int msgId = Web.intParam(req, "msgId", 0);
        int st = Web.intParam(req, "st", 0);
        if (messageDao.updateStatus(msgId, st == 1 ? 1 : 0)) {
            logDao.insert(me.getUserId(), st == 1 ? "恢复留言" : "屏蔽留言", "#" + msgId, Web.ip(req));
            Web.flash(req, st == 1 ? "留言已恢复显示" : "留言已屏蔽");
        } else {
            Web.flash(req, "操作失败", "err");
        }
        Web.redirect(req, resp, "/message");
    }

    private String validate(String title, String content) {
        if (content.isEmpty()) {
            return "留言内容不能为空";
        }
        if (content.length() > 1000) {
            return "留言内容不能超过 1000 字";
        }
        if (title.length() > 100) {
            return "标题不能超过 100 字";
        }
        return null;
    }
}
