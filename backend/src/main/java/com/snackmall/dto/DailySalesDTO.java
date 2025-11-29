package com.snackmall.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailySalesDTO {

    private LocalDate day;
    private BigDecimal totalAmount;
    private Long orderCount;

    public LocalDate getDay() {
        return day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Long orderCount) {
        this.orderCount = orderCount;
    }
}
