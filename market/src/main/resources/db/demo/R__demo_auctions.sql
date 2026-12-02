INSERT IGNORE INTO users (user_id, created_at, updated_at, nickname, user_role)
VALUES (10001, NOW(), NOW(), '치즈마켓 데모', 'USER');

INSERT IGNORE INTO auction
    (auction_id, created_at, updated_at, seller_id, name, description, min_price, category,
     end_date_time, status, like_count, bid_count)
VALUES
    (10001, NOW(), NOW(), 10001, '나이키 에어 조던', '전시용 경매 상품입니다.', 69000,
     'FASHION_AND_CLOTHING', DATE_ADD(NOW(), INTERVAL 180 DAY), 'PROCEEDING', 0, 0),
    (10002, NOW(), NOW(), 10001, '아디다스 슈퍼스타', '전시용 경매 상품입니다.', 45000,
     'FASHION_AND_CLOTHING', DATE_ADD(NOW(), INTERVAL 180 DAY), 'PROCEEDING', 0, 0),
    (10003, NOW(), NOW(), 10001, '뉴발란스 993', '전시용 경매 상품입니다.', 80000,
     'FASHION_AND_CLOTHING', NULL, 'PRE', 0, 0);

INSERT IGNORE INTO image (image_id, auction_id, cdn_path, sequence)
VALUES
    (10001, 10001, '/demo-images/jordan-red.jpeg', 1),
    (10002, 10002, '/demo-images/adidas-superstar.jpeg', 1),
    (10003, 10003, '/demo-images/newbalance-993.jpeg', 1);
