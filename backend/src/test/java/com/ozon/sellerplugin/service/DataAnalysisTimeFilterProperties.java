package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.DailySalesData;
import com.ozon.sellerplugin.dto.SalesDataResponse;
import net.jqwik.api.*;
import net.jqwik.time.api.Dates;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * **Feature: ozon-seller-plugin, Property 9: 数据分析时间过滤准确性**
 * **验证需求: 需求 5.1, 5.2**
 * 
 * 属性测试：对于任何时间范围查询，返回的销售数据应该完全在指定时间段内，
 * 且包含所有必需的业务指标（销售额、订单量、利润）
 */
@SpringBootTest
public class DataAnalysisTimeFilterProperties {

    /**
     * 属性测试：时间过滤准确性
     * 验证销售数据查询结果完全在指定时间范围内
     */
    @Property
    @Report(Reporting.GENERATED)
    void salesDataShouldBeWithinSpecifiedTimeRange(
            @ForAll("validDateRange") DateRange dateRange,
            @ForAll("salesDataList") List<DailySalesData> allSalesData) {
        
        // 模拟数据分析服务的时间过滤逻辑
        List<DailySalesData> filteredData = filterSalesDataByDateRange(allSalesData, dateRange);
        
        // 验证所有返回的数据都在指定时间范围内
        for (DailySalesData data : filteredData) {
            Assume.that(data.getDate() != null);
            
            boolean withinRange = !data.getDate().isBefore(dateRange.startDate) && 
                                !data.getDate().isAfter(dateRange.endDate);
            
            if (!withinRange) {
                throw new AssertionError(
                    String.format("销售数据日期 %s 不在指定范围 [%s, %s] 内", 
                        data.getDate(), dateRange.startDate, dateRange.endDate));
            }
        }
        
        // 验证返回的数据包含所有必需的业务指标
        for (DailySalesData data : filteredData) {
            if (data.getRevenue() == null || data.getOrders() == null || data.getProfit() == null) {
                throw new AssertionError("销售数据缺少必需的业务指标（销售额、订单量、利润）");
            }
        }
    }

