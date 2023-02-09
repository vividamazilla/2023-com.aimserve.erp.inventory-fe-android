package com.aimserve.erp.inventory.model;

public class MovementLineIndatas {
    private Integer lineno;
    private Integer moveinqty;
    private Integer locatortoid;
    private Integer movementlineid;

    public MovementLineIndatas() {
    }

    public MovementLineIndatas(Integer lineno, Integer moveinqty, Integer locatortoid, Integer movementlineid) {
        this.lineno = lineno;
        this.moveinqty = moveinqty;
        this.locatortoid = locatortoid;
        this.movementlineid = movementlineid;
    }

    public Integer getLineno() {
        return lineno;
    }

    public void setLineno(Integer lineno) {
        this.lineno = lineno;
    }

    public Integer getMoveinqty() {
        return moveinqty;
    }

    public void setMoveinqty(Integer moveinqty) {
        this.moveinqty = moveinqty;
    }

    public Integer getLocatortoid() {
        return locatortoid;
    }

    public void setLocatortoid(Integer locatortoid) {
        this.locatortoid = locatortoid;
    }

    public Integer getMovementlineid() {
        return movementlineid;
    }

    public void setMovementlineid(Integer movementlineid) {
        this.movementlineid = movementlineid;
    }
}
