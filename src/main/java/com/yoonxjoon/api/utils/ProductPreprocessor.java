package com.yoonxjoon.api.utils;

import com.yoonxjoon.api.constant.CurUnitCd;
import com.yoonxjoon.api.domain.model.Price;
import com.yoonxjoon.api.domain.model.Product;
import com.yoonxjoon.api.domain.model.Ratio;
import com.yoonxjoon.api.domain.model.TransFee;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProductPreprocessor {

    public List<Ratio> addTaxRatio(Product originalProduct) {
        List<Ratio> newRatio = new ArrayList<>();

        for (Ratio ratio : originalProduct.getRatios()) {
            newRatio.add(Ratio.builder().ratioTypeCd(ratio.getRatioTypeCd())
                    .value(ratio.getValue().divide(new BigDecimal("100"),
                            2,
                            RoundingMode.HALF_UP)).build());
        }
        return newRatio;
    }

    public List<Price> addExchangedPrices(List<Price> prices) {
        // 기존 prices 리스트를 복사하여 새로운 리스트를 만듭니다.
        List<Price> newPrices = new ArrayList<>(prices);

        // 리스트가 비어있지 않은지 확인하고, 첫 번째 Price 객체를 가져옵니다.
        if (newPrices.isEmpty()) {
            return List.copyOf(newPrices);
        }

        Price sourcePrice = newPrices.get(0);
        // 첫 번째 Price 객체가 null인지 확인합니다.
        if (sourcePrice == null) {
            return List.copyOf(newPrices);
        }

        // 환율 상수를 정의합니다.
        final BigDecimal KRW_EXCHANGE_RATE = BigDecimal.valueOf(1400);

        // 1. USD 가격 추가 (KRW 환율과는 별개)
        if (!sourcePrice.getCurUnitCd().equals(CurUnitCd.USD)) {
            Price usdPrice = Price.builder()
                    .amount(sourcePrice.getAmount().multiply(BigDecimal.ONE))
                    .curUnitCd(CurUnitCd.USD)
                    .build();
            newPrices.add(usdPrice);
        }

        // 2. KRW (원화) 가격 추가: 환율 1400 적용
        Price krwPrice = Price.builder()
                // 원본 금액에 환율 1400을 곱하여 KRW 금액을 계산합니다.
                .amount(sourcePrice.getAmount().multiply(KRW_EXCHANGE_RATE))
                .curUnitCd(CurUnitCd.KRW)
                .build();
        newPrices.add(krwPrice);

        // 불변(Immutable) 리스트로 변환하여 반환합니다.
        return List.copyOf(newPrices);
    }

    public List<TransFee> addTransFee(List<TransFee> transFees) {
        List<TransFee> newTransFees = new ArrayList<>(transFees);

        TransFee sourceTransFee = newTransFees.get(0);
        if (sourceTransFee == null) {
            return newTransFees;
        }

        if (!sourceTransFee.getCurUnitCd().equals(CurUnitCd.USD)) {
            TransFee usdTransFee = TransFee.builder()
                    .amount(sourceTransFee.getAmount().multiply(BigDecimal.ONE))
                    .curUnitCd(CurUnitCd.USD)
                    .build();

            newTransFees.add(usdTransFee);
        }

        TransFee targetTransFee = TransFee.builder()
                .amount(sourceTransFee.getAmount().multiply(BigDecimal.ONE))
                .curUnitCd(CurUnitCd.KRW)
                .build();

        newTransFees.add(targetTransFee);

        return List.copyOf(newTransFees);
    }

}
