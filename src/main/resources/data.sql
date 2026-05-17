-- ============================================
-- SAMPLE DATA - SMART HOSTEL MANAGEMENT SYSTEM
-- ============================================
USE smart_hostel_db;

-- ============================================
-- USERS (passwords are BCrypt-encoded)
-- Admin password: admin123
-- Student passwords: student123
-- ============================================
INSERT INTO users (username, email, password, role) VALUES
('admin', 'admin@hostel.com', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
('john.doe', 'john.doe@email.com', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT'),
('jane.smith', 'jane.smith@email.com', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT'),
('alice.johnson', 'alice.j@email.com', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT'),
('bob.wilson', 'bob.w@email.com', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT'),
('charlie.brown', 'charlie.b@email.com', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STUDENT');

-- ============================================
-- ROOMS
-- ============================================
INSERT INTO rooms (room_number, floor, room_type, capacity, occupied, monthly_fee, status, amenities) VALUES
('101', 1, 'SINGLE', 1, 1, 8000.00, 'FULL', 'AC, WiFi, Attached Bathroom'),
('102', 1, 'DOUBLE', 2, 2, 6000.00, 'FULL', 'WiFi, Attached Bathroom'),
('103', 1, 'DOUBLE', 2, 1, 6000.00, 'AVAILABLE', 'WiFi, Shared Bathroom'),
('104', 1, 'TRIPLE', 3, 2, 4500.00, 'AVAILABLE', 'WiFi, Shared Bathroom'),
('201', 2, 'SINGLE', 1, 0, 8000.00, 'AVAILABLE', 'AC, WiFi, Attached Bathroom'),
('202', 2, 'DOUBLE', 2, 2, 6500.00, 'FULL', 'AC, WiFi, Attached Bathroom'),
('203', 2, 'DOUBLE', 2, 0, 6000.00, 'AVAILABLE', 'WiFi, Shared Bathroom'),
('204', 2, 'TRIPLE', 3, 3, 4500.00, 'FULL', 'WiFi, Shared Bathroom'),
('301', 3, 'DORMITORY', 6, 4, 3000.00, 'AVAILABLE', 'WiFi, Shared Bathroom, Common Lounge'),
('302', 3, 'SINGLE', 1, 0, 9000.00, 'MAINTENANCE', 'AC, WiFi, Attached Bathroom, Balcony');

-- ============================================
-- STUDENTS
-- ============================================
INSERT INTO students (user_id, student_id, first_name, last_name, date_of_birth, gender, phone, email,
    address, parent_name, parent_phone, emergency_contact, blood_group, course, college,
    year_of_study, room_id, admission_date, status) VALUES
(2, 'STU-2024-001', 'John', 'Doe', '2002-05-15', 'MALE', '9876543210', 'john.doe@email.com',
    '45 Park Avenue, Mumbai, MH - 400001', 'Robert Doe', '9876543211', '9876543212',
    'B+', 'B.Tech Computer Science', 'MIT College of Engineering', 3, 2, '2023-07-01', 'ACTIVE'),
(3, 'STU-2024-002', 'Jane', 'Smith', '2003-08-22', 'FEMALE', '9876543220', 'jane.smith@email.com',
    '12 Rose Garden, Pune, MH - 411001', 'Emily Smith', '9876543221', '9876543222',
    'A+', 'B.Sc Information Technology', 'Pune University', 2, 3, '2023-07-05', 'ACTIVE'),
(4, 'STU-2024-003', 'Alice', 'Johnson', '2001-12-10', 'FEMALE', '9876543230', 'alice.j@email.com',
    '78 Green Street, Bangalore, KA - 560001', 'James Johnson', '9876543231', '9876543232',
    'O+', 'MCA', 'Bangalore Institute of Technology', 1, 2, '2024-01-10', 'ACTIVE'),
(5, 'STU-2024-004', 'Bob', 'Wilson', '2002-03-07', 'MALE', '9876543240', 'bob.w@email.com',
    '33 Lake View, Chennai, TN - 600001', 'Mary Wilson', '9876543241', '9876543242',
    'AB+', 'B.Tech ECE', 'Anna University', 2, 4, '2023-07-20', 'ACTIVE'),
(6, 'STU-2024-005', 'Charlie', 'Brown', '2003-11-28', 'MALE', '9876543250', 'charlie.b@email.com',
    '90 Hill Road, Hyderabad, TS - 500001', 'David Brown', '9876543251', '9876543252',
    'B-', 'B.Tech Civil', 'JNTU Hyderabad', 3, 4, '2023-07-25', 'ACTIVE');

-- ============================================
-- COMPLAINTS
-- ============================================
INSERT INTO complaints (student_id, category, subject, description, status, priority) VALUES
(1, 'PLUMBING', 'Leaking Tap in Bathroom', 'The bathroom tap has been leaking since yesterday causing water wastage. Please fix it urgently.', 'IN_PROGRESS', 'HIGH'),
(2, 'INTERNET', 'WiFi Connectivity Issues', 'WiFi signal is very weak in room 103. Pages load very slowly affecting my studies.', 'PENDING', 'MEDIUM'),
(3, 'FOOD', 'Meal Quality Concern', 'The quality of food served in the mess has degraded over the past week. Vegetables are not fresh.', 'RESOLVED', 'LOW'),
(4, 'ELECTRICAL', 'Power Socket Not Working', 'One of the power sockets in room 104 is not working. Need it fixed for laptop charging.', 'PENDING', 'MEDIUM'),
(1, 'CLEANLINESS', 'Common Bathroom Not Cleaned', 'The common bathroom on Floor 1 has not been cleaned for 2 days. Extremely unhygienic.', 'PENDING', 'URGENT');

-- ============================================
-- ATTENDANCE (last 7 days)
-- ============================================
INSERT INTO attendance (student_id, date, status, check_in, check_out) VALUES
(1, CURDATE() - INTERVAL 6 DAY, 'PRESENT', '06:30:00', '22:00:00'),
(2, CURDATE() - INTERVAL 6 DAY, 'PRESENT', '07:00:00', '21:30:00'),
(3, CURDATE() - INTERVAL 6 DAY, 'ABSENT', NULL, NULL),
(4, CURDATE() - INTERVAL 6 DAY, 'PRESENT', '06:45:00', '22:15:00'),
(5, CURDATE() - INTERVAL 6 DAY, 'LATE', '23:30:00', '06:00:00'),

(1, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '06:30:00', '22:00:00'),
(2, CURDATE() - INTERVAL 5 DAY, 'LEAVE', NULL, NULL),
(3, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '07:10:00', '21:00:00'),
(4, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '06:50:00', '22:30:00'),
(5, CURDATE() - INTERVAL 5 DAY, 'PRESENT', '06:55:00', '21:45:00'),

(1, CURDATE() - INTERVAL 4 DAY, 'PRESENT', '06:30:00', '22:00:00'),
(2, CURDATE() - INTERVAL 4 DAY, 'PRESENT', '07:05:00', '21:00:00'),
(3, CURDATE() - INTERVAL 4 DAY, 'PRESENT', '06:40:00', '22:20:00'),
(4, CURDATE() - INTERVAL 4 DAY, 'ABSENT', NULL, NULL),
(5, CURDATE() - INTERVAL 4 DAY, 'PRESENT', '07:00:00', '22:00:00'),

(1, CURDATE() - INTERVAL 3 DAY, 'LATE', '23:45:00', NULL),
(2, CURDATE() - INTERVAL 3 DAY, 'PRESENT', '06:30:00', '22:00:00'),
(3, CURDATE() - INTERVAL 3 DAY, 'PRESENT', '06:55:00', '21:50:00'),
(4, CURDATE() - INTERVAL 3 DAY, 'PRESENT', '06:45:00', '22:10:00'),
(5, CURDATE() - INTERVAL 3 DAY, 'PRESENT', '07:00:00', '21:55:00'),

(1, CURDATE() - INTERVAL 2 DAY, 'PRESENT', '06:30:00', '22:00:00'),
(2, CURDATE() - INTERVAL 2 DAY, 'PRESENT', '07:00:00', '21:30:00'),
(3, CURDATE() - INTERVAL 2 DAY, 'PRESENT', '06:50:00', '22:00:00'),
(4, CURDATE() - INTERVAL 2 DAY, 'PRESENT', '06:40:00', '22:15:00'),
(5, CURDATE() - INTERVAL 2 DAY, 'ABSENT', NULL, NULL),

(1, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '06:35:00', '22:05:00'),
(2, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '07:00:00', '21:30:00'),
(3, CURDATE() - INTERVAL 1 DAY, 'LATE', '00:10:00', NULL),
(4, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '06:45:00', '22:20:00'),
(5, CURDATE() - INTERVAL 1 DAY, 'PRESENT', '07:00:00', '21:50:00');

-- ============================================
-- FEES
-- ============================================
INSERT INTO fees (student_id, fee_type, amount, paid_amount, due_date, paid_date, status, month_year, receipt_number, payment_mode) VALUES
(1, 'MONTHLY_RENT', 6000.00, 6000.00, '2024-11-05', '2024-10-30', 'PAID', 'NOV-2024', 'RCP-2024-0001', 'UPI'),
(1, 'MONTHLY_RENT', 6000.00, 6000.00, '2024-12-05', '2024-11-28', 'PAID', 'DEC-2024', 'RCP-2024-0002', 'ONLINE'),
(1, 'MONTHLY_RENT', 6000.00, 0.00, '2025-01-05', NULL, 'PENDING', 'JAN-2025', NULL, NULL),
(2, 'MONTHLY_RENT', 6000.00, 6000.00, '2024-11-05', '2024-10-29', 'PAID', 'NOV-2024', 'RCP-2024-0003', 'CASH'),
(2, 'MONTHLY_RENT', 6000.00, 3000.00, '2024-12-05', NULL, 'PARTIALLY_PAID', 'DEC-2024', 'RCP-2024-0004', 'CASH'),
(3, 'MONTHLY_RENT', 6000.00, 6000.00, '2024-11-05', '2024-11-01', 'PAID', 'NOV-2024', 'RCP-2024-0005', 'UPI'),
(3, 'MONTHLY_RENT', 6000.00, 6000.00, '2024-12-05', '2024-12-02', 'PAID', 'DEC-2024', 'RCP-2024-0006', 'ONLINE'),
(4, 'MONTHLY_RENT', 4500.00, 0.00, '2024-11-05', NULL, 'OVERDUE', 'NOV-2024', NULL, NULL),
(4, 'MONTHLY_RENT', 4500.00, 0.00, '2024-12-05', NULL, 'OVERDUE', 'DEC-2024', NULL, NULL),
(4, 'FINE', 500.00, 0.00, '2024-12-15', NULL, 'PENDING', NULL, NULL, NULL),
(5, 'MONTHLY_RENT', 4500.00, 4500.00, '2024-11-05', '2024-11-04', 'PAID', 'NOV-2024', 'RCP-2024-0007', 'UPI'),
(5, 'MONTHLY_RENT', 4500.00, 0.00, '2024-12-05', NULL, 'PENDING', 'DEC-2024', NULL, NULL);

-- ============================================
-- VISITORS
-- ============================================
INSERT INTO visitors (student_id, visitor_name, visitor_phone, relation, purpose, id_type, id_number, check_in, check_out, status) VALUES
(1, 'Robert Doe', '9876543211', 'Father', 'Personal Visit', 'AADHAR', 'XXXX-XXXX-1234', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY + INTERVAL 3 HOUR, 'CHECKED_OUT'),
(2, 'Emily Smith', '9876543221', 'Mother', 'Bringing Essentials', 'AADHAR', 'XXXX-XXXX-5678', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY + INTERVAL 2 HOUR, 'CHECKED_OUT'),
(3, 'Mike Johnson', '9876543233', 'Brother', 'Personal Visit', 'DRIVING_LICENSE', 'MH12-XXX-1234', NOW(), NULL, 'APPROVED');

-- ============================================
-- ANNOUNCEMENTS
-- ============================================
INSERT INTO announcements (title, content, type, target_role, is_active, created_by) VALUES
('Welcome to Smart Hostel!', 'We are pleased to welcome all residents to Smart Hostel. Please read the rulebook available at the front desk.', 'GENERAL', 'ALL', TRUE, 1),
('Maintenance Schedule - January 2025', 'Scheduled maintenance for water pipes will be conducted on January 15th from 10 AM to 2 PM. Water supply will be interrupted during this period.', 'MAINTENANCE', 'ALL', TRUE, 1),
('Fee Reminder', 'All pending hostel fees for the month of December 2024 must be paid by 10th January 2025 to avoid late fine charges.', 'URGENT', 'STUDENT', TRUE, 1),
('Annual Sports Day', 'The Annual Hostel Sports Day is scheduled for January 26th, 2025. All residents are encouraged to participate.', 'EVENT', 'ALL', TRUE, 1);

-- ============================================
-- LEAVE REQUESTS
-- ============================================
INSERT INTO leave_requests (student_id, from_date, to_date, reason, destination, contact_during_leave, status) VALUES
(1, CURDATE() + INTERVAL 5 DAY, CURDATE() + INTERVAL 8 DAY, 'Family function at home', 'Mumbai, Maharashtra', '9876543212', 'PENDING'),
(2, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 7 DAY, 'Medical treatment', 'Pune, Maharashtra', '9876543222', 'APPROVED');
