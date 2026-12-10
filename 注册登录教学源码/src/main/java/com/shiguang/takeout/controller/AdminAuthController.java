package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.common.ResultCode;
import com.shiguang.takeout.dto.AdminLoginDTO;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final EmployeeMapper employeeMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    private final Map<String, Integer> failCountMap = new ConcurrentHashMap<>();
    private final Map<String, Long> lockTimeMap = new ConcurrentHashMap<>();

    private static final int MAX_FAIL = 5;
    private static final long LOCK_DURATION = 5 * 60 * 1000L;

    @PostMapping("/login")
    public Result<String> login(@RequestBody AdminLoginDTO dto) {
        String username = dto.getUsername();
        long now = System.currentTimeMillis();

        // 参数校验：账号为空
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }

        // 判断锁定
        if (lockTimeMap.containsKey(username)) {
            Long lockEnd = lockTimeMap.get(username);
            if (now < lockEnd) {
                throw new BusinessException(ResultCode.ACCOUNT_LOCKED);
            } else {
                lockTimeMap.remove(username);
                failCountMap.remove(username);
            }
        }

        Employee emp = employeeMapper.selectByUsername(username);
        if (emp == null || !passwordEncoder.matches(dto.getPassword(), emp.getPassword())) {
            int count = failCountMap.getOrDefault(username, 0) + 1;
            failCountMap.put(username, count);

            if (count >= MAX_FAIL) {
                lockTimeMap.put(username, now + LOCK_DURATION);
                failCountMap.remove(username);
                throw new BusinessException(ResultCode.ACCOUNT_LOCKED);
            }
            String tip = "密码错误，剩余可尝试次数：" + (MAX_FAIL - count);
            throw new BusinessException(ResultCode.PASSWORD_ERROR, tip);
        }

        // 登录成功，清空计数
        failCountMap.remove(username);
        lockTimeMap.remove(username);
        String token = jwtUtil.createAdminToken(emp.getId(), emp.getUsername(), emp.getName());

        // 重点：用 Result 的成功方法，返回 code=200
        return Result.taskSuccess(token);
    }
}
