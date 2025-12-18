package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.DailySalesData;
import com.ozon.sellerplugin.dto.SalesDataResponse;
import com.ozon.sellerplugin.service.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据分析系统单元测试
 * 测试数据收集和处理逻辑、趋势分析和计算准确性、异常检测和预警机制
 * 需求: 5.3, 5.5
 */
public class AnalyticsServiceTest {

    private TestAnalyticsService analyticsService;
    private AnalyticsServiceImpl realAnalyticsService;
    private List<DailySalesData> testSalesData;

    @BeforeEach
    void setUp() {
        analyticsService = new TestAnalyticsService();
        realAnalyticsService = new AnalyticsServiceImpl();
        testSalesData = createTestSalesData();
    }

    @Test
    @DisplayName("测试销售数据收集和聚合计算")
    void testSalesDataCollectionAndAggregation() {
        // 执行数据聚合
        SalesDataResponse response = analyticsService.aggregateSalesData(testSalesData, "2023-01-01", "2023-01-31");
        
        // 验证聚合结果
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("2023-01-01 to 2023-01-31", response.getDateRange());
        
        // 验证总收入计算
        BigDecimal expectedRevenue = testSalesData.stream()
            .map(DailySalesData::getRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(expectedRevenue, response.getTotalRevenue());
        
        // 验证总订单数计算
        Integer expectedOrders = testSalesData.stream()
            .map(DailySalesData::getOrders)
            .reduce(0, Integer::sum);
        assertEquals(expectedOrders, response.getTotalOrders());
        
        // 验证总利润计算
        BigDecimal expectedProfit = testSalesData.stream()
            .map(DailySalesData::getProfit)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(expectedProfit, response.getTotalProfit());
    }

    @Test
    @DisplayName("测试趋势分析计算准确性")
    void testTrendAnalysisAccuracy() {
        // 创建有明显趋势的测试数据
        List<DailySalesData> trendData = createTrendTestData();
        
        // 执行趋势分析
        TrendAnalysisResult result = analyticsService.analyzeTrend(trendData, "revenue");
        
        // 验证趋势分析结果
        assertNotNull(result);
        assertEquals("up", result.getTrend()); // 收入呈上升趋势
        assertTrue(result.getGrowthRate() > 0); // 增长率为正
        
        // 验证移动平均计算
        List<BigDecimal> movingAverages = result.getMovingAverages();
        assertNotNull(movingAverages);
        assertFalse(movingAverages.isEmpty());
        
        // 验证第一个移动平均值
        BigDecimal firstAverage = movingAverages.get(0);
        BigDecimal expectedFirstAverage = trendData.subList(0, 3).stream()
            .map(DailySalesData::getRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(3), 2, BigDecimal.ROUND_HALF_UP);
        assertEquals(expectedFirstAverage, firstAverage);
    }

    @Test
    @DisplayName("测试异常检测机制")
    void testAnomalyDetection() {
        // 创建包含异常值的测试数据
        List<DailySalesData> anomalyData = createAnomalyTestData();
        
        // 执行异常检测
        List<AnomalyResult> anomalies = analyticsService.detectAnomalies(anomalyData, "revenue", "medium");
        
        // 验证异常检测结果
        assertNotNull(anomalies);
        assertFalse(anomalies.isEmpty());
        
        // 验证检测到的异常
        AnomalyResult firstAnomaly = anomalies.get(0);
        assertNotNull(firstAnomaly.getDate());
        assertEquals("revenue", firstAnomaly.getMetric());
        assertTrue(firstAnomaly.getActualValue().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(firstAnomaly.getExpectedValue().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(Math.abs(firstAnomaly.getDeviation()) > 0);
        assertNotNull(firstAnomaly.getSeverity());
    }

    @Test
    @DisplayName("测试预警机制触发条件")
    void testAlertTriggerConditions() {
        // 创建触发预警的测试数据
        List<DailySalesData> alertData = createAlertTestData();
        
        // 执行预警检查
        List<AlertResult> alerts = analyticsService.checkAlerts(alertData);
        
        // 验证预警结果
        assertNotNull(alerts);
        assertFalse(alerts.isEmpty());
        
        // 验证预警内容
        AlertResult alert = alerts.get(0);
        assertNotNull(alert.getAlertType());
        assertNotNull(alert.getMessage());
        assertNotNull(alert.getSeverity());
        assertNotNull(alert.getTriggeredAt());
        
        // 验证预警阈值逻辑
        assertTrue(alert.getSeverity().equals("high") || alert.getSeverity().equals("medium"));
    }

    @Test
    @DisplayName("测试数据处理边界条件")
    void testDataProcessingBoundaryConditions() {
        // 测试空数据集
        SalesDataResponse emptyResponse = analyticsService.aggregateSalesData(new ArrayList<>(), "2023-01-01", "2023-01-31");
        assertNotNull(emptyResponse);
        assertTrue(emptyResponse.isSuccess());
        assertEquals(BigDecimal.ZERO, emptyResponse.getTotalRevenue());
        assertEquals(0, emptyResponse.getTotalOrders());
        assertEquals(BigDecimal.ZERO, emptyResponse.getTotalProfit());
        
        // 测试单条数据
        List<DailySalesData> singleData = new ArrayList<>();
        singleData.add(new DailySalesData(LocalDate.of(2023, 1, 1), BigDecimal.valueOf(1000), 10, BigDecimal.valueOf(200)));
        SalesDataResponse singleResponse = analyticsService.aggregateSalesData(singleData, "2023-01-01", "2023-01-01");
        assertNotNull(singleResponse);
        assertTrue(singleResponse.isSuccess());
        assertEquals(BigDecimal.valueOf(1000), singleResponse.getTotalRevenue());
        assertEquals(10, singleResponse.getTotalOrders());
        assertEquals(BigDecimal.valueOf(200), singleResponse.getTotalProfit());
    }

    @Test
    @DisplayName("测试数据验证和错误处理")
    void testDataValidationAndErrorHandling() {
        // 测试无效日期范围
        SalesDataResponse invalidResponse = analyticsService.aggregateSalesData(testSalesData, "2023-12-31", "2023-01-01");
        assertNotNull(invalidResponse);
        assertFalse(invalidResponse.isSuccess());
        assertNotNull(invalidResponse.getErrorCode());
        
        // 测试包含null值的数据
        List<DailySalesData> nullData = new ArrayList<>();
        nullData.add(new DailySalesData(LocalDate.of(2023, 1, 1), null, null, null));
        
        SalesDataResponse nullResponse = analyticsService.aggregateSalesData(nullData, "2023-01-01", "2023-01-31");
        assertNotNull(nullResponse);
        // 应该能够处理null值而不崩溃
        assertTrue(nullResponse.isSuccess());
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的销售数据获取")
    void testRealAnalyticsServiceGetSalesData() {
        // 测试正常日期范围
        SalesDataResponse response = realAnalyticsService.getSalesData("2023-01-01", "2023-01-10", "day");
        
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("2023-01-01 to 2023-01-10", response.getDateRange());
        assertNotNull(response.getTotalRevenue());
        assertNotNull(response.getTotalOrders());
        assertNotNull(response.getTotalProfit());
        assertNotNull(response.getDailyData());
        assertFalse(response.getDailyData().isEmpty());
        
        // 验证数据一致性
        BigDecimal calculatedRevenue = response.getDailyData().stream()
            .map(DailySalesData::getRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(response.getTotalRevenue(), calculatedRevenue);
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的KPI计算")
    void testRealAnalyticsServiceKPIs() {
        Map<String, Object> kpis = realAnalyticsService.getKPIs("2023-01-01", "2023-01-31");
        
        assertNotNull(kpis);
        assertTrue(kpis.containsKey("totalRevenue"));
        assertTrue(kpis.containsKey("totalOrders"));
        assertTrue(kpis.containsKey("totalProfit"));
        assertTrue(kpis.containsKey("averageOrderValue"));
        assertTrue(kpis.containsKey("profitMargin"));
        assertTrue(kpis.containsKey("conversionRate"));
        assertTrue(kpis.containsKey("customerAcquisitionCost"));
        assertTrue(kpis.containsKey("lifetimeValue"));
        assertTrue(kpis.containsKey("growthRate"));
        assertTrue(kpis.containsKey("returnOnAdSpend"));
        
        // 验证数值类型
        assertInstanceOf(BigDecimal.class, kpis.get("totalRevenue"));
        assertInstanceOf(Integer.class, kpis.get("totalOrders"));
        assertInstanceOf(BigDecimal.class, kpis.get("totalProfit"));
        assertInstanceOf(BigDecimal.class, kpis.get("averageOrderValue"));
        assertInstanceOf(BigDecimal.class, kpis.get("profitMargin"));
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的产品排行")
    void testRealAnalyticsServiceTopProducts() {
        List<Map<String, Object>> topProducts = realAnalyticsService.getTopProducts("2023-01-01", "2023-01-31", "revenue", 5);
        
        assertNotNull(topProducts);
        assertEquals(5, topProducts.size());
        
        // 验证每个产品包含必要字段
        for (Map<String, Object> product : topProducts) {
            assertTrue(product.containsKey("productId"));
            assertTrue(product.containsKey("productTitle"));
            assertTrue(product.containsKey("revenue"));
            assertTrue(product.containsKey("orders"));
            assertTrue(product.containsKey("profit"));
            assertTrue(product.containsKey("roi"));
            assertTrue(product.containsKey("rank"));
        }
        
        // 验证排序正确性（收入降序）
        BigDecimal previousRevenue = new BigDecimal("999999");
        for (Map<String, Object> product : topProducts) {
            BigDecimal currentRevenue = (BigDecimal) product.get("revenue");
            assertTrue(currentRevenue.compareTo(previousRevenue) <= 0);
            previousRevenue = currentRevenue;
        }
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的趋势分析")
    void testRealAnalyticsServiceTrendAnalysis() {
        Map<String, Object> trendAnalysis = realAnalyticsService.getTrendAnalysis("revenue", "month", 3);
        
        assertNotNull(trendAnalysis);
        assertTrue(trendAnalysis.containsKey("currentPeriod"));
        assertTrue(trendAnalysis.containsKey("previousPeriod"));
        assertTrue(trendAnalysis.containsKey("growthRate"));
        assertTrue(trendAnalysis.containsKey("trend"));
        assertTrue(trendAnalysis.containsKey("forecast"));
        
        // 验证趋势值
        String trend = (String) trendAnalysis.get("trend");
        assertTrue(trend.equals("up") || trend.equals("down") || trend.equals("stable"));
        
        // 验证预测数据
        @SuppressWarnings("unchecked")
        List<Double> forecast = (List<Double>) trendAnalysis.get("forecast");
        assertNotNull(forecast);
        assertEquals(3, forecast.size());
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的异常检测")
    void testRealAnalyticsServiceAnomalyDetection() {
        List<Map<String, Object>> anomalies = realAnalyticsService.getAnomalies("2023-01-01", "2023-01-31", "medium");
        
        assertNotNull(anomalies);
        
        // 验证异常数据结构
        for (Map<String, Object> anomaly : anomalies) {
            assertTrue(anomaly.containsKey("date"));
            assertTrue(anomaly.containsKey("metric"));
            assertTrue(anomaly.containsKey("actualValue"));
            assertTrue(anomaly.containsKey("expectedValue"));
            assertTrue(anomaly.containsKey("deviation"));
            assertTrue(anomaly.containsKey("severity"));
            assertTrue(anomaly.containsKey("description"));
            
            // 验证严重程度值
            String severity = (String) anomaly.get("severity");
            assertTrue(severity.equals("high") || severity.equals("medium") || severity.equals("low"));
        }
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的报告导出")
    void testRealAnalyticsServiceReportExport() {
        List<String> sections = new ArrayList<>();
        sections.add("sales");
        sections.add("products");
        sections.add("trends");
        Map<String, Object> exportResult = realAnalyticsService.exportReport("2023-01-01", "2023-01-31", "excel", sections);
        
        assertNotNull(exportResult);
        assertTrue(exportResult.containsKey("downloadUrl"));
        assertTrue(exportResult.containsKey("fileName"));
        assertTrue(exportResult.containsKey("expiresAt"));
        assertTrue(exportResult.containsKey("success"));
        
        assertTrue((Boolean) exportResult.get("success"));
        
        String fileName = (String) exportResult.get("fileName");
        assertTrue(fileName.contains("sales_report"));
        assertTrue(fileName.contains("2023-01-01"));
        assertTrue(fileName.contains("2023-01-31"));
        assertTrue(fileName.endsWith(".excel"));
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的预测功能")
    void testRealAnalyticsServiceForecast() {
        Map<String, Object> forecast = realAnalyticsService.getForecast("revenue", 7, 0.95);
        
        assertNotNull(forecast);
        assertTrue(forecast.containsKey("predictions"));
        assertTrue(forecast.containsKey("accuracy"));
        assertTrue(forecast.containsKey("model"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> predictions = (List<Map<String, Object>>) forecast.get("predictions");
        assertNotNull(predictions);
        assertEquals(7, predictions.size());
        
        // 验证预测数据结构
        for (Map<String, Object> prediction : predictions) {
            assertTrue(prediction.containsKey("date"));
            assertTrue(prediction.containsKey("predicted"));
            assertTrue(prediction.containsKey("lower"));
            assertTrue(prediction.containsKey("upper"));
        }
        
        assertEquals("ARIMA", forecast.get("model"));
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的实时数据")
    void testRealAnalyticsServiceRealTimeData() {
        Map<String, Object> realTimeData = realAnalyticsService.getRealTimeData();
        
        assertNotNull(realTimeData);
        assertTrue(realTimeData.containsKey("todayRevenue"));
        assertTrue(realTimeData.containsKey("todayOrders"));
        assertTrue(realTimeData.containsKey("activeVisitors"));
        assertTrue(realTimeData.containsKey("conversionRate"));
        assertTrue(realTimeData.containsKey("averageOrderValue"));
        assertTrue(realTimeData.containsKey("lastUpdated"));
        
        // 验证数值合理性
        Double todayRevenue = (Double) realTimeData.get("todayRevenue");
        assertTrue(todayRevenue > 0);
        
        Integer todayOrders = (Integer) realTimeData.get("todayOrders");
        assertTrue(todayOrders > 0);
        
        Integer activeVisitors = (Integer) realTimeData.get("activeVisitors");
        assertTrue(activeVisitors > 0);
    }

    @Test
    @DisplayName("测试实际AnalyticsServiceImpl的错误处理")
    void testRealAnalyticsServiceErrorHandling() {
        // 测试无效日期范围
        SalesDataResponse invalidResponse = realAnalyticsService.getSalesData("2023-12-31", "2023-01-01", "day");
        assertNotNull(invalidResponse);
        assertFalse(invalidResponse.isSuccess());
        assertEquals("INVALID_DATE_RANGE", invalidResponse.getErrorCode());
        assertEquals("开始日期不能晚于结束日期", invalidResponse.getMessage());
        
        // 测试无效日期格式
        SalesDataResponse invalidFormatResponse = realAnalyticsService.getSalesData("invalid-date", "2023-01-31", "day");
        assertNotNull(invalidFormatResponse);
        assertFalse(invalidFormatResponse.isSuccess());
        assertEquals("PROCESSING_ERROR", invalidFormatResponse.getErrorCode());
        assertTrue(invalidFormatResponse.getMessage().contains("数据处理失败"));
    }

    // 辅助方法：创建测试数据
    private List<DailySalesData> createTestSalesData() {
        List<DailySalesData> data = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            LocalDate date = LocalDate.of(2023, 1, i);
            BigDecimal revenue = BigDecimal.valueOf(1000 + i * 100);
            Integer orders = 10 + i;
            BigDecimal profit = BigDecimal.valueOf(200 + i * 20);
            data.add(new DailySalesData(date, revenue, orders, profit));
        }
        return data;
    }

    private List<DailySalesData> createTrendTestData() {
        List<DailySalesData> data = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            LocalDate date = LocalDate.of(2023, 1, i);
            BigDecimal revenue = BigDecimal.valueOf(1000 + i * 200); // 明显上升趋势
            Integer orders = 10 + i * 2;
            BigDecimal profit = BigDecimal.valueOf(200 + i * 40);
            data.add(new DailySalesData(date, revenue, orders, profit));
        }
        return data;
    }

    private List<DailySalesData> createAnomalyTestData() {
        List<DailySalesData> data = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            LocalDate date = LocalDate.of(2023, 1, i);
            BigDecimal revenue;
            if (i == 5) {
                revenue = BigDecimal.valueOf(10000); // 异常高值
            } else {
                revenue = BigDecimal.valueOf(1000 + i * 100);
            }
            Integer orders = 10 + i;
            BigDecimal profit = BigDecimal.valueOf(200 + i * 20);
            data.add(new DailySalesData(date, revenue, orders, profit));
        }
        return data;
    }

    private List<DailySalesData> createAlertTestData() {
        List<DailySalesData> data = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            LocalDate date = LocalDate.of(2023, 1, i);
            BigDecimal revenue = BigDecimal.valueOf(100); // 异常低收入，触发预警
            Integer orders = 1;
            BigDecimal profit = BigDecimal.valueOf(10);
            data.add(new DailySalesData(date, revenue, orders, profit));
        }
        return data;
    }

    // 测试用的分析服务实现
    private static class TestAnalyticsService {
        
        public SalesDataResponse aggregateSalesData(List<DailySalesData> data, String startDate, String endDate) {
            // 验证日期范围
            if (startDate.compareTo(endDate) > 0) {
                SalesDataResponse errorResponse = new SalesDataResponse();
                errorResponse.setSuccess(false);
                errorResponse.setErrorCode("INVALID_DATE_RANGE");
                errorResponse.setMessage("开始日期不能晚于结束日期");
                return errorResponse;
            }
            
            BigDecimal totalRevenue = BigDecimal.ZERO;
            Integer totalOrders = 0;
            BigDecimal totalProfit = BigDecimal.ZERO;
            
            for (DailySalesData daily : data) {
                if (daily.getRevenue() != null) {
                    totalRevenue = totalRevenue.add(daily.getRevenue());
                }
                if (daily.getOrders() != null) {
                    totalOrders += daily.getOrders();
                }
                if (daily.getProfit() != null) {
                    totalProfit = totalProfit.add(daily.getProfit());
                }
            }
            
            SalesDataResponse response = new SalesDataResponse(
                true,
                startDate + " to " + endDate,
                totalRevenue,
                totalOrders,
                totalProfit
            );
            response.setDailyData(data);
            
            return response;
        }
        
        public TrendAnalysisResult analyzeTrend(List<DailySalesData> data, String metric) {
            TrendAnalysisResult result = new TrendAnalysisResult();
            
            if (data.size() < 2) {
                result.setTrend("stable");
                result.setGrowthRate(0.0);
                result.setMovingAverages(new ArrayList<>());
                return result;
            }
            
            // 计算趋势
            BigDecimal firstValue = getMetricValue(data.get(0), metric);
            BigDecimal lastValue = getMetricValue(data.get(data.size() - 1), metric);
            
            if (lastValue.compareTo(firstValue) > 0) {
                result.setTrend("up");
            } else if (lastValue.compareTo(firstValue) < 0) {
                result.setTrend("down");
            } else {
                result.setTrend("stable");
            }
            
            // 计算增长率
            if (firstValue.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal growth = lastValue.subtract(firstValue)
                    .divide(firstValue, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
                result.setGrowthRate(growth.doubleValue());
            } else {
                result.setGrowthRate(0.0);
            }
            
            // 计算移动平均
            List<BigDecimal> movingAverages = new ArrayList<>();
            int windowSize = 3;
            for (int i = 0; i <= data.size() - windowSize; i++) {
                BigDecimal sum = BigDecimal.ZERO;
                for (int j = i; j < i + windowSize; j++) {
                    sum = sum.add(getMetricValue(data.get(j), metric));
                }
                BigDecimal average = sum.divide(BigDecimal.valueOf(windowSize), 2, BigDecimal.ROUND_HALF_UP);
                movingAverages.add(average);
            }
            result.setMovingAverages(movingAverages);
            
            return result;
        }
        
        public List<AnomalyResult> detectAnomalies(List<DailySalesData> data, String metric, String sensitivity) {
            List<AnomalyResult> anomalies = new ArrayList<>();
            
            if (data.size() < 3) {
                return anomalies;
            }
            
            // 计算平均值和标准差
            BigDecimal sum = BigDecimal.ZERO;
            for (DailySalesData daily : data) {
                sum = sum.add(getMetricValue(daily, metric));
            }
            BigDecimal mean = sum.divide(BigDecimal.valueOf(data.size()), 2, BigDecimal.ROUND_HALF_UP);
            
            // 简化的异常检测：超过平均值2倍的视为异常
            BigDecimal threshold = mean.multiply(BigDecimal.valueOf(2));
            
            for (DailySalesData daily : data) {
                BigDecimal value = getMetricValue(daily, metric);
                if (value.compareTo(threshold) > 0) {
                    AnomalyResult anomaly = new AnomalyResult();
                    anomaly.setDate(daily.getDate().toString());
                    anomaly.setMetric(metric);
                    anomaly.setActualValue(value);
                    anomaly.setExpectedValue(mean);
                    anomaly.setDeviation(value.subtract(mean).doubleValue());
                    anomaly.setSeverity("high");
                    anomaly.setDescription("数值异常偏高");
                    anomalies.add(anomaly);
                }
            }
            
            return anomalies;
        }
        
        public List<AlertResult> checkAlerts(List<DailySalesData> data) {
            List<AlertResult> alerts = new ArrayList<>();
            
            // 检查收入过低预警
            BigDecimal lowRevenueThreshold = BigDecimal.valueOf(500);
            int lowRevenueCount = 0;
            
            for (DailySalesData daily : data) {
                if (daily.getRevenue().compareTo(lowRevenueThreshold) < 0) {
                    lowRevenueCount++;
                }
            }
            
            if (lowRevenueCount >= 3) {
                AlertResult alert = new AlertResult();
                alert.setAlertType("LOW_REVENUE");
                alert.setMessage("连续多日收入低于预期阈值");
                alert.setSeverity("high");
                alert.setTriggeredAt(LocalDate.now().toString());
                alerts.add(alert);
            }
            
            return alerts;
        }
        
        private BigDecimal getMetricValue(DailySalesData data, String metric) {
            switch (metric) {
                case "revenue":
                    return data.getRevenue() != null ? data.getRevenue() : BigDecimal.ZERO;
                case "orders":
                    return BigDecimal.valueOf(data.getOrders() != null ? data.getOrders() : 0);
                case "profit":
                    return data.getProfit() != null ? data.getProfit() : BigDecimal.ZERO;
                default:
                    return BigDecimal.ZERO;
            }
        }
    }

    // 结果类
    static class TrendAnalysisResult {
        private String trend;
        private Double growthRate;
        private List<BigDecimal> movingAverages;

        public String getTrend() { return trend; }
        public void setTrend(String trend) { this.trend = trend; }
        public Double getGrowthRate() { return growthRate; }
        public void setGrowthRate(Double growthRate) { this.growthRate = growthRate; }
        public List<BigDecimal> getMovingAverages() { return movingAverages; }
        public void setMovingAverages(List<BigDecimal> movingAverages) { this.movingAverages = movingAverages; }
    }

    static class AnomalyResult {
        private String date;
        private String metric;
        private BigDecimal actualValue;
        private BigDecimal expectedValue;
        private Double deviation;
        private String severity;
        private String description;

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getMetric() { return metric; }
        public void setMetric(String metric) { this.metric = metric; }
        public BigDecimal getActualValue() { return actualValue; }
        public void setActualValue(BigDecimal actualValue) { this.actualValue = actualValue; }
        public BigDecimal getExpectedValue() { return expectedValue; }
        public void setExpectedValue(BigDecimal expectedValue) { this.expectedValue = expectedValue; }
        public Double getDeviation() { return deviation; }
        public void setDeviation(Double deviation) { this.deviation = deviation; }
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    static class AlertResult {
        private String alertType;
        private String message;
        private String severity;
        private String triggeredAt;

        public String getAlertType() { return alertType; }
        public void setAlertType(String alertType) { this.alertType = alertType; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        public String getTriggeredAt() { return triggeredAt; }
        public void setTriggeredAt(String triggeredAt) { this.triggeredAt = triggeredAt; }
    }
}