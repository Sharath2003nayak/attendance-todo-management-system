package com.example.springbootregistrationform.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "userregister")
public class User {

    @Id
    private String username;

    private String name;
    private String email;
    private String phone;
    private String password;

    @Transient
    private String cpassword;

    private String gender;

    private String role; // ADMIN or EMPLOYEE
}
