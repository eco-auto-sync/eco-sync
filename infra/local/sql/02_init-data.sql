-- EcoSync Initial Data
-- Sample data for local development environment

-- =====================================================
-- Sample Subscriptions
-- =====================================================
INSERT INTO subscriptions (email, calendar_token) VALUES
('user1@example.com', '550e8400-e29b-41d4-a716-446655440001'),
('user2@example.com', '550e8400-e29b-41d4-a716-446655440002');

-- =====================================================
-- Sample Subscription Countries (Phase 1: COUNTRY)
-- =====================================================
INSERT INTO subscription_countries (subscription_id, country_code) VALUES
(1, 'KR'),
(1, 'US'),
(2, 'JP'),
(2, 'US');

-- =====================================================
-- Sample Market Holidays (Phase 1: HOLIDAY)
-- =====================================================
INSERT INTO market_holidays (uid, title, event_date, event_time, country_code, exchange, is_closed) VALUES
('KRX-2026-01-01', '신정', '2026-01-01', NULL, 'KR', 'KRX', true),
('KRX-2026-01-27', '설날 연휴', '2026-01-27', NULL, 'KR', 'KRX', true),
('KRX-2026-01-28', '설날', '2026-01-28', NULL, 'KR', 'KRX', true),
('KRX-2026-01-29', '설날 연휴', '2026-01-29', NULL, 'KR', 'KRX', true),
('NYSE-2026-01-01', "New Year's Day", '2026-01-01', NULL, 'US', 'NYSE', true),
('NYSE-2026-01-20', 'Martin Luther King Jr. Day', '2026-01-20', NULL, 'US', 'NYSE', true),
('NYSE-2026-02-16', "Presidents' Day", '2026-02-16', NULL, 'US', 'NYSE', true);
