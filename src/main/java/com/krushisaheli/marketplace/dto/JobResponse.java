
package com.krushisaheli.marketplace.dto;

import com.krushisaheli.marketplace.enums.JobCategory;
import com.krushisaheli.marketplace.enums.JobStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private Long farmerId;
    private String farmerName;
    private String title;
    private String description;
    private JobCategory category;
    private BigDecimal wagePerDay;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer requiredWorkers;
    private Integer vacanciesFilled;
    private String village;
    private String district;
    private String state;
    private String pinCode;
    private JobStatus status;
    private LocalDateTime createdAt;
}
