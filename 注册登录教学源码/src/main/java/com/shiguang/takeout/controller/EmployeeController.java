package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.dto.EmployeeAddDTO;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import com.shiguang.takeout.service.EmployeeService;
import com.shiguang.takeout.vo.EmployeeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.shiguang.takeout.common.PageResult;

import java.util.List;



import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeMapper employeeMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 新增员工
     */
    @PostMapping
    public Result<String> add(@RequestBody EmployeeAddDTO dto) {
        int count = employeeMapper.countByUsername(dto.getUsername(), null);
        if (count > 0) {
            throw new BusinessException("账号已存在，请更换");
        }
        Employee emp = new Employee();
        emp.setUsername(dto.getUsername());
        emp.setName(dto.getName());
        emp.setPassword(passwordEncoder.encode(dto.getPassword()));
        emp.setPhone(dto.getPhone());
        emp.setRole(dto.getRole());
        emp.setStatus(1);
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        employeeMapper.insert(emp);
        return Result.success("账号创建成功");
    }

    /**
     * 员工分页查询（原生limit，无PageHelper）
     */
    @GetMapping("/page")
    public Result<PageResult<EmployeeVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name
    ) {
        int start = (pageNum - 1) * pageSize;
        List<Employee> empList = employeeMapper.pageQueryLimit(name, start, pageSize);
        long total = employeeMapper.countQuery(name);

        List<EmployeeVO> voList = empList.stream().map(emp -> {
            EmployeeVO vo = new EmployeeVO();
            vo.setId(emp.getId());
            vo.setUsername(emp.getUsername());
            vo.setName(emp.getName());
            vo.setPhone(emp.getPhone());
            vo.setRole(emp.getRole());
            vo.setStatus(emp.getStatus());
            vo.setCreateTime(emp.getCreateTime());
            vo.setUpdateTime(emp.getUpdateTime());
            return vo;
        }).collect(Collectors.toList());

        PageResult<EmployeeVO> pageResult = new PageResult<>();
        pageResult.setRows(voList);
        pageResult.setTotal(total);
        return Result.success(pageResult);
    }

    /**
     * 根据id查询员工（回显，用于修改）
     */
    // ① 类上面
    @RestController
    @RequestMapping("/admin/employee")
    public class employeeController {
        private final EmployeeService employeeService;

        public employeeController(EmployeeService employeeService) {
            this.employeeService = employeeService;
        }

        // ② 方法
        @GetMapping("/{id}")
        public Result<Employee> getById(@PathVariable Long id) {  //③
            return Result.success(employeeService.getById(id));  //④
        }
    }



    /**
     * 修改员工信息
     */
    @PutMapping
    public Result<String> update(@RequestBody Employee employee) {
        employee.setUpdateTime(LocalDateTime.now());
        employeeMapper.update(employee);
        return Result.success("修改成功");
    }

    /**
     * 启用/禁用员工状态
     */
    @PostMapping("/status/{status}")
    public Result<String> changeStatus(@PathVariable Integer status, @RequestParam Long id) {
        Employee emp = new Employee();
        emp.setId(id);
        emp.setStatus(status);
        emp.setUpdateTime(LocalDateTime.now());
        employeeMapper.update(emp);
        return Result.success(status == 1 ? "启用成功" : "禁用成功");
    }

}
