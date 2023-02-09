package com.aimserve.erp.inventory.model;

public class ShipmentLine {
    private Integer lineno;
    private Integer shipmentlineid;
    private Integer solineid;
    private Integer productid;
    private Integer locatorid;
    private String productvalue;
    private String productname;
    private Integer expectedqty;
    private Integer scanqty;

    public ShipmentLine() {
    }

    public ShipmentLine(Integer lineno, Integer shipmentlineid, Integer solineid, Integer productid, Integer locatorid, String productvalue, String productname, Integer expectedqty, Integer scanqty) {
        this.lineno = lineno;
        this.shipmentlineid = shipmentlineid;
        this.solineid = solineid;
        this.productid = productid;
        this.locatorid = locatorid;
        this.productvalue = productvalue;
        this.productname = productname;
        this.expectedqty = expectedqty;
        this.scanqty = scanqty;
    }

    public Integer getLineno() {
        return lineno;
    }

    public void setLineno(Integer lineno) {
        this.lineno = lineno;
    }

    public Integer getShipmentlineid() {
        return shipmentlineid;
    }

    public void setShipmentlineid(Integer shipmentlineid) {
        this.shipmentlineid = shipmentlineid;
    }

    public Integer getSolineid() {
        return solineid;
    }

    public void setSolineid(Integer solineid) {
        this.solineid = solineid;
    }

    public Integer getProductid() {
        return productid;
    }

    public void setProductid(Integer productid) {
        this.productid = productid;
    }

    public Integer getLocatorid() {
        return locatorid;
    }

    public void setLocatorid(Integer locatorid) {
        this.locatorid = locatorid;
    }

    public String getProductvalue() {
        return productvalue;
    }

    public void setProductvalue(String productvalue) {
        this.productvalue = productvalue;
    }

    public String getProductname() {
        return productname;
    }

    public void setProductname(String productname) {
        this.productname = productname;
    }

    public Integer getExpectedqty() {
        return expectedqty;
    }

    public void setExpectedqty(Integer expectedqty) {
        this.expectedqty = expectedqty;
    }

    public Integer getScanqty() {
        return scanqty;
    }

    public void setScanqty(Integer scanqty) {
        this.scanqty = scanqty;
    }
}
