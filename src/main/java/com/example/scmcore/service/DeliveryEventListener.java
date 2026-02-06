package com.example.scmcore.service;

import com.example.scmcore.client.CrmClient;
import com.example.scmcore.dto.DeliveryPostedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryEventListener {
    
    private final CrmClient crmClient;
    
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDeliveryPosted(DeliveryPostedEvent event) {
        crmClient.notifyDeliveryPosted(event);
    }
}
