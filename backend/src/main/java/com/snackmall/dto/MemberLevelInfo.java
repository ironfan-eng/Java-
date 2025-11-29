package com.snackmall.dto;

import java.math.BigDecimal;

/**
 * 会员等级信息DTO
 */
public class MemberLevelInfo {
    private Integer currentLevel;           // 当前等级: 0-普通, 1-银卡, 2-金卡, 3-钻石
    private String currentLevelName;        // 当前等级名称
    private BigDecimal currentConsumption;  // 当前累计消费
    private BigDecimal nextLevelAmount;     // 升级到下一等级所需消费金额(null表示已达最高级)
    private BigDecimal nextLevelProgress;   // 升级进度百分比(0-100)
    private String nextLevelName;           // 下一等级名称
    private String currentDiscount;         // 当前享有的折扣说明
    private Boolean isMemberDay;            // 是否是会员日
    
    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public String getCurrentLevelName() {
        return currentLevelName;
    }

    public void setCurrentLevelName(String currentLevelName) {
        this.currentLevelName = currentLevelName;
    }

    public BigDecimal getCurrentConsumption() {
        return currentConsumption;
    }

    public void setCurrentConsumption(BigDecimal currentConsumption) {
        this.currentConsumption = currentConsumption;
    }

    public BigDecimal getNextLevelAmount() {
        return nextLevelAmount;
    }

    public void setNextLevelAmount(BigDecimal nextLevelAmount) {
        this.nextLevelAmount = nextLevelAmount;
    }

    public BigDecimal getNextLevelProgress() {
        return nextLevelProgress;
    }

    public void setNextLevelProgress(BigDecimal nextLevelProgress) {
        this.nextLevelProgress = nextLevelProgress;
    }

    public String getNextLevelName() {
        return nextLevelName;
    }

    public void setNextLevelName(String nextLevelName) {
        this.nextLevelName = nextLevelName;
    }

    public String getCurrentDiscount() {
        return currentDiscount;
    }

    public void setCurrentDiscount(String currentDiscount) {
        this.currentDiscount = currentDiscount;
    }

    public Boolean getIsMemberDay() {
        return isMemberDay;
    }

    public void setIsMemberDay(Boolean isMemberDay) {
        this.isMemberDay = isMemberDay;
    }
}