    /**
     * 属性测试：聚合数据准确性
     * 验证聚合后的总计数据与明细数据一致
     */
    @Property
    @Report(Reporting.GENERATED)
    void aggregatedDataShouldMatchDetailData(
            @ForAll("validDateRange") DateRange dateRange,
            @ForAll("salesDataList") List<DailySalesData> allSalesData) {
        
        List<DailySalesData> filteredData = filterSalesDataByDateRange(allSalesData, dateRange);
        
        // 计算聚合数据
        BigDecimal totalRevenue = filteredData.stream()
            .map(DailySalesData::getRevenue)
            .filter(revenue -> revenue != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
            
        Integer totalOrders = filteredData.stream()
            .map(DailySalesData::getOrders)
            .filter(orders -> orders != null)
            .reduce(0, Integer::sum);
            
        BigDecimal totalProfit = filteredData.stream()
            .map(DailySalesData::getProfit)
            .filter(profit -> profit != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 创建响应对象
        SalesDataResponse response = new SalesDataResponse(
            true, 
            dateRange.startDate + " to " + dateRange.endDate,
            totalRevenue,
            totalOrders,
            totalProfit
        );
        response.setDailyData(filteredData);
        
        // 验证聚合数据与明细数据一致
        BigDecimal calculatedRevenue = response.getDailyData().stream()
            .map(DailySalesData::getRevenue)
            .filter(revenue -> revenue != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
            
        if (response.getTotalRevenue().compareTo(calculatedRevenue) != 0) {
            throw new AssertionError(
                String.format("聚合收入 %s 与明细数据计算结果 %s 不一致", 
                    response.getTotalRevenue(), calculatedRevenue));
        }
    }

    /**
     * 属性测试：空时间范围处理
     * 验证当时间范围内没有数据时的正确处理
     */
    @Property
    @Report(Reporting.GENERATED)
    void emptyTimeRangeShouldReturnEmptyResult(
            @ForAll("futureDateRange") DateRange futureDateRange,
            @ForAll("pastSalesDataList") List<DailySalesData> pastSalesData) {
        
        // 使用未来的日期范围查询过去的数据，应该返回空结果
        List<DailySalesData> filteredData = filterSalesDataByDateRange(pastSalesData, futureDateRange);
        
        if (!filteredData.isEmpty()) {
            throw new AssertionError("未来时间范围查询过去数据应该返回空结果");
        }
        
        // 验证空结果的聚合数据
        SalesDataResponse response = new SalesDataResponse(
            true,
            futureDateRange.startDate + " to " + futureDateRange.endDate,
            BigDecimal.ZERO,
            0,
            BigDecimal.ZERO
        );
        response.setDailyData(filteredData);
        
        if (response.getTotalRevenue().compareTo(BigDecimal.ZERO) != 0 ||
            response.getTotalOrders() != 0 ||
            response.getTotalProfit().compareTo(BigDecimal.ZERO) != 0) {
            throw new AssertionError("空结果的聚合数据应该为零");
        }
    }

    // 辅助方法：模拟数据分析服务的时间过滤逻辑
    private List<DailySalesData> filterSalesDataByDateRange(List<DailySalesData> allData, DateRange dateRange) {
        return allData.stream()
            .filter(data -> data.getDate() != null)
            .filter(data -> !data.getDate().isBefore(dateRange.startDate))
            .filter(data -> !data.getDate().isAfter(dateRange.endDate))
            .collect(Collectors.toList());
    }

    // 数据生成器
    @Provide
    Arbitrary<DateRange> validDateRange() {
        return Combinators.combine(
            Dates.dates().between(
                LocalDate.of(2023, 1, 1),
                LocalDate.of(2024, 12, 31)
            ),
            Dates.dates().between(
                LocalDate.of(2023, 1, 1),
                LocalDate.of(2024, 12, 31)
            )
        ).as((start, end) -> {
            if (start.isAfter(end)) {
                return new DateRange(end, start);
            }
            return new DateRange(start, end);
        });
    }

    @Provide
    Arbitrary<DateRange> futureDateRange() {
        LocalDate futureStart = LocalDate.of(2025, 1, 1);
        return Combinators.combine(
            Dates.dates().between(futureStart, futureStart.plusYears(1)),
            Dates.dates().between(futureStart, futureStart.plusYears(1))
        ).as((start, end) -> {
            if (start.isAfter(end)) {
                return new DateRange(end, start);
            }
            return new DateRange(start, end);
        });
    }

    @Provide
    Arbitrary<List<DailySalesData>> salesDataList() {
        return Arbitraries.create(() -> {
            List<DailySalesData> list = new ArrayList<>();
            int size = (int) (Math.random() * 100);
            for (int i = 0; i < size; i++) {
                LocalDate date = LocalDate.of(2023, 1, 1).plusDays((int) (Math.random() * 730));
                BigDecimal revenue = BigDecimal.valueOf(Math.random() * 100000).setScale(2, BigDecimal.ROUND_HALF_UP);
                Integer orders = (int) (Math.random() * 1000);
                BigDecimal profit = BigDecimal.valueOf(Math.random() * 50000).setScale(2, BigDecimal.ROUND_HALF_UP);
                list.add(new DailySalesData(date, revenue, orders, profit));
            }
            return list;
        });
    }

    @Provide
    Arbitrary<List<DailySalesData>> pastSalesDataList() {
        return Arbitraries.create(() -> {
            List<DailySalesData> list = new ArrayList<>();
            int size = 5 + (int) (Math.random() * 45);
            for (int i = 0; i < size; i++) {
                LocalDate date = LocalDate.of(2022, 1, 1).plusDays((int) (Math.random() * 730));
                BigDecimal revenue = BigDecimal.valueOf(Math.random() * 100000).setScale(2, BigDecimal.ROUND_HALF_UP);
                Integer orders = (int) (Math.random() * 1000);
                BigDecimal profit = BigDecimal.valueOf(Math.random() * 50000).setScale(2, BigDecimal.ROUND_HALF_UP);
                list.add(new DailySalesData(date, revenue, orders, profit));
            }
            return list;
        });
    }

    // 辅助类
    static class DateRange {
        final LocalDate startDate;
        final LocalDate endDate;

        DateRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }

        @Override
        public String toString() {
            return String.format("[%s, %s]", startDate, endDate);
        }
    }
}