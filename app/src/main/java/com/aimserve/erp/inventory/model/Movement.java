package com.aimserve.erp.inventory.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class Movement extends BaseModel {
    private Integer movementid;
    private Integer linecount;
    private String documentno;
    private String movementdate;
    private boolean iscomplete;
    @JsonProperty("OutLines")
    private List<MovementLine> outLines;
    @JsonProperty("InLines")
    private List<MovementLine> inLines;

    public Movement() {
    }

    public Movement(Integer status, String msg, Integer movementid, Integer linecount, String documentno, String movementdate, boolean iscomplete, List<MovementLine> OutLines, List<MovementLine> InLines) {
        this.movementid = movementid;
        this.linecount = linecount;
        this.documentno = documentno;
        this.movementdate = movementdate;
        this.iscomplete = iscomplete;
        this.outLines = OutLines;
        this.inLines = InLines;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public Integer getMovementid() {
        return movementid;
    }

    public void setMovementid(Integer movementid) {
        this.movementid = movementid;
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

    public String getMovementdate() {
        return movementdate;
    }

    public void setMovementdate(String movementdate) {
        this.movementdate = movementdate;
    }

    public boolean isIscomplete() {
        return iscomplete;
    }

    public void setIscomplete(boolean iscomplete) {
        this.iscomplete = iscomplete;
    }

    public List<MovementLine> getOutLines() {
        return outLines;
    }

    public void setOutLines(List<MovementLine> outLines) {
        this.outLines = outLines;
    }

    public List<MovementLine> getInLines() {
        return inLines;
    }

    public void setInLines(List<MovementLine> inLines) {
        this.inLines = inLines;
    }
}
