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
    // 任务提交后立刻异步执行，避免接口线程被真实文件转换阻塞。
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

      // 真正的格式转换放到独立线程池里执行，并附带超时保护，防止第三方库卡死整个任务线程。
      byte[] resultBytes = convertWithTimeout(sourceFile, task.getTargetFormat(), task.getId());

      task.setProgress(80);
      convertTaskMapper.updateById(task);
      convertTaskQueueService.setProgress(taskId, 80);

      // 结果文件统一重新生成 storedName / objectKey，避免直接复用源文件路径。
      String resultStoredName = FileUtil.generateStoredFileName(
          "result." + task.getTargetFormat()
      );
      resultObjectKey = FileUtil.buildObjectKey(
          task.getUserId(),
          FileCategoryConstant.RESULT,
          resultStoredName
      );

      // 先把转换结果上传到 R2，后面数据库里只保存可回溯的文件元数据。
      String resultMimeType = resolveResultMimeType(task.getTargetFormat());
      String resultFileUrl = r2StorageService.uploadBytes(
          resultBytes,
          resultObjectKey,
          resultMimeType
      );

      task.setProgress(90);
      convertTaskMapper.updateById(task);
      convertTaskQueueService.setProgress(taskId, 90);

      // 成功上传后再写结果文件记录，这样 file_info 和真实对象存储保持一致。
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

      // 历史记录面向用户查询，任务表面向执行状态，两者分开保存。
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

      // 最后一步才把任务标记为成功，避免前面任何一步失败时出现“任务成功但结果文件不存在”的脏状态。
      task.setResultFileId(resultFile.getId());
      task.setStatus(TaskStatusConstant.SUCCESS);
      task.setProgress(100);
      task.setFinishTime(LocalDateTime.now());
      convertTaskMapper.updateById(task);

      convertTaskQueueService.setStatus(taskId, TaskStatusConstant.SUCCESS);
      convertTaskQueueService.setProgress(taskId, 100);
      // 失败分支把进度同步清掉，成功分支保持 100%，让前端能拿到最终一致状态。
    } catch (Exception e) {
      // 如果结果文件已经上传但后续数据库写入失败，需要主动回滚 R2 对象，避免留下孤儿文件。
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
      // 超时后直接中断 future，并把任务交给上层按失败处理。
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
    // 结果文件的 mimeType 会影响下载响应头和前端识别，所以这里统一按目标格式归一化。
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
