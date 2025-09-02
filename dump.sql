-- MySQL dump 10.13  Distrib 8.1.0, for Linux (x86_64)
--
-- Host: 10.10.110.47    Database: datahub
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `dt_access_token`
--

DROP TABLE IF EXISTS `dt_access_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_access_token` (
  `id` bigint NOT NULL COMMENT 'key',
  `user_id` bigint DEFAULT NULL COMMENT 'user id',
  `token` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT 'token',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_access_token`
--

LOCK TABLES `dt_access_token` WRITE;
/*!40000 ALTER TABLE `dt_access_token` DISABLE KEYS */;
INSERT INTO `dt_access_token` VALUES (18432822219200,18099619239488,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiIxNzcxOTdhYS04YTRiLTQxNjUtYjMxYi0wOTY0NTYwZmRmMDYiLCJhdWQiOiIxODA5OTYxOTIzOTQ4OCIsInN1YiI6IuS9oOWlveaIkeWlveWkp-WutuWlvSIsImlhdCI6MTc1MzQzNjgyMywiZXhwIjoxNzUzNDQ3NjIzfQ.AvuOdmK70HoZSDS0_W1HrCY2lk6pnR7q6nuAR-JkMN4','2025-07-25 09:47:20','2025-07-25 09:47:20'),(18652636632416,18542182814816,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiJiMTdjMjUwZS04NTkyLTQ5YjYtOGQxNC03NTVmNzY1ZjRlMGIiLCJhdWQiOiIxODU0MjE4MjgxNDgxNiIsInN1YiI6InRlc3QiLCJpYXQiOjE3NTUxNTQxMjMsImV4cCI6MTc1NTE2NDkyM30.P0PqdMXx1jWZapUoUkjLNUrw5Hhxq7FyfNbNI5kVGMw','2025-08-14 06:48:43','2025-08-14 06:48:43'),(18663342240704,18550749862240,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiI4OTljZmIwMC1iZTI5LTQ3ZjUtYjkxOS03MzlhNTg1MjM2YWMiLCJhdWQiOiIxODU1MDc0OTg2MjI0MCIsInN1YiI6InRlc3QyIiwiaWF0IjoxNzU1MjM3NzYxLCJleHAiOjE3NTUyNDg1NjF9.IJw-ydGhDKDyM3YprXCvTgSPi13VYHZv3w_t9FewJk4','2025-08-15 06:02:46','2025-08-15 06:02:46'),(18663480360672,18543148342240,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiI5YzhiODU2Zi0zZmQ2LTQ5M2ItODNlYy1hODkwNGFkNWJhY2MiLCJhdWQiOiIxODU0MzE0ODM0MjI0MCIsInN1YiI6ImxpemhpbnVhbiIsImlhdCI6MTc1NTIzODg0MCwiZXhwIjoxNzU1MjQ5NjQwfQ.SEyfn_eNa0SmvHqIToDynIg8GcR_gMeDKXdzClVqTq8','2025-08-15 06:20:40','2025-08-15 06:20:40'),(18665042262112,18631941951584,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiJlZGVkN2Q5NS1mMDUxLTQ1MDQtYThmOS00MzdmYzBmNzM2NmEiLCJhdWQiOiIxODYzMTk0MTk1MTU4NCIsInN1YiI6Iml0X2F1ZGl0IiwiaWF0IjoxNzU1MjUxMDQyLCJleHAiOjE3NTUyNjE4NDJ9.YkkNkrgghGB7mr-1A8YfflayuIrEVSOJ92j-pFb-br0','2025-08-15 09:44:02','2025-08-15 09:44:02'),(18732386549472,18510021997888,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiI0Yzk3MzVjMy1lYjc3LTRiNzEtYjg1MC1hYTZhNjk2YmNkYzYiLCJhdWQiOiIxODUxMDAyMTk5Nzg4OCIsInN1YiI6ImxpemhlbmRvbmciLCJpYXQiOjE3NTU3NzcxNjksImV4cCI6MTc1NTc4Nzk2OX0.DidqJbjDUTrKATyELUmhlsUs1x_w1njvVGVeOM6Nw4E','2025-08-21 11:52:49','2025-08-21 11:52:49'),(18741279031392,1,'eyJhbGciOiJIUzI1NiJ9.eyJqdGkiOiIyNzMwNDhkZi1lZGFjLTQzM2YtYmJmYy05MzVmMmU1MzA0MmYiLCJhdWQiOiIxIiwic3ViIjoiYWRtaW4iLCJpYXQiOjE3NTU4NDY2NDIsImV4cCI6MTc1NTg1NzQ0Mn0.gAS0X22WfZH62YGfc8jlwX-h_JBIwKC-IJ2e7cJO4N4','2025-08-22 07:10:44','2025-08-22 07:10:44');
/*!40000 ALTER TABLE `dt_access_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_datasource`
--

DROP TABLE IF EXISTS `dt_datasource`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_datasource` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'key',
  `name` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT 'data source name',
  `note` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT 'description',
  `type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'data source type: 0:mysql,1:postgresql,2:hive,3:spark',
  `connection_params` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT 'json connection params',
  `origin_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  `create_user` bigint DEFAULT NULL COMMENT '创建用户ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `t_ds_datasource_name_un` (`name`,`type`)
) ENGINE=InnoDB AUTO_INCREMENT=18631963933153 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_datasource`
--

LOCK TABLES `dt_datasource` WRITE;
/*!40000 ALTER TABLE `dt_datasource` DISABLE KEYS */;
INSERT INTO `dt_datasource` VALUES (18542210241504,'StarRocks生产RD','','STARROCKS','{\"userName\":\"hbn_rd\",\"password\":\"IUAjJCVeJipjalpWYWpWbmNFMXNXVlZqZW5OUE9BPT0=\",\"address\":\"jdbc:mysql://HBD.bigdata.hbn.cn:9030\",\"database\":\"business_trade\",\"jdbcUrl\":\"jdbc:mysql://HBD.bigdata.hbn.cn:9030/business_trade\",\"driverClassName\":\"com.mysql.cj.jdbc.Driver\",\"validationQuery\":\"select 1\",\"props\":{}}','{\"type\":\"STARROCKS\",\"id\":null,\"name\":\"StarRocks生产RD\",\"note\":\"\",\"host\":\"HBD.bigdata.hbn.cn\",\"port\":9030,\"database\":\"business_trade\",\"userName\":\"hbn_rd\",\"password\":\"r6Uj5gpMlYUczsO8\",\"other\":{}}','2025-08-04 07:10:17','2025-08-14 10:47:17',1),(18587675979104,'StarRocks生产环境ETL','用于数据处理！非数据开发，禁用此数据源','STARROCKS','{\"userName\":\"hbn_etl\",\"password\":\"IUAjJCVeJipUM2N6UmtWWVlqSkNibFpvZUd4elp3PT0=\",\"address\":\"jdbc:mysql://HBD.bigdata.hbn.cn:9030\",\"database\":\"input_flow\",\"jdbcUrl\":\"jdbc:mysql://HBD.bigdata.hbn.cn:9030/input_flow\",\"driverClassName\":\"com.mysql.cj.jdbc.Driver\",\"validationQuery\":\"select 1\",\"props\":{}}','{\"type\":\"STARROCKS\",\"id\":18587675979104,\"name\":\"StarRocks生产环境ETL\",\"note\":\"用于数据处理！非数据开发，禁用此数据源\",\"host\":\"HBD.bigdata.hbn.cn\",\"port\":9030,\"database\":\"input_flow\",\"userName\":\"hbn_etl\",\"password\":\"Ow3FEXb2BnVhxlsg\",\"other\":{}}','2025-08-08 09:50:18','2025-08-14 10:47:17',1),(18631963933152,'审计SR数据源','用来审计的数据源','STARROCKS','{\"userName\":\"it_audit\",\"password\":\"IUAjJCVeJipUM2N6UmtWWVlqSkNibFpvZUd4elp3PT0=\",\"address\":\"jdbc:mysql://HBD.bigdata.hbn.cn:9030\",\"database\":\"ods_oms_data\",\"jdbcUrl\":\"jdbc:mysql://HBD.bigdata.hbn.cn:9030/ods_oms_data\",\"driverClassName\":\"com.mysql.cj.jdbc.Driver\",\"validationQuery\":\"select 1\",\"props\":{}}','{\"type\":\"STARROCKS\",\"id\":18631963933152,\"name\":\"审计SR数据源\",\"note\":\"用来审计的数据源\",\"host\":\"HBD.bigdata.hbn.cn\",\"port\":9030,\"database\":\"ods_oms_data\",\"userName\":\"it_audit\",\"password\":\"Ow3FEXb2BnVhxlsg\",\"other\":{}}','2025-08-12 09:56:58','2025-08-14 10:47:17',1);
/*!40000 ALTER TABLE `dt_datasource` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_datasource_user_relation`
--

