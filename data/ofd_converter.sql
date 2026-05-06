/*
 Navicat Premium Dump SQL

 Source Server         : project
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45)
 Source Host           : localhost:3306
 Source Schema         : ofd_converter

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45)
 File Encoding         : 65001

 Date: 23/04/2026 10:59:03
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for convert_record
-- ----------------------------
DROP TABLE IF EXISTS `convert_record`;
CREATE TABLE `convert_record` (
  `id` bigint NOT NULL COMMENT '记录主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `source_name` varchar(255) NOT NULL COMMENT '源文件名',
  `source_format` varchar(20) NOT NULL COMMENT '源格式',
  `target_format` varchar(20) NOT NULL COMMENT '目标格式',
  `file_size` bigint NOT NULL COMMENT '文件大小',
  `convert_status` varchar(20) NOT NULL COMMENT '转换状态',
  `download_count` int NOT NULL DEFAULT '0' COMMENT '下载次数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_convert_record_user_id` (`user_id`),
  KEY `idx_convert_record_task_id` (`task_id`),
  KEY `idx_convert_record_status` (`convert_status`),
  KEY `idx_convert_record_create_time` (`create_time`),
  KEY `idx_convert_record_user_time` (`user_id`,`create_time`),
  KEY `idx_convert_record_format` (`source_format`,`target_format`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转换记录表';

-- ----------------------------
-- Records of convert_record
-- ----------------------------
BEGIN;
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045439231334846465, 2044942108730425346, 2045439211600646146, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-18 17:48:10', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045439778418888706, 2044942108730425346, 2045439759552909313, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-18 17:50:20', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045456022341713922, 2044942108730425346, 2045456002230026242, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-18 18:54:53', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045457805159989249, 2044942108730425346, 2045457786352730113, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 2, '2026-04-18 19:01:58', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045541520571412481, 2044942108730425346, 2045541503618035713, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-19 00:34:37', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045541536908226562, 2044942108730425346, 2045541520231673858, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-19 00:34:41', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045542760999026690, 2044942108730425346, 2045542741675868161, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-19 00:39:33', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045542862362771458, 2044942108730425346, 2045542846118232065, 'mianshi.pdf', 'pdf', 'docx', 182207, 'SUCCESS', 0, '2026-04-19 00:39:57', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045547655651168258, 2045544044254724097, 2045547635510120450, 'result.ofd', 'ofd', 'pdf', 174, 'SUCCESS', 0, '2026-04-19 00:59:00', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045632992354570241, 2045544044254724097, 2045632975849984001, 'mianshi.pdf', 'pdf', 'docx', 182207, 'SUCCESS', 1, '2026-04-19 06:38:06', 0);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045633062906957825, 2045544044254724097, 2045633046641446913, 'mianshi.pdf', 'pdf', 'ofd', 182207, 'SUCCESS', 0, '2026-04-19 06:38:23', 1);
INSERT INTO `convert_record` (`id`, `user_id`, `task_id`, `source_name`, `source_format`, `target_format`, `file_size`, `convert_status`, `download_count`, `create_time`, `is_deleted`) VALUES (2045644075664478209, 2045544044254724097, 2045644059264749569, 'OFD文档转换系统需求说明书.docx', 'docx', 'pdf', 37495, 'SUCCESS', 0, '2026-04-19 07:22:09', 0);
COMMIT;

-- ----------------------------
-- Table structure for convert_task
-- ----------------------------
DROP TABLE IF EXISTS `convert_task`;
CREATE TABLE `convert_task` (
  `id` bigint NOT NULL COMMENT '任务主键',
  `task_no` varchar(64) NOT NULL COMMENT '任务编号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `source_file_id` bigint NOT NULL COMMENT '源文件ID',
  `result_file_id` bigint DEFAULT NULL COMMENT '结果文件ID',
  `source_format` varchar(20) NOT NULL COMMENT '源格式',
  `target_format` varchar(20) NOT NULL COMMENT '目标格式',
  `status` varchar(20) NOT NULL COMMENT '状态: WAITING/PROCESSING/SUCCESS/FAILED/EXPIRED',
  `progress` int NOT NULL DEFAULT '0' COMMENT '进度(0-100)',
  `fail_reason` varchar(1000) DEFAULT NULL COMMENT '失败原因',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT '重试次数',
  `submit_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_convert_task_task_no` (`task_no`),
  KEY `idx_convert_task_user_id` (`user_id`),
  KEY `idx_convert_task_status` (`status`),
  KEY `idx_convert_task_submit_time` (`submit_time`),
  KEY `idx_convert_task_user_status` (`user_id`,`status`),
  KEY `idx_convert_task_format` (`source_format`,`target_format`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转换任务表';

-- ----------------------------
-- Records of convert_task
-- ----------------------------
BEGIN;
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2044966712777723906, 'TASK-1776393032624-b23ccf80', 2044942108730425346, 2044956395821670401, NULL, 'pdf', 'ofd', 'FAILED', 100, '\n### Error updating database.  Cause: java.sql.SQLSyntaxErrorException: Unknown column \'update_time\' in \'field list\'\n### The error may exist in com/fanny/ofd/mapper/ConvertRecordMapper.java (best guess)\n### The error may involve com.fanny.ofd.mapper.ConvertRecordMapper.insert-Inline\n### The error occurred while setting parameters\n### SQL: INSERT INTO convert_record  ( id, user_id, task_id, source_name, source_format, target_format, file_size, convert_status, download_count, create_time, update_time )  VALUES (  ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?  )\n### Cause: java.sql.SQLSyntaxErrorException: Unknown column \'update_time\' in \'field list\'\n; bad SQL grammar []', 0, '2026-04-17 10:30:33', '2026-04-17 10:30:33', '2026-04-17 10:30:36', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2044966727344541697, 'TASK-1776393036099-7c3ad26f', 2044942108730425346, 2044956395821670401, NULL, 'pdf', 'ofd', 'FAILED', 100, '\n### Error updating database.  Cause: java.sql.SQLSyntaxErrorException: Unknown column \'update_time\' in \'field list\'\n### The error may exist in com/fanny/ofd/mapper/ConvertRecordMapper.java (best guess)\n### The error may involve com.fanny.ofd.mapper.ConvertRecordMapper.insert-Inline\n### The error occurred while setting parameters\n### SQL: INSERT INTO convert_record  ( id, user_id, task_id, source_name, source_format, target_format, file_size, convert_status, download_count, create_time, update_time )  VALUES (  ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?  )\n### Cause: java.sql.SQLSyntaxErrorException: Unknown column \'update_time\' in \'field list\'\n; bad SQL grammar []', 0, '2026-04-17 10:30:36', '2026-04-17 10:30:36', '2026-04-17 10:30:39', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045263575691128834, 'TASK-1776463810258-10026d60', 2044942108730425346, 2045263511761547265, 2045263592841637890, 'pdf', 'ofd', 'FAILED', 100, '\n### Error updating database.  Cause: java.sql.SQLSyntaxErrorException: Unknown column \'update_time\' in \'field list\'\n### The error may exist in com/fanny/ofd/mapper/ConvertRecordMapper.java (best guess)\n### The error may involve com.fanny.ofd.mapper.ConvertRecordMapper.insert-Inline\n### The error occurred while setting parameters\n### SQL: INSERT INTO convert_record  ( id, user_id, task_id, source_name, source_format, target_format, file_size, convert_status, download_count, create_time, update_time )  VALUES (  ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?  )\n### Cause: java.sql.SQLSyntaxErrorException: Unknown column \'update_time\' in \'field list\'\n; bad SQL grammar []', 0, '2026-04-18 06:10:10', '2026-04-18 06:10:10', '2026-04-18 06:10:14', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045439211600646146, 'TASK-1776505685123-f534b1cd', 2044942108730425346, 2045437900327079937, 2045439231305486338, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-18 17:48:05', '2026-04-18 17:48:05', '2026-04-18 17:48:10', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045439759552909313, 'TASK-1776505815767-4edfcc29', 2044942108730425346, 2045437900327079937, 2045439778372751362, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-18 17:50:16', '2026-04-18 17:50:16', '2026-04-18 17:50:20', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045456002230026242, 'TASK-1776509688320-7200a15c', 2044942108730425346, 2045437900327079937, 2045456022303965186, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-18 18:54:48', '2026-04-18 18:54:49', '2026-04-18 18:54:53', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045457786352730113, 'TASK-1776510113690-feceb141', 2044942108730425346, 2045437900327079937, 2045457805097074690, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-18 19:01:54', '2026-04-18 19:01:54', '2026-04-18 19:01:58', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045541503618035713, 'TASK-1776530073437-aa87a2bc', 2044942108730425346, 2045437900327079937, 2045541520525275137, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-19 00:34:33', '2026-04-19 00:34:34', '2026-04-19 00:34:37', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045541520231673858, 'TASK-1776530077403-120f776c', 2044942108730425346, 2045437900327079937, 2045541536849506305, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-19 00:34:37', '2026-04-19 00:34:37', '2026-04-19 00:34:41', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045542741675868161, 'TASK-1776530368616-cca6277d', 2044942108730425346, 2045541476292145154, 2045542760969666561, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-19 00:39:29', '2026-04-19 00:39:29', '2026-04-19 00:39:33', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045542846118232065, 'TASK-1776530393519-fb096d44', 2044942108730425346, 2045263511761547265, 2045542862299856897, 'pdf', 'docx', 'SUCCESS', 100, NULL, 0, '2026-04-19 00:39:54', '2026-04-19 00:39:54', '2026-04-19 00:39:57', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045547635510120450, 'TASK-1776531535397-7d9c6fa0', 2045544044254724097, 2045544321741488130, 2045547655613419522, 'ofd', 'pdf', 'SUCCESS', 100, NULL, 0, '2026-04-19 00:58:55', '2026-04-19 00:58:56', '2026-04-19 00:59:00', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045632975849984001, 'TASK-1776551882120-268762a2', 2045544044254724097, 2045632769469255681, 2045632992291655682, 'pdf', 'docx', 'SUCCESS', 100, NULL, 0, '2026-04-19 06:38:02', '2026-04-19 06:38:02', '2026-04-19 06:38:06', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045633046641446913, 'TASK-1776551899000-03cdb395', 2045544044254724097, 2045632769469255681, 2045633062848237570, 'pdf', 'ofd', 'SUCCESS', 100, NULL, 0, '2026-04-19 06:38:19', '2026-04-19 06:38:19', '2026-04-19 06:38:23', 0);
INSERT INTO `convert_task` (`id`, `task_no`, `user_id`, `source_file_id`, `result_file_id`, `source_format`, `target_format`, `status`, `progress`, `fail_reason`, `retry_count`, `submit_time`, `start_time`, `finish_time`, `is_deleted`) VALUES (2045644059264749569, 'TASK-1776554524613-c75d2b36', 2045544044254724097, 2045643989307953153, 2045644075614146561, 'docx', 'pdf', 'SUCCESS', 100, NULL, 0, '2026-04-19 07:22:05', '2026-04-19 07:22:05', '2026-04-19 07:22:09', 0);
COMMIT;

-- ----------------------------
-- Table structure for file_info
-- ----------------------------
DROP TABLE IF EXISTS `file_info`;
CREATE TABLE `file_info` (
  `id` bigint NOT NULL COMMENT '文件主键',
  `user_id` bigint NOT NULL COMMENT '上传用户ID',
  `original_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `stored_name` varchar(255) NOT NULL COMMENT '存储文件名',
  `bucket_name` varchar(100) NOT NULL COMMENT '对象存储桶名',
  `object_key` varchar(500) NOT NULL COMMENT '对象路径',
  `file_url` varchar(1000) DEFAULT NULL COMMENT '文件访问地址',
  `file_size` bigint NOT NULL COMMENT '文件大小(字节)',
  `file_ext` varchar(20) NOT NULL COMMENT '文件扩展名',
  `mime_type` varchar(100) DEFAULT NULL COMMENT 'MIME类型',
  `file_category` varchar(20) NOT NULL COMMENT '文件类别: SOURCE/RESULT',
  `storage_provider` varchar(20) NOT NULL DEFAULT 'R2' COMMENT '存储提供商',
  `upload_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_file_info_user_id` (`user_id`),
  KEY `idx_file_info_file_category` (`file_category`),
  KEY `idx_file_info_file_ext` (`file_ext`),
  KEY `idx_file_info_upload_time` (`upload_time`),
  KEY `idx_file_info_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件信息表';

-- ----------------------------
-- Records of file_info
-- ----------------------------
BEGIN;
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2044956395821670401, 2044942108730425346, 'mianshi.pdf', '3bee27b800884f6ab5bb9e87de87302f.pdf', 'ofd-files', 'ofd/2044942108730425346/source/3bee27b800884f6ab5bb9e87de87302f.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/source/3bee27b800884f6ab5bb9e87de87302f.pdf', 182207, 'pdf', 'application/pdf', 'SOURCE', 'R2', '2026-04-17 09:49:33', '2026-05-17 09:49:33', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045263511761547265, 2044942108730425346, 'mianshi.pdf', 'd24700ce14224c06ab76b5d96214b452.pdf', 'ofd-files', 'ofd/2044942108730425346/source/d24700ce14224c06ab76b5d96214b452.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/source/d24700ce14224c06ab76b5d96214b452.pdf', 182207, 'pdf', 'application/pdf', 'SOURCE', 'R2', '2026-04-18 06:09:55', '2026-05-18 06:09:55', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045263592841637890, 2044942108730425346, 'result.ofd', 'b89af07e63554368bc3822c9c7366878.ofd', 'ofd-files', 'ofd/2044942108730425346/result/b89af07e63554368bc3822c9c7366878.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/b89af07e63554368bc3822c9c7366878.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-18 06:10:14', '2026-05-18 06:10:14', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045437900327079937, 2044942108730425346, 'mianshi.pdf', '6541f0f99df1403e87bdd537a1f18786.pdf', 'ofd-files', 'ofd/2044942108730425346/source/6541f0f99df1403e87bdd537a1f18786.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/source/6541f0f99df1403e87bdd537a1f18786.pdf', 182207, 'pdf', 'application/pdf', 'SOURCE', 'R2', '2026-04-18 17:42:52', '2026-05-18 17:42:52', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045439231305486338, 2044942108730425346, 'result.ofd', '3df876e2802243a286c819f82d2c24ce.ofd', 'ofd-files', 'ofd/2044942108730425346/result/3df876e2802243a286c819f82d2c24ce.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/3df876e2802243a286c819f82d2c24ce.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-18 17:48:10', '2026-05-18 17:48:10', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045439778372751362, 2044942108730425346, 'result.ofd', 'd8fa12202e774fd59b724890d2930f8b.ofd', 'ofd-files', 'ofd/2044942108730425346/result/d8fa12202e774fd59b724890d2930f8b.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/d8fa12202e774fd59b724890d2930f8b.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-18 17:50:20', '2026-05-18 17:50:20', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045456022303965186, 2044942108730425346, 'result.ofd', '7a22a8e6b1d54749b67afcd7545747fc.ofd', 'ofd-files', 'ofd/2044942108730425346/result/7a22a8e6b1d54749b67afcd7545747fc.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/7a22a8e6b1d54749b67afcd7545747fc.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-18 18:54:53', '2026-05-18 18:54:53', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045457805097074690, 2044942108730425346, 'result.ofd', 'ba25b7a5003d4f5c9d19310e8dce8225.ofd', 'ofd-files', 'ofd/2044942108730425346/result/ba25b7a5003d4f5c9d19310e8dce8225.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/ba25b7a5003d4f5c9d19310e8dce8225.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-18 19:01:58', '2026-05-18 19:01:58', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045536748497842178, 2045475131204861954, 'mianshi.pdf', '0905cc61501247188c700cbe8d360380.pdf', 'ofd-files', 'ofd/2045475131204861954/source/0905cc61501247188c700cbe8d360380.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045475131204861954/source/0905cc61501247188c700cbe8d360380.pdf', 182207, 'pdf', 'application/pdf', 'SOURCE', 'R2', '2026-04-19 00:15:40', '2026-05-19 00:15:40', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045541476292145154, 2044942108730425346, 'mianshi.pdf', '3898ffa72f714f869cfe396405dff1f4.pdf', 'ofd-files', 'ofd/2044942108730425346/source/3898ffa72f714f869cfe396405dff1f4.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/source/3898ffa72f714f869cfe396405dff1f4.pdf', 182207, 'pdf', 'application/pdf', 'SOURCE', 'R2', '2026-04-19 00:34:27', '2026-05-19 00:34:27', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045541520525275137, 2044942108730425346, 'result.ofd', 'a838a58d6eb446328d35696f69fc49c3.ofd', 'ofd-files', 'ofd/2044942108730425346/result/a838a58d6eb446328d35696f69fc49c3.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/a838a58d6eb446328d35696f69fc49c3.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 00:34:37', '2026-05-19 00:34:37', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045541536849506305, 2044942108730425346, 'result.ofd', '0658572e99d047ef895ec56f8ade7ad3.ofd', 'ofd-files', 'ofd/2044942108730425346/result/0658572e99d047ef895ec56f8ade7ad3.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/0658572e99d047ef895ec56f8ade7ad3.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 00:34:41', '2026-05-19 00:34:41', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045542760969666561, 2044942108730425346, 'result.ofd', 'c41bd0daae8143308629f73d3a6f4893.ofd', 'ofd-files', 'ofd/2044942108730425346/result/c41bd0daae8143308629f73d3a6f4893.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/c41bd0daae8143308629f73d3a6f4893.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 00:39:33', '2026-05-19 00:39:33', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045542862299856897, 2044942108730425346, 'result.docx', '84d6cb04924d4d1fb2cb8552f20be637.docx', 'ofd-files', 'ofd/2044942108730425346/result/84d6cb04924d4d1fb2cb8552f20be637.docx', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2044942108730425346/result/84d6cb04924d4d1fb2cb8552f20be637.docx', 175, 'docx', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 00:39:57', '2026-05-19 00:39:57', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045544140493029377, 2045544044254724097, 'result.ofd', '8c5b479f18984601a2ede6fd8ad18316.ofd', 'ofd-files', 'ofd/2045544044254724097/source/8c5b479f18984601a2ede6fd8ad18316.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/source/8c5b479f18984601a2ede6fd8ad18316.ofd', 174, 'ofd', 'application/ofd', 'SOURCE', 'R2', '2026-04-19 00:45:02', '2026-05-19 00:45:02', 1);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045544321741488130, 2045544044254724097, 'result.ofd', '69d50854e5e140928689e70b01ede9c9.ofd', 'ofd-files', 'ofd/2045544044254724097/source/69d50854e5e140928689e70b01ede9c9.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/source/69d50854e5e140928689e70b01ede9c9.ofd', 174, 'ofd', 'application/ofd', 'SOURCE', 'R2', '2026-04-19 00:45:45', '2026-05-19 00:45:45', 1);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045547655613419522, 2045544044254724097, 'result.pdf', '96cb6b63a66e4bdab490f4e8c8f89f53.pdf', 'ofd-files', 'ofd/2045544044254724097/result/96cb6b63a66e4bdab490f4e8c8f89f53.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/result/96cb6b63a66e4bdab490f4e8c8f89f53.pdf', 173, 'pdf', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 00:59:00', '2026-05-19 00:59:00', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045632769469255681, 2045544044254724097, 'mianshi.pdf', '449665b08f62490c9b9ab3fd62bdb58d.pdf', 'ofd-files', 'ofd/2045544044254724097/source/449665b08f62490c9b9ab3fd62bdb58d.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/source/449665b08f62490c9b9ab3fd62bdb58d.pdf', 182207, 'pdf', 'application/pdf', 'SOURCE', 'R2', '2026-04-19 06:37:13', '2026-05-19 06:37:13', 1);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045632815757594626, 2045544044254724097, 'OFD文档转换系统需求说明书.docx', '8a007ab92aa241e282faab26bee10a32.docx', 'ofd-files', 'ofd/2045544044254724097/source/8a007ab92aa241e282faab26bee10a32.docx', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/source/8a007ab92aa241e282faab26bee10a32.docx', 37495, 'docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'SOURCE', 'R2', '2026-04-19 06:37:24', '2026-05-19 06:37:24', 1);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045632992291655682, 2045544044254724097, 'result.docx', 'f7c6d3dedf3c41ad80c4c26701d33ad8.docx', 'ofd-files', 'ofd/2045544044254724097/result/f7c6d3dedf3c41ad80c4c26701d33ad8.docx', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/result/f7c6d3dedf3c41ad80c4c26701d33ad8.docx', 175, 'docx', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 06:38:06', '2026-05-19 06:38:06', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045633062848237570, 2045544044254724097, 'result.ofd', '4881541e03064320b185c68722797ce8.ofd', 'ofd-files', 'ofd/2045544044254724097/result/4881541e03064320b185c68722797ce8.ofd', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/result/4881541e03064320b185c68722797ce8.ofd', 174, 'ofd', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 06:38:23', '2026-05-19 06:38:23', 1);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045643989307953153, 2045544044254724097, 'OFD文档转换系统需求说明书.docx', '55a744a0a1354d6ca6b31ff7de831f9b.docx', 'ofd-files', 'ofd/2045544044254724097/source/55a744a0a1354d6ca6b31ff7de831f9b.docx', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/source/55a744a0a1354d6ca6b31ff7de831f9b.docx', 37495, 'docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'SOURCE', 'R2', '2026-04-19 07:21:48', '2026-05-19 07:21:48', 0);
INSERT INTO `file_info` (`id`, `user_id`, `original_name`, `stored_name`, `bucket_name`, `object_key`, `file_url`, `file_size`, `file_ext`, `mime_type`, `file_category`, `storage_provider`, `upload_time`, `expire_time`, `is_deleted`) VALUES (2045644075614146561, 2045544044254724097, 'result.pdf', '3667b8ae3c3a4ef0afa2c7afff765f40.pdf', 'ofd-files', 'ofd/2045544044254724097/result/3667b8ae3c3a4ef0afa2c7afff765f40.pdf', 'https://pub-aa54d172466d4213bd8b35520b3e4020.r2.dev/ofd/2045544044254724097/result/3667b8ae3c3a4ef0afa2c7afff765f40.pdf', 205, 'pdf', 'application/octet-stream', 'RESULT', 'R2', '2026-04-19 07:22:09', '2026-05-19 07:22:09', 0);
COMMIT;

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL COMMENT '配置主键',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` varchar(1000) NOT NULL COMMENT '配置值',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统配置表';

-- ----------------------------
-- Records of sys_config
-- ----------------------------
BEGIN;
INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `remark`, `update_time`) VALUES (1, 'max_upload_size', '104857600', '最大上传大小，单位字节，默认100MB', '2026-04-17 06:47:45');
INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `remark`, `update_time`) VALUES (2, 'file_expire_days', '30', '文件过期天数', '2026-04-17 06:47:45');
INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `remark`, `update_time`) VALUES (3, 'allow_batch_upload', 'true', '是否允许批量上传', '2026-04-17 06:47:45');
INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `remark`, `update_time`) VALUES (4, 'allowed_source_formats', 'ofd,pdf,doc,docx,xls,xlsx,txt,png,jpg,jpeg', '允许的源文件格式', '2026-04-17 06:47:45');
INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `remark`, `update_time`) VALUES (5, 'allowed_target_formats', 'ofd,pdf,txt,png,jpg,doc,docx,xls,xlsx', '允许的目标文件格式', '2026-04-17 06:47:45');
COMMIT;

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `id` bigint NOT NULL COMMENT '日志主键',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `module` varchar(50) NOT NULL COMMENT '所属模块',
  `operation_type` varchar(50) NOT NULL COMMENT '操作类型',
  `request_uri` varchar(500) DEFAULT NULL COMMENT '请求地址',
  `request_method` varchar(20) DEFAULT NULL COMMENT '请求方法',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `status` varchar(20) NOT NULL COMMENT '状态',
  `message` varchar(1000) DEFAULT NULL COMMENT '日志内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_sys_log_user_id` (`user_id`),
  KEY `idx_sys_log_module` (`module`),
  KEY `idx_sys_log_operation_type` (`operation_type`),
  KEY `idx_sys_log_status` (`status`),
  KEY `idx_sys_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统日志表';

-- ----------------------------
-- Records of sys_log
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL COMMENT '用户主键',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '加密密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `role` varchar(20) NOT NULL COMMENT '角色: USER/ADMIN',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态: 1启用 0禁用',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  KEY `idx_sys_user_role` (`role`),
  KEY `idx_sys_user_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- ----------------------------
-- Records of sys_user
-- ----------------------------
BEGIN;
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `role`, `status`, `last_login_time`, `create_time`, `update_time`, `is_deleted`) VALUES (1, 'admin', '$2a$10$replace_with_bcrypt_password', '系统管理员', 'admin@ofd.com', '13800000000', 'ADMIN', 1, NULL, '2026-04-17 06:47:45', '2026-04-17 06:47:45', 0);
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `role`, `status`, `last_login_time`, `create_time`, `update_time`, `is_deleted`) VALUES (2044942108730425346, 'fanny', '$2a$10$LS50WpnjshhKlt/MWswF4.SdpYQ5J9xO4yogczCPmC8WC3R8XBZaq', 'Fanny', 'fanny@example.com', '13800000000', 'USER', 1, NULL, '2026-04-17 08:52:47', '2026-04-17 08:52:47', 0);
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `role`, `status`, `last_login_time`, `create_time`, `update_time`, `is_deleted`) VALUES (2045475131204861954, 'testuser', '$2a$10$JcDjTMO2mV3K2iMPsLyR8ut9UTAkMBD2hDTa.Oj3yYkXC4ZAOW92S', 'testuser', '', '', 'USER', 1, NULL, '2026-04-18 20:10:49', '2026-04-18 20:10:49', 0);
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `role`, `status`, `last_login_time`, `create_time`, `update_time`, `is_deleted`) VALUES (2045544044254724097, 'test', '$2a$10$1a2uZp4ELwYosDUXXznxReD542mrFj2LViih9wEa/qoh4N8CCEtIC', 'test', '', '', 'USER', 1, NULL, '2026-04-19 00:44:39', '2026-04-19 00:44:39', 0);
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
