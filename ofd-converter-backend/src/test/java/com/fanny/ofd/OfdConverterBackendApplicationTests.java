package com.fanny.ofd;

import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.mapper.SysUserMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OfdConverterBackendApplicationTests {
  @Resource
  private SysUserMapper sysUserMapper;

  @Test
  void testSelect() {
    SysUser user = sysUserMapper.selectById(1L);
    System.out.println(user);
  }

}
