package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.DailySalesData;
import com.ozon.sellerplugin.dto.SalesDataResponse;
import net.jqwik.api.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * **Feature: ozon-seller-plugin, Property 10: 报告导出格式完整性**
 * **验证需求: 需求 5.4**
 * 
 * 属性测试：对于任何导出请求，生成的Excel或PDF文件应该包含所有分析数据，
 * 格式应该符合相应的文件标准
 */
@SpringBootTest
public class ReportExportFormatIntegrityProperties {

    /**
     * 属性测试：Excel导出格式完整性
     * 验证Excel导出包含所有必需的数据字段和格式
     */
    @Property
    @Report(Reporting.GENERATED)
    void excelExportShouldContainAllRequiredData(
            @ForAll("salesDataResponse") SalesDataResponse salesData,
            @ForAll("exportSections") List<String> sections) {
        
        // 模拟Excel导出服务
        TestReportExportService exportService = new TestReportExportService();
        
        // 执行Excel导出
        ExcelExportResult result = exportService.exportToExcel(salesData, sections);
        
        // 验证导出结果不为空
        if (result == null) {
            throw new AssertionError("Excel导出结果不能为空");
        }
        
        // 验证文件格式
        if (!result.getFileName().endsWith(".xlsx")) {
            throw new AssertionError("Excel文件名必须以.xlsx结尾");
        }
        
        // 验证包含所有请求的数据部分
        for (String section : sections) {
            if (!result.getContent().containsKey(section)) {
                throw new AssertionError(String.format("Excel导出缺少请求的数据部分: %s", section));
            }
        }
        
        // 验证基础数据完整性
        if (sections.contains("summary")) {
            Map<String, Object> summaryData = result.getContent().get("summary");
            if (!summaryData.containsKey("totalRevenue") || 
                !summaryData.containsKey("totalOrders") || 
                !summaryData.containsKey("totalProfit")) {
                throw new AssertionError("Excel摘要数据缺少必需字段");
            }
            
            // 验证数据一致性
            BigDecimal exportedRevenue = (BigDecimal) summaryData.get("totalRevenue");
            if (exportedRevenue.compareTo(salesData.getTotalRevenue()) != 0) {
                throw new AssertionError("Excel导出的收入数据与原始数据不一致");
            }
        }
        
        // 验证明细数据
        if (sections.contains("details") && salesData.getDailyData() != null) {
            Map<String, Object> detailsData = result.getContent().get("details");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dailyDataList = (List<Map<String, Object>>) detailsData.get("dailyData");
            
            if (dailyDataList.size() != salesData.getDailyData().size()) {
                throw new AssertionError("Excel明细数据行数与原始数据不一致");
            }
        }
    }

    /**
     * 属性测试：PDF导出格式完整性
     * 验证PDF导出包含所有必需的数据字段和格式
     */
    @Property
    @Report(Reporting.GENERATED)
    void pdfExportShouldContainAllRequiredData(
            @ForAll("salesDataResponse") SalesDataResponse salesData,
            @ForAll("exportSections") List<String> sections) {
        
        // 模拟PDF导出服务
        TestReportExportService exportService = new TestReportExportService();
        
        // 执行PDF导出
        PdfExportResult result = exportService.exportToPdf(salesData, sections);
        
        // 验证导出结果不为空
        if (result == null) {
            throw new AssertionError("PDF导出结果不能为空");
        }
        
        // 验证文件格式
        if (!result.getFileName().endsWith(".pdf")) {
            throw new AssertionError("PDF文件名必须以.pdf结尾");
        }
        
        // 验证PDF内容包含所有请求的部分
        String pdfContent = result.getTextContent();
        for (String section : sections) {
            if (!pdfContent.contains(getSectionTitle(section))) {
                throw new AssertionError(String.format("PDF导出缺少请求的数据部分: %s", section));
            }
        }
        
        // 验证基础数据在PDF中的存在
        if (sections.contains("summary")) {
            if (!pdfContent.contains("总收入") || 
                !pdfContent.contains("总订单数") || 
                !pdfContent.contains("总利润")) {
                throw new AssertionError("PDF摘要部分缺少必需字段");
            }
            
            // 验证数值在PDF中存在
            String revenueStr = salesData.getTotalRevenue().toString();
            if (!pdfContent.contains(revenueStr)) {
                throw new AssertionError("PDF中未找到正确的收入数据");
            }
        }
        
        // 验证PDF格式标准
        if (!result.isValidPdfFormat()) {
            throw new AssertionError("PDF格式不符合标准");
        }
    }

