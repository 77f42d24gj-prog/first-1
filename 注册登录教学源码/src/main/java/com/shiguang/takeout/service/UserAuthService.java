package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.dto.UserLoginDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.mapper.UserMapper;
import com.shiguang.takeout.vo.UserLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户端登录：手机号 + 短信验证码
 */
@Service
@RequiredArgsConstructor
public class UserAuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    // 内存Map临时存放验证码（作业演示用，正式项目要用Redis）
    private final Map<String, String> codeMap = new ConcurrentHashMap<>();

    /**
     * 发送验证码
     */
    public String sendCode(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(1000000));
        // 控制台打印验证码，模拟短信发送
        System.out.println("手机号：" + phone + "，验证码：" + code);
        // 存入内存
        codeMap.put(phone, code);
        // 不再返回验证码给前端
        return null;
    }

    /**
     * 登录 / 注册
     */
    public UserLoginVO login(UserLoginDTO dto) {
        // ① 校验验证码
        String saveCode = codeMap.get(dto.getPhone());
        if (saveCode == null || !saveCode.equals(dto.getCode())) {
            throw new BusinessException("验证码不正确");
        }
        // 验证通过后删掉验证码
        codeMap.remove(dto.getPhone());

        // ② 按手机号查人
        User user = userMapper.getByPhone(dto.getPhone());
        boolean isNew = false;

        // ③ 查不到 —— 新用户自动注册
        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            user.setName("食光用户" + dto.getPhone().substring(7));
            userMapper.insert(user);
            isNew = true;
        }

        // ④ 签发令牌
        String token = jwtUtil.createUserToken(user.getId());
        return new UserLoginVO(token, user.getId(), user.getPhone(), user.getName(), isNew);
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }
}
