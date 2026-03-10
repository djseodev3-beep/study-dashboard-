package com.study.dashboard.domain.portfolio.repository;

import com.study.dashboard.domain.portfolio.entity.PortfolioItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioItemRepository extends JpaRepository<PortfolioItem, Long> {
}
