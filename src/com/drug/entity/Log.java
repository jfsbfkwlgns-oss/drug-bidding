package com.drug.entity;

import java.util.Date;

/**
 * 操作日志实体，对应 t_log 表。
 *
 * 存在的意义：需求规格说明书里"操作可审计"是一条非功能需求，
 * 如果只在文档里写而代码里没有落点，答辩时就是空话。这张表就是落点。
 */
public class Log {

    private int logId;
    private Integer userId;      // 操作人，允许为空（如登录失败时还不知道是谁）
    private String action;       // 操作类型：登录/新增招标/投标/屏蔽留言
    private String target;       // 操作对象描述
    private String ip;           // 来源 IP
    private Date logTime;

    private String unitName;     // 关联查询出来的操作人单位名，仅用于展示

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public Date getLogTime() { return logTime; }
    public void setLogTime(Date logTime) { this.logTime = logTime; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }
}
