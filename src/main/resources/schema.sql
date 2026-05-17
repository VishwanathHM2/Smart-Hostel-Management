-- ============================================
-- SMART HOSTEL MANAGEMENT SYSTEM - SCHEMA
-- ============================================

CREATE DATABASE IF NOT EXISTS smart_hostel_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_hostel_db;

-- ============================================
-- USERS TABLE (Admin + Students)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'STUDENT') NOT NULL DEFAULT 'STUDENT',
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
);

-- ============================================
-- ROOMS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS rooms (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number  VARCHAR(10)  NOT NULL UNIQUE,
    floor        INT          NOT NULL DEFAULT 1,
    room_type    ENUM('SINGLE', 'DOUBLE', 'TRIPLE', 'DORMITORY') NOT NULL DEFAULT 'DOUBLE',
    capacity     INT          NOT NULL DEFAULT 2,
    occupied     INT          NOT NULL DEFAULT 0,
    monthly_fee  DECIMAL(10,2) NOT NULL DEFAULT 5000.00,
    status       ENUM('AVAILABLE', 'FULL', 'MAINTENANCE', 'RESERVED') NOT NULL DEFAULT 'AVAILABLE',
    amenities    TEXT,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_occupied CHECK (occupied >= 0 AND occupied <= capacity),
    INDEX idx_rooms_status (status),
    INDEX idx_rooms_floor (floor)
);

-- ============================================
-- STUDENTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS students (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT       NOT NULL UNIQUE,
    student_id       VARCHAR(20)  NOT NULL UNIQUE,
    first_name       VARCHAR(50)  NOT NULL,
    last_name        VARCHAR(50)  NOT NULL,
    date_of_birth    DATE,
    gender           ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    phone            VARCHAR(15)  NOT NULL,
    email            VARCHAR(100) NOT NULL,
    address          TEXT,
    parent_name      VARCHAR(100),
    parent_phone     VARCHAR(15),
    emergency_contact VARCHAR(15),
    blood_group      VARCHAR(5),
    course           VARCHAR(100),
    college          VARCHAR(150),
    year_of_study    INT,
    room_id          BIGINT,
    admission_date   DATE         NOT NULL DEFAULT (CURRENT_DATE),
    checkout_date    DATE,
    status           ENUM('ACTIVE', 'CHECKED_OUT', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    profile_photo    VARCHAR(255),
    created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL,
    INDEX idx_students_status (status),
    INDEX idx_students_room (room_id),
    INDEX idx_students_name (first_name, last_name)
);

-- ============================================
-- COMPLAINTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS complaints (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id   BIGINT       NOT NULL,
    category     ENUM('MAINTENANCE', 'FOOD', 'CLEANLINESS', 'SECURITY', 'ELECTRICAL', 'PLUMBING', 'INTERNET', 'OTHER') NOT NULL,
    subject      VARCHAR(200) NOT NULL,
    description  TEXT         NOT NULL,
    status       ENUM('PENDING', 'IN_PROGRESS', 'RESOLVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    priority     ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NOT NULL DEFAULT 'MEDIUM',
    admin_remark TEXT,
    resolved_at  DATETIME,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    INDEX idx_complaints_status (status),
    INDEX idx_complaints_student (student_id),
    INDEX idx_complaints_category (category)
);

-- ============================================
-- ATTENDANCE TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS attendance (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id   BIGINT  NOT NULL,
    date         DATE    NOT NULL,
    status       ENUM('PRESENT', 'ABSENT', 'LATE', 'LEAVE') NOT NULL DEFAULT 'PRESENT',
    check_in     TIME,
    check_out    TIME,
    remarks      VARCHAR(255),
    marked_by    BIGINT,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uniq_attendance (student_id, date),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (marked_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_attendance_date (date),
    INDEX idx_attendance_student (student_id)
);

-- ============================================
-- FEES TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS fees (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id     BIGINT         NOT NULL,
    fee_type       ENUM('MONTHLY_RENT', 'ADMISSION', 'SECURITY_DEPOSIT', 'FINE', 'OTHER') NOT NULL DEFAULT 'MONTHLY_RENT',
    amount         DECIMAL(10,2)  NOT NULL,
    paid_amount    DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    due_date       DATE           NOT NULL,
    paid_date      DATE,
    status         ENUM('PENDING', 'PAID', 'PARTIALLY_PAID', 'OVERDUE', 'WAIVED') NOT NULL DEFAULT 'PENDING',
    month_year     VARCHAR(10),
    receipt_number VARCHAR(50)    UNIQUE,
    payment_mode   ENUM('CASH', 'ONLINE', 'CHEQUE', 'UPI') DEFAULT 'CASH',
    remarks        TEXT,
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    INDEX idx_fees_student (student_id),
    INDEX idx_fees_status (status),
    INDEX idx_fees_due_date (due_date)
);

-- ============================================
-- VISITORS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS visitors (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id    BIGINT       NOT NULL,
    visitor_name  VARCHAR(100) NOT NULL,
    visitor_phone VARCHAR(15)  NOT NULL,
    relation      VARCHAR(50),
    purpose       VARCHAR(255),
    id_type       ENUM('AADHAR', 'PAN', 'DRIVING_LICENSE', 'PASSPORT', 'OTHER') DEFAULT 'AADHAR',
    id_number     VARCHAR(50),
    check_in      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    check_out     DATETIME,
    approved_by   BIGINT,
    status        ENUM('PENDING', 'APPROVED', 'DENIED', 'CHECKED_OUT') NOT NULL DEFAULT 'PENDING',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_visitors_student (student_id),
    INDEX idx_visitors_status (status),
    INDEX idx_visitors_date (check_in)
);

-- ============================================
-- ANNOUNCEMENTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS announcements (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    content     TEXT         NOT NULL,
    type        ENUM('GENERAL', 'URGENT', 'MAINTENANCE', 'EVENT') NOT NULL DEFAULT 'GENERAL',
    target_role ENUM('ALL', 'STUDENT', 'ADMIN') NOT NULL DEFAULT 'ALL',
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_by  BIGINT,
    expires_at  DATETIME,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

-- ============================================
-- LEAVE REQUESTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS leave_requests (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id   BIGINT NOT NULL,
    from_date    DATE   NOT NULL,
    to_date      DATE   NOT NULL,
    reason       TEXT   NOT NULL,
    destination  VARCHAR(255),
    contact_during_leave VARCHAR(15),
    status       ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    admin_remark TEXT,
    reviewed_by  BIGINT,
    reviewed_at  DATETIME,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_leave_student (student_id),
    INDEX idx_leave_status (status)
);

-- ============================================
-- ROOM TRANSFER REQUESTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS room_transfers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT NOT NULL,
    current_room_id BIGINT,
    requested_room_id BIGINT NOT NULL,
    reason          TEXT   NOT NULL,
    status          ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    admin_remark    TEXT,
    reviewed_by     BIGINT,
    reviewed_at     DATETIME,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (current_room_id) REFERENCES rooms(id) ON DELETE SET NULL,
    FOREIGN KEY (requested_room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
);
