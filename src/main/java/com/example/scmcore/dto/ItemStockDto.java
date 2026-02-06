package com.example.scmcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 품목 + 재고 정보 DTO
 * CRM에서 판매오더 등록 시 사용
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemStockDto {
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private Double onHandQty;      // 실재고
    private Double reservedQty;    // 예약 수량
    private Double availableQty;   // 가용 재고 (실재고 - 예약)
}