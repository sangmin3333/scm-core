package com.example.scmcore.mapper;

import com.example.scmcore.model.GrHeader;
import com.example.scmcore.model.GrLine;
import com.example.scmcore.model.StockBalance;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface GrMapper {

    // GR Header 삽입
    @Insert("INSERT INTO GR_HEADER (GR_ID, POSTED_AT, CREATED_DATE) " +
            "VALUES (SEQ_GR_HEADER.NEXTVAL, #{postedAt}, SYSDATE)")
    @Options(useGeneratedKeys = true, keyProperty = "grId", keyColumn = "GR_ID")
    void insertGrHeader(GrHeader grHeader);

    // GR Line 삽입
    @Insert("INSERT INTO GR_LINE (GR_LINE_ID, GR_ID, ITEM_ID, QTY, CREATED_DATE) " +
            "VALUES (SEQ_GR_LINE.NEXTVAL, #{grId}, #{itemId}, #{qty}, SYSDATE)")
    void insertGrLine(GrLine grLine);

    // GR Header 조회
    @Select("SELECT GR_ID as grId, POSTED_AT as postedAt, CREATED_DATE as createdDate " +
            "FROM GR_HEADER ORDER BY GR_ID DESC")
    List<GrHeader> selectAllGrHeaders();

    // GR Lines by Header 조회
    @Select("SELECT GR_LINE_ID as grLineId, GR_ID as grId, ITEM_ID as itemId, " +
            "QTY as qty, CREATED_DATE as createdDate " +
            "FROM GR_LINE WHERE GR_ID = #{grId}")
    List<GrLine> selectGrLinesByHeaderId(@Param("grId") Long grId);

    // 재고 집계 조회
    @Select("SELECT ITEM_ID as itemId, STOCK_QTY as stockQty " +
            "FROM V_STOCK_BALANCE ORDER BY ITEM_ID")
    List<StockBalance> selectStockBalance();
}
