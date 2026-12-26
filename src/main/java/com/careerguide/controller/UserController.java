package com.careerguide.controller;

import com.careerguide.common.Result;
import com.careerguide.dto.UpdateMajorRequest;
import com.careerguide.dto.UpdatePasswordRequest;
import com.careerguide.dto.UpdateUsernameRequest;
import com.careerguide.dto.UserProfileVO;
import com.careerguide.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前登录人的接口。
 *
 * GET /api/users/me              我的资料（含当前专业）
 * PUT /api/users/me/major        切换当前专业
 * PUT /api/users/me/username     改用户名（需当前密码）
 * PUT /api/users/me/password     改密码（需旧密码）
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public Result<UserProfileVO> me() {
        return Result.ok(userService.me());
    }

    @PutMapping("/me/major")
    public Result<UserProfileVO> updateMajor(@RequestBody UpdateMajorRequest req) {
        return Result.ok(userService.updateMajor(req.getMajorId()));
    }

    @PutMapping("/me/username")
    public Result<UserProfileVO> updateUsername(@RequestBody UpdateUsernameRequest req) {
        return Result.ok(userService.updateUsername(req.getUsername(), req.getPassword()));
    }

    @PutMapping("/me/password")
    public Result<Void> updatePassword(@RequestBody UpdatePasswordRequest req) {
        userService.updatePassword(req.getOldPassword(), req.getNewPassword());
        return Result.ok(null);
    }
}
