package com.example.scmcore.controller;

import com.example.scmcore.dto.ApiResponse;
import com.example.scmcore.model.Item;
import com.example.scmcore.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "품목 관리", description = "Item Master API")
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "품목 목록 조회", description = "전체 품목 마스터 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<Item>>> getAllItems() {
        List<Item> items = itemService.getAllItems();
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @Operation(summary = "품목 상세 조회", description = "품목 ID로 단건 조회")
    @GetMapping("/{itemId}")
    public ResponseEntity<ApiResponse<Item>> getItem(@PathVariable Long itemId) {
        Item item = itemService.getItemById(itemId);
        return ResponseEntity.ok(ApiResponse.success(item));
    }
}