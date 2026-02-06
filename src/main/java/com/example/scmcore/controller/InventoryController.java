package com.example.scmcore.controller;

import com.example.scmcore.dto.ApiResponse;
import com.example.scmcore.dto.ItemStockDto;
import com.example.scmcore.model.Inventory;
import com.example.scmcore.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 재고 조회 API
 * CRM에서 판매오더 등록 시 사용
 */
@Slf4j
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080")
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * 전체 품목 + 재고 정보 조회
     * GET /api/inventory/items-with-stock
     */
    @GetMapping("/items-with-stock")
    public ResponseEntity<ApiResponse<List<ItemStockDto>>> getItemsWithStock() {
        log.info("=== 품목+재고 정보 조회 API 호출 ===");

        try {
            List<ItemStockDto> items = inventoryService.getItemsWithStock();
            log.info("조회된 품목 수: {}", items.size());

            return ResponseEntity.ok(ApiResponse.<List<ItemStockDto>>builder()
                    .success(true)
                    .message("품목+재고 정보 조회 성공")
                    .data(items)
                    .build());
        } catch (Exception e) {
            log.error("품목+재고 정보 조회 실패", e);
            return ResponseEntity.badRequest().body(ApiResponse.<List<ItemStockDto>>builder()
                    .success(false)
                    .message("조회 실패: " + e.getMessage())
                    .build());
        }
    }

    /**
     * 특정 품목의 재고 정보 조회
     * GET /api/inventory/{itemId}
     */
    @GetMapping("/{itemId}")
    public ResponseEntity<ApiResponse<Inventory>> getInventoryByItemId(@PathVariable Long itemId) {
        log.info("=== 품목 재고 조회 API 호출 - ItemId: {} ===", itemId);

        try {
            Inventory inventory = inventoryService.getInventoryByItemId(itemId);
            if (inventory == null) {
                return ResponseEntity.badRequest().body(ApiResponse.<Inventory>builder()
                        .success(false)
                        .message("재고 정보가 없습니다.")
                        .build());
            }

            return ResponseEntity.ok(ApiResponse.<Inventory>builder()
                    .success(true)
                    .message("재고 정보 조회 성공")
                    .data(inventory)
                    .build());
        } catch (Exception e) {
            log.error("재고 정보 조회 실패", e);
            return ResponseEntity.badRequest().body(ApiResponse.<Inventory>builder()
                    .success(false)
                    .message("조회 실패: " + e.getMessage())
                    .build());
        }
    }

    /**
     * 재고 예약 (판매오더 등록 시)
     * POST /api/inventory/reserve
     */
    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<Void>> reserveInventory(
            @RequestParam Long itemId,
            @RequestParam Double qty) {
        log.info("=== 재고 예약 API 호출 - ItemId: {}, Qty: {} ===", itemId, qty);

        try {
            inventoryService.reserveStock(itemId, qty);
            log.info("✅ 재고 예약 완료: itemId={}, qty={}", itemId, qty);

            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .success(true)
                    .message("재고 예약 성공")
                    .build());
        } catch (Exception e) {
            log.error("재고 예약 실패", e);
            return ResponseEntity.badRequest().body(ApiResponse.<Void>builder()
                    .success(false)
                    .message("예약 실패: " + e.getMessage())
                    .build());
        }
    }
}