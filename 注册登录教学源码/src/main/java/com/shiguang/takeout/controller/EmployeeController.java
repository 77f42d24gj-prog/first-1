package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * 1. 根据id查询员工
     * GET /admin/employee/{id}
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }

    /**
     * 2. 多条件查询员工列表 name、status
     * GET /admin/employees
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status
    ) {
        List<Employee> list = employeeService.listByCond(name, status);
        return Result.success(list);
    }

    /**
     * 3. 批量停用
     * PUT /admin/employees/disable
     */
    @PutMapping("/employees/disable")
    public Result<String> batchDisable(@RequestBody List<Long> ids) {
        employeeService.batchDisable(ids);
        return Result.success("批量停用成功");
    }

    // 如果你还保留原来的修改、单条状态切换，可以放下面，按需取舍
    /*
    @PutMapping("/employee")
    public Result<String> update(@RequestBody Employee employee) {
        employeeService.update(employee);
        return Result.success("修改成功");
    }

    @PostMapping("/employee/status/{status}")
    public Result<String> changeStatus(@PathVariable Integer status, @RequestParam Long id) {
        employeeService.changeStatus(id, status);
        return Result.success(status == 1 ? "启用成功" : "禁用成功");
    }
    */
}
