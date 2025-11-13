package com.yoonxjoon.api.controller;

import com.yoonxjoon.api.domain.dto.ProductResponse;
import com.yoonxjoon.api.domain.dto.TaxCalculationRequest;
import com.yoonxjoon.api.domain.dto.TaxCalculationResponse;
import com.yoonxjoon.api.service.ProductService;
import com.yoonxjoon.api.service.TaxCalculatorService;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Slf4j
public class TaxCalculatorController {

    private final TaxCalculatorService taxCalculatorService;

    private final ProductService productSevice;

    @PostMapping("/calculator")
    public TaxCalculationResponse calculator(@RequestBody TaxCalculationRequest request) {

        return taxCalculatorService.calculate(request);
    }

    @GetMapping("/comodity/{id}")
    public ProductResponse selectProductInfo(@PathVariable @NotBlank String id) {

        return productSevice.selectProductInfo(id);
    }
}
