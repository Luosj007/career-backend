package com.careerguide.dto;

import java.util.List;

/**
 * 管理端新增 / 编辑技能的入参。
 *
 * aliases 是全量：编辑时传什么就以什么为准，没传等于清空别名。
 */
public class SkillRequest {

    private String name;
    private String category;
    private String description;
    private List<String> aliases;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }
}
