INSERT INTO user_entity (
    id, account_id, full_name, city, image_link, persist_date, last_redaction_date, nickname, dtype)
VALUES
    (100, 1000, 'Test Full Name', 'Moscow', 'https://example.com/image.jpg', NOW(), NOW(), 'test_nick', 'association'),
    (999, 1999, 'Sender One', 'SPb', NULL, NOW(), NOW(), 'sender_one', 'association'),
    (998, 1998, 'Sender Two', 'Kazan', NULL, NOW(), NOW(), 'sender_two', 'association');

INSERT INTO tag (id, name, description, persist_date)
VALUES (100, 'java', 'Java programming language tag', NOW());

INSERT INTO question (id, title, description, account_id, last_redaction_date, is_deleted, persist_date)
VALUES (101, 'Test Question', 'Content of test question', 100, NOW(), FALSE, NOW());

INSERT INTO question_has_tag (question_id, tag_id) VALUES (101, 100);

INSERT INTO answer (id, html_body, is_helpful, is_deleted, is_deleted_by_moderator,
                    question_id, account_id, persist_date, update_date)
VALUES (102, '<p>Test answer content</p>', TRUE, FALSE, FALSE, 101, 100, NOW(), NOW());

INSERT INTO reputation (id, author_id, sender_id, count, type, persist_date)
VALUES (1001, 100, 999, 50, 1, NOW()),
       (1002, 100, 998, 25, 2, NOW());

INSERT INTO votes_on_answers (id, user_id, answer_id, persist_date, vote_type_answer)
VALUES (1003, 100, 102, NOW(), 'UP'),
       (1004, 100, 102, NOW(), 'UP'),
       (1005, 100, 102, NOW(), 'DOWN');
