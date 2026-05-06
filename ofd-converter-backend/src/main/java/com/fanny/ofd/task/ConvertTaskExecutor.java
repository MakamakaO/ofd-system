package com.fanny.ofd.task;

import com.fanny.ofd.common.constant.FileCategoryConstant;
import com.fanny.ofd.common.constant.TaskStatusConstant;
import com.fanny.ofd.entity.ConvertRecord;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.service.ConvertRecordService;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.storage.R2StorageService;
import com.fanny.ofd.util.FileUtil;
import com.fanny.ofd.service.DocumentConvertService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class ConvertTaskExecutor {

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private ConvertRecordService convertRecordService;

  @Resource
  private FileService fileService;

  @Resource
  private ConvertTaskQueueService convertTaskQueueService;

  @Resource
  private R2StorageService r2StorageService;

  @Resource
  private DocumentConvertService documentConvertService;

  @Resource
  @Qualifier("convertExecutor")
  private Executor convertExecutor;

  @Value("${app.convert.timeout-seconds:120}")
  private Long convertTimeoutSeconds;

  @Async("taskExecutor")
  public void execute(Long taskId) {
    ConvertTask task = convertTaskMapper.selectById(taskId);
    if (task == null) {
      return;
    }

    String resultObjectKey = null;

    try {
      task.setStatus(TaskStatusConstant.PROCESSING);
      task.setProgress(10);
      task.setStartTime(LocalDateTime.now());
      convertTaskMapper.updateById(task);

      convertTaskQueueService.setStatus(taskId, TaskStatusConstant.PROCESSING);
      convertTaskQueueService.setProgress(taskId, 10);

      FileInfo sourceFile = fileService.getById(task.getSourceFileId());
      if (sourceFile == null) {
        throw new RuntimeException("源文件不存在");
      }

      task.setProgress(20);
      convertTaskMapper.updateById(task);
      convertTaskQueueService.setProgress(taskId, 20);

      task.setProgress(40);
      convertTaskMapper.updateById(task);
      convertTaskQueueService.setProgress(taskId, 40);

      // 1. 执行文档转换
      byte[] resultBytes = convertWithTimeout(sourceFile, task.getTargetFormat(), task.getId());

      task.setProgress(80);
      convertTaskMapper.updateById(task);
      convertTaskQueueService.setProgress(taskId, 80);

      // 2. 构造结果文件名
      String resultStoredName = FileUtil.generateStoredFileName(
          "result." + task.getTargetFormat()
      );
      resultObjectKey = FileUtil.buildObjectKey(
          task.getUserId(),
          FileCategoryConstant.RESULT,
          resultStoredName
      );

      // 3. 上传结果文件到 R2
      String resultMimeType = resolveResultMimeType(task.getTargetFormat());
      String resultFileUrl = r2StorageService.uploadBytes(
          resultBytes,
          resultObjectKey,
          resultMimeType
      );

      task.setProgress(90);
      convertTaskMapper.updateById(task);
      convertTaskQueueService.setProgress(taskId, 90);

      // 4. 写 file_info 结果文件记录
      FileInfo resultFile = fileService.createResultFile(
          task.getUserId(),
          "result." + task.getTargetFormat(),
          resultStoredName,
          resultObjectKey,
          resultFileUrl,
          (long) resultBytes.length,
          task.getTargetFormat(),
          resultMimeType
      );

      // 5. 先写转换记录
      ConvertRecord record = new ConvertRecord();
      record.setUserId(task.getUserId());
      record.setTaskId(task.getId());
      record.setSourceName(sourceFile.getOriginalName());
      record.setSourceFormat(task.getSourceFormat());
      record.setTargetFormat(task.getTargetFormat());
      record.setFileSize(sourceFile.getFileSize());
      record.setConvertStatus(TaskStatusConstant.SUCCESS);
      record.setDownloadCount(0);
      convertRecordService.save(record);

      // 6. 最后更新任务结果文件ID和成功状态
      task.setResultFileId(resultFile.getId());
      task.setStatus(TaskStatusConstant.SUCCESS);
      task.setProgress(100);
      task.setFinishTime(LocalDateTime.now());
      convertTaskMapper.updateById(task);

      convertTaskQueueService.setStatus(taskId, TaskStatusConstant.SUCCESS);
      convertTaskQueueService.setProgress(taskId, 100);
      // 失败分支把进度同步清掉，成功分支保持100%，让前端看到完整的进度
    } catch (Exception e) {
      if (resultObjectKey != null) {
        try {
          r2StorageService.deleteFile(resultObjectKey);
        } catch (Exception ignored) {
        }
      }

      task.setStatus(TaskStatusConstant.FAILED);
      task.setProgress(0);
      task.setFailReason(e.getMessage());
      task.setFinishTime(LocalDateTime.now());
      convertTaskMapper.updateById(task);

      convertTaskQueueService.setStatus(taskId, TaskStatusConstant.FAILED);
      convertTaskQueueService.setProgress(taskId, 0);
    }
  }

  private byte[] convertWithTimeout(FileInfo sourceFile, String targetFormat, Long taskId) throws Exception {
    CompletableFuture<byte[]> future = CompletableFuture.supplyAsync(
        () -> documentConvertService.convert(sourceFile, targetFormat, taskId),
        convertExecutor
    );

    try {
      return future.get(convertTimeoutSeconds, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      future.cancel(true);
      throw new RuntimeException("文档转换超过 " + convertTimeoutSeconds + " 秒未完成，已自动标记为失败");
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof Exception exception) {
        throw exception;
      }
      throw new RuntimeException(cause == null ? e.getMessage() : cause.getMessage());
    }
  }

  private String resolveResultMimeType(String targetFormat) {
    String format = targetFormat == null ? "" : targetFormat.toLowerCase();
    return switch (format) {
      case "pdf" -> "application/pdf";
      case "ofd" -> "application/ofd";
      case "png" -> "image/png";
      case "jpg", "jpeg" -> "image/jpeg";
      case "txt" -> "text/plain; charset=UTF-8";
      default -> "application/octet-stream";
    };
  }
}
