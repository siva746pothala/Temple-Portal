CREATE TABLE temple_settings (
    setting_key VARCHAR(60) PRIMARY KEY,
    setting_value TEXT NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

INSERT INTO temple_settings (setting_key, setting_value) VALUES
('temple_name', 'Sri Venkateswara Temple'),
('temple_tagline', 'Seek blessings, find peace.'),
('temple_address', 'Temple Road, Hyderabad, Telangana'),
('temple_phone', '+91 40 2345 6789'),
('hero_bg_filename', '');

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE darshan_timings (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    schedule_text VARCHAR(100) NOT NULL,
    status_label VARCHAR(30) NOT NULL DEFAULT 'Open',
    display_order INT NOT NULL DEFAULT 1
);

CREATE TABLE temple_offerings (
    id BIGSERIAL PRIMARY KEY,
    offering_type VARCHAR(20) NOT NULL CHECK (offering_type IN ('SEVA', 'HOMA', 'POOJA')),
    name VARCHAR(120) NOT NULL,
    description TEXT,
    schedule_time VARCHAR(60) NOT NULL,
    amount_inr INT NOT NULL CHECK (amount_inr >= 0),
    image_filename VARCHAR(255) NOT NULL DEFAULT '',
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE room_types (
    id BIGSERIAL PRIMARY KEY,
    room_name VARCHAR(100) NOT NULL,
    description TEXT,
    capacity INT NOT NULL CHECK (capacity > 0),
    tariff_per_day_inr INT NOT NULL CHECK (tariff_per_day_inr >= 0),
    total_rooms INT NOT NULL CHECK (total_rooms >= 0),
    image_filename VARCHAR(255) NOT NULL DEFAULT '',
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE receipts (
    id BIGSERIAL PRIMARY KEY,
    receipt_number VARCHAR(32) NOT NULL UNIQUE,
    access_token VARCHAR(64) NOT NULL UNIQUE,
    category VARCHAR(20) NOT NULL CHECK (category IN ('SEVA', 'HOMA', 'DONATION', 'ROOM')),
    reference_item_name VARCHAR(150) NOT NULL,
    devotee_name VARCHAR(120) NOT NULL,
    gotra VARCHAR(80),
    devotee_phone VARCHAR(20) NOT NULL,
    scheduled_date DATE,
    amount_inr INT NOT NULL CHECK (amount_inr > 0),
    payment_mode VARCHAR(30) NOT NULL DEFAULT 'COUNTER_CASH',
    payment_ref VARCHAR(100),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE room_bookings (
    id BIGSERIAL PRIMARY KEY,
    room_type_id BIGINT NOT NULL REFERENCES room_types(id),
    devotee_name VARCHAR(120) NOT NULL,
    devotee_phone VARCHAR(20) NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    num_rooms INT NOT NULL CHECK (num_rooms > 0),
    total_amount_inr INT NOT NULL CHECK (total_amount_inr > 0),
    receipt_id BIGINT NOT NULL REFERENCES receipts(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CHECK (check_out_date > check_in_date)
);

CREATE TABLE gallery_photos (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    category VARCHAR(40) NOT NULL DEFAULT 'TEMPLE',
    image_filename VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE admin_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_ADMIN',
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO darshan_timings (title, schedule_text, status_label, display_order) VALUES
('Dharma Darshan', '6:00 AM - 1:00 PM', 'Open', 1),
('Special Darshan', '2:00 PM - 6:00 PM', 'Open', 2),
('Sarva Darshan', '7:00 PM - 9:00 PM', 'Open', 3);

INSERT INTO temple_offerings (offering_type, name, description, schedule_time, amount_inr) VALUES
('SEVA', 'Suprabhata Seva', 'Morning awakening ritual with Vedic chanting.', '6:00 AM', 120),
('SEVA', 'Kalyanotsavam', 'Celestial wedding ritual of the Lord.', '11:00 AM', 1000),
('SEVA', 'Archana', 'Sacred Sahasranama Archana offering.', '6:30 PM', 250),
('HOMA', 'Sudarshana Homa', 'Sacred fire ritual for protection and prosperity.', '8:30 AM', 1500),
('HOMA', 'Ganapathi Homa', 'Auspicious fire ritual removing obstacles.', '7:30 AM', 1100);

INSERT INTO room_types (room_name, description, capacity, tariff_per_day_inr, total_rooms) VALUES
('Pilgrim Standard Non-AC Room', 'Clean 2-bed room with attached bath near East Gopuram.', 2, 500, 10),
('Devotee Deluxe AC Suite', 'Spacious 4-bed AC suite for families.', 4, 1200, 5);

INSERT INTO notifications (title, message, priority) VALUES
('Brahmotsavam Special Darshan', 'Advance Seva, Homa, and Room requests are open for devotees.', 'FESTIVAL');

-- Dynamic Custom Fields (ServiceNow-style metadata + PostgreSQL JSONB)

CREATE TABLE IF NOT EXISTS field_definitions (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    field_key VARCHAR(64) NOT NULL,
    label VARCHAR(120) NOT NULL,
    data_type VARCHAR(30) NOT NULL DEFAULT 'TEXT',
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    options TEXT,
    sort_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_field_def_entity_key UNIQUE (entity_type, field_key)
);

CREATE INDEX IF NOT EXISTS idx_field_def_entity_active
    ON field_definitions (entity_type, is_active, sort_order);

ALTER TABLE receipts
    ADD COLUMN IF NOT EXISTS custom_fields JSONB NOT NULL DEFAULT '{}'::jsonb;

CREATE INDEX IF NOT EXISTS idx_receipts_custom_fields
    ON receipts USING GIN (custom_fields);
