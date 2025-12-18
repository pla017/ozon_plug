package com.ozon.sellerplugin.model;

public enum ProductStatus {
    SCRAPED,        // 已抓取
    ANALYZED,       // 已分析
    READY_TO_LIST,  // 准备铺货
    LISTED,         // 已铺货
    ACTIVE,         // 活跃销售中
    INACTIVE,       // 非活跃
    ERROR           // 错误状态
}