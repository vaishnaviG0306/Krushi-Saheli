
package com.krushisaheli.worker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class WorkerProfileResponse {

    private Long id;
    private String address;
    private String village;
    private String district;
    private String state;
    private String pinCode;
    private String experience;
    private boolean available;
    private LocalDateTime createdAt;
}
