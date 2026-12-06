
package com.krushisaheli.farmer.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class FarmerProfileResponse {

    private Long id;
    private String farmName;
    private String farmAddress;
    private String village;
    private String district;
    private String state;
    private String pinCode;
    private LocalDateTime createdAt;
}
