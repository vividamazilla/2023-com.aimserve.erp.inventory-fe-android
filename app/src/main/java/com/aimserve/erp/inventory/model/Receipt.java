package com.aimserve.erp.inventory.model;

import java.util.List;

public class Receipt extends BaseModel {
    private Integer receiptid;
    private Integer linecount;
    private String documentno;
    private String receiptdate;
    private String vendorname;
    private String vendorvalue;
    private boolean iscomplete;
    private List<ReceiptLine> lines;

    public Receipt() {
    }

    public Receipt(Integer receiptid, Integer linecount, String documentno, String receiptdate, String vendorname, String vendorvalue, boolean iscomplete, List<ReceiptLine> lines, Integer status, String msg) {
        this.receiptid = receiptid;
        this.linecount = linecount;
        this.documentno = documentno;
        this.receiptdate = receiptdate;
        this.vendorname = vendorname;
        this.vendorvalue = vendorvalue;
        this.iscomplete = iscomplete;
        this.lines = lines;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public Integer getReceiptid() {
        return receiptid;
    }

    public void setReceiptid(Integer receiptid) {
        this.receiptid = receiptid;
    }

    public Integer getLinecount() {
        return linecount;
    }

    public void setLinecount(Integer linecount) {
        this.linecount = linecount;
    }

    public String getDocumentno() {
        return documentno;
    }

    public void setDocumentno(String documentno) {
        this.documentno = documentno;
    }

    public String getReceiptdate() {
        return receiptdate;
    }

    public void setReceiptdate(String receiptdate) {
        this.receiptdate = receiptdate;
    }

    public String getVendorname() {
        return vendorname;
    }

    public void setVendorname(String vendorname) {
        this.vendorname = vendorname;
    }

    public String getVendorvalue() {
        return vendorvalue;
    }

    public void setVendorvalue(String vendorvalue) {
        this.vendorvalue = vendorvalue;
    }

    public boolean isIscomplete() {
        return iscomplete;
    }

    public void setIscomplete(boolean iscomplete) {
        this.iscomplete = iscomplete;
    }

    public List<ReceiptLine> getLines() {
        return lines;
    }

    public void setLines(List<ReceiptLine> lines) {
        this.lines = lines;
    }
}
