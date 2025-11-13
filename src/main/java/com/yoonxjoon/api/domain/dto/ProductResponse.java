package com.yoonxjoon.api.domain.dto;


import com.yoonxjoon.api.domain.model.Ratio;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProductResponse{
    private String name;

    private List<Ratio> ratios;
}
