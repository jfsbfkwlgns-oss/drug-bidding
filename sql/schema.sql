-- =====================================================================
-- 药品在线招投标管理信息系统  数据库建库脚本
-- 数据库：MySQL 8.0+    字符集：utf8mb4
-- 课程设计题目编号 002
-- 说明：本脚本可重复执行（先删库再建库），演示前重跑即可恢复初始数据
-- =====================================================================

DROP DATABASE IF EXISTS drug_bidding;
CREATE DATABASE drug_bidding DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE drug_bidding;

-- ---------------------------------------------------------------------
-- 1. 用户表：三类角色共用一张表，用 role 字段区分
--    1 = 药品投标单位   2 = 药品招标单位   9 = 系统管理员
--    密码不明文存储：password 存 SHA-256(salt + 明文) 的十六进制串
-- ---------------------------------------------------------------------
CREATE TABLE t_user (
  user_id      INT           NOT NULL AUTO_INCREMENT COMMENT '用户主键',
  username     VARCHAR(50)   NOT NULL                COMMENT '登录账号',
  password     CHAR(64)      NOT NULL                COMMENT '密码哈希值 SHA-256',
  salt         CHAR(32)      NOT NULL                COMMENT '每用户独立随机盐（16字节十六进制）',
  role         TINYINT       NOT NULL                COMMENT '1=投标单位 2=招标单位 9=管理员',
  unit_name    VARCHAR(100)  NOT NULL                COMMENT '单位名称',
  legal_person VARCHAR(30)   DEFAULT NULL            COMMENT '法人姓名',
  phone        VARCHAR(20)   DEFAULT NULL            COMMENT '联系电话',
  email        VARCHAR(80)   DEFAULT NULL            COMMENT '电子邮箱',
  address      VARCHAR(200)  DEFAULT NULL            COMMENT '单位地址',
  status       TINYINT       NOT NULL DEFAULT 1      COMMENT '1=正常 0=已禁用',
  reg_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表（投标单位/招标单位/管理员）';

-- ---------------------------------------------------------------------
-- 2. 药品招标信息表
--    字段与任务书"主要数据库表单（1）"逐条对应，另加主键、发布人、状态
-- ---------------------------------------------------------------------
CREATE TABLE t_tender (
  tender_id    INT           NOT NULL AUTO_INCREMENT COMMENT '招标主键',
  tender_no    VARCHAR(40)   NOT NULL                COMMENT '招标项目编号',
  drug_name    VARCHAR(100)  NOT NULL                COMMENT '药品名称',
  maker        VARCHAR(100)  DEFAULT NULL            COMMENT '制药单位',
  pack_req     VARCHAR(200)  DEFAULT NULL            COMMENT '包装要求',
  total_qty    INT           DEFAULT NULL            COMMENT '招标总量',
  deadline     DATE          NOT NULL                COMMENT '招标截止日期',
  deposit      DECIMAL(12,2) DEFAULT 0.00            COMMENT '投标保证金（元）',
  pub_user_id  INT           NOT NULL                COMMENT '发布人，关联招标单位',
  pub_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  status       TINYINT       NOT NULL DEFAULT 0      COMMENT '0=招标中 1=已截止 2=已开标',
  remark       VARCHAR(500)  DEFAULT NULL            COMMENT '备注',
  PRIMARY KEY (tender_id),
  UNIQUE KEY uk_tender_no (tender_no),
  KEY idx_deadline (deadline),
  CONSTRAINT fk_tender_user FOREIGN KEY (pub_user_id) REFERENCES t_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品招标信息表';

-- ---------------------------------------------------------------------
-- 3. 投标信息表
--    uk_bid(tender_id, bid_user_id) 保证同一单位对同一项目只能投一次
-- ---------------------------------------------------------------------
CREATE TABLE t_bid (
  bid_id           INT           NOT NULL AUTO_INCREMENT COMMENT '投标主键',
  tender_id        INT           NOT NULL                COMMENT '关联招标项目',
  bid_user_id      INT           NOT NULL                COMMENT '投标单位',
  bid_date         DATE          NOT NULL                COMMENT '投标日期',
  legal_person     VARCHAR(30)   DEFAULT NULL            COMMENT '法人姓名',
  phone            VARCHAR(20)   DEFAULT NULL            COMMENT '联系电话',
  batch_no         VARCHAR(50)   DEFAULT NULL            COMMENT '产品批号',
  produce_date     DATE          DEFAULT NULL            COMMENT '生产日期',
  valid_date       DATE          DEFAULT NULL            COMMENT '有效期至',
  total_amount     DECIMAL(14,2) DEFAULT 0.00            COMMENT '投标总金额（元）',
  deposit_pay_date DATE          DEFAULT NULL            COMMENT '投标保证金缴款日期',
  status           TINYINT       NOT NULL DEFAULT 0      COMMENT '0=待审 1=中标 2=未中标',
  remark           VARCHAR(500)  DEFAULT NULL            COMMENT '备注',
  PRIMARY KEY (bid_id),
  UNIQUE KEY uk_bid (tender_id, bid_user_id),
  CONSTRAINT fk_bid_tender FOREIGN KEY (tender_id) REFERENCES t_tender (tender_id),
  CONSTRAINT fk_bid_user   FOREIGN KEY (bid_user_id) REFERENCES t_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投标信息表';

-- ---------------------------------------------------------------------
-- 4. 留言板表
--    parent_id = 0 表示主帖，大于 0 表示对某条留言的回复
-- ---------------------------------------------------------------------
CREATE TABLE t_message (
  msg_id    INT           NOT NULL AUTO_INCREMENT COMMENT '留言主键',
  user_id   INT           NOT NULL                COMMENT '留言人',
  tender_id INT           DEFAULT NULL            COMMENT '关联招标项目，可为空',
  title     VARCHAR(100)  DEFAULT NULL            COMMENT '留言标题',
  content   VARCHAR(1000) NOT NULL                COMMENT '留言内容',
  parent_id INT           NOT NULL DEFAULT 0      COMMENT '回复的上级留言，0=主帖',
  msg_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
  status    TINYINT       NOT NULL DEFAULT 1      COMMENT '1=显示 0=已屏蔽',
  PRIMARY KEY (msg_id),
  KEY idx_tender (tender_id),
  CONSTRAINT fk_msg_user   FOREIGN KEY (user_id)   REFERENCES t_user (user_id),
  CONSTRAINT fk_msg_tender FOREIGN KEY (tender_id) REFERENCES t_tender (tender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言板表';

-- ---------------------------------------------------------------------
-- 5. 操作日志表（非任务书要求，用于支撑"操作可审计"这一非功能需求）
-- ---------------------------------------------------------------------
CREATE TABLE t_log (
  log_id   INT          NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  user_id  INT          DEFAULT NULL            COMMENT '操作人',
  action   VARCHAR(50)  NOT NULL                COMMENT '操作类型：登录/新增招标/投标/屏蔽留言',
  target   VARCHAR(100) DEFAULT NULL            COMMENT '操作对象描述',
  ip       VARCHAR(40)  DEFAULT NULL            COMMENT '来源 IP',
  log_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_time (log_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =====================================================================
-- 初始演示数据
-- 密码算法：password = SHA-256(salt + 明文)，salt 为 32 位十六进制字符串
-- 下面三个账号的明文密码均为 123456
-- =====================================================================

INSERT INTO t_user (username, password, salt, role, unit_name, legal_person, phone, email, address, status) VALUES
('admin',    SHA2(CONCAT('a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6','123456'),256), 'a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6', 9, '系统管理中心',   '管理员', '0791-88880000', 'admin@drug.com',  '江西省南昌市广兰大道', 1),
('huadong',  SHA2(CONCAT('0f1e2d3c4b5a69788796a5b4c3d2e1f0','123456'),256), '0f1e2d3c4b5a69788796a5b4c3d2e1f0', 2, '华东医药股份公司', '李国强', '0791-88881001', 'hd@huadong.com',  '江西省南昌市高新区',   1),
('jianmin',  SHA2(CONCAT('11223344556677889900aabbccddeeff','123456'),256), '11223344556677889900aabbccddeeff', 1, '济民药业有限公司', '王建民', '0791-88882002', 'jm@jianmin.com',  '江西省九江市开发区',   1);

INSERT INTO t_tender (tender_no, drug_name, maker, pack_req, total_qty, deadline, deposit, pub_user_id, status, remark) VALUES
('ZB2026001', '阿莫西林胶囊', '华北制药', '0.25g×24粒/盒，铝塑泡罩', 120000, '2026-12-15', 50000.00, 2, 0, '要求提供药品 GMP 证书复印件'),
('ZB2026002', '布洛芬缓释胶囊', '中美史克', '0.3g×20粒/盒，铝塑泡罩', 80000,  '2026-12-20', 30000.00, 2, 0, '投标单位须具备药品经营许可证'),
('ZB2026003', '头孢克肟分散片', '齐鲁制药', '50mg×12片/盒，双铝包装',  60000,  '2026-11-30', 40000.00, 2, 0, '近三年无质量事故记录');

INSERT INTO t_bid (tender_id, bid_user_id, bid_date, legal_person, phone, batch_no, produce_date, valid_date, total_amount, deposit_pay_date, status, remark) VALUES
(1, 3, '2026-11-01', '王建民', '0791-88882002', 'PH20260901', '2026-09-01', '2028-08-31', 1560000.00, '2026-11-02', 0, '含税含运费'),
(2, 3, '2026-11-03', '王建民', '0791-88882002', 'PH20260815', '2026-08-15', '2028-08-14', 960000.00,  '2026-11-04', 0, '可分批发货');

INSERT INTO t_message (user_id, tender_id, title, content, parent_id) VALUES
(3, 1, '关于交货期的疑问', '请问阿莫西林胶囊的中标后交货周期是多少天？我方可在 15 日内完成首批交付。', 0),
(2, 1, '回复：关于交货期的疑问', '首批交货期为中标通知发出后 20 日内，请按此安排生产计划。', 1),
(3, NULL, '留言板测试', '本系统留言功能正常，欢迎各位同行交流。', 0);

INSERT INTO t_log (user_id, action, target, ip) VALUES
(9, '初始化数据', '系统建库', '127.0.0.1');

-- 验证查询
SELECT '用户' AS 表名, COUNT(*) AS 记录数 FROM t_user
UNION ALL SELECT '招标信息', COUNT(*) FROM t_tender
UNION ALL SELECT '投标信息', COUNT(*) FROM t_bid
UNION ALL SELECT '留言',     COUNT(*) FROM t_message;
