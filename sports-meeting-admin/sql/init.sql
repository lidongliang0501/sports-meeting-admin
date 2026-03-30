-- 高校运动会管理系统 - 数据库建表脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS sports_meeting DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sports_meeting;

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色: ADMIN/JUDGE/STUDENT',
    student_id VARCHAR(20) COMMENT '学号',
    department VARCHAR(50) COMMENT '院系',
    class_name VARCHAR(50) COMMENT '班级',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_student_id (student_id),
    INDEX idx_department (department),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 项目表
DROP TABLE IF EXISTS sport_event;
CREATE TABLE sport_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '项目名称',
    event_type VARCHAR(20) NOT NULL COMMENT '类型: TRACK-径赛 FIELD-田赛',
    gender VARCHAR(10) NOT NULL COMMENT '性别: MALE/FEMALE/MIXED',
    unit VARCHAR(20) NOT NULL DEFAULT '秒' COMMENT '成绩单位',
    max_participants INT DEFAULT 0 COMMENT '最大报名人数',
    location VARCHAR(100) COMMENT '比赛地点',
    event_date DATE COMMENT '比赛日期',
    start_time TIME COMMENT '开始时间',
    end_time TIME COMMENT '结束时间',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING/RUNNING/FINISHED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_event_type (event_type),
    INDEX idx_gender (gender),
    INDEX idx_event_date (event_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛项目表';

-- 报名表
DROP TABLE IF EXISTS registration;
CREATE TABLE registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '运动员ID',
    event_id BIGINT NOT NULL COMMENT '项目ID',
    registration_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING/CONFIRMED/CANCELLED',
    remarks VARCHAR(255) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_event_id (event_id),
    UNIQUE KEY uk_user_event (user_id, event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报名表';

-- 成绩表
DROP TABLE IF EXISTS score;
CREATE TABLE score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    registration_id BIGINT NOT NULL COMMENT '报名ID',
    event_id BIGINT NOT NULL COMMENT '项目ID',
    judge_id BIGINT COMMENT '裁判ID',
    result DECIMAL(10,2) COMMENT '比赛成绩',
    rank INT COMMENT '名次',
    record_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING/CONFIRMED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_event_id (event_id),
    INDEX idx_registration_id (registration_id),
    INDEX idx_rank (rank),
    UNIQUE KEY uk_registration (registration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, name, role, department, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'ADMIN', '信息中心', 1);

-- 插入测试裁判
INSERT INTO sys_user (username, password, name, role, department, status) VALUES
('judge1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张裁判', 'JUDGE', '体育部', 1);

-- 插入测试学生
INSERT INTO sys_user (username, password, name, role, student_id, department, class_name, status) VALUES
('student001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三', 'STUDENT', '2021001', '计算机学院', '计科21-1班', 1),
('student002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四', 'STUDENT', '2021002', '计算机学院', '计科21-1班', 1),
('student003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王五', 'STUDENT', '2021003', '机械工程学院', '机械21-1班', 1);

-- 插入测试项目
INSERT INTO sport_event (name, event_type, gender, unit, max_participants, location, event_date, start_time, status) VALUES
('男子100米', 'TRACK', 'MALE', '秒', 8, '田径场', '2024-04-20', '09:00:00', 'RUNNING'),
('女子100米', 'TRACK', 'FEMALE', '秒', 8, '田径场', '2024-04-20', '09:30:00', 'PENDING'),
('男子800米', 'TRACK', 'MALE', '秒', 8, '田径场', '2024-04-20', '10:00:00', 'PENDING'),
('女子800米', 'TRACK', 'FEMALE', '秒', 8, '田径场', '2024-04-20', '10:30:00', 'PENDING'),
('男子跳远', 'FIELD', 'MALE', '米', 12, '沙坑', '2024-04-21', '09:00:00', 'PENDING'),
('女子跳远', 'FIELD', 'FEMALE', '米', 12, '沙坑', '2024-04-21', '10:00:00', 'PENDING'),
('男子铅球', 'FIELD', 'MALE', '米', 12, '投掷区', '2024-04-21', '14:00:00', 'PENDING'),
('女子铅球', 'FIELD', 'FEMALE', '米', 12, '投掷区', '2024-04-21', '15:00:00', 'PENDING'),
('男子4x100米接力', 'TRACK', 'MALE', '秒', 8, '田径场', '2024-04-22', '14:00:00', 'PENDING'),
('女子4x100米接力', 'TRACK', 'FEMALE', '秒', 8, '田径场', '2024-04-22', '15:00:00', 'PENDING');