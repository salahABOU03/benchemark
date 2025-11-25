CREATE TABLE category (
  id            BIGSERIAL PRIMARY KEY,
  code          VARCHAR(32) UNIQUE NOT NULL,
  name          VARCHAR(128)       NOT NULL,
  updated_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE item (
  id            BIGSERIAL PRIMARY KEY,
  sku           VARCHAR(64) UNIQUE NOT NULL,
  name          VARCHAR(128)       NOT NULL,
  price         NUMERIC(10,2)      NOT NULL,
  stock         INT                NOT NULL,
  category_id   BIGINT             NOT NULL REFERENCES category(id),
  updated_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_item_category   ON item(category_id);
CREATE INDEX idx_item_updated_at ON item(updated_at);

-- Insert sample data: 2000 categories
INSERT INTO category (code, name)
SELECT 'CAT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 4, '0'), 'Category ' || ROW_NUMBER() OVER ()
FROM generate_series(1, 2000);

-- Insert sample data: ~100,000 items, distributed across categories
INSERT INTO item (sku, name, price, stock, category_id)
SELECT
  'SKU' || LPAD(ROW_NUMBER() OVER ()::TEXT, 6, '0'),
  'Item ' || ROW_NUMBER() OVER (),
  (RANDOM() * 1000 + 10)::NUMERIC(10,2),
  (RANDOM() * 1000 + 1)::INT,
  (RANDOM() * 1999 + 1)::BIGINT
FROM generate_series(1, 100000);
