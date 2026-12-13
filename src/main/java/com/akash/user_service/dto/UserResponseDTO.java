package com.akash.user_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
@Schema(description = "A stored user")
public class UserResponseDTO {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "Akash")
    private String name;

    @Schema(example = "akash@example.com")
    private String email;

    @Schema(example = "9999999999")
    private String phone;

    @Schema(example = "22")
    private Integer age;

    @Schema(example = "50000.00")
    private BigDecimal monthlyIncome;
}
