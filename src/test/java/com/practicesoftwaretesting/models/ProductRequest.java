package com.practicesoftwaretesting.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductRequest {
    private String name;
    private String description;
    private Double price;
    @JsonProperty("category_id")
    private String categoryId;
    @JsonProperty("brand_id")
    private String brandId;
    @JsonProperty("product_image_id")
    private String productImageId;
    @JsonProperty("is_location_offer")
    private Boolean isLocationOffer;
    @JsonProperty("is_rental")
    private Boolean isRental;
    @JsonProperty("co2_rating")
    private String co2Rating;

    public ProductRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public String getProductImageId() {
        return productImageId;
    }

    public void setProductImageId(String productImageId) {
        this.productImageId = productImageId;
    }

    public Boolean getIsLocationOffer() {
        return isLocationOffer;
    }

    public void setIsLocationOffer(Boolean locationOffer) {
        isLocationOffer = locationOffer;
    }

    public Boolean getIsRental() {
        return isRental;
    }

    public void setIsRental(Boolean rental) {
        isRental = rental;
    }

    public String getCo2Rating() {
        return co2Rating;
    }

    public void setCo2Rating(String co2Rating) {
        this.co2Rating = co2Rating;
    }
}
