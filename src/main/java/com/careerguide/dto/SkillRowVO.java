package com.careerguide.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * 技能库列表的一张卡片。
 *
 * 比实体多两个东西：被多少职业要求、以及别名列表。
 * aliasText 只是 SQL 用 GROUP_CONCAT 拼出来的中间值，拆成 aliases 后不返回给前端。
 */
public class SkillRowVO {

    private Long id;
    private String name;
    private String category;
    private String description;
    private String sourceType;
    /** 有多少个职业要求这项技能，卡片上显示「12 个职业要求」 */
    private Integer occupationCount;

    /** SQL 里 GROUP_CONCAT 出来的别名串，分隔符 | */
    @JsonIgnore
    private String aliasText;

    /** 拆好的别名，卡片上显示「别名：JS、ES6」 */
    private List<String> aliases;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Integer getOccupationCount() {
        return occupationCount;
    }

    public void setOccupationCount(Integer occupationCount) {
        this.occupationCount = occupationCount;
    }

    public String getAliasText() {
        return aliasText;
    }

    public void setAliasText(String aliasText) {
        this.aliasText = aliasText;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }
}
