package com.study.dashboard.domain.stock.controller;

import com.study.dashboard.common.response.ApiResponse;
import com.study.dashboard.domain.stock.dto.StockDto;
import com.study.dashboard.domain.stock.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StockDto>>> getAllStocks() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllStocks()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StockDto>> createStock(@Valid @RequestBody StockDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Stock created", stockService.createStock(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StockDto>> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Stock updated", stockService.updateStock(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStock(@PathVariable Long id) {
        stockService.deleteStock(id);
        return ResponseEntity.ok(ApiResponse.success("Stock deleted", null));
    }
}
