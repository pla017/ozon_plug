package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.DailySalesData;
import com.ozon.sellerplugin.dto.SalesDataResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 数据分析服务接口
 * 提供销售数据收集、趋势分析、异常检测和报告生成功能
 */
public interface AnalyticsService {
    
    /**
     * 获取销售数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param granularity 数据粒度 (day, week, month)
     * @return 销售数据响应
     */
    SalesDataResponse getSalesData(String startDate, String endDate, String granularity);
    
    /**
     * 获取关键业务指标
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return KPI数据
     */
    Map<String, Object> getKPIs(String startDate, String endDate);
    
    /**
     * 获取产品表现排行
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param metric 排序指标 (revenue, orders, profit, roi)
     * @param limit 返回数量限制
     * @return 产品排行数据
     */
    List<Map<String, Object>> getTopProducts(String startDate, String endDate, String metric, Integer limit);
    
    /**
     * 获取趋势分析
     * @param metric 分析指标 (revenue, orders, profit)
     * @param period 时间周期 (week, month, quarter)
     * @param periods 周期数量
     * @return 趋势分析结果
     */
    Map<String, Object> getTrendAnalysis(String metric, String period, Integer periods);
    
    /**
     * 导出报告
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param format 导出格式 (excel, pdf)
     * @param sections 包含的部分
     * @return 导出结果
     */
    Map<String, Object> exportReport(String startDate, String endDate, String format, List<String> sections);
    
    /**
     * 获取异常检测结果
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param sensitivity 敏感度 (low, medium, high)
     * @return 异常检测结果
     */
    List<Map<String, Object>> getAnomalies(String startDate, String endDate, String sensitivity);
    
    /**
     * 获取预测数据
     * @param metric 预测指标 (revenue, orders, profit)
     * @param days 预测天数
     * @param confidence 置信度
     * @return 预测结果
     */
    Map<String, Object> getForecast(String metric, Integer days, Double confidence);
    
    /**
     * 获取实时数据
     * @return 实时数据
     */
    Map<String, Object> getRealTimeData();
}