-- MySQL dump 10.13  Distrib 26.10.0, for Win64 (x86_64)
--
-- Host: localhost    Database: biblioteca_db
-- ------------------------------------------------------
-- Server version	26.10.0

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
-- Current Database: `biblioteca_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `biblioteca_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `biblioteca_db`;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(200) DEFAULT NULL,
  `nombre` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqcog8b7hps1hioi9onqwjdt6y` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,'Lenguajes y buenas prácticas de código','Programación'),(2,'Modelado, SQL y sistemas de datos','Bases de datos'),(3,'Redes de computadoras y protocolos','Redes'),(4,'Matemática discreta y algoritmos','Matemática'),(5,'Diseño, arquitectura y patrones','Ingeniería de software');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `libros`
--

DROP TABLE IF EXISTS `libros`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `libros` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `anio_publicacion` int DEFAULT NULL,
  `autor` varchar(100) NOT NULL,
  `editorial` varchar(100) DEFAULT NULL,
  `ejemplares_disponibles` int NOT NULL,
  `ejemplares_totales` int NOT NULL,
  `isbn` varchar(13) NOT NULL,
  `titulo` varchar(150) NOT NULL,
  `version` bigint NOT NULL,
  `categoria_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK278ekmuxh4b6i98mqypvacdcu` (`isbn`),
  KEY `FKk4md5nj7qbtjlbogulcn963xv` (`categoria_id`),
  CONSTRAINT `FKk4md5nj7qbtjlbogulcn963xv` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `libros`
--

LOCK TABLES `libros` WRITE;
/*!40000 ALTER TABLE `libros` DISABLE KEYS */;
INSERT INTO `libros` VALUES (1,2008,'Robert C. Martin','Prentice Hall',3,4,'9780132350884','Clean Code',1,1),(2,2018,'Joshua Bloch','Addison-Wesley',3,3,'9780134685991','Effective Java',0,1),(3,2019,'David Thomas y Andrew Hunt','Addison-Wesley',1,2,'9780135957059','The Pragmatic Programmer',3,1),(4,2017,'Martin Kleppmann','O\'Reilly',2,2,'9781449373320','Designing Data-Intensive Applications',0,2),(5,2019,'Abraham Silberschatz','McGraw-Hill',3,3,'9780078022159','Database System Concepts',0,2),(6,2021,'James Kurose y Keith Ross','Pearson',2,2,'9780135928615','Computer Networking: A Top-Down Approach',0,3),(7,2009,'Thomas H. Cormen','MIT Press',0,1,'9780262033848','Introduction to Algorithms',1,4),(8,2011,'Kenneth H. Rosen','McGraw-Hill',2,2,'9780073383095','Discrete Mathematics and Its Applications',0,4),(9,2018,'Martin Fowler','Addison-Wesley',2,2,'9780134757599','Refactoring',0,5),(10,2004,'Eric Freeman y Elisabeth Robson','O\'Reilly',3,3,'9780596007126','Head First Design Patterns',0,5);
/*!40000 ALTER TABLE `libros` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prestamos`
--

DROP TABLE IF EXISTS `prestamos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prestamos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `estado` enum('ACTIVO','DEVUELTO') NOT NULL,
  `fecha_devolucion` date DEFAULT NULL,
  `fecha_limite` date NOT NULL,
  `fecha_prestamo` date NOT NULL,
  `libro_id` bigint NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKqwwlmlxm19mwwnpng9945iy3` (`libro_id`),
  KEY `FKeqd1t799y0x5ck9mdeltepy1w` (`usuario_id`),
  CONSTRAINT `FKeqd1t799y0x5ck9mdeltepy1w` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKqwwlmlxm19mwwnpng9945iy3` FOREIGN KEY (`libro_id`) REFERENCES `libros` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prestamos`
--

