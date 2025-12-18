-- 创建商品表
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(100) NOT NULL,
    image_url VARCHAR(1000),
    potential_score DECIMAL(5,2),
    scraped_at DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_potential_score (potential_score),
    INDEX idx_scraped_at (scraped_at)
);

-- 创建定价策略表
CREATE TABLE pricing_strategies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    min_price DECIMAL(10,2) NOT NULL,
    max_price DECIMAL(10,2) NOT NULL,
    min_profit_margin DECIMAL(5,4) NOT NULL,
    rule VARCHAR(20) NOT NULL,
    auto_update BOOLEAN NOT NULL DEFAULT TRUE,
    
    UNIQUE KEY uk_product_id (product_id),
    INDEX idx_rule (rule),
    INDEX idx_auto_update (auto_update)
);

-- 创建广告活动表
CREATE TABLE ad_campaigns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    budget DECIMAL(10,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    status VARCHAR(20) NOT NULL,
    
    INDEX idx_status (status),
    INDEX idx_start_date (start_date),
    INDEX idx_end_date (end_date)
);

-- 创建广告关键词表
CREATE TABLE ad_keywords (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campaign_id BIGINT NOT NULL,
    keyword VARCHAR(100) NOT NULL,
    bid DECIMAL(8,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    
    FOREIGN KEY (campaign_id) REFERENCES ad_campaigns(id) ON DELETE CASCADE,
    INDEX idx_campaign_id (campaign_id),
    INDEX idx_status (status),
    INDEX idx_keyword (keyword)
);

-- 创建价格历史表（用于记录价格变更）
CREATE TABLE price_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    old_price DECIMAL(10,2),
    new_price DECIMAL(10,2) NOT NULL,
    change_reason VARCHAR(200),
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_product_id (product_id),
    INDEX idx_changed_at (changed_at)
);

-- 创建抓取日志表
CREATE TABLE scraping_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_url VARCHAR(1000),
    products_found INT DEFAULT 0,
    products_saved INT DEFAULT 0,
    started_at DATETIME NOT NULL,
    completed_at DATETIME,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    
    INDEX idx_status (status),
    INDEX idx_started_at (started_at)
);

-- 创建销售数据表
CREATE TABLE sales_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    order_count INT NOT NULL DEFAULT 0,
    revenue DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    profit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    date_recorded DATE NOT NULL,
    
    INDEX idx_product_id (product_id),
    INDEX idx_date_recorded (date_recorded),
    UNIQUE KEY uk_product_date (product_id, date_recorded)
);