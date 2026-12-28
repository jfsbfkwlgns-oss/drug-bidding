package com.drug.servlet;

import com.drug.dao.BidDao;
import com.drug.dao.LogDao;
import com.drug.dao.MessageDao;
import com.drug.dao.TenderDao;
import com.drug.dao.UserDao;
import com.drug.entity.Bid;
import com.drug.entity.Tender;
import com.drug.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 首页工作台。
 *
 * 三种角色看到的三块数字不同：
 * 投标单位关心"现在有几个标可以投、我投了几个、中没中"；
 * 招标单位关心"我发了几个标、收到几份投标、待评几份"；
 * 管理员关心"全站单位数、项目数、待审投标、留言数"。
 *
 * 统计一律现查数据库，不做缓存：课设数据量小，缓存反而引入一致性风险。
 */
public class IndexServlet extends HttpServlet {

    private final TenderDao tenderDao = new TenderDao();
    private final BidDao bidDao = new BidDao();
    private final MessageDao messageDao = new MessageDao();
    private final UserDao userDao = new UserDao();
    private final LogDao logDao = new LogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User me = Web.me(req);

        if (Web.isAdmin(me)) {
            req.setAttribute("statUnits", userDao.countByRole(0));
            req.setAttribute("statBidders", userDao.countByRole(1));
            req.setAttribute("statPublishers", userDao.countByRole(2));
            req.setAttribute("statTenders", tenderDao.list(null, -1, 0).size());
            req.setAttribute("statTenderOpen", tenderDao.countByStatus(0));
            req.setAttribute("statBids", bidDao.listAll(-1).size());
            req.setAttribute("statBidsPending", bidDao.countByStatus(0));
            req.setAttribute("statMessages", messageDao.count());
            req.setAttribute("recentLogs", logDao.recent(8));
            req.setAttribute("roleView", "admin");

        } else if (Web.isPublisher(me)) {
            List<Tender> mine = tenderDao.list(null, -1, me.getUserId());
            int pending = 0;
            int totalBids = 0;
            for (Tender t : mine) {
                totalBids += t.getBidCount();
                List<Bid> bids = bidDao.listByTender(t.getTenderId());
                for (Bid b : bids) {
                    if (b.getStatus() == 0) {
                        pending++;
                    }
                }
            }
            req.setAttribute("statMyTenders", mine.size());
            req.setAttribute("statMyOpen", countOpen(mine));
            req.setAttribute("statBidsReceived", totalBids);
            req.setAttribute("statBidsPending", pending);
            req.setAttribute("myTenders", mine.size() > 5 ? mine.subList(0, 5) : mine);
            req.setAttribute("roleView", "publisher");

        } else {
            List<Bid> myBids = bidDao.listByUser(me.getUserId());
            int win = 0;
            for (Bid b : myBids) {
                if (b.getStatus() == 1) {
                    win++;
                }
            }
            List<Tender> open = tenderDao.list(null, 0, 0);
            req.setAttribute("statOpenTenders", open.size());
            req.setAttribute("statMyBids", myBids.size());
            req.setAttribute("statMyWin", win);
            req.setAttribute("statMyPending", myBids.size() - win);
            req.setAttribute("openTenders", open.size() > 5 ? open.subList(0, 5) : open);
            req.setAttribute("roleView", "bidder");
        }

        Web.forward(req, resp, "index.jsp");
    }

    private int countOpen(List<Tender> list) {
        int n = 0;
        for (Tender t : list) {
            if (t.getStatus() == 0) {
                n++;
            }
        }
        return n;
    }
}
