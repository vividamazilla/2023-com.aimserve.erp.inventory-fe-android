package com.aimserve.erp.inventory.model;

import java.util.List;

public class Locator extends BaseModel {
    private List<LocatorLine> locators;

    public Locator() {
    }

    public Locator(List<LocatorLine> locators, Integer status, String msg) {
        this.locators = locators;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public List<LocatorLine> getLocators() {
        return locators;
    }

    public void setLocators(List<LocatorLine> locators) {
        this.locators = locators;
    }
}
