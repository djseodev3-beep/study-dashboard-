package com.study.dashboard.domain.stock.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "stocks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String ticker;

    @Column(nullable = false)
    private String name;

    @Column(precision = 15, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 15, scale = 4)
    private BigDecimal previousClose;

    private String sector;

    // 엔티티 내부 상태 변경을 명시적 메서드로 캡슐화
    // → 외부에서 setter를 직접 호출하는 것보다 도메인 의도가 명확해짐
    public void update(String name, BigDecimal currentPrice, BigDecimal previousClose, String sector) {
        this.name = name;
        this.currentPrice = currentPrice;
        this.previousClose = previousClose;
        this.sector = sector;
    }
}
