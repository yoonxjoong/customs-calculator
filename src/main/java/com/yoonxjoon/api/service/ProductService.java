package com.yoonxjoon.api.service;

import com.yoonxjoon.api.domain.dto.ProductResponse;
import com.yoonxjoon.api.domain.entity.ProductEntity;
import com.yoonxjoon.api.domain.model.Product;
import com.yoonxjoon.api.domain.repository.ProductRepository;
import com.yoonxjoon.api.mapper.TaxCalculatorMapper;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    private final TaxCalculatorMapper taxCalculatorMapper;


    public ProductResponse selectProductInfo(String id) {
        Optional<ProductEntity> optionalProductEntity = productRepository.findById(id);

        Product finalProduct = optionalProductEntity
                .map(taxCalculatorMapper::toDomain)
                // 만약 Optional이 비어있다면(ProductEntity를 찾지 못했다면), 예외를 발생시킵니다.
                .orElseThrow(() -> new NoSuchElementException("Product not found with id: " + id));


        return taxCalculatorMapper.toDtoProduct(finalProduct);
    }
}