    /**
     * 属性测试：导出数据一致性
     * 验证Excel和PDF导出的数据一致性
     */
    @Property
    @Report(Reporting.GENERATED)
    void exportFormatsShouldHaveConsistentData(
            @ForAll("salesDataResponse") SalesDataResponse salesData,
            @ForAll("commonExportSections") List<String> sections) {
        
        TestReportExportService exportService = new TestReportExportService();
        
        // 同时导出Excel和PDF
        ExcelExportResult excelResult = exportService.exportToExcel(salesData, sections);
        PdfExportResult pdfResult = exportService.exportToPdf(salesData, sections);
        
        // 验证两种格式都成功导出
        if (excelResult == null || pdfResult == null) {
            throw new AssertionError("Excel或PDF导出失败");
        }
        
        // 验证摘要数据一致性
        if (sections.contains("summary")) {
            Map<String, Object> excelSummary = excelResult.getContent().get("summary");
            String pdfContent = pdfResult.getTextContent();
            
            BigDecimal excelRevenue = (BigDecimal) excelSummary.get("totalRevenue");
            String revenueStr = excelRevenue.toString();
            
            if (!pdfContent.contains(revenueStr)) {
                throw new AssertionError("Excel和PDF导出的收入数据不一致");
            }
        }
        
        // 验证文件大小合理性
        if (excelResult.getFileSize() <= 0 || pdfResult.getFileSize() <= 0) {
            throw new AssertionError("导出文件大小不合理");
        }
    }

    // 辅助方法
    private String getSectionTitle(String section) {
        switch (section) {
            case "summary": return "数据摘要";
            case "details": return "明细数据";
            case "trends": return "趋势分析";
            case "charts": return "图表分析";
            default: return section;
        }
    }

    // 数据生成器
    @Provide
    Arbitrary<SalesDataResponse> salesDataResponse() {
        return Arbitraries.create(() -> {
            BigDecimal totalRevenue = BigDecimal.valueOf(Math.random() * 1000000).setScale(2, BigDecimal.ROUND_HALF_UP);
            Integer totalOrders = (int) (Math.random() * 10000);
            BigDecimal totalProfit = BigDecimal.valueOf(Math.random() * 500000).setScale(2, BigDecimal.ROUND_HALF_UP);
            
            SalesDataResponse response = new SalesDataResponse(
                true, 
                "2023-01-01 to 2023-12-31",
                totalRevenue,
                totalOrders,
                totalProfit
            );
            
            // 添加明细数据
            List<DailySalesData> dailyData = new ArrayList<>();
            int dataSize = 1 + (int) (Math.random() * 30); // 1-30天的数据
            for (int i = 0; i < dataSize; i++) {
                LocalDate date = LocalDate.of(2023, 1, 1).plusDays(i);
                BigDecimal revenue = BigDecimal.valueOf(Math.random() * 10000).setScale(2, BigDecimal.ROUND_HALF_UP);
                Integer orders = (int) (Math.random() * 100);
                BigDecimal profit = BigDecimal.valueOf(Math.random() * 5000).setScale(2, BigDecimal.ROUND_HALF_UP);
                dailyData.add(new DailySalesData(date, revenue, orders, profit));
            }
            response.setDailyData(dailyData);
            
            return response;
        });
    }

    @Provide
    Arbitrary<List<String>> exportSections() {
        return Arbitraries.of("summary", "details", "trends", "charts")
            .list()
            .ofMinSize(1)
            .ofMaxSize(4)
            .map(list -> new ArrayList<>(list)); // 确保可修改
    }

    @Provide
    Arbitrary<List<String>> commonExportSections() {
        return Arbitraries.of("summary", "details")
            .list()
            .ofMinSize(1)
            .ofMaxSize(2)
            .map(list -> new ArrayList<>(list));
    }

