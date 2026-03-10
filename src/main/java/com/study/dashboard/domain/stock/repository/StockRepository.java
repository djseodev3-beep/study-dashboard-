package com.study.dashboard.domain.stock.repository;

import com.study.dashboard.domain.stock.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {
}
