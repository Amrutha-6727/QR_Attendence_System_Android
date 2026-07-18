CREATE DATABASE IF NOT EXISTS attendance_db;
USE attendance_db;

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    university_roll_no VARCHAR(255) NOT NULL UNIQUE,
    student_section VARCHAR(255),
    class_roll_no VARCHAR(255),
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS student_profiles (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    university_roll_no VARCHAR(255) NOT NULL UNIQUE,
    personal_info JSON,
    academic_info JSON,
    skills JSON,
    documents JSON,
    CONSTRAINT fk_student_profiles_user_roll_no FOREIGN KEY (university_roll_no)
        REFERENCES users (university_roll_no)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS attendance (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    university_roll_no VARCHAR(255) NOT NULL,
    student_section VARCHAR(255),
    class_roll_no VARCHAR(255),
    date VARCHAR(10) NOT NULL,
    time VARCHAR(8) NOT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    distance DOUBLE,
    session_id VARCHAR(255),
    device_fingerprint VARCHAR(255) NOT NULL,
    attendance_photo TEXT,
    face_match_score DOUBLE,
    status VARCHAR(32) NOT NULL,
    student_id VARCHAR(36),
    CONSTRAINT uk_attendance_student_date UNIQUE (university_roll_no, date),
    CONSTRAINT uk_attendance_device_date UNIQUE (device_fingerprint, date),
    CONSTRAINT fk_attendance_user_id FOREIGN KEY (student_id)
        REFERENCES users (id)
        ON DELETE SET NULL
);

INSERT INTO users (id, name, university_roll_no, student_section, class_roll_no, registered_at) VALUES
('11111111-1111-1111-1111-111111111111', 'Arjun Kumar', 'CSE-001', 'A', '1', CURRENT_TIMESTAMP),
('22222222-2222-2222-2222-222222222222', 'Priya Sharma', 'CSE-002', 'A', '2', CURRENT_TIMESTAMP),
('33333333-3333-3333-3333-333333333333', 'Rahul Verma', 'CSE-003', 'B', '3', CURRENT_TIMESTAMP),
('44444444-4444-4444-4444-444444444444', 'Anjali Rao', 'CSE-004', 'B', '4', CURRENT_TIMESTAMP),
('55555555-5555-5555-5555-555555555555', 'Kiran Patel', 'CSE-005', 'C', '5', CURRENT_TIMESTAMP)
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO student_profiles (id, university_roll_no, personal_info, academic_info, skills, documents) VALUES
(
  'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
  'CSE-001',
  JSON_OBJECT('fullName', 'Arjun Kumar', 'profilePicture', '', 'dob', '2003-04-15', 'gender', 'Male', 'contactNumber', '9000000001', 'email', 'arjun@example.com', 'address', 'Campus Road, Hyderabad', 'linkedin', '', 'github', ''),
  JSON_OBJECT('universityName', 'Demo University', 'classRollNo', '1', 'regNo', 'REG-001', 'department', 'Computer Science', 'courseDuration', '2022-2026', 'admissionYear', '2022', 'gradYear', '2026', 'section', 'A', 'academicYear', '2025-2026', 'attendancePercentage', 88, 'cgpa', 8.4, 'advisor', 'Dr. Sharma'),
  JSON_OBJECT('programming', JSON_ARRAY('Java', 'JavaScript'), 'tools', JSON_ARRAY('Spring Boot', 'MySQL'), 'domains', JSON_ARRAY('Web Development', 'Automation'), 'softSkills', JSON_ARRAY('Communication', 'Teamwork'), 'proficiency', JSON_OBJECT('Java', 'Advanced', 'MySQL', 'Intermediate')),
  JSON_OBJECT('idCardUrl', '', 'bonafideUrl', '', 'feeReceipts', JSON_ARRAY(), 'gradeSheets', JSON_ARRAY(), 'resumeUrl', '')
),
(
  'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
  'CSE-002',
  JSON_OBJECT('fullName', 'Priya Sharma', 'profilePicture', '', 'dob', '2003-08-09', 'gender', 'Female', 'contactNumber', '9000000002', 'email', 'priya@example.com', 'address', 'Campus Road, Hyderabad', 'linkedin', '', 'github', ''),
  JSON_OBJECT('universityName', 'Demo University', 'classRollNo', '2', 'regNo', 'REG-002', 'department', 'Computer Science', 'courseDuration', '2022-2026', 'admissionYear', '2022', 'gradYear', '2026', 'section', 'A', 'academicYear', '2025-2026', 'attendancePercentage', 92, 'cgpa', 8.8, 'advisor', 'Dr. Sharma'),
  JSON_OBJECT('programming', JSON_ARRAY('Java', 'Python'), 'tools', JSON_ARRAY('Spring Boot', 'MySQL'), 'domains', JSON_ARRAY('Backend Development'), 'softSkills', JSON_ARRAY('Leadership', 'Presentation'), 'proficiency', JSON_OBJECT('Java', 'Advanced', 'Python', 'Intermediate')),
  JSON_OBJECT('idCardUrl', '', 'bonafideUrl', '', 'feeReceipts', JSON_ARRAY(), 'gradeSheets', JSON_ARRAY(), 'resumeUrl', '')
),
(
  'cccccccc-cccc-cccc-cccc-cccccccccccc',
  'CSE-003',
  JSON_OBJECT('fullName', 'Rahul Verma', 'profilePicture', '', 'dob', '2002-12-02', 'gender', 'Male', 'contactNumber', '9000000003', 'email', 'rahul@example.com', 'address', 'Campus Road, Hyderabad', 'linkedin', '', 'github', ''),
  JSON_OBJECT('universityName', 'Demo University', 'classRollNo', '3', 'regNo', 'REG-003', 'department', 'Computer Science', 'courseDuration', '2022-2026', 'admissionYear', '2022', 'gradYear', '2026', 'section', 'B', 'academicYear', '2025-2026', 'attendancePercentage', 76, 'cgpa', 7.9, 'advisor', 'Dr. Sharma'),
  JSON_OBJECT('programming', JSON_ARRAY('C++', 'Java'), 'tools', JSON_ARRAY('Git', 'Linux'), 'domains', JSON_ARRAY('Algorithms'), 'softSkills', JSON_ARRAY('Problem Solving'), 'proficiency', JSON_OBJECT('C++', 'Intermediate', 'Java', 'Advanced')),
  JSON_OBJECT('idCardUrl', '', 'bonafideUrl', '', 'feeReceipts', JSON_ARRAY(), 'gradeSheets', JSON_ARRAY(), 'resumeUrl', '')
),
(
  'dddddddd-dddd-dddd-dddd-dddddddddddd',
  'CSE-004',
  JSON_OBJECT('fullName', 'Anjali Rao', 'profilePicture', '', 'dob', '2003-01-21', 'gender', 'Female', 'contactNumber', '9000000004', 'email', 'anjali@example.com', 'address', 'Campus Road, Hyderabad', 'linkedin', '', 'github', ''),
  JSON_OBJECT('universityName', 'Demo University', 'classRollNo', '4', 'regNo', 'REG-004', 'department', 'Computer Science', 'courseDuration', '2022-2026', 'admissionYear', '2022', 'gradYear', '2026', 'section', 'B', 'academicYear', '2025-2026', 'attendancePercentage', 84, 'cgpa', 8.1, 'advisor', 'Dr. Sharma'),
  JSON_OBJECT('programming', JSON_ARRAY('JavaScript', 'TypeScript'), 'tools', JSON_ARRAY('React', 'Vite'), 'domains', JSON_ARRAY('Frontend Development'), 'softSkills', JSON_ARRAY('Creativity', 'Collaboration'), 'proficiency', JSON_OBJECT('JavaScript', 'Advanced', 'React', 'Intermediate')),
  JSON_OBJECT('idCardUrl', '', 'bonafideUrl', '', 'feeReceipts', JSON_ARRAY(), 'gradeSheets', JSON_ARRAY(), 'resumeUrl', '')
),
(
  'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
  'CSE-005',
  JSON_OBJECT('fullName', 'Kiran Patel', 'profilePicture', '', 'dob', '2002-10-11', 'gender', 'Male', 'contactNumber', '9000000005', 'email', 'kiran@example.com', 'address', 'Campus Road, Hyderabad', 'linkedin', '', 'github', ''),
  JSON_OBJECT('universityName', 'Demo University', 'classRollNo', '5', 'regNo', 'REG-005', 'department', 'Computer Science', 'courseDuration', '2022-2026', 'admissionYear', '2022', 'gradYear', '2026', 'section', 'C', 'academicYear', '2025-2026', 'attendancePercentage', 68, 'cgpa', 7.2, 'advisor', 'Dr. Sharma'),
  JSON_OBJECT('programming', JSON_ARRAY('Python', 'SQL'), 'tools', JSON_ARRAY('Docker', 'MySQL'), 'domains', JSON_ARRAY('Data Processing'), 'softSkills', JSON_ARRAY('Adaptability', 'Organization'), 'proficiency', JSON_OBJECT('Python', 'Advanced', 'SQL', 'Intermediate')),
  JSON_OBJECT('idCardUrl', '', 'bonafideUrl', '', 'feeReceipts', JSON_ARRAY(), 'gradeSheets', JSON_ARRAY(), 'resumeUrl', '')
)
ON DUPLICATE KEY UPDATE university_roll_no = VALUES(university_roll_no);

INSERT INTO attendance (
  id, name, university_roll_no, student_section, class_roll_no, date, time,
  latitude, longitude, distance, session_id, device_fingerprint, attendance_photo,
  status, student_id
) VALUES
('f1111111-1111-1111-1111-111111111111', 'Arjun Kumar', 'CSE-001', 'A', '1', '2026-05-22', '09:30:00', 17.4459044, 78.3578002, 12, 'seed-session-CSE-001-0', 'CSE-001-device-0', NULL, 'present', '11111111-1111-1111-1111-111111111111'),
('f2222222-2222-2222-2222-222222222222', 'Priya Sharma', 'CSE-002', 'A', '2', '2026-05-22', '09:31:00', 17.4459044, 78.3578002, 12, 'seed-session-CSE-002-0', 'CSE-002-device-0', NULL, 'present', '22222222-2222-2222-2222-222222222222'),
('f3333333-3333-3333-3333-333333333333', 'Rahul Verma', 'CSE-003', 'B', '3', '2026-05-22', '09:32:00', 17.4469044, 78.3588002, 145, 'seed-session-CSE-003-0', 'CSE-003-device-0', NULL, 'absent', '33333333-3333-3333-3333-333333333333'),
('f4444444-4444-4444-4444-444444444444', 'Anjali Rao', 'CSE-004', 'B', '4', '2026-05-22', '09:33:00', 17.4459044, 78.3578002, 12, 'seed-session-CSE-004-0', 'CSE-004-device-0', NULL, 'present', 'dddddddd-dddd-dddd-dddd-dddddddddddd'),
('f5555555-5555-5555-5555-555555555555', 'Kiran Patel', 'CSE-005', 'C', '5', '2026-05-22', '09:34:00', 17.4469044, 78.3588002, 145, 'seed-session-CSE-005-0', 'CSE-005-device-0', NULL, 'absent', 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee')
ON DUPLICATE KEY UPDATE status = VALUES(status);