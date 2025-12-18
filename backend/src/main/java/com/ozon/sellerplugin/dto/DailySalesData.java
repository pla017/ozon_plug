package com.ozon.sellerplugin.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 每日销售数据DTO
 */
public class DailySalesData {
    private LocalDate date;
    private BigDecimal revenue;
    private Integer orders;
    private BigDecimal profit;
    
    public DailySalesData() {}
    
    public DailySalesData(LocalDate date, BigDecimal revenue, Integer orders, BigDecimal profit) {
        this.date = date;
        this.revenue = revenue;
        this.orders = orders;
        this.profit = profit;
    }
    
    // Getters and Setters
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public BigDecimal getRevenue() {
        return revenue;
    }
    
    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
    
    public Integer getOrders() {
        return orders;
    }
    
    public void setOrders(Integer orders) {
        this.orders = orders;
    }
    
    public BigDecimal getProfit() {
        return profit;
    }
    
    public void setProfit(BigDecimal profit) {
        this.profit = profit;
    }
    
    @Override
    public String toString() {
        return "DailySalesData{" +
                "date=" + date +
                ", revenue=" + revenue +
                ", orders=" + orders +
                ", profit=" + profit +
                '}';
    }
}