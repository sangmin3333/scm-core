package com.example.scmcore.service;

import com.example.scmcore.dto.ItemStockDto;
import com.example.scmcore.mapper.InventoryMapper;
import com.example.scmcore.model.Inventory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;

    /**
     * 전체 품목 + 재고 정보 조회
     */
    public List<ItemStockDto> getItemsWithStock() {
        return inventoryMapper.selectItemsWithStock();
    }

    /**
     * 특정 품목의 재고 조회
     */
    public Inventory getInventoryByItemId(Long itemId) {
        return inventoryMapper.selectByItemId(itemId);
    }

    /**
     * 재고 예약 (출고 생성 시)
     */
    @Transactional
    public void reserveStock(Long itemId, Double qty) {
        Inventory inventory = inventoryMapper.selectByItemId(itemId);
        if (inventory == null) {
            throw new RuntimeException("재고 정보가 없습니다. Item ID: " + itemId);
        }

        Double availableQty = inventory.getAvailableQty();
        if (availableQty < qty) {
            throw new RuntimeException("재고가 부족합니다. 가용재고: " + availableQty + ", 요청수량: " + qty);
        }

        inventoryMapper.increaseReservedQty(itemId, qty);
        log.info("재고 예약 완료 - ItemId: {}, Qty: {}", itemId, qty);
    }

    /**
     * 재고 출고 확정 (출고 포스팅 시)
     */
    @Transactional
    public void confirmDelivery(Long itemId, Double qty) {
        inventoryMapper.decreaseOnHandQty(itemId, qty);
        log.info("재고 출고 확정 - ItemId: {}, Qty: {}", itemId, qty);
    }
}