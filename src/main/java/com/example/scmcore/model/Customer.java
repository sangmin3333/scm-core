package com.example.scmcore.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {
    private Long customerId;
    private String customerName;
    private Long companyId;
    private String position;
    private String phone;
    private String email;
}