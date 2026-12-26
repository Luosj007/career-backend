package com.careerguide.dto;

import java.util.List;

/**
 * 按专业推荐职业的返回：把关联职业按匹配等级分四档，前端直接渲染四块。
 */
public class MajorRecommendVO {

    private Long majorId;
    private String majorName;

    /**
     * 对口职业覆盖的去重技能数，详情页「覆盖技能」用它。
     * 直接把各职业的 skillCount 相加会重复计算同一门技能，所以单独查一次 DISTINCT。
     */
    private Integer skillCount;

    private List<MatchGroup> groups;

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

    public Integer getSkillCount() {
        return skillCount;
    }

    public void setSkillCount(Integer skillCount) {
        this.skillCount = skillCount;
    }

    public List<MatchGroup> getGroups() {
        return groups;
    }

    public void setGroups(List<MatchGroup> groups) {
        this.groups = groups;
    }

    /**
     * 一档匹配：matchLevel + 这一档下的所有职业。
     */
    public static class MatchGroup {

        private String matchLevel;
        private List<OccupationItemVO> occupations;

        public String getMatchLevel() {
            return matchLevel;
        }

        public void setMatchLevel(String matchLevel) {
            this.matchLevel = matchLevel;
        }

        public List<OccupationItemVO> getOccupations() {
            return occupations;
        }

        public void setOccupations(List<OccupationItemVO> occupations) {
            this.occupations = occupations;
        }
    }
}
