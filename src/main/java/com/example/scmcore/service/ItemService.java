package com.example.scmcore.service;

import com.example.scmcore.mapper.ItemMapper;
import com.example.scmcore.model.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemMapper itemMapper;

    public List<Item> getAllItems() {
        log.debug("Fetching all items");
        return itemMapper.selectAllItems();
    }

    public Item getItemById(Long itemId) {
        log.debug("Fetching item: itemId={}", itemId);
        Item item = itemMapper.selectItemById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("품목을 찾을 수 없습니다: " + itemId);
        }
        return item;
    }
}