package com.study.dashboard.domain.stock.dto;

import com.study.dashboard.domain.stock.entity.Stock;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// 단일 record를 요청/응답 DTO로 겸용
// → 생성/수정 시 id는 무시되고 경로변수로 처리
public record StockDto(
        Long id,
        @NotBlank(message = "Ticker is required") String ticker,
        @NotBlank(message = "Name is required") String name,
        @NotNull @Positive BigDecimal currentPrice,
        @NotNull @Positive BigDecimal previousClose,
        String sector
) {
    public static StockDto from(Stock stock) {
        return new StockDto(
                stock.getId(),
                stock.getTicker(),
                stock.getName(),
                stock.getCurrentPrice(),
                stock.getPreviousClose(),
                stock.getSector()
        );
    }
}
