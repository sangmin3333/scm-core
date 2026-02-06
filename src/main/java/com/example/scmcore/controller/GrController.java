package com.example.scmcore.controller;

import com.example.scmcore.dto.ApiResponse;
import com.example.scmcore.model.GrHeader;
import com.example.scmcore.model.StockBalance;
import com.example.scmcore.service.GrService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * GR (Goods Receipt) REST API
 * 입고 전기 및 재고 조회
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GrController {

    private final GrService grService;

    /**
     * 입고 전기 API
     * POST /api/gr/post
     */
    @PostMapping("/gr/post")
    public ResponseEntity<GrResponse> postGoodsReceipt(@RequestBody GrRequest request) {
        log.info("GR POST request: itemId={}, qty={}", request.getItemId(), request.getQty());

        Long grId = grService.postGr(request.getItemId(), request.getQty());

        GrResponse response = new GrResponse();
        response.setGrId(grId);
        response.setItemId(request.getItemId());
        response.setQty(request.getQty());
        response.setMessage("입고 전기 완료");

        log.info("GR POST completed: grId={}", grId);
        return ResponseEntity.ok(response);
    }

    /**
     * 재고 조회 API
     * GET /api/stock/balance
     */
    @GetMapping("/stock/balance")
    public ResponseEntity<List<StockBalance>> getStockBalance() {
        log.info("Stock balance query");
        List<StockBalance> balances = grService.getStockBalance();
        log.info("Stock balance result: {} items", balances.size());
        return ResponseEntity.ok(balances);
    }

    /**
     * GR 전체 조회 API (디버깅용)
     * GET /api/gr/headers
     */
    @GetMapping("/gr/headers")
    public ResponseEntity<List<GrHeader>> getAllGrHeaders() {
        List<GrHeader> headers = grService.getAllGrHeaders();
        return ResponseEntity.ok(headers);
    }

    // DTO Classes
    @Data
    public static class GrRequest {
        private Long itemId;
        private BigDecimal qty;
    }

    @Data
    public static class GrResponse {
        private Long grId;
        private Long itemId;
        private BigDecimal qty;
        private String message;
    }
}