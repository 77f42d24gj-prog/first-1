package com.shiguang.takeout.dto;

import lombok.Data;

@Data
public class EmployeeAddDTO {
    private String username;
    private String name;
    private String password;
    private String phone;
    private String role;
}
