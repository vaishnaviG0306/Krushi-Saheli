
package com.krushisaheli.marketplace.dto;

import com.krushisaheli.marketplace.enums.JobCategory;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class JobSearchRequest {

    // Job filters
    private JobCategory category;

    private String village;

    private String district;

    private String state;

    private String pinCode;

    private BigDecimal minWage;

    private BigDecimal maxWage;

    // Pagination
    private Integer page = 0;

    private Integer size = 10;

    // Sorting
    private String sortBy = "createdAt";

    private String sortDirection = "desc";
}
