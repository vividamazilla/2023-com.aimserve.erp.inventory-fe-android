package com.aimserve.erp.inventory.model;

public class UserToken extends BaseModel {
    private Integer userid;
    private String username;
    private String requesttoken;

    public UserToken() {
    }

    public UserToken(Integer userid, String username, String requesttoken, Integer status, String msg) {
        this.userid = userid;
        this.username = username;
        this.requesttoken = requesttoken;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public Integer getUserid() {
        return userid;
    }

    public void setUserid(Integer userid) {
        this.userid = userid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRequesttoken() {
        return requesttoken;
    }

    public void setRequesttoken(String requesttoken) {
        this.requesttoken = requesttoken;
    }

}
