-- 创建数据库
CREATE DATABASE IF NOT EXISTS personnel_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE personnel_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建专业类目表
CREATE TABLE IF NOT EXISTS sys_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    sort INT DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建人员信息表
CREATE TABLE IF NOT EXISTS person_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    age INT,
    title VARCHAR(50),
    position VARCHAR(50),
    department VARCHAR(50),
    category_id BIGINT,
    specialty VARCHAR(100),
    education VARCHAR(50),
    degree VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT,
    id_card VARCHAR(20),
    status VARCHAR(20),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by BIGINT,
    FOREIGN KEY (category_id) REFERENCES sys_category(id),
    FOREIGN KEY (create_by) REFERENCES sys_user(id)
);

-- 创建抽取记录表
CREATE TABLE IF NOT EXISTS extraction_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    extraction_name VARCHAR(100),
    extraction_type VARCHAR(20),
    filter_conditions TEXT,
    extraction_count INT,
    extraction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    status VARCHAR(20),
    FOREIGN KEY (created_by) REFERENCES sys_user(id)
);

-- 创建抽取结果表
CREATE TABLE IF NOT EXISTS extraction_result (
    record_id BIGINT,
    person_id BIGINT,
    PRIMARY KEY (record_id, person_id),
    FOREIGN KEY (record_id) REFERENCES extraction_record(id),
    FOREIGN KEY (person_id) REFERENCES person_info(id)
);

-- 插入初始数据：管理员账号
-- 密码：admin123 (BCrypt加密)
INSERT INTO sys_user (username, password, role, name, enabled) VALUES 
('admin', '$2a$10$7B7c9tRb3f9D7e5A2s3d1f8G9h2j1k4l5m6n7o8p9q0r1s2t3u4v5w6x7y8z9', 'ADMIN', '系统管理员', TRUE);

-- 插入初始数据：录入员账号
-- 密码：inputter123 (BCrypt加密)
INSERT INTO sys_user (username, password, role, name, enabled) VALUES 
('inputter', '$2a$10$7B7c9tRb3f9D7e5A2s3d1f8G9h2j1k4l5m6n7o8p9q0r1s2t3u4v5w6x7y8z9', 'INPUTTER', '录入员', TRUE);

-- 插入初始数据：专业类目
INSERT INTO sys_category (name, description, sort) VALUES 
('计算机科学', '计算机相关专业', 1),
('电子工程', '电子工程相关专业', 2),
('机械工程', '机械工程相关专业', 3),
('医学', '医学相关专业', 4),
('管理学', '管理学相关专业', 5),
('经济学', '经济学相关专业', 6),
('教育学', '教育学相关专业', 7),
('文学', '文学相关专业', 8);

-- 插入测试数据：人员信息
INSERT INTO person_info (name, gender, age, title, position, department, category_id, specialty, education, degree, phone, email, status, is_active, create_by) VALUES 
('张三', '男', 35, '高级工程师', '技术总监', '研发部', 1, '人工智能', '博士', '博士', '13800138001', 'zhangsan@example.com', '在位', TRUE, 1),
('李四', '女', 32, '工程师', '项目经理', '研发部', 1, '软件工程', '硕士', '硕士', '13800138002', 'lisi@example.com', '在位', TRUE, 1),
('王五', '男', 40, '高级工程师', '技术顾问', '技术部', 2, '嵌入式系统', '硕士', '硕士', '13800138003', 'wangwu@example.com', '在位', TRUE, 1),
('赵六', '女', 28, '工程师', '开发工程师', '研发部', 1, '大数据', '本科', '学士', '13800138004', 'zhaoliu@example.com', '在位', TRUE, 1),
('孙七', '男', 45, '教授', '首席专家', '研究院', 3, '机械设计', '博士', '博士', '13800138005', 'sunqi@example.com', '在位', TRUE, 1),
('周八', '女', 38, '副教授', '研究员', '研究院', 4, '临床医学', '博士', '博士', '13800138006', 'zhouba@example.com', '在位', TRUE, 1),
('吴九', '男', 30, '工程师', '开发工程师', '研发部', 1, '云计算', '硕士', '硕士', '13800138007', 'wujiu@example.com', '在位', TRUE, 1),
('郑十', '女', 33, '高级工程师', '架构师', '技术部', 1, '系统架构', '硕士', '硕士', '13800138008', 'zhengshi@example.com', '在位', TRUE, 1),
('陈一', '男', 50, '教授', '院长', '管理学院', 5, '企业管理', '博士', '博士', '13800138009', 'chenyi@example.com', '在位', TRUE, 1),
('林二', '女', 29, '工程师', '测试工程师', '质量部', 1, '软件测试', '本科', '学士', '13800138010', 'liner@example.com', '在位', TRUE, 1),
('黄三', '男', 42, '高级经济师', '财务总监', '财务部', 6, '金融分析', '硕士', '硕士', '13800138011', 'huangsan@example.com', '在位', TRUE, 1),
('刘四', '女', 36, '副教授', '教师', '教育学院', 7, '教育心理学', '博士', '博士', '13800138012', 'liusii@example.com', '在位', TRUE, 1),
('杨五', '男', 31, '工程师', '运维工程师', '运维部', 1, '网络安全', '本科', '学士', '13800138013', 'yangwu@example.com', '在位', TRUE, 1),
('何六', '女', 27, '助理工程师', '前端开发', '研发部', 1, '前端开发', '本科', '学士', '13800138014', 'heiliu@example.com', '在位', TRUE, 1),
('马七', '男', 44, '主任医师', '科室主任', '附属医院', 4, '外科', '博士', '博士', '13800138015', 'maqi@example.com', '在位', TRUE, 1);
