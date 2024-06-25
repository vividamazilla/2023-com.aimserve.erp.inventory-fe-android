package com.aimserve.erp.inventory.model;

import java.util.List;

public class User2Token extends BaseModel {
    private Integer userid;
    private String username;
    private List<Token> tokens;

    public static class Token {

        private Integer orgid;

        private String orgName;

        private String requesttoken;

        public Token() {
        }

        public Token(Integer orgid, String orgName, String requesttoken) {
            this.orgid = orgid;
            this.orgName = orgName;
            this.requesttoken = requesttoken;
        }

        public Integer getOrgid() {
            return orgid;
        }

        public void setOrgid(Integer orgid) {
            this.orgid = orgid;
        }

        public String getOrgName() {
            return orgName;
        }

        public void setOrgName(String orgName) {
            this.orgName = orgName;
        }

        public String getRequesttoken() {
            return requesttoken;
        }

        public void setRequesttoken(String requesttoken) {
            this.requesttoken = requesttoken;
        }
    }

    public User2Token() {
    }

    public User2Token(Integer userid, String username, List<Token> tokens, Integer status, String msg) {
        this.userid = userid;
        this.username = username;
        this.tokens = tokens;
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

    public List<Token> getTokens() {
        return tokens;
    }

    public void setTokens(List<Token> tokens) {
        this.tokens = tokens;
    }
}
