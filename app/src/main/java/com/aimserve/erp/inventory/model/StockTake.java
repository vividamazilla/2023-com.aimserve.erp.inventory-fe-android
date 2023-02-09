package com.aimserve.erp.inventory.model;

import java.util.List;

public class StockTake extends BaseModel {
    private Integer stocktakeid;
    private String documentno;
    private Integer linecount;
    private Integer warehouseid;
    private String warehousevalue;
    private String warehousename;
    private String stocktakedate;
    private boolean iscomplete;
    private List<StockTakeLine> lines;

    public StockTake() {
    }

    public StockTake(Integer stocktakeid, String documentno, Integer linecount, Integer warehouseid, String warehousevalue, String warehousename, String stocktakedate, boolean iscomplete, List<StockTakeLine> lines, Integer status, String msg) {
        this.stocktakeid = stocktakeid;
        this.documentno = documentno;
        this.linecount = linecount;
        this.warehouseid = warehouseid;
        this.warehousevalue = warehousevalue;
        this.warehousename = warehousename;
        this.stocktakedate = stocktakedate;
        this.iscomplete = iscomplete;
        this.lines = lines;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public Integer getStocktakeid() {
        return stocktakeid;
    }

    public void setStocktakeid(Integer stocktakeid) {
        this.stocktakeid = stocktakeid;
    }

    public String getDocumentno() {
        return documentno;
    }

    public void setDocumentno(String documentno) {
        this.documentno = documentno;
    }

    public Integer getLinecount() {
        return linecount;
    }

    public void setLinecount(Integer linecount) {
        this.linecount = linecount;
    }

    public Integer getWarehouseid() {
        return warehouseid;
    }

    public void setWarehouseid(Integer warehouseid) {
        this.warehouseid = warehouseid;
    }

    public String getWarehousevalue() {
        return warehousevalue;
    }

    public void setWarehousevalue(String warehousevalue) {
        this.warehousevalue = warehousevalue;
    }

    public String getWarehousename() {
        return warehousename;
    }

    public void setWarehousename(String warehousename) {
        this.warehousename = warehousename;
    }

    public String getStocktakedate() {
        return stocktakedate;
    }

    public void setStocktakedate(String stocktakedate) {
        this.stocktakedate = stocktakedate;
    }

    public boolean isIscomplete() {
        return iscomplete;
    }

    public void setIscomplete(boolean iscomplete) {
        this.iscomplete = iscomplete;
    }

    public List<StockTakeLine> getLines() {
        return lines;
    }

    public void setLines(List<StockTakeLine> lines) {
        this.lines = lines;
    }
}
