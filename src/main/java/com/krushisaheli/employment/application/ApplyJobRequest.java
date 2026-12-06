
package com.krushisaheli.employment.application;

import jakarta.validation.constraints.Size;

public record ApplyJobRequest(

        @Size(max = 1000, message = "Cover message cannot exceed 1000 characters")
        String coverMessage

) {
}
