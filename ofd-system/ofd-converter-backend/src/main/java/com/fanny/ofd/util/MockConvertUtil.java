package com.fanny.ofd.util;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class MockConvertUtil {

  public static byte[] buildMockResultContent(String sourceName,
      String sourceFormat,
      String targetFormat,
      Long taskId) {
    String content = """
                Mock converted file
                -------------------
                source file: %s
                source format: %s
                target format: %s
                task id: %s
                generate time: %s
                """.formatted(
        sourceName,
        sourceFormat,
        targetFormat,
        taskId,
        LocalDateTime.now()
    );

    return content.getBytes(StandardCharsets.UTF_8);
  }
}