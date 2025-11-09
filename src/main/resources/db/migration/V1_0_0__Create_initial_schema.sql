-- V1_0_0__Create_initial_schema.sql
-- Flyway migration to create the initial database schema for the marketplace application.
-- All ID fields use UUID data type for better uniqueness and distributed system compatibility.

-- Table: products
CREATE TABLE products (
    product_id UUID PRIMARY KEY,
    product_category_name VARCHAR(255),
    product_name_length INT,
    product_description_length INT,
    product_photos_qty INT,
    product_weight_g INT,
    product_length_cm INT,
    product_height_cm INT,
    product_width_cm INT
);

-- Table: product_category_name_translation
CREATE TABLE product_category_name_translation (
    product_category_name VARCHAR(255) PRIMARY KEY,
    product_category_name_english VARCHAR(255)
);

-- Table: orders
CREATE TABLE orders (
    order_id UUID PRIMARY KEY,
    customer_id UUID,
    order_purchase_timestamp TIMESTAMP,
    order_status VARCHAR(50),
    order_approved_at TIMESTAMP,
    order_delivered_carrier_date TIMESTAMP,
    order_delivered_customer_date TIMESTAMP,
    order_estimated_delivery_date TIMESTAMP
);

-- Table: order_payments
CREATE TABLE order_payments (
    order_id UUID,
    payment_sequential INT,
    payment_type VARCHAR(50),
    payment_installments INT,
    payment_value DECIMAL(10, 2),
    PRIMARY KEY (order_id, payment_sequential),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

-- Table: customers
CREATE TABLE customers (
    customer_id UUID PRIMARY KEY,
    customer_unique_id VARCHAR(255),
    customer_zip_code_prefix VARCHAR(10),
    customer_city VARCHAR(255),
    customer_state VARCHAR(50)
);

-- Table: order_items
CREATE TABLE order_items (
    order_id UUID,
    order_item_id INT,
    product_id UUID,
    seller_id UUID,
    shipping_limit_date TIMESTAMP,
    price DECIMAL(10, 2),
    freight_value DECIMAL(10, 2),
    PRIMARY KEY (order_id, order_item_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Table: sellers
CREATE TABLE sellers (
    seller_id UUID PRIMARY KEY,
    seller_zip_code_prefix VARCHAR(10),
    seller_city VARCHAR(255),
    seller_state VARCHAR(50)
);

-- Adding the missing foreign key for order_items to sellers
ALTER TABLE order_items
ADD CONSTRAINT fk_seller_id
FOREIGN KEY (seller_id) REFERENCES sellers(seller_id);

-- Table: order_reviews
CREATE TABLE order_reviews (
    review_id UUID PRIMARY KEY,
    order_id UUID,
    review_score INT,
    review_comment_title VARCHAR(255),
    review_comment_message TEXT,
    review_creation_date TIMESTAMP,
    review_answer_timestamp TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

-- Table: geolocation
CREATE TABLE geolocation (
    geolocation_zip_code_prefix VARCHAR(10),
    geolocation_lat DECIMAL(10, 8),
    geolocation_lng DECIMAL(11, 8),
    geolocation_city VARCHAR(255),
    geolocation_state VARCHAR(50),
    -- Composite primary key added to match JPA @IdClass entity definition
    PRIMARY KEY (geolocation_zip_code_prefix, geolocation_lat, geolocation_lng)
);

-- Table: leads_qualified
CREATE TABLE leads_qualified (
    mql_id UUID PRIMARY KEY,
    first_contact_date TIMESTAMP,
    landing_page_id VARCHAR(255),
    origin VARCHAR(255)
);

-- Table: leads_closed
CREATE TABLE leads_closed (
    mql_id UUID PRIMARY KEY,
    seller_id UUID,
    sdr_id VARCHAR(255),
    sr_id VARCHAR(255),
    won_date TIMESTAMP,
    business_segment VARCHAR(255),
    lead_type VARCHAR(255),
    lead_behaviour_profile VARCHAR(255),
    has_company BOOLEAN,
    has_gtin BOOLEAN,
    average_stock INT,
    business_type VARCHAR(255),
    declared_product_catalog_size INT,
    declared_monthly_revenue DECIMAL(10, 2),
    FOREIGN KEY (mql_id) REFERENCES leads_qualified(mql_id),
    FOREIGN KEY (seller_id) REFERENCES sellers(seller_id)
);

-- Adding Foreign Keys to 'orders' and 'customers'
ALTER TABLE orders
ADD CONSTRAINT fk_customer_id
FOREIGN KEY (customer_id) REFERENCES customers(customer_id);

-- Adding Foreign Key for product_category_name in 'products' to 'product_category_name_translation'
ALTER TABLE products
ADD CONSTRAINT fk_product_category_name
FOREIGN KEY (product_category_name) REFERENCES product_category_name_translation(product_category_name);

-- Create indexes for optimal performance with UUID columns
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_id ON order_items(product_id);
CREATE INDEX idx_order_items_seller_id ON order_items(seller_id);
CREATE INDEX idx_order_payments_order_id ON order_payments(order_id);
CREATE INDEX idx_order_reviews_order_id ON order_reviews(order_id);
CREATE INDEX idx_leads_closed_mql_id ON leads_closed(mql_id);
CREATE INDEX idx_leads_closed_seller_id ON leads_closed(seller_id);

-- Additional indexes for common query patterns
CREATE INDEX idx_orders_status ON orders(order_status);
CREATE INDEX idx_orders_purchase_timestamp ON orders(order_purchase_timestamp);
CREATE INDEX idx_customers_state ON customers(customer_state);
CREATE INDEX idx_customers_city ON customers(customer_city);
CREATE INDEX idx_sellers_state ON sellers(seller_state);
CREATE INDEX idx_sellers_city ON sellers(seller_city);
CREATE INDEX idx_products_category ON products(product_category_name);
CREATE INDEX idx_products_weight ON products(product_weight_g);
CREATE INDEX idx_order_items_price ON order_items(price);
CREATE INDEX idx_order_reviews_score ON order_reviews(review_score);