package com.study.dashboard.domain.portfolio.service;

import com.study.dashboard.common.exception.CustomException;
import com.study.dashboard.domain.portfolio.dto.PortfolioDto;
import com.study.dashboard.domain.portfolio.entity.Portfolio;
import com.study.dashboard.domain.portfolio.entity.PortfolioItem;
import com.study.dashboard.domain.portfolio.repository.PortfolioItemRepository;
import com.study.dashboard.domain.portfolio.repository.PortfolioRepository;
import com.study.dashboard.domain.stock.entity.Stock;
import com.study.dashboard.domain.stock.repository.StockRepository;
import com.study.dashboard.domain.user.entity.User;
import com.study.dashboard.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final PortfolioItemRepository portfolioItemRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;

    // FETCH JOIN으로 N+1 방지, @Transactional로 lazy loading 세션 유지
    @Transactional(readOnly = true)
    public PortfolioDto.Response getPortfolio(String username) {
        User user = findUser(username);
        Portfolio portfolio = portfolioRepository.findByUserWithItems(user)
                .orElseGet(() -> portfolioRepository.save(
                        Portfolio.builder().user(user).build()
                ));
        return toResponse(portfolio);
    }

    @Transactional
    public PortfolioDto.Response addItem(String username, PortfolioDto.ItemRequest request) {
        User user = findUser(username);
        Portfolio portfolio = portfolioRepository.findByUser(user)
                .orElseGet(() -> portfolioRepository.save(
                        Portfolio.builder().user(user).build()
                ));
        Stock stock = findStock(request.stockId());

        PortfolioItem item = PortfolioItem.builder()
                .portfolio(portfolio)
                .stock(stock)
                .quantity(request.quantity())
                .avgPrice(request.avgPrice())
                .build();
        portfolioItemRepository.save(item);

        // 저장 후 FETCH JOIN 쿼리로 최신 상태 조회
        return toResponse(portfolioRepository.findByUserWithItems(user).orElseThrow());
    }

    @Transactional
    public PortfolioDto.Response updateItem(String username, Long itemId, PortfolioDto.ItemRequest request) {
        User user = findUser(username);
        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Portfolio item not found"));

        // 소유권 검증: 아이템이 현재 유저의 포트폴리오에 속하는지 확인
        if (!item.getPortfolio().getUser().getId().equals(user.getId())) {
            throw new CustomException(HttpStatus.FORBIDDEN, "Access denied");
        }

        item.update(request.quantity(), request.avgPrice());
        return toResponse(portfolioRepository.findByUserWithItems(user).orElseThrow());
    }

    @Transactional
    public void deleteItem(String username, Long itemId) {
        User user = findUser(username);
        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Portfolio item not found"));

        if (!item.getPortfolio().getUser().getId().equals(user.getId())) {
            throw new CustomException(HttpStatus.FORBIDDEN, "Access denied");
        }

        portfolioItemRepository.delete(item);
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Stock findStock(Long stockId) {
        return stockRepository.findById(stockId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Stock not found: " + stockId));
    }

    private PortfolioDto.Response toResponse(Portfolio portfolio) {
        List<PortfolioDto.ItemResponse> items = portfolio.getItems().stream()
                .map(item -> {
                    Stock stock = item.getStock();
                    BigDecimal currentPrice = stock.getCurrentPrice() != null ? stock.getCurrentPrice() : BigDecimal.ZERO;
                    BigDecimal totalValue = currentPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                    BigDecimal cost = item.getAvgPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    BigDecimal profitLoss = totalValue.subtract(cost);

                    return new PortfolioDto.ItemResponse(
                            item.getId(),
                            stock.getId(),
                            stock.getTicker(),
                            stock.getName(),
                            item.getQuantity(),
                            item.getAvgPrice(),
                            currentPrice,
                            totalValue,
                            profitLoss
                    );
                })
                .toList();

        BigDecimal totalValue = items.stream()
                .map(PortfolioDto.ItemResponse::totalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PortfolioDto.Response(portfolio.getId(), portfolio.getCreatedAt(), items, totalValue);
    }
}
