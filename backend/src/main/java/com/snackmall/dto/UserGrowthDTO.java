package com.snackmall.dto;

import java.time.LocalDate;

public class UserGrowthDTO {

    private LocalDate day;
    private Long newUsers;

    public LocalDate getDay() {
        return day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

    public Long getNewUsers() {
        return newUsers;
    }

    public void setNewUsers(Long newUsers) {
        this.newUsers = newUsers;
    }
}
