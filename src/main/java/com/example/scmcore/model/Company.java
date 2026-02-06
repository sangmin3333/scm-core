package com.example.scmcore.model;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Company {
    private Long companyId;
    private String companyName;
    private String companyType;  // SUPPLIER / CUSTOMER
    private String businessNumber;
    private String industry;
    private String phone;
    private String email;
    private String address;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}