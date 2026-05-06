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

/**
 * 文件中心接口。
 *
 * <p>负责源文件与结果文件的上传、查询、删除和下载。
 * 具体的存储、权限校验和任务引用保护由 Service 层处理。
 */
@RestController
@RequestMapping("/file")
public class FileController {

  @Resource
  private FileService fileService;

  /**
   * 上传文件到文件中心。
   *
   * @param file 用户上传的原始文件
   * @param userDetails 当前登录用户
   * @return 上传后的文件信息，供前端立即更新列表
   */
  @PostMapping("/upload")
  public Result<FileInfoVO> upload(@RequestParam("file") MultipartFile file,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(fileService.upload(file, userDetails.getUserId()));
  }

  /**
   * 分页查询当前用户文件。
   *
   * @param queryDTO 查询条件，包含文件分类、文件格式和分页参数
   * @param userDetails 当前登录用户
   * @return 当前用户可见的文件分页列表
   */
  @GetMapping("/list")
  public Result<IPage<FileInfoVO>> list(FileQueryDTO queryDTO,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(fileService.pageList(queryDTO, userDetails.getUserId()));
  }

  /**
   * 删除当前用户文件。
   *
   * @param id 文件 ID
   * @param userDetails 当前登录用户
   * @return 通用成功结果
   */
  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    fileService.deleteById(id, userDetails.getUserId());
    return Result.success();
  }

  /**
   * 下载文件内容。
   *
   * <p>该接口直接输出二进制流，因此不走 {@code Result<T>} 包装。
   * 适用于文件中心和历史记录页的下载动作。
   *
   * @param id 文件 ID
   * @param userDetails 当前登录用户
   * @param response HTTP 响应对象
   * @throws Exception 写出文件流时的异常继续向上抛，由上层容器处理
   */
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
