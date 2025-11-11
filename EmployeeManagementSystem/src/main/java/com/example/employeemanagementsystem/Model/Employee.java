package com.example.employeemanagementsystem.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Employee {

    @NotEmpty(message = "Id can't be empty")
    @Size(min = 3, message = "Id should be longer than 2 characters")
    private String id;

    @NotEmpty(message = "Name can't be empty")
    @Size(min = 5, message = "Name should be longer than 4 characters")
    @Pattern(regexp = "^\\D+$" , message = "Name shouldn't contains numbers")
    /*@Pattern(regexp = "^\\p{L}+$" , message = "Name should contain only letters")
    in this commented pattern even the spaces will not been accepted
    it means character property{Letter} it will accept all letters even the chinese letters but the spaces not acceptable*/
    private String name;

    @Email
    private String email;

    @Pattern(regexp = "^05\\d{8}$", message = "Phone number should be a saudi number starts with 05")
    private String phone;

    @NotNull(message = "Age can't be null") //will not work with int primitive data time since it will be initialized with 0
    @Min(value = 26, message = "Age must be greater than 25")
    private int age;

    @NotEmpty(message = "Position can't be empty")
    @Pattern(regexp = "^(?i)(supervisor|coordinator)$", message = "Position should be supervisor or coordinator")
    private String position;

    @AssertFalse(message = "onLeave should be false at the beginning")
    private boolean onLeave;

    @NotNull(message = "Hire date can't be null")
    @PastOrPresent(message = "Hire date can't be in future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;

    @NotNull(message = "annualLeaves can't be null") //will not work with int primitive data time since it will be initialized with 0
    @PositiveOrZero(message = "annual leaves can't be negative")
    private int annualLeaves;

}
