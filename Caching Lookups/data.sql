-- Insert sample configuration data
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('max_order_amount', '10000', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('tax_rate', '0.15', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('shipping_cost', '5.99', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('discount_threshold', '100', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('free_shipping_threshold', '50', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('max_items_per_order', '20', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('default_currency', 'USD', CURRENT_TIMESTAMP);
INSERT INTO configurations (config_key, config_value, updated_at) VALUES ('support_email', 'support@example.com', CURRENT_TIMESTAMP);