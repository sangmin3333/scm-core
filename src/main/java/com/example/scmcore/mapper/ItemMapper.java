package com.example.scmcore.mapper;

import com.example.scmcore.model.Item;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ItemMapper {
    List<Item> selectAllItems();
    Item selectItemById(Long itemId);
}