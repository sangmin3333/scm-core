package com.example.scmcore.service;

import com.example.scmcore.mapper.GrMapper;
import com.example.scmcore.mapper.InventoryMapper;
import com.example.scmcore.model.GrHeader;
import com.example.scmcore.model.GrLine;
import com.example.scmcore.model.Inventory;
import com.example.scmcore.model.StockBalance;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GrService {

    private final GrMapper grMapper;
    private final InventoryMapper inventoryMapper;

    /**
     * GR POST (입고 전기)
     * @param itemId 품목 ID
     * @param qty 입고 수량
     * @return 생성된 GR Header ID
     */
    @Transactional
    public Long postGr(Long itemId, BigDecimal qty) {
        // 1. Header 생성
        GrHeader header = new GrHeader();
        header.setPostedAt(LocalDateTime.now());
        grMapper.insertGrHeader(header);

        Long grId = header.getGrId();
        log.info("GR Header created: grId={}", grId);

        // 2. Line 생성
        GrLine line = new GrLine();
        line.setGrId(grId);
        line.setItemId(itemId);
        line.setQty(qty);
        grMapper.insertGrLine(line);

        log.info("GR posted: grId={}, itemId={}, qty={}", grId, itemId, qty);

        // 3. INVENTORY 테이블 업데이트 (실재고 증가)
        Inventory inventory = inventoryMapper.selectByItemId(itemId);
        if (inventory == null) {
            // INVENTORY 레코드가 없으면 생성
            inventory = new Inventory();
            inventory.setItemId(itemId);
            inventory.setOnHandQty(qty.doubleValue());
            inventory.setReservedQty(0.0);
            // INSERT 로직 필요 (InventoryMapper에 insertInventory 추가 필요)
            log.warn("⚠️ INVENTORY 레코드가 없습니다. 수동으로 생성하세요: itemId={}", itemId);
        } else {
            // 기존 재고에 추가
            inventory.setOnHandQty(inventory.getOnHandQty() + qty.doubleValue());
            inventoryMapper.updateInventory(inventory);
            log.info("✅ INVENTORY 업데이트 완료: itemId={}, 기존={}, 추가={}, 새재고={}",
                    itemId, inventory.getOnHandQty() - qty.doubleValue(), qty, inventory.getOnHandQty());
        }

        return grId;
    }

    /**
     * 전체 GR Header 조회
     */
    public List<GrHeader> getAllGrHeaders() {
        return grMapper.selectAllGrHeaders();
    }

    /**
     * GR Header별 Line 조회
     */
    public List<GrLine> getGrLinesByHeaderId(Long grId) {
        return grMapper.selectGrLinesByHeaderId(grId);
    }

    /**
     * 재고 집계 조회 (입고 - 출고)
     */
    public List<StockBalance> getStockBalance() {
        return grMapper.selectStockBalance();
    }
}