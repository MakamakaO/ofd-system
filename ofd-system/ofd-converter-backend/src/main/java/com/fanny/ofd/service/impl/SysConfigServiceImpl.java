package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.entity.SysConfig;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.mapper.SysConfigMapper;
import com.fanny.ofd.service.SysConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysConfigServiceImpl implements SysConfigService {

  private static final String FILE_EXPIRE_DAYS_KEY = "file_expire_days";
  private static final Integer DEFAULT_FILE_EXPIRE_DAYS = 30;

  @Resource
  private SysConfigMapper sysConfigMapper;

  @Resource
  private FileInfoMapper fileInfoMapper;

  @Override
  public Integer getFileExpireDays() {
    SysConfig config = getByKey(FILE_EXPIRE_DAYS_KEY);
    if (config == null || config.getConfigValue() == null || config.getConfigValue().isBlank()) {
      return DEFAULT_FILE_EXPIRE_DAYS;
    }

    try {
      return Integer.parseInt(config.getConfigValue());
    } catch (NumberFormatException e) {
      return DEFAULT_FILE_EXPIRE_DAYS;
    }
  }

  @Override
  public void updateFileExpireDays(Integer days) {
    if (days == null || (days != 7 && days != 30)) {
      throw new BusinessException("文件保留天数仅支持 7 天或 30 天");
    }

    SysConfig config = getByKey(FILE_EXPIRE_DAYS_KEY);
    if (config == null) {
      config = new SysConfig();
      config.setConfigKey(FILE_EXPIRE_DAYS_KEY);
      config.setConfigValue(String.valueOf(days));
      config.setRemark("文件保留天数，仅支持 7 或 30");
      sysConfigMapper.insert(config);
    } else {
      config.setConfigValue(String.valueOf(days));
      sysConfigMapper.updateById(config);
    }

    refreshAllFileExpireTime(days);
  }

  private SysConfig getByKey(String key) {
    return sysConfigMapper.selectOne(
        new LambdaQueryWrapper<SysConfig>()
            .eq(SysConfig::getConfigKey, key)
            .last("LIMIT 1")
    );
  }

  private void refreshAllFileExpireTime(Integer days) {
    List<FileInfo> files = fileInfoMapper.selectList(
        new LambdaQueryWrapper<FileInfo>()
            .isNotNull(FileInfo::getUploadTime)
    );

    for (FileInfo file : files) {
      file.setExpireTime(file.getUploadTime().plusDays(days));
      fileInfoMapper.updateById(file);
    }
  }
}
