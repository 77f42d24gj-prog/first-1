package com.shiguang.takeout.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmployeeVO {
    private Long id;
    private String username;
    private String name;
    private String phone;
    private String role;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
