package com.akash.user_service.user.api;

import java.math.BigDecimal;

public record UserProfile(
        Long userId,
        Integer age,
        BigDecimal monthlyIncome
){}
