package com.akash.user_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Payload to create or update a user")
public class UserRequestDTO {

    @Schema(description = "Full name", example = "Akash")
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;

    @Schema(description = "Unique email address", example = "akash@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    @Schema(description = "Phone number (optional)", example = "9999999999")
    @Size(max = 20, message = "Phone cannot exceed 20 characters")
    private String phone;

    @Schema(description = "Age in years, 18 to 120", example = "22")
    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 120, message = "Age cannot exceed 120")
    private Integer age;

    @Schema(description = "Monthly income, greater than zero", example = "50000")
    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Monthly income must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Monthly income must have at most 10 integer digits and 2 decimal places")
    private BigDecimal monthlyIncome;
}
