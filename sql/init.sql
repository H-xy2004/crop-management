-- 农作物生长状态管理系统 数据库初始化脚本
-- 基于Spring Boot + Vue.js

CREATE DATABASE IF NOT EXISTS crop_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE crop_management;

CREATE TABLE IF NOT EXISTS user (
  id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
  username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
  password    VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  role        VARCHAR(20)  NOT NULL DEFAULT '普通用户' COMMENT '角色: 管理员/普通用户',
  status      VARCHAR(10)  NOT NULL DEFAULT '正常' COMMENT '状态: 正常/禁用',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS field (
  id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT       NOT NULL COMMENT '所属用户ID',
  name        VARCHAR(100) NOT NULL COMMENT '农田名称',
  location    VARCHAR(255) DEFAULT NULL COMMENT '地理位置',
  area        DECIMAL(10,2) DEFAULT NULL COMMENT '面积(亩)',
  soil_type   VARCHAR(50)  DEFAULT NULL COMMENT '土壤类型',
  crop        VARCHAR(50)  DEFAULT NULL COMMENT '当前作物',
  stage       VARCHAR(50)  DEFAULT NULL COMMENT '当前生长阶段',
  note        TEXT         DEFAULT NULL COMMENT '备注',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农田表';

CREATE TABLE IF NOT EXISTS growth_record (
  id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
  field_id      BIGINT       NOT NULL COMMENT '关联农田ID',
  crop          VARCHAR(50)  NOT NULL COMMENT '作物品种',
  stage         VARCHAR(50)  NOT NULL COMMENT '生长阶段: 播种期/苗期/生长期/成熟期',
  height        DECIMAL(8,2) DEFAULT NULL COMMENT '株高(cm)',
  leaf_color    VARCHAR(50)  DEFAULT NULL COMMENT '叶色',
  soil_humidity INT          DEFAULT NULL COMMENT '土壤湿度(%)',
  fertilizer    VARCHAR(255) DEFAULT NULL COMMENT '施肥记录',
  irrigation    VARCHAR(255) DEFAULT NULL COMMENT '灌溉记录',
  note          TEXT         DEFAULT NULL COMMENT '备注',
  record_date   DATE         NOT NULL COMMENT '记录日期',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_field (field_id),
  INDEX idx_date  (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生长记录表';

CREATE TABLE IF NOT EXISTS pest_alert (
  id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
  field_id      BIGINT       NOT NULL COMMENT '关联农田ID',
  crop          VARCHAR(50)  NOT NULL COMMENT '作物品种',
  symptom       TEXT         NOT NULL COMMENT '症状描述',
  image_url     VARCHAR(255) DEFAULT NULL COMMENT '现场照片URL',
  severity      VARCHAR(20)  NOT NULL DEFAULT '轻度' COMMENT '严重程度: 轻度/中度/重度',
  status        VARCHAR(20)  NOT NULL DEFAULT '待处理' COMMENT '状态: 待处理/处理中/已解决',
  reporter      VARCHAR(50)  DEFAULT NULL COMMENT '上报人',
  progress      VARCHAR(255) DEFAULT NULL COMMENT '处置进展',
  report_date   DATE         NOT NULL COMMENT '上报日期',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_field (field_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病虫害预警表';

INSERT IGNORE INTO user (username, password, real_name, phone, role, status) VALUES
('admin', '.VmDV.xzFyNfk4sxWubTP6fW3pPGUI5vlogQu', '管理员', '13800000000', '管理员', '正常');

INSERT IGNORE INTO field (user_id, name, location, area, soil_type, crop, stage, note) VALUES
(1, '东区一号田', '广西南宁市武鸣区东区', 2.5, '壤土', '水稻', '生长期', '灌溉系统完善，土壤监测设备已部署'),
(1, '东区二号田', '广西南宁市武鸣区东区', 1.8, '砂壤土', '玉米', '苗期', '露天种植，排水良好'),
(1, '西区试验田', '广西南宁市武鸣区西区', 3.0, '黏土', '甘蔗', '生长期', '灌溉系统完善，重点试验区'),
(1, '南区果园', '广西南宁市武鸣区南区', 5.0, '砂土', '柑橘', '成熟期', '滴灌系统覆盖，丘陵地形'),
(1, '北区大棚A', '广西南宁市武鸣区北区', 0.8, '壤土', '番茄', '苗期', '温室大棚，自动化管理'),
(1, '北区大棚B', '广西南宁市武鸣区北区', 1.2, '壤土', '黄瓜', '生长期', '温室大棚');

INSERT IGNORE INTO growth_record (field_id, crop, stage, height, leaf_color, soil_humidity, fertilizer, irrigation, note, record_date) VALUES
(1, '水稻', '生长期', 68, '深绿', 72, '复合肥15kg', '灌溉1次', '长势良好，叶色浓绿，分蘖数增加', '2026-06-25'),
(1, '水稻', '生长期', 55, '深绿', 68, '尿素10kg', '灌溉1次', '开始拔节，株高增长较快', '2026-06-20'),
(1, '水稻', '苗期', 35, '嫩绿', 75, '复合肥8kg', '灌溉2次', '秧苗返青良好，叶片挺直', '2026-06-15'),
(2, '玉米', '苗期', 22, '嫩绿', 65, '-', '灌溉1次', '三叶一心，出苗整齐', '2026-06-10'),
(3, '甘蔗', '生长期', 120, '深绿', 60, '复合肥20kg', '灌溉1次', '蔗茎粗壮，长势良好', '2026-06-05'),
(4, '柑橘', '成熟期', 180, '深绿', 55, '钾肥5kg', '滴灌1次', '果实开始着色，含糖量上升', '2026-05-28');

INSERT IGNORE INTO pest_alert (field_id, crop, symptom, severity, status, reporter, progress, report_date) VALUES
(1, '水稻', '部分叶片出现褐色斑点，叶尖发黄枯萎，疑似稻瘟病初期症状。受害面积约5%，集中在田块东南角。', '中度', '处理中', '管理员', '已喷洒三环唑', '2026-06-24'),
(5, '番茄', '幼苗茎基部出现水渍状病斑，部分苗株倒伏，疑似猝倒病。', '重度', '待处理', '管理员', '等待处置', '2026-06-23'),
(2, '玉米', '心叶出现排孔状食痕，叶片边缘有虫蛀痕迹，疑似玉米螟危害。', '轻度', '已解决', '管理员', '已施药处理', '2026-06-20'),
(3, '甘蔗', '叶片表面出现白色粉末物，部分叶片卷曲变形，疑似白粉病。', '中度', '处理中', '管理员', '已喷洒硫磺悬浮剂', '2026-06-22');
