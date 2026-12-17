-- 1. Drop foreign key and remove AUTO_INCREMENT so primary keys can be dropped
ALTER TABLE product DROP FOREIGN KEY FK1mtsbur82frn64de7balymq9s;
ALTER TABLE category MODIFY id BIGINT NOT NULL;
ALTER TABLE product MODIFY id BIGINT NOT NULL;

-- 2. Add temporary BINARY(16) columns for the new UUIDs
ALTER TABLE category ADD COLUMN new_id BINARY(16);
ALTER TABLE product ADD COLUMN new_id BINARY(16), ADD COLUMN new_category_id BINARY(16);

-- 3. Populate valid 16-byte UUIDs and remap product -> category relationships
UPDATE category SET new_id = UUID_TO_BIN(UUID());

UPDATE product p
JOIN category c ON p.category_id = c.id
SET p.new_id = UUID_TO_BIN(UUID()),
    p.new_category_id = c.new_id;

-- 4. Drop old BIGINT columns, rename UUID columns, and re-apply keys
ALTER TABLE category
    DROP PRIMARY KEY,
    DROP COLUMN id,
    CHANGE new_id id BINARY(16) NOT NULL,
    ADD PRIMARY KEY (id);

ALTER TABLE product
    DROP PRIMARY KEY,
    DROP INDEX FK1mtsbur82frn64de7balymq9s,
    DROP COLUMN id,
    DROP COLUMN category_id,
    CHANGE new_id id BINARY(16) NOT NULL,
    CHANGE new_category_id category_id BINARY(16),
    ADD PRIMARY KEY (id),
    ADD CONSTRAINT FK1mtsbur82frn64de7balymq9s FOREIGN KEY (category_id) REFERENCES category (id);