LOCK TABLES `prestamos` WRITE;
/*!40000 ALTER TABLE `prestamos` DISABLE KEYS */;
INSERT INTO `prestamos` VALUES (1,'ACTIVO',NULL,'2026-12-18','2026-12-04',1,2),(2,'DEVUELTO','2026-11-19','2026-11-21','2026-11-07',2,2),(3,'ACTIVO',NULL,'2026-12-01','2026-11-17',7,3),(4,'DEVUELTO','2026-12-07','2026-12-14','2026-12-07',3,2),(5,'ACTIVO',NULL,'2026-12-21','2026-12-07',3,2);
/*!40000 ALTER TABLE `prestamos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `refresh_tokens`
--

DROP TABLE IF EXISTS `refresh_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `refresh_tokens` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fecha_expiracion` datetime(6) NOT NULL,
  `revocado` bit(1) NOT NULL,
  `token` varchar(64) NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKghpmfn23vmxfu3spu3lfg4r2d` (`token`),
  KEY `FKpdrw1klic7bvvhhkjojwu64t2` (`usuario_id`),
  CONSTRAINT `FKpdrw1klic7bvvhhkjojwu64t2` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `refresh_tokens`
--

LOCK TABLES `refresh_tokens` WRITE;
/*!40000 ALTER TABLE `refresh_tokens` DISABLE KEYS */;
INSERT INTO `refresh_tokens` VALUES (1,'2026-12-14 23:16:31.843735',_binary '\0','6Zv6Solw1dDqNOXnlqb4N4eOx3qwVbp4I9nU7ppkY_vyL94Y2dBNRAUx_TaSJaZU',1),(2,'2026-12-14 23:16:43.370364',_binary '','xSg-8PW5NViKxyIPxA2_Mz2ApNs_XZ5JdfE2VJ4_QIjKf2afZ3pdnvN7XYLrmFfk',1),(3,'2026-12-14 23:16:43.462168',_binary '\0','Kxo6gSZsmPwgkQ9q3Xeok20DErqQoeeo4o2tyxQaUZru4tOqoHsDInI1Lo-HziNR',2),(4,'2026-12-14 23:16:43.745060',_binary '\0','yLy_OpoJPj1g9iI60KBtDJxY_cS-_jLlaW9N2chni3FS5-fOirpgEutTI7pOMdC0',3),(5,'2026-12-14 23:16:43.837166',_binary '\0','gEf2cg4fdIUBAHtpe124VEUC-LlsDFdDoXJzc7ux7vOB8wgde0yiDTsrcogjHY0G',1),(6,'2026-12-14 23:16:49.676596',_binary '\0','VJBqH-_k7EmPmNRMuNOtci8tUu8XXOjXCWR5sLWPa6TkJ6ct863julf2zh8P7fFA',1),(7,'2026-12-14 23:16:55.460212',_binary '\0','cfhIfpZID_497xWBV0q0hkwzkrP69DyclJparG3az2XhQ8i5V00aI8O6YeaNiZV1',1),(8,'2026-12-14 23:21:47.313141',_binary '\0','weXp3r2coXptoZBBOohzPhM3DfnTBa1pSw9pgO06vsU2o2imUlvuOhptxrQ99mP5',1),(9,'2026-12-14 23:22:59.857565',_binary '\0','rLvndP2_4gGrLARb0kWakWWsWrnKNiKknPgJU2u0NkLNdQCT7w1fr43QTmmyXC7w',1),(10,'2026-12-14 23:23:00.878917',_binary '\0','G0XNouqKtgnuWF66AKCr75oaJb-b_GK_ugHp8Ob50fJssapLGqUaOZhh41dfCEUJ',1),(11,'2026-12-14 23:32:48.934797',_binary '\0','CwldKAD3dDdgVCeXkT6AzQbeowrACEPnZKKJt8Tnyg6YToG-V7u-qw-YRbb_jVBW',1),(12,'2026-12-14 23:39:37.744966',_binary '\0','qFh8LGx1gVRdmc5b6aTtjleW3_UxJIqJaYul3gRHl5aEdtURR1IWdlVttUMnJQaO',2);
/*!40000 ALTER TABLE `refresh_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` enum('ADMIN','USUARIO') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKldv0v52e0udsh2h1rs0r0gw1n` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN'),(2,'USUARIO');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario_roles`
--

DROP TABLE IF EXISTS `usuario_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario_roles` (
  `usuario_id` bigint NOT NULL,
  `rol_id` bigint NOT NULL,
  PRIMARY KEY (`usuario_id`,`rol_id`),
  KEY `FKbt9i9yrb9ug88xnh82n9m60pr` (`rol_id`),
  CONSTRAINT `FKbt9i9yrb9ug88xnh82n9m60pr` FOREIGN KEY (`rol_id`) REFERENCES `roles` (`id`),
  CONSTRAINT `FKuu9tea04xb29m2km5lwe46ua` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario_roles`
--

LOCK TABLES `usuario_roles` WRITE;
/*!40000 ALTER TABLE `usuario_roles` DISABLE KEYS */;
INSERT INTO `usuario_roles` VALUES (1,1),(2,2),(3,2);
/*!40000 ALTER TABLE `usuario_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `codigo_universitario` varchar(12) DEFAULT NULL,
  `email` varchar(120) NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkfsp0s1tflm1cwlj8idhqsad0` (`email`),
  UNIQUE KEY `UKpx1ypv6mresm8l9ayvi8dfnnt` (`codigo_universitario`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,_binary '','A000001','admin@bibliouni.edu.pe','2026-12-07 18:15:58.159823','Administrador Biblioteca','$2a$10$BUtYhkjc5VZo3uSWTXtg.OWXTJKbjlZL.WDwunOownWPeoqLSjSey'),(2,_binary '','U2026001','maria.lopez@bibliouni.edu.pe','2026-12-07 18:15:58.288009','María López','$2a$10$t3W7UG5SGQhTN8gMSvHAjuu800G4HOtDqn3qQt6iOzDQhZlw8YG2W'),(3,_binary '','U2026002','jorge.salas@bibliouni.edu.pe','2026-12-07 18:15:58.407932','Jorge Salas','$2a$10$lVmPXMFS2426DbUpGBbiK.STQtTAdBmP2R/SYt7grL3cLaL04aWn.');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-07 19:38:41