DROP TABLE IF EXISTS `dt_datasource_user_relation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_datasource_user_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'key',
  `datasource_id` bigint NOT NULL COMMENT 'data source id',
  `user_id` bigint NOT NULL COMMENT 'user id',
  `status` tinyint NOT NULL COMMENT '0:true,1:false',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  UNIQUE KEY `ds_user` (`datasource_id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_datasource_user_relation`
--

LOCK TABLES `dt_datasource_user_relation` WRITE;
/*!40000 ALTER TABLE `dt_datasource_user_relation` DISABLE KEYS */;
INSERT INTO `dt_datasource_user_relation` VALUES (24,18542210241504,18542182814816,1,'2025-08-08 07:54:57','2025-08-08 07:54:57'),(25,18542210241504,18543148342240,1,'2025-08-08 07:54:57','2025-08-08 07:54:57'),(26,18542210241504,18550749862240,1,'2025-08-08 07:54:57','2025-08-08 07:54:57'),(27,18631963933152,18631941951584,1,'2025-08-12 09:57:23','2025-08-12 09:57:23');
/*!40000 ALTER TABLE `dt_datasource_user_relation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_module`
--

DROP TABLE IF EXISTS `dt_module`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_module` (
  `id` bigint NOT NULL COMMENT 'ID',
  `chinese_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'chinese name',
  `english_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'english name',
  `parent_id` bigint DEFAULT NULL COMMENT 'parent id',
  `status` tinyint DEFAULT '0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_module`
--

LOCK TABLES `dt_module` WRITE;
/*!40000 ALTER TABLE `dt_module` DISABLE KEYS */;
INSERT INTO `dt_module` VALUES (1,'首页','home',NULL,0,'2025-07-25 09:47:00','2025-07-25 09:47:00'),(2,'数据治理','data-governance',NULL,0,'2025-07-15 10:10:05','2025-07-15 10:33:47'),(3,'系统设置','system-settings',NULL,0,'2025-07-15 10:10:05','2025-07-15 10:33:47'),(4,'用户设置','user-management',NULL,0,'2025-07-15 10:10:05','2025-07-15 10:33:47'),(5,'数据查询','data-query',NULL,0,'2025-08-06 06:58:24','2025-08-06 06:58:24'),(10,'数据源管理','system-settings_datasource-management',3,0,'2025-07-15 10:31:49','2025-07-15 10:33:47'),(11,'用户管理','user-management_user',4,0,'2025-07-15 10:33:11','2025-07-24 11:54:35'),(12,'角色管理','user-management_role',4,0,'2025-07-15 10:33:11','2025-07-24 11:54:35'),(13,'数据查询','data-governance_data-query',2,0,'2025-07-24 11:49:52','2025-08-06 06:57:54'),(14,'个人中心','user-management_user-center',4,0,'2025-08-04 03:22:54','2025-08-04 03:22:54');
/*!40000 ALTER TABLE `dt_module` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_module_bak`
--

DROP TABLE IF EXISTS `dt_module_bak`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_module_bak` (
  `id` bigint NOT NULL COMMENT 'ID',
  `chinese_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'chinese name',
  `english_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'english name',
  `parent_id` bigint DEFAULT NULL COMMENT 'parent id',
  `status` tinyint DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_module_bak`
--

LOCK TABLES `dt_module_bak` WRITE;
/*!40000 ALTER TABLE `dt_module_bak` DISABLE KEYS */;
INSERT INTO `dt_module_bak` VALUES (1,'工作台','Root',NULL,0,'2024-09-30 09:29:55','2024-09-30 09:29:55'),(2,'系统配置','SystemManagement',NULL,0,'2024-09-30 10:04:09','2024-09-30 10:04:09'),(3,'用户配置','PersonnelManagement',NULL,0,'2024-09-30 10:04:09','2024-09-30 10:04:09'),(4,'数据开发','DataDevelop',NULL,0,'2024-10-22 13:49:51','2024-10-22 13:59:45'),(5,'数据治理','DataManage',NULL,0,'2024-11-05 06:23:01','2025-06-19 10:28:22'),(6,'数据服务','DataService',NULL,0,'2024-11-05 06:29:34','2024-11-05 06:29:34'),(21,'数据查询','DataQuery',5,0,'2024-09-30 10:04:10','2025-06-19 09:54:03'),(22,'离线开发','OfflineEtl',4,0,'2024-09-30 10:04:10','2024-10-22 14:16:45'),(23,'实时开发','RealTimeTask',4,0,'2024-10-22 13:50:47','2024-11-19 09:00:21'),(24,'元数据管理','Dashboard',1,0,'2024-09-30 09:21:14','2024-10-22 14:17:04'),(25,'数据源配置','DataSourceManagement',2,0,'2024-09-30 10:04:41','2024-10-22 14:17:08'),(26,'系统日志','SystemLog',2,0,'2024-09-30 10:04:41','2024-10-22 14:17:10'),(27,'用户管理','UserManagement',3,0,'2024-09-30 10:04:41','2024-10-22 14:17:13'),(28,'角色管理','RoleManagement',3,0,'2024-09-30 10:04:42','2024-10-22 14:17:15'),(29,'菜单管理','MenuManagement',3,0,'2024-09-30 10:04:42','2024-10-22 14:17:19'),(30,'数据同步','RetailDataSync',4,0,'2024-10-22 13:51:38','2024-10-22 14:17:25'),(31,'看板','Index',1,0,'2024-10-22 14:46:24','2024-10-22 14:46:24'),(32,'数据地图','DataMap',5,0,'2024-11-05 06:32:15','2024-11-05 06:32:15'),(33,'项目管理','ProjectManager',4,0,'2024-11-05 12:05:15','2024-11-12 11:05:06'),(101,'开发中心','JobDevelop',22,0,'2024-11-05 12:15:25','2024-11-19 10:13:48');
/*!40000 ALTER TABLE `dt_module_bak` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_project`
--

DROP TABLE IF EXISTS `dt_project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_project` (
  `id` bigint NOT NULL COMMENT 'key',
  `project_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT 'project name',
  `description` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `enabled_flag` tinyint DEFAULT '0' COMMENT '是否正常，正常为1，失效为0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_project`
--

LOCK TABLES `dt_project` WRITE;
/*!40000 ALTER TABLE `dt_project` DISABLE KEYS */;
INSERT INTO `dt_project` VALUES (1,'测试项目','',0,'2024-11-14 12:20:16','2024-11-19 08:44:35');
/*!40000 ALTER TABLE `dt_project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_project_user_relation`
--

DROP TABLE IF EXISTS `dt_project_user_relation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_project_user_relation` (
  `id` bigint NOT NULL COMMENT 'key',
  `user_id` bigint NOT NULL COMMENT 'user code',
  `project_id` bigint NOT NULL COMMENT 'project_id',
  `project_role` tinyint DEFAULT NULL COMMENT '项目管理员人2,项目负责人1,普通用户0',
  `enabled_flag` tinyint DEFAULT '0' COMMENT '正常为1，失效为0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`),
  KEY `user_id_index` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_project_user_relation`
--

LOCK TABLES `dt_project_user_relation` WRITE;
/*!40000 ALTER TABLE `dt_project_user_relation` DISABLE KEYS */;
INSERT INTO `dt_project_user_relation` VALUES (15689659593152,1,1,0,0,'2024-11-19 08:44:26','2024-11-19 08:44:26'),(15689659593280,15313251800000,1,0,0,'2024-11-19 08:44:26','2024-11-19 08:44:26');
/*!40000 ALTER TABLE `dt_project_user_relation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_role`
--

DROP TABLE IF EXISTS `dt_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_role` (
  `id` bigint NOT NULL COMMENT 'ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'english name',
  `role_type` tinyint DEFAULT NULL COMMENT 'admin:0, general:1',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '注释',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_role`
--

LOCK TABLES `dt_role` WRITE;
/*!40000 ALTER TABLE `dt_role` DISABLE KEYS */;
INSERT INTO `dt_role` VALUES (1,'超级管理员',0,'超级管理员账户，具有唯一性','2024-09-26 08:31:16','2024-10-11 06:42:00'),(15266919235904,'普通用户角色',1,'普通角色','2024-10-12 03:20:07','2024-10-12 03:20:07');
/*!40000 ALTER TABLE `dt_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_role_module_relation`
--

DROP TABLE IF EXISTS `dt_role_module_relation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_role_module_relation` (
  `id` bigint NOT NULL COMMENT 'ID',
  `role_id` bigint DEFAULT NULL COMMENT 'chinese name',
  `module_id` bigint DEFAULT NULL COMMENT 'parent id',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_role_module_relation`
--

LOCK TABLES `dt_role_module_relation` WRITE;
/*!40000 ALTER TABLE `dt_role_module_relation` DISABLE KEYS */;
INSERT INTO `dt_role_module_relation` VALUES (18540466526784,18539768453216,2,'2025-08-04 03:23:15','2025-08-04 03:23:15'),(18540466547776,18539768453216,4,'2025-08-04 03:23:15','2025-08-04 03:23:15'),(18540466577088,18539768453216,13,'2025-08-04 03:23:15','2025-08-04 03:23:15'),(18551585347777,18539768453216,5,'2025-08-06 07:56:15','2025-08-06 07:56:15'),(18564839837536,15266919235904,3,'2025-08-06 08:16:51','2025-08-06 08:16:51'),(18564839846496,15266919235904,4,'2025-08-06 08:16:51','2025-08-06 08:16:51'),(18564839855200,15266919235904,5,'2025-08-06 08:16:51','2025-08-06 08:16:51'),(18564839863648,15266919235904,10,'2025-08-06 08:16:51','2025-08-06 08:16:51'),(18564839872224,15266919235904,14,'2025-08-06 08:16:52','2025-08-06 08:16:52');
/*!40000 ALTER TABLE `dt_role_module_relation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_sql_note`
--

DROP TABLE IF EXISTS `dt_sql_note`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_sql_note` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `tab_id` varchar(50) NOT NULL COMMENT '前端tabId',
  `title` varchar(200) NOT NULL COMMENT '笔记名称',
  `content` text NOT NULL COMMENT 'SQL内容',
  `datasource_id` bigint DEFAULT NULL COMMENT '查询限制条数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB AUTO_INCREMENT=18720235481697 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='SQL笔记表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_sql_note`
--

LOCK TABLES `dt_sql_note` WRITE;
/*!40000 ALTER TABLE `dt_sql_note` DISABLE KEYS */;
INSERT INTO `dt_sql_note` VALUES (18501759899072,1,'note-1-1753975387650','使用什么','select * from xxxx',18086870785216,'2025-07-31 23:23:34','2025-08-04 09:46:07'),(18509089986624,1,'note-1-1754032661794','你好呀','你看好呀',18086870785216,'2025-08-01 15:17:44','2025-08-01 15:28:40'),(18542969284448,18510021997888,'note-18510021997888-1754297314304','1112','se',18542210241504,'2025-08-04 16:49:07','2025-08-04 16:49:07'),(18542981542880,18510021997888,'note-18510021997888-1754297368251','2025-08-04 16:49:28.251','select * from business_trade.dwd_sale_ks_order_base_da',18542210241504,'2025-08-04 16:50:43','2025-08-08 16:58:07'),(18554921507264,1,'note-1-1754390613336','天猫货品销售数据','select\n  a.stat_date,\n  sum(a.payment_amount) as dabo_payment_amt,\n  sum(a.refund_amount) as dabo_refund_amt,\n  sum(a.payment_amount) - sum(a.refund_amount) as dabo_net_sale_amt,\n  case\n    when sum(a.payment_amount) = 0 then 0\n    else sum(a.refund_amount) / sum(a.payment_amount)\n  end as dabo_refund_rate\nfrom\n  rpa_mysql.business_carrier.pre_all_products_daily_tmall a\n  JOIN etl_mid_mysql_prd.feishu_wiki.feishu_business_product_category b on a.product_id = b.product_id\nwhere\n  a.stat_date = \'2025-08-13\'\n  and sales_channel = \'达播\'\ngroup by\n  a.stat_date\nselect\n  *\nfrom\n  business_trade.dwd_wdt_order_base_di\nwhere\n  wdt_product_id = \'907964843848\'\nselect\n  *\nfrom\n  public_dim.dim_wdt_product_info_da\nwhere\n  product_no = \'907964843848\' feishu_wiki.feishu_business_product_category show\ncreate table ods_rpa_data.ods_sale_tmall_tbk_sale_order_di\n  \nCREATE TABLE `ods_sale_tmall_tbk_sale_order_di` (\n  `order_detail_no` varchar(128) NULL COMMENT \"淘宝子订单编号\",\n  `order_no` varchar(128) NULL COMMENT \"淘宝父订单编号\",\n  `confirm_receive_time` datetime NULL COMMENT \"确认收货时间\",\n  `account_pay_time` datetime NULL COMMENT \"账户支出时间\",\n  `order_settle_time` datetime NULL COMMENT \"淘客结算时间\",\n  `order_create_time` datetime NULL COMMENT \"创建时间\",\n  `plan_name` varchar(300) NULL COMMENT \"计划名称\",\n  `product_id` bigint(20) NULL COMMENT \"商品ID\",\n  `product_name` varchar(600) NULL COMMENT \"商品名称\",\n  `actual_deal_amt` decimal(20, 2) NULL COMMENT \"实际成交价格\",\n  `deal_num` decimal(20, 2) NULL COMMENT \"成交商品数\",\n  `commission_rate` varchar(60) NULL COMMENT \"佣金比例\",\n  `commission_amt` decimal(20, 2) NULL COMMENT \"佣金\",\n  `service_rate` varchar(20) NULL COMMENT \"服务费率\",\n  `service_amt` decimal(20, 4) NULL COMMENT \"服务费金额\",\n  `sale_service_rate` varchar(60) NULL COMMENT \"营销服务费比例\",\n  `sale_service_amt` decimal(20, 2) NULL COMMENT \"营销服务费金额\",\n  `sale_service_rate_form` decimal(20, 2) NULL COMMENT \"营销服务费比率构成\",\n  `sale_service_amt_form` decimal(20, 2) NULL COMMENT \"营销服务费金额构成\",\n  `source_nickname` varchar(300) NULL COMMENT \"来源或淘客昵称\",\n  `leader_name` varchar(150) NULL COMMENT \"团长名称\",\n  `is_presale_unpay` varchar(10) NULL COMMENT \"是否预售未付款订单\",\n  `remark` varchar(600) NULL COMMENT \"备注\",\n  `update_time` datetime NULL COMMENT \"落库时间\",\n  `etl_time` datetime NULL COMMENT \"ETL时间\"\n) ENGINE = OLAP \n  PRIMARY KEY (`order_detail_no`) \n  COMMENT \"淘宝订单数据表\"\n  DISTRIBUTED BY HASH (`order_detail_no`) \n  PROPERTIES (\n  \"compression\" = \"LZ4\",\n  \"fast_schema_evolution\" = \"true\",\n  \"replicated_storage\" = \"true\",\n  \"replication_num\" = \"3\"\n);',18542210241504,'2025-08-05 18:45:22','2025-08-19 17:34:55'),(18563877534816,18543148342240,'note-18543148342240-1754460676089','2025-08-06 14:11:16.089','select * from ods_oms_data.ods_wdgj_order_detail limit 100',18542210241504,'2025-08-06 14:11:33','2025-08-11 09:29:41'),(18587281363424,18510021997888,'note-18510021997888-1754643481380','2025-08-08 16:58:01.380','select * from business_trade.dwd_sale_ks_order_base_da limit 100',18542210241504,'2025-08-08 16:58:55','2025-08-08 16:58:55'),(18587820257376,1,'note-1-1754646662980','查询的sql','CREATE TABLE finance_analysis.dws_sal_send_analysis_mi like finance_analysis.dws_supply_channel_sal_send_analysis_mi show\ncreate table finance_analysis.dws_sal_send_analysis_mi\ndrop table finance_analysis.dws_sal_send_analysis_mi\nalter table business_trade.dws_finance_dy_product_stock_inout_di\n\nadd column dy_channel_type varchar(50) comment \'渠道类型\' after master_nickname;\n\ndrop table dwd_finance_tmall_tbk_commission_order_di\n  ',18587675979104,'2025-08-08 18:09:07','2025-08-20 17:30:06'),(18640186068832,1,'note-1-1755056642473','2025-08-13 11:44:02.473','SELECT\n  `DATART_VTABLE`.`日期` AS `日期`,\n  SUM(\n    `DATART_VTABLE`.`E客服评价-很满意` + `DATART_VTABLE`.`E客服评价-满意`\n  ) / SUM(`DATART_VTABLE`.`E客服评价-收到评价数`) AS `满意率`,\n  SUM(`DATART_VTABLE`.`售前人数`) AS `售前人数`,\n  SUM(`DATART_VTABLE`.`询单->最终付款人数`) / SUM(`DATART_VTABLE`.`询单人数`) AS `转化率`,\n  SUM(`DATART_VTABLE`.`响应总耗时（秒）`) / SUM(`DATART_VTABLE`.`响应总次数`) AS `平均响应时长`,\n  SUM(`DATART_VTABLE`.`客服销售额`) / SUM(`DATART_VTABLE`.`客服销售人数`) AS `客单价`,\n  SUM(`DATART_VTABLE`.`接待人数`) AS `接待人数`,\n  SUM(`DATART_VTABLE`.`客服销售额`) AS `客服销售额`,\n  SUM(\n    ROUND(\n      `DATART_VTABLE`.`接待人数` / `DATART_VTABLE`.`售前人数`,\n      2\n    )\n  ) AS `人均接待量`\nFROM\n  (\n    select\n      a.dt as \'日期\',\n      a.group_type as \'客服类型\',\n      wangwang_payments AS \'客服销售额\',\n      `wangwang_paid_num` AS \'客服销售人数\',\n      `consult_num` AS \'咨询人数\',\n      `ask_num` AS \'询单人数\',\n      `service_num` AS \'接待人数\',\n      `total_reply_cost` AS \'响应总耗时（秒）\',\n      `total_reply_times` AS \'响应总次数\',\n      `ask_today_final_paid_num` AS \'询单->最终付款人数\',\n      `send_eval_num` AS \'E客服评价-发出评价数\',\n      `receive_eval_num` AS \'E客服评价-收到评价数\',\n      `very_satisfied_num` AS \'E客服评价-很满意\',\n      `satisfied_num` AS \'E客服评价-满意\',\n      `today_after_reception_num` AS \'当日售后接待人数\',\n      `three_days_after_reception_again_num` AS \'当日后三日内售后接待人数\',\n      coalesce(c.presale_total_staff, 0) as \'售前人数\',\n      coalesce(c.aftersale_total_staff, 0) as \'售后人数\'\n    from\n      (\n        SELECT\n          case\n            when b.group_name in (\'售前组\', \'网萌长期合作客服\', \'臣信长期售前\', \'25年臣信临促售前\') then \'售前\'\n            when b.group_name in (\'售后组\', \'网萌售后\', \'臣信长期售后\', \'25年臣信临促售后\', \'售前支援售后\') then \'售后\'\n            else \'-\'\n          end as group_type,\n          date_format (a.the_date, \'%Y-%m-%d\') as dt,\n          sum(ask_today_final_paid_num) as ask_today_final_paid_num,\n          sum(wangwang_payments) as wangwang_payments,\n          sum(ask_num) as ask_num,\n          sum(wangwang_paid_num) as wangwang_paid_num,\n          sum(wangwang_paid_item_num) as wangwang_paid_item_num,\n          sum(consult_num) as consult_num,\n          sum(service_num) as service_num,\n          sum(total_reply_cost) as total_reply_cost,\n          sum(total_reply_times) as total_reply_times,\n          sum(send_eval_num) as send_eval_num,\n          sum(receive_eval_num) as receive_eval_num,\n          sum(very_satisfied_num) as very_satisfied_num,\n          sum(satisfied_num) as satisfied_num,\n          sum(today_after_reception_num) as today_after_reception_num,\n          sum(three_days_after_reception_again_num) as three_days_after_reception_again_num\n        FROM\n          etl_mid_mysql_prd.collector.chitu_wangwang_kpis a\n          left join etl_mid_mysql_prd.collector.chitu_wangwang_info b on a.wangwang_nick = trim(b.wangwang_nick)\n        where\n          the_date >= \'2025-07-08\'\n          and the_date <= \'2025-07-15\'\n        group by\n          case\n            when b.group_name in (\'售前组\', \'网萌长期合作客服\', \'臣信长期售前\', \'25年臣信临促售前\') then \'售前\'\n            when b.group_name in (\'售后组\', \'网萌售后\', \'臣信长期售后\', \'25年臣信临促售后\', \'售前支援售后\') then \'售后\'\n            else \'-\'\n          end,\n          the_date\n      ) a\n      left join (\n        select\n          \'售前\' as group_type,\n          presale_total_staff,\n          0 as aftersale_total_staff,\n          date as dt\n        from\n          etl_mid_mysql_prd.feishu_wiki.feishu_customer_achievement\n        where\n          `date` >= \'2025-07-08\'\n          and `date` <= \'2025-07-15\'\n        union all\n        select\n          \'售后\' as group_type,\n          0 as presale_total_staff,\n          aftersale_total_staff,\n          date as dt\n        from\n          etl_mid_mysql_prd.feishu_wiki.feishu_customer_achievement\n        where\n          date >= \'2025-07-08\'\n          and date <= \'2025-07-15\'\n      ) c on a.dt = c.dt\n      and a.group_type = c.group_type\n  ) AS `DATART_VTABLE`\nWHERE\n  `DATART_VTABLE`.`客服类型` IN (\'售前\')\nGROUP BY\n  `DATART_VTABLE`.`日期`\nORDER BY\n  `DATART_VTABLE`.`日期` DESC',18542210241504,'2025-08-13 11:47:33','2025-08-13 11:47:40'),(18651053565792,1,'note-1-1755141714281','2025-08-14 11:21:54.281','select \n    a.stat_date,\n    sum(a.payment_amount) as dabo_payment_amt,\n    sum(a.refund_amount) as dabo_refund_amt,\n    sum(a.payment_amount) - sum(a.refund_amount) as dabo_net_sale_amt,\n    case when sum(a.payment_amount) = 0 then 0 else sum(a.refund_amount) / sum(a.payment_amount) end as dabo_refund_rate\nfrom rpa_mysql.business_carrier.pre_all_products_daily_tmall a\nJOIN etl_mid_mysql_prd.feishu_wiki.feishu_business_product_category b on a.product_id = b.product_id\nwhere a.stat_date = \'2025-08-13\' and sales_channel = \'达播\'\ngroup by a.stat_date\n\nselect * from business_trade.dwd_wdt_order_base_di where wdt_product_id=\'907964843848\'\n  \nselect * from public_dim.dim_wdt_product_info_da where product_no =\'907964843848\'  ',18542210241504,'2025-08-14 11:22:36','2025-08-20 09:58:32'),(18720235481696,1,'note-1-1755682206348','淘宝客佣金报表','-- 淘宝客报表\nselect\n  case\n    when b.src_platform_order_detail_no is null then \'全付款\'\n    else \'已付定金\'\n  end as order_type,\n  platform_name,\n  shop_no,\n  shop_name,\n  a.product_id as src_product_no,\n  b.product_name as src_product_name,\n  b.product_no as product_no,\n  b.product_name as product_name,\n  c.suite_prop3 as suite_type,\n  d.product_type as product_type,\n  d.main_prop5 as product_category_name,\n  d.retail_price as retail_price,\n  a.source_nickname as source_nickname,\n  a.leader_name as leader_name,\n  b.sal_stockout_num as sal_stockout_num,\n  a.actual_deal_amt as actual_deal_amt,\n  a.service_rate as service_rate,\n  a.commission_rate as commission_rate\nfrom\n  finance_analysis.dwd_finance_tmall_tbk_commission_order_di a\n  left join business_trade.dwd_finance_order_stock_inout_di b on a.order_detail_no = b.src_platform_order_detail_no\n  left join finance_analysis.dwd_finance_order_suite_group_di c on a.order_detail_no = c.src_platform_order_detail_no\n  left join public_dim.dim_wdt_product_info_da d on b.product_no = d.product_no\nwhere\n  to_date (a.order_settle_time) >= \'2025-08-13\'\n  and to_date (a.order_settle_time) <= \'2025-08-19\'\n  and to_date (b.dt) >= \'2025-08-13\'\n  and to_date (b.dt) <= \'2025-08-19\'\n  and to_date (c.dt) >= \'2025-08-13\'\n  and to_date (c.dt) <= \'2025-08-19\'',18587675979104,'2025-08-20 17:30:39','2025-08-20 17:31:39');
/*!40000 ALTER TABLE `dt_sql_note` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dt_user`
--

DROP TABLE IF EXISTS `dt_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dt_user` (
  `id` bigint NOT NULL COMMENT 'user id',
  `user_code` varchar(64) DEFAULT NULL COMMENT 'user code',
  `user_name` varchar(64) DEFAULT NULL COMMENT 'user name',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `password` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT 'user password',
  `email` varchar(64) DEFAULT NULL COMMENT 'email',
  `phone` varchar(11) DEFAULT NULL COMMENT 'phone',
  `state` tinyint DEFAULT '0' COMMENT 'state 0:disable 1:enable',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_name_unique` (`user_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dt_user`
--

LOCK TABLES `dt_user` WRITE;
/*!40000 ALTER TABLE `dt_user` DISABLE KEYS */;
INSERT INTO `dt_user` VALUES (1,'111111','admin',1,'47a9e05773d0e0eb4155c8b66b15b09b','wangchunshun@hbn.cn','17690135763',0,'2024-09-19 10:10:19','2025-08-01 07:49:46'),(18510021997888,'000001','lizhendong',1,'bc01aad756ee48077dcc92a7ab637c5a','lizhendong@hbn.cn','18517316094',0,'2025-08-01 09:19:06','2025-08-01 09:22:59'),(18510096061632,'1111123','wangchunshun',1,'6b1a92bb4ba17958f51c5a35d24017b7','wangchunshun@hbn.cn','17690135763',0,'2025-08-01 09:28:44','2025-08-01 09:28:44'),(18542182814816,'00002','test',15266919235904,'cc03e747a6afbbcbf8be7668acfebee5','test@hbn.cn','17600000008',0,'2025-08-04 07:06:43','2025-08-04 07:06:43'),(18543148342240,'0000000','lizhinuan',15266919235904,'c0276d62886fb5468273e3cad0f6b32f','lizhinuan@hbn.cn','13719552165',0,'2025-08-04 09:12:26','2025-08-04 09:12:26'),(18550749862240,'54262456','test2',15266919235904,'e10adc3949ba59abbe56e057f20f883e','123245235@dfeg.com','13455677899',0,'2025-08-05 01:42:13','2025-08-05 01:42:13'),(18631941951584,'1000001','it_audit',15266919235904,'4efa1e59a2e9ee70400d7b225a7bd2ba','it_audit@hbn.cn','13423232323',0,'2025-08-12 09:54:06','2025-08-12 09:54:06');
/*!40000 ALTER TABLE `dt_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-09-02 19:43:31
