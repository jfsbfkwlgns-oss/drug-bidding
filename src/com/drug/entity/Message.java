package com.drug.entity;

import java.util.Date;

/**
 * 留言实体，对应 t_message 表。
 * parentId = 0 表示主帖，大于 0 表示对某条留言的回复。
 */
public class Message {

    private int msgId;
    private int userId;
    private Integer tenderId;
    private String title;
    private String content;
    private int parentId;
    private Date msgTime;
    private int status;

    // 关联查询带出的展示字段
    private String unitName;
    private int role;
    private String tenderNo;
    private String parentUnitName;

    public String getRoleName() {
        if (role == 1) return "投标单位";
        if (role == 2) return "招标单位";
        if (role == 9) return "管理员";
        return "";
    }

    public int getMsgId() { return msgId; }
    public void setMsgId(int msgId) { this.msgId = msgId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getTenderId() { return tenderId; }
    public void setTenderId(Integer tenderId) { this.tenderId = tenderId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getParentId() { return parentId; }
    public void setParentId(int parentId) { this.parentId = parentId; }

    public Date getMsgTime() { return msgTime; }
    public void setMsgTime(Date msgTime) { this.msgTime = msgTime; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    public int getRole() { return role; }
    public void setRole(int role) { this.role = role; }

    public String getTenderNo() { return tenderNo; }
    public void setTenderNo(String tenderNo) { this.tenderNo = tenderNo; }

    public String getParentUnitName() { return parentUnitName; }
    public void setParentUnitName(String parentUnitName) { this.parentUnitName = parentUnitName; }
}
