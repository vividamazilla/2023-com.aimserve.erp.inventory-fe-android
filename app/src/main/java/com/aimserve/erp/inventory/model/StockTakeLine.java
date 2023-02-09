package com.aimserve.erp.inventory.model;

public class StockTakeLine {
    private Integer stocktakelineid;
    private Integer locatorid;
    private Integer lineno;
    private Integer scanqty;
    private Integer productid;

    public StockTakeLine() {
    }

    public StockTakeLine(Integer stocktakelineid, Integer locatorid, Integer lineno, Integer scanqty, Integer productid) {
        this.stocktakelineid = stocktakelineid;
        this.locatorid = locatorid;
        this.lineno = lineno;
        this.scanqty = scanqty;
        this.productid = productid;
    }

    public Integer getStocktakelineid() {
        return stocktakelineid;
    }

    public void setStocktakelineid(Integer stocktakelineid) {
        this.stocktakelineid = stocktakelineid;
    }

    public Integer getLocatorid() {
        return locatorid;
    }

    public void setLocatorid(Integer locatorid) {
        this.locatorid = locatorid;
    }

    public Integer getLineno() {
        return lineno;
    }

    public void setLineno(Integer lineno) {
        this.lineno = lineno;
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
}
