package com.study.dashboard.domain.portfolio.repository;

import com.study.dashboard.domain.portfolio.entity.Portfolio;
import com.study.dashboard.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    // FETCH JOIN으로 items와 stock을 한 번에 로딩 → N+1 쿼리 방지
    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.items i LEFT JOIN FETCH i.stock WHERE p.user = :user")
    Optional<Portfolio> findByUserWithItems(@Param("user") User user);

    Optional<Portfolio> findByUser(User user);
}
