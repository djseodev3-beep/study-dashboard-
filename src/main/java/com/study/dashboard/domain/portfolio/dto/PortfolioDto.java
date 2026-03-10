package com.study.dashboard.domain.portfolio.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PortfolioDto {

    // 포트폴리오 전체 응답 (아이템 목록 + 총 평가금액 포함)
    public record Response(
            Long id,
            LocalDateTime createdAt,
            List<ItemResponse> items,
            BigDecimal totalValue
    ) {}

    // 포트폴리오 아이템 응답 (수익률 계산 포함)
    public record ItemResponse(
            Long id,
            Long stockId,
            String ticker,
            String stockName,
            Integer quantity,
            BigDecimal avgPrice,
            BigDecimal currentPrice,
            BigDecimal totalValue,   // quantity * currentPrice
            BigDecimal profitLoss    // totalValue - (quantity * avgPrice)
    ) {}

    // 아이템 생성/수정 요청
    public record ItemRequest(
            @NotNull(message = "Stock ID is required") Long stockId,
            @NotNull @Positive(message = "Quantity must be positive") Integer quantity,
            @NotNull @Positive(message = "Average price must be positive") BigDecimal avgPrice
    ) {}
}
