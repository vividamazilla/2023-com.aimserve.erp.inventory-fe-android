package com.aimserve.erp.inventory.model;

import java.util.List;

public class Shipment extends BaseModel {
    private Integer shipmentid;
    private String customervalue;
    private String customername;
    private String shipmentdate;
    private String documentno;
    private Integer linecount;
    private boolean iscomplete;
    private List<ShipmentLine> lines;

    public Shipment() {
    }

    public Shipment(Integer shipmentid, String customervalue, String customername, String shipmentdate, String documentno, Integer linecount, boolean iscomplete, List<ShipmentLine> lines, Integer status, String msg) {
        this.shipmentid = shipmentid;
        this.customervalue = customervalue;
        this.customername = customername;
        this.shipmentdate = shipmentdate;
        this.documentno = documentno;
        this.linecount = linecount;
        this.iscomplete = iscomplete;
        this.lines = lines;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public Integer getShipmentid() {
        return shipmentid;
    }

    public void setShipmentid(Integer shipmentid) {
        this.shipmentid = shipmentid;
    }

    public String getCustomervalue() {
        return customervalue;
    }

    public void setCustomervalue(String customervalue) {
        this.customervalue = customervalue;
    }

    public String getCustomername() {
        return customername;
    }

    public void setCustomername(String customername) {
        this.customername = customername;
    }

    public String getShipmentdate() {
        return shipmentdate;
    }

    public void setShipmentdate(String shipmentdate) {
        this.shipmentdate = shipmentdate;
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

    public boolean isIscomplete() {
        return iscomplete;
    }

    public void setIscomplete(boolean iscomplete) {
        this.iscomplete = iscomplete;
    }

    public List<ShipmentLine> getLines() {
        return lines;
    }

    public void setLines(List<ShipmentLine> lines) {
        this.lines = lines;
    }
}
