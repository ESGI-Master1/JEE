package com.formation.products.dto;

public class CategoryStatsDto {
    private final String categoryName;
    private final Long productCount;
    private final Double averagePrice;

    public CategoryStatsDto(String categoryName, Long productCount, Double averagePrice) {
        this.categoryName = categoryName;
        this.productCount = productCount;
        this.averagePrice = averagePrice;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Long getProductCount() {
        return productCount;
    }

    public Double getAveragePrice() {
        return averagePrice;
    }
}
