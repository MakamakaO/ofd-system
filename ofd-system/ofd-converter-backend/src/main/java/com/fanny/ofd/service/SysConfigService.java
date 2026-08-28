package com.fanny.ofd.service;

public interface SysConfigService {

  Integer getFileExpireDays();

  void updateFileExpireDays(Integer days);
}
