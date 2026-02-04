-- Insert sample persons data
INSERT INTO persons (first_name, last_name, email, phone_number, street, city, state, postal_code, country, created_at, updated_at) VALUES
    ('John', 'Doe', 'john.doe@example.com', '+15550101', '123 Main St', 'New York', 'NY', '10001', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Jane', 'Smith', 'jane.smith@example.com', '+15550102', '456 Oak Ave', 'Los Angeles', 'CA', '90001', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Robert', 'Johnson', 'robert.johnson@example.com', '+15550103', '789 Pine Rd', 'Chicago', 'IL', '60601', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Maria', 'Garcia', 'maria.garcia@example.com', '+15550104', '321 Elm St', 'Houston', 'TX', '77001', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Michael', 'Brown', 'michael.brown@example.com', '+15550105', '654 Maple Dr', 'Phoenix', 'AZ', '85001', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
