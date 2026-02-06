package com.example.scmcore.mapper;

import com.example.scmcore.model.DeliveryHeader;
import com.example.scmcore.model.DeliveryLine;
import org.apache.ibatis.annotations.*;

@Mapper
public interface DeliveryMapper {

    // Delivery Header 삽입
    @Insert("INSERT INTO DELIVERY_HEADER (DLV_HEADER_ID, COMPANY_ID, DLV_DATE, STATUS, POSTED_AT, CREATED_DATE) " +
            "VALUES (#{dlvHeaderId}, #{companyId}, #{dlvDate}, #{status}, #{postedAt}, SYSDATE)")
    void insertDeliveryHeader(DeliveryHeader header);

    // Delivery Line 삽입
    @Insert("INSERT INTO DELIVERY_LINE (DLV_LINE_ID, DLV_HEADER_ID, LINE_NO, ITEM_ID, DLV_QTY, ORDER_REF_ID, CREATED_AT) " +
            "VALUES (SEQ_DELIVERY_LINE.NEXTVAL, #{dlvHeaderId}, #{lineNo}, #{itemId}, #{dlvQty}, #{orderRefId}, SYSDATE)")
    void insertDeliveryLine(DeliveryLine line);
}