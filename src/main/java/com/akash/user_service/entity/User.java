package com.akash.user_service.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false, length = 100)
    private String name;

    @Setter
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Setter
    @Column(length = 20)
    private String phone;

    @Setter
    @Column(nullable = false)
    private Integer age;

    @Setter
    @Column(name = "monthly_income", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyIncome;

    public User(String name, String email, String phone, Integer age, BigDecimal monthlyIncome) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.monthlyIncome = monthlyIncome;
    }
}
