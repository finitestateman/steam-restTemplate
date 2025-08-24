package com.example.demo.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class YourEntity {
    private Integer no;
    private String firstName;
    private String lastName;
    private String gender;
    private String country;
    private Integer age;
    private LocalDate date;
    private Integer id;
    private Integer sheetNo;
}
