package com.study.dashboard.domain.portfolio.controller;

import com.study.dashboard.common.response.ApiResponse;
import com.study.dashboard.domain.portfolio.dto.PortfolioDto;
import com.study.dashboard.domain.portfolio.service.PortfolioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping
    public ResponseEntity<ApiResponse<PortfolioDto.Response>> getPortfolio(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(portfolioService.getPortfolio(authentication.getName())));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<PortfolioDto.Response>> addItem(
            Authentication authentication,
            @Valid @RequestBody PortfolioDto.ItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success(portfolioService.addItem(authentication.getName(), request)));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ApiResponse<PortfolioDto.Response>> updateItem(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody PortfolioDto.ItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success(portfolioService.updateItem(authentication.getName(), id, request)));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            Authentication authentication,
            @PathVariable Long id) {
        portfolioService.deleteItem(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Item removed", null));
    }
}
