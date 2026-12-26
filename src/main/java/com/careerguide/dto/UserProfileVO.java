package com.careerguide.dto;

/**
 * 当前登录人的资料。
 *
 * 比登录返回多了 majorId / majorName——首页要靠它决定「给哪个专业做四档推荐」。
 * 注意 majorId 是「当前查看的专业」，不是就读专业，用户可以在首页切换。
 */
public class UserProfileVO {

    private Long id;
    private String username;
    private String role;

    /** 当前选中的专业 id，可能为 null（未选择） */
    private Long majorId;

    /** 当前选中专业的名称，方便前端直接显示，不用再查一次 */
    private String majorName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }
}
