CREATE TABLE IF NOT EXISTS user (
  id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
  username    VARCHAR(50)  NOT NULL UNIQUE,
  password    VARCHAR(255) NOT NULL,
  real_name   VARCHAR(50),
  phone       VARCHAR(20),
  avatar      VARCHAR(255),
  role        VARCHAR(20)  NOT NULL DEFAULT '普通用户',
  status      VARCHAR(10)  NOT NULL DEFAULT '正常',
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS field (
  id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT       NOT NULL,
  name        VARCHAR(100) NOT NULL,
  location    VARCHAR(255),
  area        DECIMAL(10,2),
  soil_type   VARCHAR(50),
  crop        VARCHAR(50),
  stage       VARCHAR(50),
  note        VARCHAR(1000),
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS growth_record (
  id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
  field_id      BIGINT       NOT NULL,
  crop          VARCHAR(50)  NOT NULL,
  stage         VARCHAR(50)  NOT NULL,
  height        DECIMAL(8,2),
  leaf_color    VARCHAR(50),
  soil_humidity INT,
  fertilizer    VARCHAR(255),
  irrigation    VARCHAR(255),
  note          VARCHAR(1000),
  record_date   DATE         NOT NULL,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pest_alert (
  id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
  field_id      BIGINT       NOT NULL,
  crop          VARCHAR(50)  NOT NULL,
  symptom       VARCHAR(2000) NOT NULL,
  image_url     VARCHAR(255),
  severity      VARCHAR(20)  NOT NULL DEFAULT '轻度',
  status        VARCHAR(20)  NOT NULL DEFAULT '待处理',
  reporter      VARCHAR(50),
  progress      VARCHAR(255),
  report_date   DATE         NOT NULL,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);