INSERT INTO user_entity (id, account_id, full_name, city, image_link, persist_date, last_redaction_date, nickname, dtype)
VALUES (100, 100, 'Test Full Name', 'Moscow', 'https://example.com/image.jpg', NOW(), NOW(), 'test_nick', 'association');
INSERT INTO tag (id, name, description, persist_date)
VALUES (100, 'java', 'Java programming language tag', NOW());
INSERT INTO question (id, title, description, account_id, last_redaction_date, is_deleted, persist_date)
VALUES (100, 'Test Question', 'Content of test question', 100, NOW(), FALSE, NOW());
INSERT INTO question_has_tag (question_id, tag_id) VALUES (100, 100);
INSERT INTO question_viewed (id, account_id, question_id, persist_date) VALUES (100, 100, 100, NOW());
INSERT INTO answer (id, html_body, is_helpful, is_deleted, is_deleted_by_moderator,
                    question_id, account_id, persist_date, update_date)
VALUES (100, '<p>Test answer</p>', TRUE, FALSE, FALSE, 100, 100, NOW(), NOW());
INSERT INTO reputation (id, author_id, sender_id, count, type, persist_date)
VALUES (100, 100, 100, 50, 1, NOW());
INSERT INTO votes_on_questions (id, user_id, question_id, persist_date, vote_type_question)
VALUES (100, 100, 100, NOW(), 'UP');
