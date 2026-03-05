package com.example.springbootregistrationform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@Entity
@Table(name = "`leave`") // ✅ Backticks fix the reserved keyword issue
public class Leave {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String reason;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate appliedDate;

    // getters & setters
}
