package com.snackmall.entity;

public class IntegralMallProduct {
    private Long id;
    private String name;
    private Integer requiredIntegral;
    private String imageUrl;
    private Integer stock;
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getRequiredIntegral() {
        return requiredIntegral;
    }

    public void setRequiredIntegral(Integer requiredIntegral) {
        this.requiredIntegral = requiredIntegral;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
