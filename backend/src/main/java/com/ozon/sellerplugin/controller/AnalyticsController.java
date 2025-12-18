package com.ozon.sellerplugin.controller;

import com.ozon.sellerplugin.dto.SalesDataResponse;
import com.ozon.sellerplugin.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据分析控制器
 * 提供销售数据分析、报告生成和异常检测的REST API
 */
@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * 获取销售数据
     */
    @GetMapping("/sales")
    public ResponseEntity<SalesDataResponse> getSalesData(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "day") String granularity) {
        
        SalesDataResponse response = analyticsService.getSalesData(startDate, endDate, granularity);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取关键业务指标
     */
    @GetMapping("/kpis")
    public ResponseEntity<Map<String, Object>> getKPIs(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        // 如果没有提供日期范围，使用默认的最近30天
        if (startDate == null || endDate == null) {
            java.time.LocalDate today = java.time.LocalDate.now();
            endDate = today.toString();
            startDate = today.minusDays(30).toString();
        }
        
        Map<String, Object> kpis = analyticsService.getKPIs(startDate, endDate);
        return ResponseEntity.ok(kpis);
    }

    /**
     * 获取产品表现排行
     */
    @GetMapping("/top-products")
    public ResponseEntity<List<Map<String, Object>>> getTopProducts(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "revenue") String metric,
            @RequestParam(defaultValue = "10") Integer limit) {
        
        List<Map<String, Object>> topProducts = analyticsService.getTopProducts(startDate, endDate, metric, limit);
        return ResponseEntity.ok(topProducts);
    }

    /**
     * 获取趋势分析
     */
    @GetMapping("/trends")
    public ResponseEntity<Map<String, Object>> getTrendAnalysis(
            @RequestParam(defaultValue = "revenue") String metric,
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(defaultValue = "6") Integer periods) {
        
        Map<String, Object> trendAnalysis = analyticsService.getTrendAnalysis(metric, period, periods);
        return ResponseEntity.ok(trendAnalysis);
    }

    /**
     * 导出报告
     */
    @PostMapping("/export")
    public ResponseEntity<Map<String, Object>> exportReport(@RequestBody Map<String, Object> request) {
        String startDate = (String) request.get("startDate");
        String endDate = (String) request.get("endDate");
        String format = (String) request.get("format");
        @SuppressWarnings("unchecked")
        List<String> sections = (List<String>) request.get("sections");
        
        Map<String, Object> exportResult = analyticsService.exportReport(startDate, endDate, format, sections);
        return ResponseEntity.ok(exportResult);
    }

    /**
     * 获取异常检测结果
     */
    @GetMapping("/anomalies")
    public ResponseEntity<List<Map<String, Object>>> getAnomalies(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "medium") String sensitivity) {
        
        // 如果没有提供日期范围，使用默认的最近7天
        if (startDate == null || endDate == null) {
            java.time.LocalDate today = java.time.LocalDate.now();
            endDate = today.toString();
            startDate = today.minusDays(7).toString();
        }
        
        List<Map<String, Object>> anomalies = analyticsService.getAnomalies(startDate, endDate, sensitivity);
        return ResponseEntity.ok(anomalies);
    }

    /**
     * 获取预测数据
     */
    @GetMapping("/forecast")
    public ResponseEntity<Map<String, Object>> getForecast(
            @RequestParam(defaultValue = "revenue") String metric,
            @RequestParam(defaultValue = "7") Integer days,
            @RequestParam(required = false) Double confidence) {
        
        Map<String, Object> forecast = analyticsService.getForecast(metric, days, confidence);
        return ResponseEntity.ok(forecast);
    }

    /**
     * 获取实时数据
     */
    @GetMapping("/realtime")
    public ResponseEntity<Map<String, Object>> getRealTimeData() {
        Map<String, Object> realTimeData = analyticsService.getRealTimeData();
        return ResponseEntity.ok(realTimeData);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Analytics Service");
        health.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(health);
    }
}