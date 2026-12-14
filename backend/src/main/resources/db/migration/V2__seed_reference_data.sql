INSERT IGNORE INTO cities (name, state, active, created_at, updated_at) VALUES
('Hyderabad', 'Telangana', TRUE, NOW(6), NOW(6)),
('Bengaluru', 'Karnataka', TRUE, NOW(6), NOW(6)),
('Mumbai', 'Maharashtra', TRUE, NOW(6), NOW(6)),
('Delhi', 'Delhi NCR', TRUE, NOW(6), NOW(6)),
('Chennai', 'Tamil Nadu', TRUE, NOW(6), NOW(6)),
('Pune', 'Maharashtra', TRUE, NOW(6), NOW(6));

INSERT IGNORE INTO coupons (code, description, discount_type, discount_value, min_order_amount, max_discount_amount, valid_from, valid_until, usage_limit, used_count, active, created_at, updated_at) VALUES
('CINE10', '10% off on bookings above Rs. 300 (up to Rs. 150)', 'PERCENTAGE', 10.00, 300.00, 150.00, DATE_SUB(NOW(6), INTERVAL 1 DAY), DATE_ADD(NOW(6), INTERVAL 365 DAY), 5000, 0, TRUE, NOW(6), NOW(6)),
('FIRST50', 'Flat Rs. 50 off on orders above Rs. 200', 'FLAT', 50.00, 200.00, 50.00, DATE_SUB(NOW(6), INTERVAL 1 DAY), DATE_ADD(NOW(6), INTERVAL 365 DAY), 5000, 0, TRUE, NOW(6), NOW(6)),
('MOVIE20', '20% off on weekend & combo bookings above Rs. 500 (up to Rs. 250)', 'PERCENTAGE', 20.00, 500.00, 250.00, DATE_SUB(NOW(6), INTERVAL 1 DAY), DATE_ADD(NOW(6), INTERVAL 365 DAY), 2000, 0, TRUE, NOW(6), NOW(6));

INSERT IGNORE INTO food_items (name, category, description, image_url, price, available, is_veg, created_at, updated_at) VALUES
('Classic Salted Popcorn (Large)', 'POPCORN', 'Freshly popped golden theatre corn tossed with gourmet sea salt.', '/images/food/popcorn-salted.svg', 240.00, TRUE, TRUE, NOW(6), NOW(6)),
('Caramel Cheese Mix Popcorn', 'POPCORN', 'Sweet crunchy caramel glazed popcorn paired with rich cheddar dust.', '/images/food/popcorn-caramel.svg', 290.00, TRUE, TRUE, NOW(6), NOW(6)),
('Peri-Peri Butter Popcorn', 'POPCORN', 'Zesty spicy peri-peri dusted theatre popcorn with warm melted butter.', '/images/food/popcorn-peri.svg', 270.00, TRUE, TRUE, NOW(6), NOW(6)),
('Chilled Cola Fizz (650ml)', 'BEVERAGES', 'Ice-cold fountain cola served in a spill-proof cinema cup.', '/images/food/cola.svg', 160.00, TRUE, TRUE, NOW(6), NOW(6)),
('Belgian Cold Coffee', 'BEVERAGES', 'Creamy slow-brewed iced coffee topped with dark cocoa swirl.', '/images/food/cold-coffee.svg', 210.00, TRUE, TRUE, NOW(6), NOW(6)),
('Loaded Jalapeno Nachos', 'SNACKS', 'Crispy corn tortilla chips with warm nacho cheese dip and salsa.', '/images/food/nachos.svg', 260.00, TRUE, TRUE, NOW(6), NOW(6)),
('Crispy Veg Paneer Sliders (2 Pcs)', 'SNACKS', 'Toasted brioche mini burgers with spiced paneer patty and mint mayo.', '/images/food/sliders.svg', 280.00, TRUE, TRUE, NOW(6), NOW(6)),
('Blockbuster Couple Combo', 'COMBOS', '1 Large Caramel Cheese Popcorn + 2 Chilled Cola Fizz (650ml) + Loaded Nachos.', '/images/food/combo-couple.svg', 620.00, TRUE, TRUE, NOW(6), NOW(6)),
('Solo Cinema Saver Combo', 'COMBOS', '1 Medium Salted Popcorn + 1 Chilled Cola Fizz (650ml).', '/images/food/combo-solo.svg', 340.00, TRUE, TRUE, NOW(6), NOW(6));
