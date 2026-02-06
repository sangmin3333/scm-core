package com.example.scmcore.client;

import com.example.scmcore.dto.DeliveryPostedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class CrmClient {
    
    private final RestTemplate restTemplate;
    private final String crmBaseUrl;
    
    public CrmClient(RestTemplate restTemplate, 
                     @Value("${crm.base-url:http://localhost:8080}") String crmBaseUrl) {
        this.restTemplate = restTemplate;
        this.crmBaseUrl = crmBaseUrl;
    }
    
    public void notifyDeliveryPosted(DeliveryPostedEvent event) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<DeliveryPostedEvent> request = new HttpEntity<>(event, headers);
            
            restTemplate.postForObject(
                crmBaseUrl + "/api/shipments/from-scm",
                request,
                Void.class
            );
            
            log.info("Notified CRM: deliveryId={}", event.getDeliveryId());
        } catch (Exception e) {
            log.error("Failed to notify CRM: deliveryId={}", event.getDeliveryId(), e);
        }
    }
}
