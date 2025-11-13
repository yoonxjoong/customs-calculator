package com.yoonxjoon.api.calculator;

import com.yoonxjoon.api.constant.CalculatorType;

public interface TaxCalculatorFactory {
    public TaxCalculator getCalculator(CalculatorType type);
}
