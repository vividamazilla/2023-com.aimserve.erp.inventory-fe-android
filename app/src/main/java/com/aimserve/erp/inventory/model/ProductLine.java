package com.aimserve.erp.inventory.model;

public class ProductLine {
    private Integer productid;
    private String productvalue;
    private String productname_cn;
    private String productname_en;

    public ProductLine() {
    }

    public ProductLine(Integer productid, String productvalue, String productname_cn, String productname_en) {
        this.productid = productid;
        this.productvalue = productvalue;
        this.productname_cn = productname_cn;
        this.productname_en = productname_en;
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

    public String getProductname_cn() {
        return productname_cn;
    }

    public void setProductname_cn(String productname_cn) {
        this.productname_cn = productname_cn;
    }

    public String getProductname_en() {
        return productname_en;
    }

    public void setProductname_en(String productname_en) {
        this.productname_en = productname_en;
    }
}
