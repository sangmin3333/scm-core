package com.example.scmcore.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GrHeader {
    private Long grId;
    private LocalDateTime postedAt;
    private LocalDateTime createdDate;
}
