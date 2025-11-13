package com.yoonxjoon.api.domain.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class TaxCalculationResponse {

    private String productId;

    private String categoryId;

    private String sumTax;

    private String customs;

    private String vat;

    private String spclSales;

    private String baseSales;

    private String edu;

    private String rural;

    private String liquor;
}
