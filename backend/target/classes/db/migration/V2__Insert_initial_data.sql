-- 插入示例商品数据
INSERT INTO products (title, description, price, category, image_url, potential_score, scraped_at, status) VALUES
('智能手机保护壳', '高质量TPU材质，全面保护您的手机', 29.99, '手机配件', 'https://example.com/phone-case.jpg', 85.5, NOW(), 'ANALYZED'),
('无线蓝牙耳机', '高音质立体声，长续航时间', 89.99, '电子产品', 'https://example.com/bluetooth-earphones.jpg', 92.3, NOW(), 'READY_TO_LIST'),
('运动水杯', '不锈钢保温杯，适合运动和日常使用', 19.99, '运动用品', 'https://example.com/water-bottle.jpg', 78.2, NOW(), 'SCRAPED'),
('LED台灯', '护眼台灯，可调节亮度和色温', 45.99, '家居用品', 'https://example.com/led-lamp.jpg', 88.7, NOW(), 'ANALYZED'),
('笔记本电脑支架', '铝合金材质，可调节高度和角度', 35.99, '电脑配件', 'https://example.com/laptop-stand.jpg', 81.4, NOW(), 'READY_TO_LIST');

-- 插入定价策略数据
INSERT INTO pricing_strategies (product_id, min_price, max_price, min_profit_margin, rule, auto_update) VALUES
(1, 25.00, 40.00, 0.3000, 'COMPETITIVE', TRUE),
(2, 75.00, 120.00, 0.2500, 'DYNAMIC', TRUE),
(3, 15.00, 30.00, 0.3500, 'MARGIN_BASED', FALSE),
(4, 35.00, 60.00, 0.2800, 'COMPETITIVE', TRUE),
(5, 28.00, 50.00, 0.3200, 'DYNAMIC', TRUE);

-- 插入广告活动数据
INSERT INTO ad_campaigns (name, budget, start_date, end_date, status) VALUES
('春季促销活动', 1000.00, '2024-03-01', '2024-03-31', 'ACTIVE'),
('新品推广', 500.00, '2024-02-15', '2024-04-15', 'ACTIVE'),
('清仓特卖', 300.00, '2024-01-01', '2024-01-31', 'COMPLETED'),
('夏季大促', 1500.00, '2024-06-01', '2024-08-31', 'DRAFT');

-- 插入广告关键词数据
INSERT INTO ad_keywords (campaign_id, keyword, bid, status) VALUES
(1, '手机壳', 2.50, 'ACTIVE'),
(1, '保护套', 2.20, 'ACTIVE'),
(1, '手机配件', 1.80, 'ACTIVE'),
(2, '蓝牙耳机', 3.50, 'ACTIVE'),
(2, '无线耳机', 3.20, 'ACTIVE'),
(2, '运动耳机', 2.80, 'PAUSED'),
(3, '台灯', 1.50, 'ACTIVE'),
(3, 'LED灯', 1.30, 'ACTIVE'),
(4, '电脑支架', 2.00, 'ACTIVE'),
(4, '笔记本配件', 1.70, 'ACTIVE');

-- 插入价格历史数据
INSERT INTO price_history (product_id, old_price, new_price, change_reason, changed_at) VALUES
(1, 32.99, 29.99, '竞争对手降价调整', '2024-02-10 10:30:00'),
(2, 95.99, 89.99, '促销活动价格', '2024-02-12 14:20:00'),
(4, 49.99, 45.99, '库存清理', '2024-02-08 09:15:00');

-- 插入抓取日志数据
INSERT INTO scraping_logs (source_url, products_found, products_saved, started_at, completed_at, status, error_message) VALUES
('https://example-source1.com', 150, 145, '2024-02-15 08:00:00', '2024-02-15 08:45:00', 'COMPLETED', NULL),
('https://example-source2.com', 200, 195, '2024-02-14 10:00:00', '2024-02-14 11:20:00', 'COMPLETED', NULL),
('https://example-source3.com', 80, 0, '2024-02-13 15:00:00', '2024-02-13 15:05:00', 'FAILED', '网站反爬虫机制阻止访问');

-- 插入销售数据
INSERT INTO sales_data (product_id, order_count, revenue, profit, date_recorded) VALUES
(1, 25, 749.75, 224.93, '2024-02-14'),
(2, 12, 1079.88, 269.97, '2024-02-14'),
(3, 18, 359.82, 125.94, '2024-02-14'),
(4, 8, 367.92, 103.02, '2024-02-14'),
(5, 15, 539.85, 172.75, '2024-02-14'),
(1, 30, 899.70, 269.91, '2024-02-15'),
(2, 15, 1349.85, 337.46, '2024-02-15'),
(3, 22, 439.78, 153.92, '2024-02-15');