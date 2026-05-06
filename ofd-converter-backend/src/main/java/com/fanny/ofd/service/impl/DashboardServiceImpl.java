package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fanny.ofd.common.constant.TaskStatusConstant;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.mapper.SysUserMapper;
import com.fanny.ofd.service.DashboardService;
import com.fanny.ofd.vo.dashboard.DashboardStatsVO;
import com.fanny.ofd.vo.dashboard.FormatStatVO;
import com.fanny.ofd.vo.dashboard.TrendStatVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private FileInfoMapper fileInfoMapper;

  @Resource
  private SysUserMapper sysUserMapper;

  @Override
  public DashboardStatsVO getUserStats(Long userId) {
    // 用户统计只看当前账号自己的任务和文件，避免在 service 层混入角色判断。
    List<ConvertTask> tasks = convertTaskMapper.selectList(
        new LambdaQueryWrapper<ConvertTask>()
            .eq(ConvertTask::getUserId, userId)
    );

    List<FileInfo> files = fileInfoMapper.selectList(
        new LambdaQueryWrapper<FileInfo>()
            .eq(FileInfo::getUserId, userId)
    );

    return buildStats(tasks, files, false);
  }

  @Override
  public DashboardStatsVO getAdminStats() {
    // 管理员概览直接看全站数据，然后额外补充用户维度统计。
    List<ConvertTask> tasks = convertTaskMapper.selectList(new LambdaQueryWrapper<>());
    List<FileInfo> files = fileInfoMapper.selectList(new LambdaQueryWrapper<>());
    DashboardStatsVO vo = buildStats(tasks, files, true);

    Long totalUserCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>());
    Long disabledUserCount = sysUserMapper.selectCount(
        new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getStatus, 0)
    );

    vo.setTotalUserCount(totalUserCount);
    vo.setDisabledUserCount(disabledUserCount);

    return vo;
  }

  private DashboardStatsVO buildStats(List<ConvertTask> tasks, List<FileInfo> files, boolean admin) {
    DashboardStatsVO vo = new DashboardStatsVO();

    long totalTaskCount = tasks.size();
    long successTaskCount = tasks.stream()
        .filter(item -> TaskStatusConstant.SUCCESS.equals(item.getStatus()))
        .count();
    long failedTaskCount = tasks.stream()
        .filter(item -> TaskStatusConstant.FAILED.equals(item.getStatus()))
        .count();

    // 这里统一返回百分比数值，前端再决定展示成 66.7% 还是图表值。
    double successRate = totalTaskCount == 0
        ? 0D
        : successTaskCount * 100.0 / totalTaskCount;

    long totalFileCount = files.size();
    long totalFileSize = files.stream()
        .map(FileInfo::getFileSize)
        .filter(Objects::nonNull)
        .reduce(0L, Long::sum);

    vo.setTotalTaskCount(totalTaskCount);
    vo.setSuccessTaskCount(successTaskCount);
    vo.setFailedTaskCount(failedTaskCount);
    vo.setSuccessRate(successRate);
    vo.setTotalFileCount(totalFileCount);
    vo.setTotalFileSize(totalFileSize);
    vo.setFormatStats(buildFormatStats(files));
    vo.setTrendStats(buildTrendStats(tasks));

    if (!admin) {
      // 普通用户统计不返回全站用户数据，避免同一个 VO 被前端误用。
      vo.setTotalUserCount(null);
      vo.setDisabledUserCount(null);
    }

    return vo;
  }

  private List<FormatStatVO> buildFormatStats(List<FileInfo> files) {
    // 文件格式分布直接按 fileExt 聚合，供前端饼图展示。
    Map<String, Long> formatMap = files.stream()
        .collect(Collectors.groupingBy(
            item -> item.getFileExt() == null || item.getFileExt().isBlank()
                ? "unknown"
                : item.getFileExt().toLowerCase(),
            Collectors.counting()
        ));

    return formatMap.entrySet().stream()
        .map(entry -> new FormatStatVO(entry.getKey(), entry.getValue()))
        .collect(Collectors.toList());
  }

  private List<TrendStatVO> buildTrendStats(List<ConvertTask> tasks) {
    Map<String, Long> trendMap = new LinkedHashMap<>();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

    // 先补齐最近 7 天的空日期，保证前端折线图横轴连续。
    for (int i = 6; i >= 0; i--) {
      LocalDate date = LocalDate.now().minusDays(i);
      trendMap.put(date.format(formatter), 0L);
    }

    for (ConvertTask task : tasks) {
      if (task.getSubmitTime() == null) {
        continue;
      }

      // 只统计落在最近 7 天窗口内的任务提交量。
      String key = task.getSubmitTime().toLocalDate().format(formatter);
      if (trendMap.containsKey(key)) {
        trendMap.put(key, trendMap.get(key) + 1);
      }
    }

    return trendMap.entrySet().stream()
        .map(entry -> new TrendStatVO(entry.getKey(), entry.getValue()))
        .collect(Collectors.toList());
  }
}
