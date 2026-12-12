CREATE DATABASE  IF NOT EXISTS `blog_v2_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `blog_v2_db`;
-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: blog_v2_db
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `article_tags`
--

DROP TABLE IF EXISTS `article_tags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_tags` (
  `article_id` int NOT NULL,
  `tag_id` int NOT NULL,
  PRIMARY KEY (`article_id`,`tag_id`),
  KEY `tag_id` (`tag_id`),
  CONSTRAINT `article_tags_ibfk_1` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `article_tags_ibfk_2` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_tags`
--

LOCK TABLES `article_tags` WRITE;
/*!40000 ALTER TABLE `article_tags` DISABLE KEYS */;
INSERT INTO `article_tags` VALUES (2,1),(4,1),(6,1),(8,1),(11,1),(12,1),(13,1),(15,1),(2,3),(6,3),(11,3),(12,3),(5,4),(7,5),(9,5),(14,5),(3,6),(4,6),(5,6),(7,6),(14,6),(15,6),(16,6),(3,7),(8,7),(13,7);
/*!40000 ALTER TABLE `article_tags` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `article_visits`
--

DROP TABLE IF EXISTS `article_visits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_visits` (
  `article_id` int NOT NULL,
  `visit_day` date NOT NULL,
  `visitor_hash` char(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `pv` bigint NOT NULL DEFAULT '1',
  PRIMARY KEY (`article_id`,`visit_day`,`visitor_hash`),
  KEY `ix_visit_day` (`visit_day`,`article_id`),
  CONSTRAINT `fk_v2_visit_article` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_visits`
--

LOCK TABLES `article_visits` WRITE;
/*!40000 ALTER TABLE `article_visits` DISABLE KEYS */;
INSERT INTO `article_visits` VALUES (11,'2026-12-12','31500b602c3918a6a9b44a4f0fe6c42d28128c4710d902e578ffbfd5cd7a4cf7',3),(11,'2026-12-12','3ece5066961ab8424a3eaa9b29d27f5529e2fc1d1dc938fd54d44a1e94195fd9',4),(11,'2026-12-12','64116d301a2737d229f5e27f664b03a89f5e9f59e1690f5c10b01abe3be4de8a',3),(11,'2026-12-12','a3820dd6d3a4db72399d33b9d279694ef880cf22ed69d0a6f789a238e1d064a5',2),(11,'2026-12-12','bcda272107487429214d192e4928832c7069d79ef0fa194941a7aa2f174308a4',3),(11,'2026-12-12','de05f69c5ab1312618f3492191f8785659a5abe507e0975ca384b7d608b48280',3),(12,'2026-12-12','31500b602c3918a6a9b44a4f0fe6c42d28128c4710d902e578ffbfd5cd7a4cf7',1),(12,'2026-12-12','64116d301a2737d229f5e27f664b03a89f5e9f59e1690f5c10b01abe3be4de8a',2),(12,'2026-12-12','bcda272107487429214d192e4928832c7069d79ef0fa194941a7aa2f174308a4',2),(12,'2026-12-12','de05f69c5ab1312618f3492191f8785659a5abe507e0975ca384b7d608b48280',2),(13,'2026-12-12','31500b602c3918a6a9b44a4f0fe6c42d28128c4710d902e578ffbfd5cd7a4cf7',1),(13,'2026-12-12','64116d301a2737d229f5e27f664b03a89f5e9f59e1690f5c10b01abe3be4de8a',1),(13,'2026-12-12','bcda272107487429214d192e4928832c7069d79ef0fa194941a7aa2f174308a4',1),(13,'2026-12-12','de05f69c5ab1312618f3492191f8785659a5abe507e0975ca384b7d608b48280',1),(14,'2026-12-12','64116d301a2737d229f5e27f664b03a89f5e9f59e1690f5c10b01abe3be4de8a',1),(14,'2026-12-12','de05f69c5ab1312618f3492191f8785659a5abe507e0975ca384b7d608b48280',1);
/*!40000 ALTER TABLE `article_visits` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `articles`
--

DROP TABLE IF EXISTS `articles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `articles` (
  `id` int NOT NULL AUTO_INCREMENT,
  `author_id` int NOT NULL,
  `category_id` int NOT NULL,
  `title` varchar(200) NOT NULL,
  `summary` varchar(500) DEFAULT NULL,
  `content` longtext NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'DRAFT',
  `view_count` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `published_at` datetime DEFAULT NULL,
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `author_id` (`author_id`),
  KEY `category_id` (`category_id`),
  KEY `ix_article_status` (`status`,`published_at`,`id`),
  CONSTRAINT `articles_ibfk_1` FOREIGN KEY (`author_id`) REFERENCES `users` (`id`),
  CONSTRAINT `articles_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `articles`
--

LOCK TABLES `articles` WRITE;
/*!40000 ALTER TABLE `articles` DISABLE KEYS */;
INSERT INTO `articles` VALUES (2,2,1,'【测试】Spring Boot入门与项目搭建','记录Spring Boot项目的创建、配置和启动过程。','Spring Boot可以通过Maven管理项目依赖，并使用内置Tomcat启动Web应用。创建启动类后，可通过Controller处理浏览器请求。\n在项目配置文件中可以设置端口、数据库连接和模板缓存等参数。','PUBLISHED',0,'2026-11-27 10:20:48','2026-11-27 10:20:48','2026-11-27 10:20:48',NULL),(3,2,1,'【测试】MySQL数据库基础知识','介绍关系型数据库中的数据表、主键、外键和基本查询。','MySQL使用数据表保存结构化数据。主键用于唯一标识记录，外键用于建立数据表之间的关联。\n使用SELECT查询数据，通过INSERT、UPDATE和DELETE分别完成新增、修改和删除操作。','PUBLISHED',0,'2026-11-27 10:20:48','2026-11-27 10:20:48','2026-11-27 10:20:48',NULL),(4,2,2,'【测试】Java面向对象编程学习总结','整理Java的封装、继承与多态知识。','面向对象编程将数据与操作封装在类中，通过对象访问相应的属性和方法。\n封装有助于保护数据，继承可以复用已有代码，多态使不同对象能够使用统一的接口。','PUBLISHED',0,'2026-11-27 10:20:48','2026-11-27 10:20:48','2026-11-27 10:20:48',NULL),(5,2,2,'【测试】Linux常用命令整理','记录Linux环境下常用的文件和目录操作命令。','pwd用于查看当前目录，ls用于列出目录内容，cd用于切换目录，mkdir用于创建目录。\n使用cat可以查看文本文件内容，使用grep可以查找包含指定关键字的文本。','PUBLISHED',0,'2026-11-27 10:20:48','2026-11-27 10:20:48','2026-11-27 10:20:48',NULL),(6,2,2,'【测试】Java Web课程设计心得','总结个人博客系统的分层开发和功能测试过程。','本次课程设计将Web项目划分为Controller、Service和Mapper等层，各层负责请求处理、业务逻辑和数据库操作。\n通过逐步实现文章发布、分类标签和评论功能，可以更清楚地理解Java Web的数据交互过程。','PUBLISHED',0,'2026-11-27 10:20:48','2026-11-27 10:20:48','2026-11-27 10:20:48',NULL),(7,2,3,'【测试】我的大学学习生活','记录日常学习安排与课余生活。','平时除了完成课程作业，也会整理学习笔记，复习课堂中遇到的问题。\n合理安排学习与休息时间，有助于保持良好的学习状态。','DRAFT',0,'2026-11-27 10:20:49','2026-12-12 00:58:21',NULL,NULL),(8,2,1,'【测试】使用MyBatis实现数据访问','介绍Mapper接口、SQL语句和实体对象之间的关系。','MyBatis通过Mapper接口执行SQL语句，并将查询结果映射为Java对象。参数绑定可以让查询条件更加灵活。\r\n在文章发布业务中，文章数据与标签关联应在同一个事务中保存，以保证数据一致性。','DRAFT',6,'2026-11-27 10:20:49','2026-12-12 00:58:21',NULL,NULL),(9,2,3,'【测试】11.27','11.27晴','武汉晴','DRAFT',0,'2026-11-27 10:43:23','2026-11-27 10:43:23',NULL,NULL),(11,2,1,'【V2演示】Java Web博客开发实践','【V2演示数据】用于展示Markdown排版与实时预览。','## 一、项目架构\n本系统采用 **Spring Boot**、MyBatis和MySQL实现博客发布与管理。\n\n### 核心功能\n- 文章管理与AJAX异步查询\n- Markdown编辑和相关文章推荐\n- 评论审核、回收站和访问统计\n\n## 二、Java代码示例\n```java\npublic class Hello {\n    public static void main(String[] args) {\n        System.out.println(\"Hello Blog V2.0\");\n    }\n}\n```\n\n## 三、技术对比\n| 技术 | 作用 |\n| --- | --- |\n| Spring Boot | Web后端 |\n| MyBatis | 数据库访问 |\n| Vue | 异步页面交互 |\n\n> 本文为课程设计功能展示样本。\n','PUBLISHED',18,'2026-12-12 01:47:26','2026-12-12 01:47:26','2026-12-12 01:47:26',NULL),(12,2,1,'【V2演示】Spring Boot与MVC开发','【V2演示数据】用于展示同分类、同标签的推荐结果。','## Spring MVC\n\n使用Controller接收HTTP请求，Service组织业务逻辑。','PUBLISHED',7,'2026-12-12 01:47:26','2026-12-12 01:47:26','2026-12-12 01:47:26',NULL),(13,2,1,'【V2演示】MyBatis关联查询实践','【V2演示数据】用于展示部分共同标签的推荐结果。','## 多表关联\n\n通过MyBatis查询文章、分类及标签关系。','PUBLISHED',4,'2026-12-12 01:47:26','2026-12-12 01:47:26','2026-12-12 01:47:26',NULL),(14,2,3,'【V2演示】大学学习生活记录','【V2演示数据】用于展示不同分类和标签的文章。','## 学习生活\n\n记录日常学习计划和课余活动。','PUBLISHED',2,'2026-12-12 01:47:26','2026-12-12 01:47:26','2026-12-12 01:47:26',NULL),(15,2,2,'【V2演示】课程设计总结草稿','【V2演示数据】用于展示未发布文章。','## 待完善的总结\n\n本篇文章仅在后台显示。','DRAFT',0,'2026-12-12 01:47:26','2026-12-12 01:47:26',NULL,NULL),(16,2,2,'【V2演示】待恢复的测试文章','【V2演示数据】用于展示回收站中的可恢复记录。','## 回收站演示\n\n该文章保留正文和标签，可恢复为草稿。','TRASH',0,'2026-12-12 01:47:26','2026-12-12 01:47:26',NULL,'2026-12-12 01:47:26');
/*!40000 ALTER TABLE `articles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `description` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'技术分享','编程与技术相关内容'),(2,'学习笔记','课程学习与知识记录'),(3,'生活随笔','日常生活与个人感想');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `comments`
--

DROP TABLE IF EXISTS `comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comments` (
  `id` int NOT NULL AUTO_INCREMENT,
  `article_id` int NOT NULL,
  `nickname` varchar(50) NOT NULL,
  `content` varchar(1000) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status` varchar(20) NOT NULL DEFAULT 'APPROVED',
  `visitor_hash` char(64) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  `request_token` char(36) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_comment_request` (`request_token`),
  KEY `article_id` (`article_id`),
  KEY `ix_comment_recent` (`article_id`,`visitor_hash`,`created_at`),
  CONSTRAINT `comments_ibfk_1` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comments`
--

LOCK TABLES `comments` WRITE;
/*!40000 ALTER TABLE `comments` DISABLE KEYS */;
INSERT INTO `comments` VALUES (2,11,'V2演示游客A','这篇学习笔记结构清晰，便于复习。','2026-12-12 01:47:26','APPROVED',NULL,NULL),(3,11,'V2演示游客B','用于展示管理员拒绝状态的样本。','2026-12-12 01:47:26','REJECTED',NULL,NULL),(4,11,'V2实际提交测试','自动提交的审核测试评论 954111ed','2026-12-12 01:47:27','PENDING','3ece5066961ab8424a3eaa9b29d27f5529e2fc1d1dc938fd54d44a1e94195fd9','c055fa59-adbd-49cc-a4fd-727a7ada19ce');
/*!40000 ALTER TABLE `comments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tags`
--

DROP TABLE IF EXISTS `tags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tags` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tags`
--

LOCK TABLES `tags` WRITE;
/*!40000 ALTER TABLE `tags` DISABLE KEYS */;
INSERT INTO `tags` VALUES (1,'Java'),(4,'Linux'),(7,'MySQL'),(3,'Spring Boot'),(6,'学习'),(5,'生活');
/*!40000 ALTER TABLE `tags` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nickname` varchar(50) NOT NULL,
  `role` varchar(20) NOT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `session_version` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','pbkdf2$600000$4i1TgPdm1W9d+p/iq2K+kA==$8ZzhLAbmPoWiFrmXeKSyGveaKo3Zh6q80ilO+Njw0GI=','管理员','ADMIN',1,0),(2,'blogger','pbkdf2$600000$cSLkPIk6HkoHnlFfF1+7hg==$j/mRsmFRgJPT8vb+82WJzEnux/oSSxAhaxCxmW4ePZM=','博主','BLOGGER',1,0),(3,'v2_demo_enabled','pbkdf2$600000$aCqeZAv5dZ4RpwnDBuUbvQ==$hxQOEGn5ZwpTuK+hTHTvyh3IpWilQhh2sgipBi4zRFU=','V2演示博主（启用）','BLOGGER',1,0),(4,'v2_demo_disabled','pbkdf2$600000$a+hTyWa4SHhDL/4/VitKRw==$ZaTsBRjPPd/ooGjTLei/tMv+diHI+xjYPewSyjqH/Og=','V2演示博主（禁用）','BLOGGER',0,0);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-12 12:16:04
