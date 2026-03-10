package com.study.dashboard.domain.stock.service;

import com.study.dashboard.common.exception.CustomException;
import com.study.dashboard.domain.stock.dto.StockDto;
import com.study.dashboard.domain.stock.entity.Stock;
import com.study.dashboard.domain.stock.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    public List<StockDto> getAllStocks() {
        return stockRepository.findAll().stream()
                .map(StockDto::from)
                .toList();
    }

    public StockDto createStock(StockDto dto) {
        Stock stock = Stock.builder()
                .ticker(dto.ticker())
                .name(dto.name())
                .currentPrice(dto.currentPrice())
                .previousClose(dto.previousClose())
                .sector(dto.sector())
                .build();
        return StockDto.from(stockRepository.save(stock));
    }

    @Transactional
    public StockDto updateStock(Long id, StockDto dto) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Stock not found: " + id));
        stock.update(dto.name(), dto.currentPrice(), dto.previousClose(), dto.sector());
        return StockDto.from(stock);  // @Transactional로 인해 변경감지(dirty checking)로 자동 저장
    }

    public void deleteStock(Long id) {
        if (!stockRepository.existsById(id)) {
            throw new CustomException(HttpStatus.NOT_FOUND, "Stock not found: " + id);
        }
        stockRepository.deleteById(id);
    }
}
