package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.base.service.impl.BaseRptTmplServiceImpl;
import com.deloitte.tms.base.core.common.dto.FileDTO;
import com.deloitte.tms.base.core.common.service.IFileService;
import com.deloitte.tms.base.core.dev.service.IBaseUploadFileStyleService;
import com.deloitte.tms.base.srv.util.SslUtil;
import com.deloitte.tms.core.service.RpcServiceFactory;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.util.string.StringUtil;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.util.Errors;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.h2.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Priority(100)
@Service
@Slf4j
public class BaseRptTmplServiceImplEx extends BaseRptTmplServiceImpl {

	@Autowired
	IFileService fileService;
	
	@Autowired
	IBaseRptMergeHeadService baseRptMergeHeadService;

	@Autowired
	IBaseRptDefService baseRptDefService;

	@Autowired
	IBaseSubSystemService baseSubSystemService;

	@Autowired
	IBaseUploadFileStyleService baseUploadFileStyleService;

	@Autowired
	IBaseRptTmplService baseRptTmplService;

	@Autowired
	IBaseSubSystemNodeService baseSubSystemNodeService;

	@Autowired
	HttpServletResponse reponse;

	@Override
	protected void onBeforeCreate(BaseRptTmplDTO baseRptTmpl) throws Throwable {

		super.onBeforeCreate(baseRptTmpl);
		// 新建和编辑时，生效日期不得重叠
		// 头表标识
		String hid = baseRptTmpl.getRpt_id();
		Timestamp startDate = baseRptTmpl.getStartdate();
		Timestamp endDate = baseRptTmpl.getEnddate();
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(this.FIELD_RPT_ID, hid);
		List<BaseRptTmplDTO> listAll = this.selectDefault(searchContextDTO);
		for (BaseRptTmplDTO et : listAll) {
			if (!et.getBaseRptTmplId().equals(baseRptTmpl.getBaseRptTmplId())) {
				Timestamp etStartDate = et.getStartdate();
				Timestamp etEndDate = et.getEnddate();

				if (endDate == null) {
					if (etEndDate == null) {
//                            throw new Exception(this.getWebContext()
//                                    .getLocalization("ERROR.STD.UPLOAD.EFFECTPERIOD.OVERLAP", "无法保存，有效期间重叠!"));
						throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!",
								Errors.NOTIMPL);
					} else if (etEndDate.after(startDate) || DateUtils.isSameDay(etEndDate, startDate)) {
						throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!",
								Errors.NOTIMPL);
					}
				} else if (etEndDate == null) {
					if (!endDate.before(etStartDate) || DateUtils.isSameDay(endDate, etStartDate)) {
						throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!",
								Errors.NOTIMPL);
					}
				} else if (((startDate.before(etEndDate) || DateUtils.isSameDay(startDate, etEndDate))
						&& (startDate.after(etStartDate) || DateUtils.isSameDay(startDate, etStartDate)))
						|| ((endDate.before(etEndDate) || DateUtils.isSameDay(endDate, etEndDate))
								&& (endDate.after(etStartDate) || DateUtils.isSameDay(endDate, etStartDate)))
						|| ((startDate.before(etStartDate) || DateUtils.isSameDay(startDate, etStartDate))
								&& (endDate.after(etEndDate) || DateUtils.isSameDay(endDate, etEndDate)))) {
					throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!", Errors.NOTIMPL);
				}
			}
		}
	}

	@Override
	protected void onBeforeUpdate(BaseRptTmplDTO baseRptTmpl) throws Throwable {
		super.onBeforeUpdate(baseRptTmpl);
		// 新建和编辑时，生效日期不得重叠
		// 头表标识
		String hid = baseRptTmpl.getRpt_id();
		Timestamp startDate = baseRptTmpl.getStartdate();
		Timestamp endDate = baseRptTmpl.getEnddate();

		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(this.FIELD_RPT_ID, hid);
		List<BaseRptTmplDTO> listAll = this.selectDefault(searchContextDTO);
		for (BaseRptTmplDTO et : listAll) {
			if (!et.getBaseRptTmplId().equals(baseRptTmpl.getBaseRptTmplId())) {
				Timestamp etStartDate = et.getStartdate();
				Timestamp etEndDate = et.getEnddate();

				if (endDate == null) {
					if (etEndDate == null) {
//                            throw new Exception(this.getWebContext()
//                                    .getLocalization("ERROR.STD.UPLOAD.EFFECTPERIOD.OVERLAP", "无法保存，有效期间重叠!"));
						throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!",
								Errors.NOTIMPL);
					} else if (etEndDate.after(startDate) || DateUtils.isSameDay(etEndDate, startDate)) {
						throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!",
								Errors.NOTIMPL);
					}
				} else if (etEndDate == null) {
					if (!endDate.before(etStartDate) || DateUtils.isSameDay(endDate, etStartDate)) {
						throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!",
								Errors.NOTIMPL);
					}
				} else if (((startDate.before(etEndDate) || DateUtils.isSameDay(startDate, etEndDate))
						&& (startDate.after(etStartDate) || DateUtils.isSameDay(startDate, etStartDate)))
						|| ((endDate.before(etEndDate) || DateUtils.isSameDay(endDate, etEndDate))
								&& (endDate.after(etStartDate) || DateUtils.isSameDay(endDate, etStartDate)))
						|| ((startDate.before(etStartDate) || DateUtils.isSameDay(startDate, etStartDate))
								&& (endDate.after(etEndDate) || DateUtils.isSameDay(endDate, etEndDate)))) {
					throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!", Errors.NOTIMPL);
				}
			}
		}
	}

	/*
	 * 执行操作[Activate]
	 */
	@Override
	protected void onActivate(BaseRptTmplDTO baseRptTmpl) throws Throwable {

		BaseRptTmplDTO baseRptTmplDTO = this.get(baseRptTmpl.getBaseRptTmplId());
		if (ObjectUtils.isNotEmpty(baseRptTmplDTO))
			baseRptTmplDTO.copyTo(baseRptTmpl);
		// check update Mode
		// update_mode=1 merge_mode
		// update_mode=0 norm_mode
		String fieldIdInMerge = "";

		FileDTO file = new FileDTO();
		if (baseRptTmpl.getUpdate_mode() == null || baseRptTmpl.getUpdate_mode() == 0) {
			log.info("***Norm. mode begin***");
			if (baseRptTmpl.getFileID() == null) {
//                throw new TmsApplicationException(this.getWebContext().getLocalization(
//                        "OTHER.REPORTINFOCONTROLLE.REPORT.NOTEMPLATEFOUNDERROR", "模板没有找到或模板定义中没有上传模板文件"));
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "模板没有找到或模板定义中没有上传模板文件",
						Errors.NOTIMPL);
			}
			// 查找模板文件信息

			JSONArray data = JSON.parseArray(baseRptTmpl.getFileID());
			JSONObject fileJson = JSON.parseObject(data.getString(0));

			SearchContextDTO searchContextDTO = new SearchContextDTO();
			searchContextDTO.eq(fileService.FIELD_FILE_ID, fileJson.getString("id"));
			file = fileService.selectOne(searchContextDTO, true);

			if (file.getFileName() == null) {
//                throw new TmsApplicationException(this.getWebContext().getLocalization(
//                        "OTHER.REPORTINFOCONTROLLE.REPORT.NOTEMPLATEFOUNDERROR", "模板没有找到或模板定义中没有上传模板文件"));
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "模板没有找到或模板定义中没有上传模板文件",
						Errors.NOTIMPL);
			}

		} else if (baseRptTmpl.getUpdate_mode() == 1) {
			log.info("***Merge mode begin***");

			if (StringUtils.isNullOrEmpty(baseRptTmpl.getRpt_merge_id())) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "合并模板关联异常！", Errors.NOTIMPL);

			}

			SearchContextDTO searchContextDTO = new SearchContextDTO();
			searchContextDTO.eq(baseRptMergeHeadService.FIELD_BASE_RPT_MERGE_HEADID, baseRptTmpl.getBaseRptTmplId());
			BaseRptMergeHeadDTO mergeHead = baseRptMergeHeadService.selectOne(searchContextDTO, true);
			fieldIdInMerge = mergeHead.getFileid();
			JSONArray data = JSON.parseArray(mergeHead.getFileid());
			JSONObject fileJson = JSON.parseObject(data.getString(0));

			searchContextDTO = new SearchContextDTO();
			searchContextDTO.eq(fileService.FIELD_FILE_ID, fileJson.getString("id"));
			file = fileService.selectOne(searchContextDTO, true);
		}

		if (file.getFileName() == null) {
//            throw new TmsApplicationException(this.getWebContext()
//                    .getLocalization("OTHER.REPORTINFOCONTROLLE.REPORT.NOTEMPLATEFOUNDERROR", "模板没有找到或模板定义中没有上传模板文件"));
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "模板没有找到或模板定义中没有上传模板文件！", Errors.NOTIMPL);
		}

		// 查找文件所在子系统,用于reportType参数传递
		// BaseRptTmpl中有相关字段但没相关值,所以走BaseRptDef查找子系统id
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(baseRptDefService.FIELD_BASE_RPT_DEFID, baseRptTmpl.getRpt_id());
		BaseRptDefDTO def = baseRptDefService.selectOne(searchContextDTO, true);
		// 查找子系统信息
		if (def.getBase_sub_systemid() == null) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "子系统id不能为空！", Errors.NOTIMPL);
		}

		searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(baseSubSystemService.FIELD_BASE_SUB_SYSTEMID, def.getBase_sub_systemid());
		BaseSubSystemDTO subSystem = baseSubSystemService.selectOne(searchContextDTO, true);
		// 获取报表子系统中对url的定义
		String[] urls = getRPTUrl();
		log.info("sub system node numbers: " + urls.length);
		// String randomId= DateUtil.formatDate(new Date(), "yyyyMMddHHmmss");
		String randomId = file.getFileId();// 使用文件的id,保持关联,方便找到对应文件
		// String url ="http://localhost:7080/Servlet/TemplateUpload";
		// 调用报表子系统服务,将报表文件传递过去
		Map<String, String> textMap = new HashMap<>();
		String reportType = ("dtt" + subSystem.getSub_sys_code() + "rpt").toUpperCase();
		textMap.put("reportType", reportType);
		textMap.put("randomId", randomId);
		Map<String, String> fileMap = new HashMap<>();
		
		java.io.File cptfile = ServiceFactory.getService(CoreFileService.class).downloadFile(file.getFileId());
		if (cptfile == null || !cptfile.exists()) {
			log.error("查找报表文件路径错误, fileId=" + file.getFileId());
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "查找报表文件路径错误！ fileId=" + file.getFileId());
		}
		fileMap.put(file.getFileName(), cptfile.getAbsolutePath());
		for (String url : urls) {
			String resultString = formUpload(url, textMap, fileMap, null);
			log.info("***resultString***:" + resultString);
			JSONObject result = JSON.parseObject(resultString);
			String code = result.getString("code");
			if (!"200".equals(code)) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "文件上传到报表服务器出错" + "(" + url + ")"
						+ "状态" + ": " + result.get("code") + "错误信息" + ": " + result.get("message"));
			}
		}
		file.setReserver3(reportType + "//" + randomId + "." + getFileType(file.getFileName()));
		fileService.update(file);

		baseRptTmpl.setIsvalid(1);
		if (baseRptTmpl.getUpdate_mode() == 1) {
			baseRptTmpl.setFileID(fieldIdInMerge.replace("CPT_MERGE_RESULT/", ""));
		}
		baseRptTmplService.update(baseRptTmpl);
		log.info("***Process end***");
	}

	/**
	 * 获取报表子系统对报表系统url的定义, 会从子系统节点里读取名为RPT的地址，如果没找到则从子系统管理读取名为RPT的地址
	 *
	 * @return
	 * @throws Exception
	 */
	public String[] getRPTUrl() throws Throwable {
		// 检查是否有有效RPT的子系统管理记录
		SearchContextDTO cond = new SearchContextDTO();
		cond.eq(baseSubSystemService.FIELD_SUB_SYS_CODE, "RPT");
		cond.eq(baseSubSystemService.FIELD_ENABLE, "1");
		cond.eq(baseSubSystemService.FIELD_IS_VALID, "1");
		List<BaseSubSystemDTO> subSystems = baseSubSystemService.selectDefault(cond);
		String subSystemId = "";
		if (subSystems.size() == 1) {
			subSystemId = subSystems.get(0).getBaseSubSystemId();
		} else {
			if (subSystems.isEmpty()) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "没找到子系统编码为【RPT】的子系统设置",
						Errors.NOTIMPL);
			} else {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "找到多条子系统编码为【RPT】的子系统设置",
						Errors.NOTIMPL);
			}

		}
		String servletPath = "/Servlet/TemplateUpload";
		List<String> servletUrlList = new ArrayList<String>();
		// 查询到有效的所有子系统记录id再查询子节点
		if (!StringUtils.isNullOrEmpty(subSystemId)) {
			cond = new SearchContextDTO();
			cond.eq(baseSubSystemNodeService.FIELD_BASE_SUB_SYSTEM_ID, subSystemId);
			cond.eq(baseSubSystemNodeService.FIELD_STATUS, "1");
			cond.eq(baseSubSystemNodeService.FIELD_ENABLE, "1");
			List<BaseSubSystemNodeDTO> subSystemsNodes = baseSubSystemNodeService.selectDefault(cond);
			// 所有的url请求都由子系统节点配置记录为准
			if (subSystemsNodes.size() > 0) {
				for (BaseSubSystemNodeDTO node : subSystemsNodes) {
					String servletUrl = node.getProtocal() + "://" + node.getIpAddress()
							+ (StringUtils.isNullOrEmpty(node.getPort()) ? "" : ":" + node.getPort())
							+ (StringUtils.isNullOrEmpty(node.getContext()) ? "" : "/" + node.getContext())
							+ servletPath;
					servletUrlList.add(servletUrl);
				}
			} else {
				return new String[] { "没找到有效与【子系统管理】关联的【子系统节点】记录" };
				// throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
				// "没找到有效与【子系统管理】关联的【子系统节点】记录", Errors.NOTIMPL);
			}
		} else {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "没找到子系统编码为【RPT】的子系统设置", Errors.NOTIMPL);
		}
		// 拼凑返回类型 String[]
		String[] url;
		if (servletUrlList.size() > 0) {
			url = new String[servletUrlList.size()];
			int count = 0;
			for (String url_ : servletUrlList) {
				url[count] = url_;
				count++;
			}
		} else {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "模板没有子系统设定或子系统没有设置相关地址信息",
					Errors.NOTIMPL);
		}
		return url;
	}

	/*** 执行getFileType操作
 * @param filepath 文件对象
 * @return 返回字符串结果
 */
	public String getFileType(String filepath) {
		java.io.File file = new java.io.File(filepath);
		String filename = file.getName();
		if (filename.lastIndexOf('.') > 0) {
			return filename.substring(filename.lastIndexOf('.') + 1);
		}
		return "";
	}

	/*** 执行formUpload操作
 * @param url URL地址
 * @param textMap 映射数据
 * @param fileMap 映射数据
 * @param contentType 类型
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String formUpload(String url, Map<String, String> textMap, Map<String, String> fileMap,
			String contentType) throws Exception {
		if (contentType == null) {
			contentType = "multipart/form-data";
		}
		long startTime = System.currentTimeMillis();
		String result = "";
		url = fixUrl(url);
		HttpPost httpPost = new HttpPost(url);
		log.info("***Upload Url is *** " + url);
		try (CloseableHttpClient httpClient = getHttpClient();) {
			RpcServiceFactory.addHeaderMap(httpPost);
			MultipartEntityBuilder builder = MultipartEntityBuilder.create();
			// Step2：初始化，设置各种属性
			builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);
			// Step3：添加part
			for (String key : textMap.keySet()) {
				builder.addTextBody(key, textMap.get(key));
			}
			for (String key : fileMap.keySet()) {
				String fileValue = fileMap.get(key);
				if (StringUtil.isNotEmpty(fileValue)) {
					File f = new File(fileMap.get(key));
					builder.addBinaryBody(key, f);
				}
			}
			// Step4：转化为消息体
			HttpEntity entity = builder.build();
			httpPost.setEntity(entity);
			HttpResponse response = httpClient.execute(httpPost);
			int status = response.getStatusLine().getStatusCode();
			if (HttpStatus.SC_OK == status) {
				result = "{\"code\":\"" + status + "\"}";
			} else {
				HttpEntity entitys = response.getEntity();
				result = "{\"code\":\"" + status + "\",\"message\":\"" + EntityUtils.toString(entitys) + "\"}";
			}
		} finally {
			httpPost.releaseConnection();
		}
		log.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		log.debug("结束调用：HttpClientUtil的httpPostWithJSON方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/*** 获取HttpClient的值
 * @return 返回CloseableHttpClient类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	public static CloseableHttpClient getHttpClient() throws Exception {
		SSLConnectionSocketFactory factory = new SSLConnectionSocketFactory(SslUtil.getSSLSocketFactory(),
				SSLConnectionSocketFactory.BROWSER_COMPATIBLE_HOSTNAME_VERIFIER);
		HttpClientBuilder httpClientBuilder = HttpClients.custom();
		httpClientBuilder.setSSLSocketFactory(factory);
		httpClientBuilder.setRetryHandler(new DefaultHttpRequestRetryHandler());
		return httpClientBuilder.build();
	}

	/*** 执行fixUrl操作
 * @param url URL地址
 * @return 返回字符串结果
 */
	public static String fixUrl(String url) {
		if (StringUtil.isNotEmpty(url)) {
			url = url.trim().replace("///", "//");
			int i = url.indexOf("://");
			if (i > 0) {
				String protocolUrl = url.substring(0, i + 3).toLowerCase();
				String suffixUrl = url.substring(i + 3).replace("\\", "/").replace("//", "/");
				if (suffixUrl.startsWith("/")) {
					suffixUrl = suffixUrl.substring(1);
				}
				url = protocolUrl + suffixUrl;
			} else {
				url = url.replace("\\", "/").replace("//", "/");
			}
		}

		return url;
	}

	/**
	 * 上传解压
	 * 
	 * @param fileDto
	 * @throws Throwable
	 */
	@Override
	public void onGetBackgrd(BaseRptTmplDTO fileDto) throws Throwable {
		try {
			File file = ServiceFactory.getService(CoreFileService.class).downloadFile(fileDto.getFileID());
			if (file != null && file.exists()) {
				String filePath = file.getAbsolutePath();
				String suffixName = filePath.substring(filePath.lastIndexOf("."));
				String imgType = "";
				if ("ico".equals(suffixName)) {
					imgType = "image/x-icon";
				} else {
					imgType = "image/" + suffixName;
				}
				reponse.setContentType(imgType + ";charset=utf-8");
				try (FileInputStream fin = new FileInputStream(file);) {
					int length = 0;
					byte[] buffer = new byte[10 * 1024];
					while (length >= 0) {
						length = fin.read(buffer);
						reponse.getOutputStream().write(buffer);
					}
					reponse.getOutputStream().close();
				} catch (Exception e) {
					log.error(e.getMessage());
				}
			}
		} catch (Throwable e) {
			log.error(e.getMessage());
		}
	}

}
