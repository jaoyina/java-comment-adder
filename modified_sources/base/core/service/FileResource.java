package com.deloitte.tms.base.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.common.service.IFileService;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.enums.HttpResponseStatusEnums;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.result.FileInfo;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.service.file.DttFileResource;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.compress.Zipper;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.file.FileUtil;
import net.ibizsys.runtime.SystemRuntimeException;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.util.Set;

/**
 * 文件处理
 */
@RestController("ibzfileResource")
public class FileResource extends DttFileResource {

	@Autowired
	IFileService fileService;

	@Autowired
	private CoreFileService coreFileService;


	@Override
	protected JSONArray onUpload(MultipartFile[] multipartFiles) {
		if (multipartFiles.length == 0) {
			throw new SystemRuntimeException(null, "未设置上传文件。");
		}
		try {
			JSONArray array = new JSONArray();
			String rootDir = this.getFileRoot() + DateUtil.getTodayDate() + File.separator + ServiceContext.getUserId()
					+ File.separator;
			File rootDirFile = new File(rootDir);
			if (!FileUtil.existsDir(rootDir)) {
				rootDirFile.mkdirs();
			}
			for (MultipartFile multipartFile : multipartFiles) {
				// 获取文件名
				String fileName = multipartFile.getOriginalFilename();
				// 获取文件后缀
				String extname = "." + this.getExtensionName(fileName);

				String fileFullPath = rootDir + fileName;
				FileUtil.correctDir(fileFullPath);

				File file = new File(fileFullPath);
				FileCopyUtils.copy(multipartFile.getInputStream(), Files.newOutputStream(file.toPath()));

				if (!FileUtil.existsFile(fileFullPath)) {
					throw new SystemRuntimeException(null, "文件创建失败:" + fileFullPath);
				}

				//针对阿里云环境无法上传cpt情况下，如果检测到是zip文件，则解压并删除zip，其它逻辑保持不变。
				if ("zip".equals(this.getExtensionName(fileName))) {
					String strBackupFileName = fileFullPath.substring(0,fileFullPath.indexOf(fileName));
					Zipper.unZip(fileFullPath, strBackupFileName);
					Set<File> unzipedFiles = com.deloitte.tms.base.srv.util.FileUtil.findFiles(strBackupFileName, "*.cpt");
					//判断zip里是cpt模板就删除原zip文件
					if (!unzipedFiles.isEmpty()) {
						com.deloitte.tms.base.srv.util.FileUtil.delFile(fileFullPath);
						fileFullPath = strBackupFileName + com.deloitte.tms.base.srv.util.FileUtil.getFilenameMain(fileName)	+ ".cpt";
						fileName = com.deloitte.tms.base.srv.util.FileUtil.getFilenameMain(fileName)	+ ".cpt";
						file = new File(fileFullPath);
					}
				}

				// 文件落库
				FileInfo fileInfo = coreFileService.uploadFile(file);
				if (fileInfo != null && fileInfo.getId() != null) {
					JSONObject item = new JSONObject();
					item.put("id", fileInfo.getId());
					item.put("fileid", fileInfo.getId());
					item.put("name", fileName);
					item.put("filename", fileName);
					item.put("size", multipartFile.getSize());
					item.put("ext", extname);
					array.add(item);
				} else {
					throw new SystemRuntimeException(null, "文件上传失败:" + fileName);
				}
			}
			return array;
		} catch (Throwable e) {
			throw new BusinessException("文件上传失败:" + e.getMessage(), e);
		}
	}

	/*** 执行download操作
 * @param id 唯一标识符字符串
 * @return 返回ResponseEntity类型的对象
 */
	@GetMapping(value = "${ibiz.file.downloadpath:" + "ibizutil/download/{id}" + "}")
	@ResponseStatus(HttpStatus.OK)
	public ResponseEntity download(@PathVariable String id) {
		try {
			File file = onDownload(id);
			HttpHeaders headers = new HttpHeaders();
			headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
			headers.add("Pragma", "no-cache");
			headers.add("Expires", "0");
			headers.add("charset", "utf-8");
			// 设置下载文件名
			String strFileName = new String(URLEncoder.encode(file.getName(), "utf-8").getBytes("utf-8"), "iso8859-1");

			Resource resource = new FileSystemResource(file);

			if (FileUtil.isImageFile(strFileName)) {
				headers.add("Content-Type", FileUtil.getHttpContentType(strFileName));
				return ResponseEntity.ok().headers(headers).body(resource);
			} else if ("pdf".equalsIgnoreCase(FileUtil.getFilenameExtension(strFileName))) {
				headers.add("Content-Type", "application/pdf; charset=utf-8");
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).headers(headers).body(resource);
			} else {
				headers.add("Content-Type", "application/octet-stream; charset=utf-8");
				headers.add("Content-Disposition", String.format("attachment;filename=%s", strFileName));
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).headers(headers)
						.body(resource);
			}
//            return ResponseEntity.ok().headers(headers).body(resource);
		} catch (Throwable e) {
			throw new SystemRuntimeException(null, String.format("获取文件异常:%s", e.getMessage()), e);
		}
	}

	/*** 执行downlowdFileById操作
 * @param fileId 唯一标识符字符串
 * @param request 请求对象
 * @param response 响应对象
 */
	@GetMapping(value = "ibizutil/downloadview.do")
	public void downlowdFileById(@RequestParam("fileId") String fileId, HttpServletRequest request,
			HttpServletResponse response) {
		OutputStream outputStream = null;
		try {
			File file = onDownload(fileId);

			byte[] data = null;
			try (InputStream fis = new BufferedInputStream(new FileInputStream(file))) {
				data = IOUtils.toByteArray(fis);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}

			String fullfilename = new String(URLEncoder.encode(file.getName(), "utf-8").getBytes("utf-8"), "iso8859-1");
			response.setCharacterEncoding(CommonConstants.CHARSET_UTF8);
			response.setHeader("Content-Length", "" + data.length);
			if (FileUtil.isImageFile(fullfilename)) {
				response.setContentType(FileUtil.getHttpContentType(fullfilename) + "; charset=utf-8");
			} else if ("pdf".equalsIgnoreCase(FileUtil.getFilenameExtension(fullfilename))) {
				response.setContentType("application/pdf; charset=utf-8");
			} else {
				response.setContentType("application/octet-stream; charset=utf-8");
				response.setHeader("Content-Disposition", "attachment;filename=" + fullfilename);
			}
// 			logger.debug("response contentType=" + response.getContentType());
			outputStream = new BufferedOutputStream(response.getOutputStream());
			outputStream.write(data);
			outputStream.flush();
		} catch (Throwable e) {
			response.setStatus(HttpResponseStatusEnums.FILE_ERROR.getStatusCode());
			response.setContentType("text/plain; charset=utf-8");
			try {
				response.getOutputStream().write(ExceptionHandleHelper.parseThrowable(e).getErrorMessage()
						.getBytes(CommonConstants.CHARSET_UTF8));
			} catch (Exception e1) {
// 				logger.error(e1);
			}
		} finally {
			if (outputStream != null) {
				try {
					outputStream.close();
				} catch (IOException e) {
				}
			}
		}
	}

}
