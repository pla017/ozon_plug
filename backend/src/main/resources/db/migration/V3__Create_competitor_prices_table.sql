-- 创建竞争对手价格表
CREATE TABLE competitor_prices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    competitor_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    product_url VARCHAR(1000),
    scraped_at DATETIME NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    
    INDEX idx_product_id (product_id),
    INDEX idx_competitor_name (competitor_name),
    INDEX idx_scraped_at (scraped_at),
    INDEX idx_available (available)
);