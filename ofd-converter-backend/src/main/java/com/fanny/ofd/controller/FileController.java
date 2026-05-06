package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.file.FileQueryDTO;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.security.CustomUserDetails;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.vo.file.FileInfoVO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/file")
public class FileController {

  @Resource
  private FileService fileService;

  @PostMapping("/upload")
  public Result<FileInfoVO> upload(@RequestParam("file") MultipartFile file,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(fileService.upload(file, userDetails.getUserId()));
  }

  @GetMapping("/list")
  public Result<IPage<FileInfoVO>> list(FileQueryDTO queryDTO,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(fileService.pageList(queryDTO, userDetails.getUserId()));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    fileService.deleteById(id, userDetails.getUserId());
    return Result.success();
  }

  @GetMapping("/download/{id}")
  public void download(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails,
      HttpServletResponse response) throws Exception {

    FileInfo fileInfo = fileService.getById(id);
    if (fileInfo == null) {
      response.setStatus(HttpServletResponse.SC_NOT_FOUND);
      return;
    }

    byte[] bytes = fileService.downloadFile(id, userDetails.getUserId());
    String fileName = fileService.buildDownloadFileName(fileInfo);

    response.setContentType("application/octet-stream");
    response.setCharacterEncoding("UTF-8");
    response.setHeader(
        "Content-Disposition",
        "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8)
    );
    response.getOutputStream().write(bytes);
    response.getOutputStream().flush();
  }
}