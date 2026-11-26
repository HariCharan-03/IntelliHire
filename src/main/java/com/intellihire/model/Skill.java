package com.intellihire.model;

import java.util.Objects;

/**
 * Skill entity representing canonical skills from the skill dictionary.
 */
public class Skill {
    private int skillId;
    private String skillName;
    private String normalizedSkillName;
    private String category;

    public Skill() {}

    public Skill(int skillId, String skillName, String normalizedSkillName, String category) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.normalizedSkillName = normalizedSkillName;
        this.category = category;
    }

    public Skill(String skillName) {
        this.skillName = skillName;
        this.normalizedSkillName = skillName != null ? skillName.trim().toLowerCase() : "";
        this.category = "General";
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
        if (this.normalizedSkillName == null || this.normalizedSkillName.isEmpty()) {
            this.normalizedSkillName = skillName != null ? skillName.trim().toLowerCase() : "";
        }
    }

    public String getNormalizedSkillName() {
        return normalizedSkillName;
    }

    public void setNormalizedSkillName(String normalizedSkillName) {
        this.normalizedSkillName = normalizedSkillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Skill skill = (Skill) o;
        return Objects.equals(normalizedSkillName, skill.normalizedSkillName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedSkillName);
    }

    @Override
    public String toString() {
        return skillName;
    }
}
