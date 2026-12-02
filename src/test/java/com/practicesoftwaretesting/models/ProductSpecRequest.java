package com.practicesoftwaretesting.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductSpecRequest {
    @JsonProperty("spec_name")
    private String specName;
    @JsonProperty("spec_value")
    private String specValue;
    @JsonProperty("spec_unit")
    private String specUnit;

    public ProductSpecRequest() {
    }

    public ProductSpecRequest(String specName, String specValue, String specUnit) {
        this.specName = specName;
        this.specValue = specValue;
        this.specUnit = specUnit;
    }

    public String getSpecName() {
        return specName;
    }

    public void setSpecName(String specName) {
        this.specName = specName;
    }

    public String getSpecValue() {
        return specValue;
    }

    public void setSpecValue(String specValue) {
        this.specValue = specValue;
    }

    public String getSpecUnit() {
        return specUnit;
    }

    public void setSpecUnit(String specUnit) {
        this.specUnit = specUnit;
    }
}
