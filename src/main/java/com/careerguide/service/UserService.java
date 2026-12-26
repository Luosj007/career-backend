package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.careerguide.common.BizException;
import com.careerguide.common.UserContext;
import com.careerguide.dto.UserProfileVO;
import com.careerguide.entity.Major;
import com.careerguide.entity.User;
import com.careerguide.mapper.MajorMapper;
import com.careerguide.mapper.UserMapper;
import com.careerguide.util.DbChecks;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户业务：查当前登录人资料、切换当前专业、改账号名与密码。
 *
 * 「当前专业」存在 user.major_id，是个人偏好而非就读专业——
 * 同一个人可以随时切换，看不同专业下的职业推荐。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final MajorMapper majorMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, MajorMapper majorMapper,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.majorMapper = majorMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /** 当前登录人资料（含当前专业的 id 和名称） */
    public UserProfileVO me() {
        return toVO(requireCurrentUser());
    }

    /**
     * 切换当前专业。只改 user.major_id 这一列，不影响账号其他资料。
     * 返回更新后的完整资料，前端可以直接拿去刷新首页。
     */
    public UserProfileVO updateMajor(Long majorId) {
        if (majorId == null || majorId <= 0) {
            throw new BizException(400, "专业 id 不能为空");
        }
        Major major = majorMapper.selectById(majorId);
        if (major == null) {
            throw new BizException(404, "专业不存在");
        }

        User u = requireCurrentUser();
        u.setMajorId(majorId);
        userMapper.updateById(u);
        return toVO(u);
    }

    /**
     * 改用户名。
     *
     * 用户名是登录凭据，所以要求带当前密码二次确认；
     * 库里 uk_username 是唯一索引，重名提前查出来返回 409，别让 SQL 抛异常。
     */
    public UserProfileVO updateUsername(String username, String password) {
        User u = requireCurrentUser();

        String next = username == null ? "" : username.trim();
        if (!next.matches("^[a-zA-Z0-9_]{2,20}$")) {
            throw new BizException(400, "用户名需为 2-20 位字母、数字或下划线");
        }
        // 同名判断保留大小写敏感：只改大小写也算有效修改（lhs → LHS 要允许通过）
        if (next.equals(u.getUsername())) {
            throw new BizException(400, "新用户名与当前用户名相同");
        }
        verifyCurrentPassword(u, password);
        // 重名查重用 LOWER 显式不区分大小写：别人叫 LHS，我就不能再改成 lhs；
        // 同时必须排除自己，否则「lhs 改成 LHS」会被自己挡住
        DbChecks.mustBeAbsent(userMapper, new LambdaQueryWrapper<User>()
                        .apply("LOWER(username) = LOWER({0})", next)
                        .ne(User::getId, u.getId()),
                "用户名已被占用：" + next);

        u.setUsername(next);
        userMapper.updateById(u);
        return toVO(u);
    }

    /**
     * 改密码。旧密码必须对，新密码 6-32 位且不能和旧的一样。
     *
     * JWT 是无状态的，改完之后旧 token 在有效期内仍然可用，
     * 强制下线由前端负责（清掉本地 token 回登录页）。
     */
    public void updatePassword(String oldPassword, String newPassword) {
        User u = requireCurrentUser();
        verifyCurrentPassword(u, oldPassword);

        String next = newPassword == null ? "" : newPassword;
        if (next.length() < 6 || next.length() > 32) {
            throw new BizException(400, "新密码长度需为 6-32 位");
        }
        if (passwordEncoder.matches(next, u.getPasswordHash())) {
            throw new BizException(400, "新密码不能与当前密码相同");
        }

        u.setPasswordHash(passwordEncoder.encode(next));
        userMapper.updateById(u);
    }

    /** 校验当前密码，改用户名和改密码都要过这一关 */
    private void verifyCurrentPassword(User u, String rawPassword) {
        if (rawPassword == null || !passwordEncoder.matches(rawPassword, u.getPasswordHash())) {
            throw new BizException(403, "当前密码不正确");
        }
    }

    /** 实体 → VO，专业名称按 id 查一次 */
    private UserProfileVO toVO(User u) {
        UserProfileVO vo = new UserProfileVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setRole(u.getRole());
        vo.setMajorId(u.getMajorId());
        if (u.getMajorId() != null) {
            Major m = majorMapper.selectById(u.getMajorId());
            vo.setMajorName(m == null ? null : m.getName());
        }
        return vo;
    }

    /** 取当前登录人实体：未登录抛 401，账号不存在抛 404 */
    private User requireCurrentUser() {
        return DbChecks.requireById(userMapper, UserContext.requireLogin().getId(), "用户不存在");
    }
}
