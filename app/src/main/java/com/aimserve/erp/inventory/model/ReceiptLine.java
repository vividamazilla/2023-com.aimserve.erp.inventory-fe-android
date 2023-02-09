package com.aimserve.erp.inventory.model;

public class ReceiptLine {
    private Integer expectedqty;
    private String productvalue;
    private String productname;
    private Integer locatorid;
    private Integer productid;
    private Integer lineno;
    private Integer polineid;
    private Integer receiptlineid;
    private Integer scanqty;

    public ReceiptLine() {
    }

    public ReceiptLine(Integer expectedqty, String productvalue, String productname, Integer locatorid, Integer productid, Integer lineno, Integer polineid, Integer receiptlineid, Integer scanqty) {
        this.expectedqty = expectedqty;
        this.productvalue = productvalue;
        this.productname = productname;
        this.locatorid = locatorid;
        this.productid = productid;
        this.lineno = lineno;
        this.polineid = polineid;
        this.receiptlineid = receiptlineid;
        this.scanqty = scanqty;
    }

    public Integer getExpectedqty() {
        return expectedqty;
    }

    public void setExpectedqty(Integer expectedqty) {
        this.expectedqty = expectedqty;
    }

    public String getProductvalue() {
        return productvalue;
    }

    public void setProductvalue(String productvalue) {
        this.productvalue = productvalue;
    }

    public Integer getScanqty() {
        return scanqty;
    }

    public void setScanqty(Integer scanqty) {
        this.scanqty = scanqty;
    }

    public Integer getProductid() {
        return productid;
    }

    public void setProductid(Integer productid) {
        this.productid = productid;
    }

    public Integer getLineno() {
        return lineno;
    }

    public void setLineno(Integer lineno) {
        this.lineno = lineno;
    }

    public Integer getReceiptlineid() {
        return receiptlineid;
    }

    public void setReceiptlineid(Integer receiptlineid) {
        this.receiptlineid = receiptlineid;
    }

    public Integer getPolineid() {
        return polineid;
    }

    public void setPolineid(Integer polineid) {
        this.polineid = polineid;
    }

    public Integer getLocatorid() {
        return locatorid;
    }

    public void setLocatorid(Integer locatorid) {
        this.locatorid = locatorid;
    }

    public String getProductname() {
        return productname;
    }

    public void setProductname(String productname) {
        this.productname = productname;
    }
}
