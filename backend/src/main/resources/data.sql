INSERT INTO Boards (code, name, description, book_required, sort_order, active, created_at)
SELECT 'FREE', '교감', '책과 산책, 일상 이야기를 자유롭게 나눠요.', FALSE, 1, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Boards WHERE code = 'FREE');

INSERT INTO Boards (code, name, description, book_required, sort_order, active, created_at)
SELECT 'RECOMMEND', '도서 추천', '함께 읽고 싶은 책을 추천해 주세요.', TRUE, 2, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Boards WHERE code = 'RECOMMEND');

INSERT INTO Boards (code, name, description, book_required, sort_order, active, created_at)
SELECT 'REPORT', '독후감', '읽고 난 마음을 기록해요.', TRUE, 3, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM Boards WHERE code = 'REPORT');
