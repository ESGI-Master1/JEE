package com.formation.products.dto;

public class CategoryProductsCountDto {
    private final Long categoryId;
    private final String categoryName;
    private final Integer productsCount;

    public CategoryProductsCountDto(Long categoryId, String categoryName, Integer productsCount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.productsCount = productsCount;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Integer getProductsCount() {
        return productsCount;
    }
}
