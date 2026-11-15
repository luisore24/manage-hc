package com.insnb.digitalization_service.digitalization.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class DigitalizationJobRequestDTO {

    @NotNull(message = "Pages to process is required")
    @Min(value = 1, message = "Pages to process must be greater than zero")
    private Integer pagesToProcess;

    @NotNull(message = "Pages by batch is required")
    @Min(value = 1, message = "Pages by batch must be greater than zero")
    private Integer pagesByBatch;

    @NotNull(message = "Confidence range is required")
    @DecimalMin(value = "0.0", message = "Confidence cannot be less than zero")
    @DecimalMax(value = "1.0", message = "Confidence cannot exceed one")
    private BigDecimal rangeConfidence;

    private Short priority;
}
