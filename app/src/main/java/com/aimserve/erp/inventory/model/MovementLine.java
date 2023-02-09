package com.aimserve.erp.inventory.model;

import java.util.List;

public class MovementLine {
    private Integer productid;
    private Integer movementlineid;
    private Integer moveinqty;
    private Integer moveoutqty;
    private Integer locatorid;
    private Integer locatortoid;
    private List<MovementLineIndatas> moveindatas;

    public MovementLine() {
    }

    public MovementLine(Integer productid, Integer movementlineid, Integer moveinqty, Integer moveoutqty, Integer locatorid, Integer locatortoid, List<MovementLineIndatas> moveindatas) {
        this.productid = productid;
        this.movementlineid = movementlineid;
        this.moveinqty = moveinqty;
        this.moveoutqty = moveoutqty;
        this.locatorid = locatorid;
        this.locatortoid = locatortoid;
        this.moveindatas = moveindatas;
    }

    public Integer getProductid() {
        return productid;
    }

    public void setProductid(Integer productid) {
        this.productid = productid;
    }

    public Integer getMovementlineid() {
        return movementlineid;
    }

    public void setMovementlineid(Integer movementlineid) {
        this.movementlineid = movementlineid;
    }

    public Integer getMoveinqty() {
        return moveinqty;
    }

    public void setMoveinqty(Integer moveinqty) {
        this.moveinqty = moveinqty;
    }

    public Integer getMoveoutqty() {
        return moveoutqty;
    }

    public void setMoveoutqty(Integer moveoutqty) {
        this.moveoutqty = moveoutqty;
    }

    public Integer getLocatorid() {
        return locatorid;
    }

    public void setLocatorid(Integer locatorid) {
        this.locatorid = locatorid;
    }

    public Integer getLocatortoid() {
        return locatortoid;
    }

    public void setLocatortoid(Integer locatortoid) {
        this.locatortoid = locatortoid;
    }

    public List<MovementLineIndatas> getMoveindatas() {
        return moveindatas;
    }

    public void setMoveindatas(List<MovementLineIndatas> moveindatas) {
        this.moveindatas = moveindatas;
    }
}
