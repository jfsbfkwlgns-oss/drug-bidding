package com.drug.entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 药品招标信息实体，对应 t_tender 表。
 * 字段与任务书"主要数据库表单（1）"一一对应。
 */
public class Tender {

    private int tenderId;
    private String tenderNo;
    private String drugName;
    private String maker;
    private String packReq;
    private Integer totalQty;
    private Date deadline;
    private BigDecimal deposit;
    private int pubUserId;
    private Date pubTime;
    private int status;
    private String remark;

    // 以下两个字段不是表字段，由关联查询带出，供页面展示
    private String pubUnitName;
    private int bidCount;

    /** 状态中文名，页面直接调用。 */
    public String getStatusName() {
        if (status == 0) return "招标中";
        if (status == 1) return "已截止";
        if (status == 2) return "已开标";
        return "未知";
    }

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public String getTenderNo() { return tenderNo; }
    public void setTenderNo(String tenderNo) { this.tenderNo = tenderNo; }

    public String getDrugName() { return drugName; }
    public void setDrugName(String drugName) { this.drugName = drugName; }

    public String getMaker() { return maker; }
    public void setMaker(String maker) { this.maker = maker; }

    public String getPackReq() { return packReq; }
    public void setPackReq(String packReq) { this.packReq = packReq; }

    public Integer getTotalQty() { return totalQty; }
    public void setTotalQty(Integer totalQty) { this.totalQty = totalQty; }

    public Date getDeadline() { return deadline; }
    public void setDeadline(Date deadline) { this.deadline = deadline; }

    public BigDecimal getDeposit() { return deposit; }
    public void setDeposit(BigDecimal deposit) { this.deposit = deposit; }

    public int getPubUserId() { return pubUserId; }
    public void setPubUserId(int pubUserId) { this.pubUserId = pubUserId; }

    public Date getPubTime() { return pubTime; }
    public void setPubTime(Date pubTime) { this.pubTime = pubTime; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getPubUnitName() { return pubUnitName; }
    public void setPubUnitName(String pubUnitName) { this.pubUnitName = pubUnitName; }

    public int getBidCount() { return bidCount; }
    public void setBidCount(int bidCount) { this.bidCount = bidCount; }
}
