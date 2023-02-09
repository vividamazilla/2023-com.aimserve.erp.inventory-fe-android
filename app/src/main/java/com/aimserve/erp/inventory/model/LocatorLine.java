package com.aimserve.erp.inventory.model;

public class LocatorLine {
    private Integer locatorid;
    private String locatorvalue;

    public LocatorLine() {
    }

    public LocatorLine(Integer locatorid, String locatorvalue) {
        this.locatorid = locatorid;
        this.locatorvalue = locatorvalue;
    }

    public Integer getLocatorid() {
        return locatorid;
    }

    public void setLocatorid(Integer locatorid) {
        this.locatorid = locatorid;
    }

    public String getLocatorvalue() {
        return locatorvalue;
    }

    public void setLocatorvalue(String locatorvalue) {
        this.locatorvalue = locatorvalue;
    }
}
