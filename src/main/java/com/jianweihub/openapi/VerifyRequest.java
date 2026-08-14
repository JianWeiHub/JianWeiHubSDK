package com.jianweihub.openapi;

import java.util.LinkedHashMap;
import java.util.Map;

public class VerifyRequest {
    private String productType;
    private Map<String, Object> params = new LinkedHashMap<>();

    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }
    public Map<String, Object> getParams() { return params; }
    public void setParams(Map<String, Object> params) { this.params = params; }
    public void putParam(String key, Object value) { this.params.put(key, value); }
}
