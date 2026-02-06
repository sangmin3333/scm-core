package com.example.scmcore.mapper;

import com.example.scmcore.dto.ItemStockDto;
import com.example.scmcore.model.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InventoryMapper {

    /**
     * 품목 + 재고 정보 전체 조회
     */
    List<ItemStockDto> selectItemsWithStock();

    /**
     * 특정 품목의 재고 정보 조회
     */
    Inventory selectByItemId(@Param("itemId") Long itemId);

    /**
     * 재고 수량 업데이트
     */
    int updateInventory(Inventory inventory);

    /**
     * 예약 수량 증가 (출고 시)
     */
    int increaseReservedQty(@Param("itemId") Long itemId, @Param("qty") Double qty);

    /**
     * 예약 수량 감소 및 실재고 감소 (출고 확정 시)
     */
    int decreaseOnHandQty(@Param("itemId") Long itemId, @Param("qty") Double qty);
}