package com.example.springbootregistrationform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@ToString
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String status; // PENDING, ONGOING, SUBMITTED, COMPLETED

    private String description;

    private String assignedTo; // username of employee

    private String deadline; // Optional: you can use LocalDate if needed

    private LocalDate submittedDate;

    @Column(updatable = false)
    private String createdDate;

    @Column(name = "file_name")
    private String fileName;

}
