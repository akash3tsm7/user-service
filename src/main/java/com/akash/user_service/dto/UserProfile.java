package com.akash.user_service.dto;

import java.math.BigDecimal;

public record UserProfile(
        Long userId,
        Integer age,
        BigDecimal monthlyIncome
){}
