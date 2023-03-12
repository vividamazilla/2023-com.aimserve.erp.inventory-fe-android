package com.aimserve.erp.inventory.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class MovementLine {
    private Integer productid;
    private String productvalue = "";
    private Integer movementlineid;
    private Integer moveinqty;
    private Integer moveoutqty;
    @JsonProperty("MovementQty")
    private Integer movementqty;
    private Integer locatorid;
    private String locatorvalue = "";
    private Integer locatortoid;
    private String locatortovalue = "";
    private List<MovementLineIndatas> moveindatas;

    public MovementLine() {
    }

    public MovementLine(Integer productid, String productvalue) {
        this.productid = productid;
        this.productvalue = productvalue;
    }

    public MovementLine(Integer productid, String productvalue, Integer movementlineid, Integer moveinqty, Integer moveoutqty, Integer movementqty, Integer locatorid, String locatorvalue, Integer locatortoid, String locatortovalue, List<MovementLineIndatas> moveindatas) {
        this.productid = productid;
        this.productvalue = productvalue;
        this.movementlineid = movementlineid;
        this.moveinqty = moveinqty;
        this.moveoutqty = moveoutqty;
        this.movementqty = movementqty;
        this.locatorid = locatorid;
        this.locatorvalue = locatorvalue;
        this.locatortoid = locatortoid;
        this.locatortovalue = locatortovalue;
        this.moveindatas = moveindatas;
    }

    public Integer getProductid() {
        return productid;
    }

    public void setProductid(Integer productid) {
        this.productid = productid;
    }

    public String getProductvalue() {
        return productvalue;
    }

    public void setProductvalue(String productvalue) {
        this.productvalue = productvalue;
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

    public Integer getMovementqty() {
        return movementqty;
    }

    public void setMovementqty(Integer movementqty) {
        this.movementqty = movementqty;
    }

    public Integer getLocatorid() {
        return locatorid;
    }

    public void setLocatorid(Integer locatorid) {
        this.locatorid = locatorid;
    }

    public String getLocatorvalue() {
        return locatorvalue;
    }

    public void setLocatorvalue(String locatorvalue) {
        this.locatorvalue = locatorvalue;
    }

    public Integer getLocatortoid() {
        return locatortoid;
    }

    public void setLocatortoid(Integer locatortoid) {
        this.locatortoid = locatortoid;
    }

    public String getLocatortovalue() {
        return locatortovalue;
    }

    public void setLocatortovalue(String locatortovalue) {
        this.locatortovalue = locatortovalue;
    }

    public List<MovementLineIndatas> getMoveindatas() {
        return moveindatas;
    }

    public void setMoveindatas(List<MovementLineIndatas> moveindatas) {
        this.moveindatas = moveindatas;
    }
}
