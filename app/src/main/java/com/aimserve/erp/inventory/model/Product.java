package com.aimserve.erp.inventory.model;

import java.util.List;

public class Product extends BaseModel {
    private List<ProductLine> products;

    public Product() {
    }

    public Product(List<ProductLine> products, Integer status, String msg) {
        this.products = products;
        super.setStatus(status);
        super.setMsg(msg);
    }

    public List<ProductLine> getProducts() {
        return products;
    }

    public void setProducts(List<ProductLine> products) {
        this.products = products;
    }
}

