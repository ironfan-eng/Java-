/*
 Navicat Premium Data Transfer

 Source Server         : 111
 Source Server Type    : MySQL
 Source Server Version : 80037
 Source Host           : localhost:3306
 Source Schema         : snack_mall

 Target Server Type    : MySQL
 Target Server Version : 80037
 File Encoding         : 65001

 Date: 27/11/2025 12:24:05
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cart
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `add_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cart
-- ----------------------------
INSERT INTO `cart` VALUES (3, 2, 3, 1, '2025-11-25 18:47:07');
INSERT INTO `cart` VALUES (4, 3, 6, 2, '2025-11-25 18:47:07');
INSERT INTO `cart` VALUES (12, 5, 2, 1, '2025-11-26 23:04:06');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `parent_id` bigint NULL DEFAULT 0,
  `sort_order` int NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '饮料', 0, 1);
INSERT INTO `category` VALUES (2, '膨化零食', 0, 2);
INSERT INTO `category` VALUES (3, '饼干糕点', 0, 3);
INSERT INTO `category` VALUES (4, '碳酸饮料', 1, 1);
INSERT INTO `category` VALUES (5, '果汁饮料', 1, 2);
INSERT INTO `category` VALUES (6, 'ces', 0, 1);
INSERT INTO `category` VALUES (7, '1', 6, 0);
INSERT INTO `category` VALUES (8, 'ceshishuju', 7, 0);

-- ----------------------------
-- Table structure for flash_sale_product
-- ----------------------------
DROP TABLE IF EXISTS `flash_sale_product`;
CREATE TABLE `flash_sale_product`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `sale_price` decimal(10, 2) NOT NULL COMMENT '秒杀价格',
  `stock` int NOT NULL COMMENT '秒杀库存',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-未开始, 1-进行中, 2-已结束',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of flash_sale_product
-- ----------------------------
INSERT INTO `flash_sale_product` VALUES (1, 1, 2.50, 50, '2025-11-26 10:00:00', '2025-11-26 12:00:00', 1, '2025-11-26 19:06:02');
INSERT INTO `flash_sale_product` VALUES (2, 4, 3.50, 80, '2025-11-26 10:00:00', '2025-11-26 12:00:00', 2, '2025-11-26 19:06:02');
INSERT INTO `flash_sale_product` VALUES (3, 3, 3.00, 60, '2025-11-26 20:00:00', '2025-11-26 22:00:00', 2, '2025-11-26 19:06:02');
INSERT INTO `flash_sale_product` VALUES (4, 7, 4.80, 40, '2025-11-26 20:00:00', '2025-11-26 22:00:00', 2, '2025-11-26 19:06:02');
INSERT INTO `flash_sale_product` VALUES (5, 1, 0.01, 0, '2025-11-24 16:00:00', '2025-11-27 16:00:00', 2, '2025-11-26 19:28:22');
INSERT INTO `flash_sale_product` VALUES (6, 2, 0.11, 1, '2025-11-24 16:00:00', '2025-11-26 16:00:00', 1, '2025-11-26 19:28:38');
INSERT INTO `flash_sale_product` VALUES (7, 9, 0.01, 0, '2025-11-24 16:00:00', '2025-11-27 16:00:00', 1, '2025-11-26 19:45:11');
INSERT INTO `flash_sale_product` VALUES (8, 6, 0.01, 0, '2025-11-24 16:00:00', '2025-11-27 16:00:00', 2, '2025-11-26 21:04:07');

-- ----------------------------
-- Table structure for integral_exchange_order
-- ----------------------------
DROP TABLE IF EXISTS `integral_exchange_order`;
CREATE TABLE `integral_exchange_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `integral_cost` int NOT NULL COMMENT '花费积分',
  `quantity` int NULL DEFAULT 1,
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-待发货, 1-已发货, 2-已完成',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of integral_exchange_order
-- ----------------------------
INSERT INTO `integral_exchange_order` VALUES (1, 5, 'EX3b89e343d58546c4', 1, '5元优惠券', NULL, 300, 1, 0, '2025-11-26 19:50:04', '2025-11-26 19:50:04');
INSERT INTO `integral_exchange_order` VALUES (2, 5, 'EX2c3e8b73fe254daa', 2, '免运费券', 'http://localhost:8080/images/f80bd536-692d-4879-99be-63ee1d9bd6a4.png', 200, 1, 0, '2025-11-26 21:03:21', '2025-11-26 21:03:21');
INSERT INTO `integral_exchange_order` VALUES (3, 5, 'EXa7f683c4a62540c6', 4, 'fwefw', 'http://localhost:8080/images/900c1593-7e9c-44a1-8e91-7b1f53dcda5a.png', 100, 1, 0, '2025-11-26 21:04:30', '2025-11-26 21:04:30');

-- ----------------------------
-- Table structure for integral_mall_product
-- ----------------------------
DROP TABLE IF EXISTS `integral_mall_product`;
CREATE TABLE `integral_mall_product`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `required_integral` int NOT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `stock` int NULL DEFAULT 0,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of integral_mall_product
-- ----------------------------
INSERT INTO `integral_mall_product` VALUES (1, '5元优惠券', 300, NULL, 99, '购物满20元可用的5元优惠券');
INSERT INTO `integral_mall_product` VALUES (2, '免运费券', 200, 'http://localhost:8080/images/f80bd536-692d-4879-99be-63ee1d9bd6a4.png', 99, '单笔订单免运费一次');
INSERT INTO `integral_mall_product` VALUES (3, '零食大礼包', 800, 'http://localhost:8080/images/bbd33a55-b296-4883-b38b-4470523a0c96.png', 50, '多种人气零食组合礼包');
INSERT INTO `integral_mall_product` VALUES (4, 'fwefw', 100, 'http://localhost:8080/images/900c1593-7e9c-44a1-8e91-7b1f53dcda5a.png', 9, 'fwfwwef');

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `total_price` decimal(10, 2) NOT NULL,
  `origin_price` decimal(10, 2) NOT NULL,
  `status` tinyint NOT NULL,
  `pay_type` tinyint NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (1, 1, 'T20231125001', 12.00, 12.00, 2, 1, '2025-11-25 18:47:07', '2025-11-26 14:13:22');
INSERT INTO `order` VALUES (2, 2, 'T20231125002', 17.48, 18.40, 2, 2, '2025-11-25 18:47:07', '2025-11-25 18:47:07');
INSERT INTO `order` VALUES (3, 2, 'T20231125003', 9.50, 10.00, 2, 1, '2025-11-25 18:47:07', '2025-11-26 14:31:49');
INSERT INTO `order` VALUES (4, 3, 'T20231125004', 13.68, 15.20, 5, 2, '2025-11-25 18:47:07', '2025-11-25 18:47:07');
INSERT INTO `order` VALUES (5, 3, 'T20231125005', 10.80, 12.00, 0, NULL, '2025-11-25 18:47:07', '2025-11-25 18:47:07');
INSERT INTO `order` VALUES (6, 1, '9c3b40060bda4a9eb37d99baed008f6f', 19.00, 19.00, 5, 1, '2025-11-25 19:38:57', '2025-11-26 14:13:19');
INSERT INTO `order` VALUES (7, 5, '52c6e73a62a44980be8c6f6f8cf1e1e4', 24.60, 24.60, 5, 1, '2025-11-26 14:32:59', '2025-11-26 14:56:50');
INSERT INTO `order` VALUES (8, 5, 'aacc6f0ed33845faba9930c57f362850', 7.30, 7.30, 1, 2, '2025-11-26 14:56:18', '2025-11-26 14:56:20');
INSERT INTO `order` VALUES (9, 5, '29b8b605b91740d89e0f31faaa239c2a', 0.01, 3.50, 1, 1, '2025-11-26 19:34:43', '2025-11-26 19:34:43');
INSERT INTO `order` VALUES (10, 5, 'a38916d1bd6648619765aab23bc7f582', 0.01, 0.10, 1, 1, '2025-11-26 19:45:15', '2025-11-26 19:45:15');
INSERT INTO `order` VALUES (11, 5, '84f7c06138284e2ab67b85ac67cb869c', 1430.00, 1430.00, 1, 1, '2025-11-26 19:46:08', '2025-11-26 19:46:21');
INSERT INTO `order` VALUES (12, 5, 'EX3b89e343d58546c4', 0.00, 0.00, 1, 3, '2025-11-26 19:50:04', '2025-11-26 19:50:04');
INSERT INTO `order` VALUES (13, 5, 'eac0c5977ccf410189df42394711ab10', 6.99, 7.60, 0, NULL, '2025-11-26 20:59:33', '2025-11-26 20:59:33');
INSERT INTO `order` VALUES (14, 5, 'EX2c3e8b73fe254daa', 0.00, 0.00, 1, 3, '2025-11-26 21:03:22', '2025-11-26 21:03:22');
INSERT INTO `order` VALUES (15, 5, 'EXa7f683c4a62540c6', 0.00, 0.00, 1, 3, '2025-11-26 21:04:31', '2025-11-26 21:04:31');
INSERT INTO `order` VALUES (16, 5, '2798c6d32bdc4d60a251f9361a7b1ca7', 0.01, 4.20, 1, 1, '2025-11-26 21:04:46', '2025-11-26 21:04:48');

-- ----------------------------
-- Table structure for order_item
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `quantity` int NOT NULL,
  `price_at_time` decimal(10, 2) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_item
-- ----------------------------
INSERT INTO `order_item` VALUES (1, 1, 1, '可口可乐 330ml', NULL, 2, 3.50);
INSERT INTO `order_item` VALUES (2, 1, 4, '薯片（原味）', NULL, 1, 5.00);
INSERT INTO `order_item` VALUES (3, 2, 4, '薯片（原味）', NULL, 2, 5.00);
INSERT INTO `order_item` VALUES (4, 2, 6, '夹心饼干', NULL, 2, 4.20);
INSERT INTO `order_item` VALUES (5, 3, 3, '果粒橙 450ml', NULL, 1, 4.50);
INSERT INTO `order_item` VALUES (6, 3, 5, '薯片（番茄味）', NULL, 1, 5.50);
INSERT INTO `order_item` VALUES (7, 4, 7, '巧克力曲奇', NULL, 1, 6.80);
INSERT INTO `order_item` VALUES (8, 4, 6, '夹心饼干', NULL, 2, 4.20);
INSERT INTO `order_item` VALUES (9, 5, 8, '海盐苏打饼干', NULL, 3, 4.00);
INSERT INTO `order_item` VALUES (10, 6, 1, '可口可乐 330ml', NULL, 4, 3.50);
INSERT INTO `order_item` VALUES (11, 6, 4, '薯片（原味）', NULL, 1, 5.00);
INSERT INTO `order_item` VALUES (12, 7, 1, '可口可乐 330ml', 'http://localhost:8080/images/154eaa1ec7ad4d21be0b54a95f945fc7.png', 2, 3.50);
INSERT INTO `order_item` VALUES (13, 7, 4, '薯片（原味）', 'http://localhost:8080/images/31593427bdb1451eab0495d60802a978.png', 2, 5.00);
INSERT INTO `order_item` VALUES (14, 7, 2, '雪碧 500ml', 'http://localhost:8080/images/65d751b54b74488da0d1ac88db0e0e1c.png', 2, 3.80);
INSERT INTO `order_item` VALUES (15, 8, 1, '可口可乐 330ml', 'http://localhost:8080/images/154eaa1ec7ad4d21be0b54a95f945fc7.png', 1, 3.50);
INSERT INTO `order_item` VALUES (16, 8, 2, '雪碧 500ml', 'http://localhost:8080/images/65d751b54b74488da0d1ac88db0e0e1c.png', 1, 3.80);
INSERT INTO `order_item` VALUES (17, 9, 1, '可口可乐 330ml [秒杀]', 'http://localhost:8080/images/154eaa1ec7ad4d21be0b54a95f945fc7.png', 1, 0.01);
INSERT INTO `order_item` VALUES (18, 10, 9, 'ces [秒杀]', 'http://localhost:8080/images/d16b41aebf8d4d3b930ce46b13833f7f.png', 1, 0.01);
INSERT INTO `order_item` VALUES (19, 11, 5, '薯片（番茄味）', NULL, 260, 5.50);
INSERT INTO `order_item` VALUES (20, 12, 1, '5元优惠券 [积分兑换]', NULL, 1, 0.00);
INSERT INTO `order_item` VALUES (21, 13, 2, '雪碧 500ml', 'http://localhost:8080/images/65d751b54b74488da0d1ac88db0e0e1c.png', 2, 3.80);
INSERT INTO `order_item` VALUES (22, 14, 2, '免运费券 [积分兑换]', 'http://localhost:8080/images/f80bd536-692d-4879-99be-63ee1d9bd6a4.png', 1, 0.00);
INSERT INTO `order_item` VALUES (23, 15, 4, 'fwefw [积分兑换]', 'http://localhost:8080/images/900c1593-7e9c-44a1-8e91-7b1f53dcda5a.png', 1, 0.00);
INSERT INTO `order_item` VALUES (24, 16, 6, '夹心饼干 [秒杀]', NULL, 1, 0.01);

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `price` decimal(10, 2) NOT NULL,
  `stock` int NULL DEFAULT 0,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `category_id` bigint NULL DEFAULT NULL,
  `is_on_sale` tinyint NULL DEFAULT 1,
  `sales` int NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product
-- ----------------------------
INSERT INTO `product` VALUES (1, '可口可乐 330ml', 3.50, 198, 'http://localhost:8080/images/154eaa1ec7ad4d21be0b54a95f945fc7.png', '冰爽可乐，提神解腻ggwwef', 4, 1, 32, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (2, '雪碧 500ml', 3.80, 149, 'http://localhost:8080/images/65d751b54b74488da0d1ac88db0e0e1c.png', '清爽柠檬味汽水', 4, 1, 21, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (3, '果粒橙 450ml', 4.50, 120, NULL, '含果粒的橙汁饮料', 5, 1, 15, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (4, '薯片（原味）', 5.00, 300, 'http://localhost:8080/images/31593427bdb1451eab0495d60802a978.png', '经典原味薯片，追剧必备111', 2, 1, 40, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (5, '薯片（番茄味）', 5.50, 0, NULL, '浓郁番茄味薯片', 2, 1, 285, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (6, '夹心饼干', 4.20, 179, NULL, '香甜夹心饼干', 3, 1, 19, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (7, '巧克力曲奇', 6.80, 160, NULL, '巧克力曲奇饼干', 3, 1, 22, '2025-11-25 18:47:07');
INSERT INTO `product` VALUES (9, 'ces', 0.10, 0, 'http://localhost:8080/images/d16b41aebf8d4d3b930ce46b13833f7f.png', 'fwefwefwe', 3, 1, 1, NULL);
INSERT INTO `product` VALUES (11, '测试数据', 1.00, 1, 'http://localhost:8080/images/f41c6ae6ac4146d2b79c7e53a78fd042.png', 'wfwefwfe', 8, 1, 0, NULL);

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'ROLE_USER', '普通用户');
INSERT INTO `role` VALUES (2, 'ROLE_ADMIN', '系统管理员');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `balance` decimal(10, 2) NULL DEFAULT 0.00,
  `total_consumption` decimal(10, 2) NULL DEFAULT 0.00,
  `level` tinyint NULL DEFAULT 0,
  `status` tinyint NULL DEFAULT 1,
  `integral` int NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'student1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '13800000001', '小明', NULL, 100.00, 350.00, 0, 1, 350, '2025-11-25 18:47:07');
INSERT INTO `user` VALUES (2, 'student2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '13800000002', '小红', NULL, 80.00, 650.00, 1, 1, 650, '2025-11-25 18:47:07');
INSERT INTO `user` VALUES (3, 'student3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '13800000003', '小刚', NULL, 50.00, 1200.00, 2, 1, 1200, '2025-11-25 18:47:07');
INSERT INTO `user` VALUES (4, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '13800000000', '管理员', NULL, 0.00, 0.00, 2, 1, 0, '2025-11-25 18:47:07');
INSERT INTO `user` VALUES (5, '111', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '19023456789', 'ydxx', 'http://localhost:8080/images/30fae9a485014bb580adbbeff52c39dd.png', 1282.67, 1437.33, 2, 1, 937, '2025-11-26 14:32:40');

-- ----------------------------
-- Table structure for user_integral_log
-- ----------------------------
DROP TABLE IF EXISTS `user_integral_log`;
CREATE TABLE `user_integral_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `change_amount` int NOT NULL,
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `current_total` int NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_integral_log
-- ----------------------------
INSERT INTO `user_integral_log` VALUES (1, 1, 100, '注册赠送积分', 100, '2025-11-25 18:47:07');
INSERT INTO `user_integral_log` VALUES (2, 1, 250, '消费获得积分', 350, '2025-11-25 18:47:07');
INSERT INTO `user_integral_log` VALUES (3, 2, 100, '注册赠送积分', 100, '2025-11-25 18:47:07');
INSERT INTO `user_integral_log` VALUES (4, 2, 550, '消费获得积分', 650, '2025-11-25 18:47:07');
INSERT INTO `user_integral_log` VALUES (5, 3, 100, '注册赠送积分', 100, '2025-11-25 18:47:07');
INSERT INTO `user_integral_log` VALUES (6, 3, 1100, '消费获得积分', 1200, '2025-11-25 18:47:07');
INSERT INTO `user_integral_log` VALUES (7, 1, 19, '消费获得积分', 369, '2025-11-25 19:38:59');
INSERT INTO `user_integral_log` VALUES (8, 1, -19, '订单退款扣减积分', 350, '2025-11-26 14:13:19');
INSERT INTO `user_integral_log` VALUES (9, 5, 24, '消费获得积分', 124, '2025-11-26 14:55:18');
INSERT INTO `user_integral_log` VALUES (10, 5, 7, '消费获得积分', 131, '2025-11-26 14:56:20');
INSERT INTO `user_integral_log` VALUES (11, 5, -24, '订单退款扣减积分', 107, '2025-11-26 14:56:51');
INSERT INTO `user_integral_log` VALUES (12, 5, 0, '秒杀消费获得积分', 107, '2025-11-26 19:34:43');
INSERT INTO `user_integral_log` VALUES (13, 5, 0, '消费获得积分', 107, '2025-11-26 19:45:16');
INSERT INTO `user_integral_log` VALUES (14, 5, 1430, '消费获得积分', 1537, '2025-11-26 19:46:21');
INSERT INTO `user_integral_log` VALUES (15, 5, -300, '兑换积分商品：5元优惠券', 1237, '2025-11-26 19:50:04');
INSERT INTO `user_integral_log` VALUES (16, 5, -200, '兑换积分商品：免运费券', 1037, '2025-11-26 21:03:22');
INSERT INTO `user_integral_log` VALUES (17, 5, -100, '兑换积分商品：fwefw', 937, '2025-11-26 21:04:31');
INSERT INTO `user_integral_log` VALUES (18, 5, 0, '消费获得积分', 937, '2025-11-26 21:04:48');

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 1, 1);
INSERT INTO `user_role` VALUES (2, 2, 1);
INSERT INTO `user_role` VALUES (3, 3, 1);
INSERT INTO `user_role` VALUES (4, 4, 2);

SET FOREIGN_KEY_CHECKS = 1;
