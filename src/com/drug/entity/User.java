package com.drug.entity;

import java.util.Date;

/**
 * 用户实体，对应 t_user 表。
 * 三类角色共用：1=投标单位 2=招标单位 9=系统管理员。
 */
public class User {

    private int userId;
    private String username;
    private String password;   // 库中存的是 SHA-256 哈希值，不是明文
    private String salt;
    private int role;
    private String unitName;
    private String legalPerson;
    private String phone;
    private String email;
    private String address;
    private int status;
    private Date regTime;

    /** 角色中文名，供 JSP 页面直接显示，免去在页面里写 if 判断。 */
    public String getRoleName() {
        if (role == 1) return "药品投标单位";
        if (role == 2) return "药品招标单位";
        if (role == 9) return "系统管理员";
        return "未知角色";
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public int getRole() { return role; }
    public void setRole(int role) { this.role = role; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    public String getLegalPerson() { return legalPerson; }
    public void setLegalPerson(String legalPerson) { this.legalPerson = legalPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public Date getRegTime() { return regTime; }
    public void setRegTime(Date regTime) { this.regTime = regTime; }
}
