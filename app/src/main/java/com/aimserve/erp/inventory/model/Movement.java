package com.aimserve.erp.inventory.model;

import java.util.List;

public class Movement extends BaseModel {
    private Integer movementid;
    private Integer linecount;
    private String documentno;
    private String movementdate;
    private boolean iscomplete;
    private List<MovementLine> lines;

    public Movement() {
    }

    public Movement(Integer status, String msg, Integer movementid, Integer linecount, String documentno, String movementdate, boolean iscomplete, List<MovementLine> lines) {
        this.movementid = movementid;
        this.linecount = linecount;
        this.documentno = documentno;
        this.movementdate = movementdate;
        this.iscomplete = iscomplete;
        this.lines = lines;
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

    public List<MovementLine> getLines() {
        return lines;
    }

    public void setLines(List<MovementLine> lines) {
        this.lines = lines;
    }
}
