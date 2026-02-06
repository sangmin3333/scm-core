package com.example.scmcore.service;

import com.example.scmcore.dto.DeliveryPostedEvent;
import com.example.scmcore.mapper.DeliveryMapper;
import com.example.scmcore.mapper.InventoryMapper;
import com.example.scmcore.model.DeliveryHeader;
import com.example.scmcore.model.DeliveryLine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final ApplicationEventPublisher eventPublisher;
    private final DeliveryMapper deliveryMapper;
    private final InventoryMapper inventoryMapper;

    @Transactional
    public void postDelivery(Long dlvHeaderId, DeliveryHeader header, List<DeliveryLine> lines) {
        if (!"DRAFT".equals(header.getStatus())) {
            throw new IllegalStateException("Only DRAFT can be posted");
        }

        // 1. Header 상태 변경 및 저장
        header.setStatus("POSTED");
        header.setPostedAt(LocalDateTime.now());
        header.setDlvHeaderId(dlvHeaderId);
        deliveryMapper.insertDeliveryHeader(header);

        log.info("Delivery Header saved: dlvHeaderId={}", dlvHeaderId);

        // 2. Lines 저장 (재고 차감 효과)
        int lineNo = 1;
        for (DeliveryLine line : lines) {
            line.setDlvHeaderId(dlvHeaderId);
            line.setLineNo(lineNo++);
            deliveryMapper.insertDeliveryLine(line);

            log.info("Delivery Line saved: itemId={}, qty={}", line.getItemId(), line.getDlvQty());
        }

        // 3. INVENTORY 테이블 업데이트 (실재고, 예약 감소)
        for (DeliveryLine line : lines) {
            inventoryMapper.decreaseOnHandQty(line.getItemId(), line.getDlvQty());
            log.info("✅ INVENTORY 업데이트 완료 (출고): itemId={}, qty={}", line.getItemId(), line.getDlvQty());
        }

        // 4. 트랜잭션 커밋 후 CRM 연동
        for (DeliveryLine line : lines) {
            DeliveryPostedEvent event = DeliveryPostedEvent.builder()
                    .deliveryId(dlvHeaderId)
                    .orderRefId(line.getOrderRefId())
                    .companyId(header.getCompanyId())
                    .itemId(line.getItemId())
                    .qty(line.getDlvQty())
                    .postedAt(header.getPostedAt())
                    .build();

            eventPublisher.publishEvent(event);
        }

        log.info("Delivery posted and saved to DB: dlvHeaderId={}", dlvHeaderId);
    }
}