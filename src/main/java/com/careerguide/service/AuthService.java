package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.careerguide.common.BizException;
import com.careerguide.common.JwtUtil;
import com.careerguide.dto.LoginRequest;
import com.careerguide.dto.LoginResponse;
import com.careerguide.entity.User;
import com.careerguide.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 登录业务：查用户 → 校验密码 → 生成 token。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        // 登录名不区分大小写：显式用 LOWER 比较，不依赖数据库排序规则
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().apply("LOWER(username) = LOWER({0})", request.getUsername())
        );

        // 用户名不存在 或 密码不对，给同一句提示（不暴露到底是哪个错）
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BizException(401, "用户名或密码错误");
        }

        // 账号被禁用
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
        }

        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole());
    }
}
