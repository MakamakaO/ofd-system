package com.fanny.ofd.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fanny.ofd.common.constant.FileCategoryConstant;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ExpiredFileCleanTask {

  @Resource
  private FileInfoMapper fileInfoMapper;

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private R2StorageService r2StorageService;

  /**
   * 每天凌晨 3 点清理过期文件。
   */
  @Scheduled(cron = "0 0 3 * * ?")
  public void cleanExpiredFiles() {
    LocalDateTime now = LocalDateTime.now();

    // 统一按 expireTime 清理，不区分源文件和结果文件入口，简化保留策略实现。
    List<FileInfo> expiredFiles = fileInfoMapper.selectList(
        new LambdaQueryWrapper<FileInfo>()
            .lt(FileInfo::getExpireTime, now)
    );

    for (FileInfo fileInfo : expiredFiles) {
      cleanOneFile(fileInfo);
    }
  }

  private void cleanOneFile(FileInfo fileInfo) {
    try {
      r2StorageService.deleteFile(fileInfo.getObjectKey());
    } catch (Exception e) {
      // R2 文件可能已经不存在，这里不阻断数据库清理
      e.printStackTrace();
    }

    if (FileCategoryConstant.RESULT.equals(fileInfo.getFileCategory())) {
      // 结果文件被清理后，需要把任务表里的 resultFileId 置空，避免任务指向失效文件。
      clearTaskResultFile(fileInfo.getId());
    }

    fileInfoMapper.deleteById(fileInfo.getId());
  }

  private void clearTaskResultFile(Long resultFileId) {
    List<ConvertTask> tasks = convertTaskMapper.selectList(
        new LambdaQueryWrapper<ConvertTask>()
            .eq(ConvertTask::getResultFileId, resultFileId)
    );

    // 理论上一条结果文件只关联一条任务，但这里按列表处理，兼容历史数据异常场景。
    for (ConvertTask task : tasks) {
      task.setResultFileId(null);
      convertTaskMapper.updateById(task);
    }
  }
}