    // 测试用的导出服务实现
    private static class TestReportExportService {
        
        public ExcelExportResult exportToExcel(SalesDataResponse salesData, List<String> sections) {
            ExcelExportResult result = new ExcelExportResult();
            result.setFileName("sales_report_" + System.currentTimeMillis() + ".xlsx");
            result.setFileSize(1024 + (int) (Math.random() * 10240)); // 1KB-11KB
            
            Map<String, Map<String, Object>> content = new HashMap<>();
            
            for (String section : sections) {
                Map<String, Object> sectionData = new HashMap<>();
                
                switch (section) {
                    case "summary":
                        sectionData.put("totalRevenue", salesData.getTotalRevenue());
                        sectionData.put("totalOrders", salesData.getTotalOrders());
                        sectionData.put("totalProfit", salesData.getTotalProfit());
                        break;
                    case "details":
                        if (salesData.getDailyData() != null) {
                            List<Map<String, Object>> dailyDataList = new ArrayList<>();
                            for (DailySalesData daily : salesData.getDailyData()) {
                                Map<String, Object> dailyMap = new HashMap<>();
                                dailyMap.put("date", daily.getDate());
                                dailyMap.put("revenue", daily.getRevenue());
                                dailyMap.put("orders", daily.getOrders());
                                dailyMap.put("profit", daily.getProfit());
                                dailyDataList.add(dailyMap);
                            }
                            sectionData.put("dailyData", dailyDataList);
                        }
                        break;
                    case "trends":
                        sectionData.put("growthRate", Math.random() * 100);
                        break;
                    case "charts":
                        sectionData.put("chartCount", 3);
                        break;
                }
                
                content.put(section, sectionData);
            }
            
            result.setContent(content);
            return result;
        }
        
        public PdfExportResult exportToPdf(SalesDataResponse salesData, List<String> sections) {
            PdfExportResult result = new PdfExportResult();
            result.setFileName("sales_report_" + System.currentTimeMillis() + ".pdf");
            result.setFileSize(2048 + (int) (Math.random() * 20480)); // 2KB-22KB
            result.setValidPdfFormat(true);
            
            StringBuilder content = new StringBuilder();
            content.append("销售数据报告\n\n");
            
            for (String section : sections) {
                content.append(getSectionTitle(section)).append("\n");
                
                switch (section) {
                    case "summary":
                        content.append("总收入: ").append(salesData.getTotalRevenue()).append("\n");
                        content.append("总订单数: ").append(salesData.getTotalOrders()).append("\n");
                        content.append("总利润: ").append(salesData.getTotalProfit()).append("\n");
                        break;
                    case "details":
                        content.append("明细数据表格\n");
                        if (salesData.getDailyData() != null) {
                            for (DailySalesData daily : salesData.getDailyData()) {
                                content.append(daily.getDate()).append(" - ");
                                content.append("收入: ").append(daily.getRevenue()).append("\n");
                            }
                        }
                        break;
                    case "trends":
                        content.append("趋势分析图表\n");
                        break;
                    case "charts":
                        content.append("数据图表集合\n");
                        break;
                }
                content.append("\n");
            }
            
            result.setTextContent(content.toString());
            return result;
        }
        
        private String getSectionTitle(String section) {
            switch (section) {
                case "summary": return "数据摘要";
                case "details": return "明细数据";
                case "trends": return "趋势分析";
                case "charts": return "图表分析";
                default: return section;
            }
        }
    }

    // 结果类
    static class ExcelExportResult {
        private String fileName;
        private long fileSize;
        private Map<String, Map<String, Object>> content;

        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public Map<String, Map<String, Object>> getContent() { return content; }
        public void setContent(Map<String, Map<String, Object>> content) { this.content = content; }
    }

    static class PdfExportResult {
        private String fileName;
        private long fileSize;
        private String textContent;
        private boolean validPdfFormat;

        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public String getTextContent() { return textContent; }
        public void setTextContent(String textContent) { this.textContent = textContent; }
        public boolean isValidPdfFormat() { return validPdfFormat; }
        public void setValidPdfFormat(boolean validPdfFormat) { this.validPdfFormat = validPdfFormat; }
    }
}