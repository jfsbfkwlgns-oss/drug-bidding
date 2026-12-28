package com.drug.entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 投标信息实体，对应 t_bid 表。
 * 字段与任务书"主要数据库表单（2）"一一对应。
 */
public class Bid {

    private int bidId;
    private int tenderId;
    private int bidUserId;
    private Date bidDate;
    private String legalPerson;
    private String phone;
    private String batchNo;
    private Date produceDate;
    private Date validDate;
    private BigDecimal totalAmount;
    private Date depositPayDate;
    private int status;
    private String remark;

    // 关联查询带出的展示字段
    private String tenderNo;
    private String drugName;
    private String unitName;

    /** 0=待审 1=中标 2=未中标 */
    public String getStatusName() {
        if (status == 0) return "待审核";
        if (status == 1) return "已中标";
        if (status == 2) return "未中标";
        return "未知";
    }

    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public int getBidUserId() { return bidUserId; }
    public void setBidUserId(int bidUserId) { this.bidUserId = bidUserId; }

    public Date getBidDate() { return bidDate; }
    public void setBidDate(Date bidDate) { this.bidDate = bidDate; }

    public String getLegalPerson() { return legalPerson; }
    public void setLegalPerson(String legalPerson) { this.legalPerson = legalPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public Date getProduceDate() { return produceDate; }
    public void setProduceDate(Date produceDate) { this.produceDate = produceDate; }

    public Date getValidDate() { return validDate; }
    public void setValidDate(Date validDate) { this.validDate = validDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public Date getDepositPayDate() { return depositPayDate; }
    public void setDepositPayDate(Date depositPayDate) { this.depositPayDate = depositPayDate; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getTenderNo() { return tenderNo; }
    public void setTenderNo(String tenderNo) { this.tenderNo = tenderNo; }

    public String getDrugName() { return drugName; }
    public void setDrugName(String drugName) { this.drugName = drugName; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }
}
