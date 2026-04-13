-- 1. Insert Users (Matches your 'users' table)
-- Note: is_admin is an INT (0 or 1)
INSERT INTO users (name, email, password, is_admin)
VALUES ('John Doe', 'test@example.com', 'password123', 0);

INSERT INTO users (name, email, password, is_admin)
VALUES ('Admin User', 'admin@foodorder.com', 'admin123', 1);

-- 2. Insert Categories (Matches 'food_categories')
INSERT INTO food_categories (name) VALUES ('Biryani');
INSERT INTO food_categories (name) VALUES ('Pizza');
INSERT INTO food_categories (name) VALUES ('Burgers');

-- 3. Insert Food Items (Matches 'food_items')
-- Mapping to category_id 1 (Biryani), 2 (Pizza), 3 (Burgers)
INSERT INTO food_items (category_id, name, description, price)
VALUES (1, 'Chicken Biryani', 'Spicy chicken with basmati rice', 250.00);

INSERT INTO food_items (category_id, name, description, price)
VALUES (2, 'Pepperoni Pizza', 'Beef pepperoni with mozzarella', 450.00);

INSERT INTO food_items (category_id, name, description, price)
VALUES (3, 'Classic Cheeseburger', 'Juicy patty with cheddar cheese', 180.00);

-- 4. Insert Kitchens (Matches 'kitchens')
INSERT INTO kitchens (name, is_active) VALUES ('Main Kitchen', TRUE);
INSERT INTO kitchens (name, is_active) VALUES ('Annex Kitchen', FALSE);