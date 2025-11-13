package com.yoonxjoon.api.calculator;

import com.yoonxjoon.api.domain.model.Product;

public interface TaxCalculator {
    Product calculate(Product product);
}
