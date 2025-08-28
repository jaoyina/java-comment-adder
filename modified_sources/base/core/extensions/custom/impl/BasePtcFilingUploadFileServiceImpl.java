package com.deloitte.tms.base.core.extensions.custom.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.common.dto.BasePtcFilingDTO;
import com.deloitte.tms.base.core.common.service.IBasePtcFilingService;
import com.deloitte.tms.base.core.extensions.custom.IBasePtcFilingUploadFileService;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.result.FileInfo;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.util.compress.Zipper;
import com.deloitte.tms.core.util.file.FileUtil;
import com.deloitte.tms.core.util.file.ServiceFile;

import jodd.util.StringUtil;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.security.UserContext;

@Service("BasePtcFilingUploadFileServiceImpl")
public class BasePtcFilingUploadFileServiceImpl extends AbstractCoreServiceImpl
		implements IBasePtcFilingUploadFileService {

	private final static String TYPE_PTC = "ptc";
	private final static String TYPE_FS = "fs";

	
	@Autowired
	IBasePtcFilingService basePtcFilingService;
	
	/**
	 * 正则匹配，忽略大小写
	 * @param text
	 * @param pattern
	 * @return
	 */
	protected String findRegex(String text, String pattern) {
		try {
			if (StringUtil.isNotEmpty(pattern)&&StringUtil.isNotBlank(text)) {
				Pattern patterns = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
				Matcher m = patterns.matcher(text);
	            if (m.find()) {
	            	return m.group();
	            }
			}
			return null;
		} catch(Throwable e) {
			log.error(e);
			throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORCONFIG", "文件名解析规则配置错误，请检查"));
		}
	}
	
	/**
	 * 获取key
	 * @param org
	 * @param year
	 * @return
	 */
	protected String getKey(String org, String year) {
		return org+"|"+year;
	}
	
	/**
	 * 从ibiz File json下载文件
	 * @param json
	 * @return
	 */
	protected List<File> downloadIbizFiles(String json) {
		try {
			List<File> fileArray = new ArrayList<>();
	
			if (json!=null) {
				JSONArray array = JSON.parseArray(json);
				CoreFileService fileService = ServiceFactory.getService(CoreFileService.class);
	
				// 记录所有文件
				for (int i=0; i<array.size(); i++) {
					JSONObject obj = array.getJSONObject(i);
					String id = obj.getString("id");
					log.info("开始下载文件:"+id);
					File file = fileService.downloadFile(id);
					if (file!=null) {
						log.info("下载文件结束:"+file.getAbsolutePath());
						fileArray.add(file);
					} else {
						log.info("下载文件失败");
					}
				}
			} 	
			return fileArray;
		} catch(Throwable e) {
			log.error(e);
			throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORDOWNLOAD", "下载文件出错"));
		}
	}
	
	/**
	 * 解析文件类型
	 * @param filename
	 * @return
	 */
	protected String findType(String filename) {
		String regexType = CoreContextUtil.getContextProperty("ptc.regex.type", "^[^_]*(?=_.*\\.(xlsx|xls)$)", "PTC文件类型正则表达式");
		String type = findRegex(filename, regexType);
		log.info(String.format("解析文件名%s:  类型%s", filename, type));
		if (StringUtil.isEmpty(type)) {
			log.info("文件"+filename+"名称无法解析");
			return null;
		} else {
			return type;
		}
	}
	
	/**
	 * 查询对应对象
	 * @param filename
	 * @return
	 * @throws Throwable 
	 */
	protected BasePtcFilingDTO findFiling(String filename, Map<String, BasePtcFilingDTO> filingMap) throws Throwable {
		String regexOrgCode = CoreContextUtil.getContextProperty("ptc.regex.org", "(?<=^[^_]{0,255}_)[^_]*(?=_.*\\.(xlsx|xls)$)", "PTC组织编码正则表达式");
		String regexYear = CoreContextUtil.getContextProperty("ptc.regex.year", "(?<=^[^_]{0,255}_[^_]{0,255}_)[^_]*(?=_.*\\.(xlsx|xls)$)", "PTC会计年度正则表达式");

		String orgCode = findRegex(filename, regexOrgCode);
		String year = findRegex(filename, regexYear);
		log.info(String.format("解析文件名%s: 组织%s, 年度%s", filename, orgCode, year));

		if (StringUtil.isNotEmpty(orgCode)&&StringUtil.isNotEmpty(year)) {
			// 转换年度文本
			year = convertYear(year);
			String key = getKey(orgCode, year);
			if (filingMap.containsKey(key)) {
				log.info(key+"已存在直接返回");
				return filingMap.get(key);
			} else {
				SearchContextDTO sc = new SearchContextDTO();
				sc.eq(IBasePtcFilingService.FIELD_ORG_CODE_DATA, orgCode);
				sc.eq(IBasePtcFilingService.FIELD_FISCAL_PERIOD, year);
				BasePtcFilingDTO filing = basePtcFilingService.selectOne(sc, true);
				filingMap.put(key, filing);
				log.info(filing==null?(key+"无结果"):(key+"成功"+filing.getBasePtcFilingId()));
				return filing;
			}
		} else {
			log.info("文件"+filename+"名称无法解析");
			return null;
		}
	}
	
	/**
	 * 转换年度
	 * @param year
	 * @return
	 */
	protected String convertYear(String year) {
		if (year!=null) {
			String newYear = year.replace('&', '/');
			log.info(String.format("转换年度字段：[%s]->[%s]", year, newYear));
			return newYear;
		} else {
			return year;
		}
	}

	/**
	 * 下载并解压缩文件
	 * @param json
	 * @return
	 */
	protected List<ServiceFile> downloadAndUnzip(String json) {
		log.info("下载文件："+json);
		List<File> list = downloadIbizFiles(json);
		if (list.size()==0) {
			throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORNOFILE", "未上传文件"));
		} else if (list.size()>1) {
			throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORMULTIPLEFILE", "只能上传单个文件"));
		} else {
			File f = list.get(0);
			String ext = FileUtil.getFilenameExtension(f.getName());
			log.info("后缀名："+ext);
			if (!"zip".equalsIgnoreCase(ext)) {
				throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORNOTZIP", new Object[]{"Zip"}, "只能上传{0}文件"));
			} else {
				try {
					return Zipper.unzip(f);
				} catch (Throwable e) {
					log.error(e);
					throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORUNZIP", "解压文件失败"));
				}
			}
		}
	}
	
	/**
	 * 检查并保存文件
	 * @param file
	 * @param type
	 * @param fileMap
	 * @return
	 */
	protected boolean checkAndPutFile(BasePtcFilingDTO dto, ServiceFile file, String type, Map<String, Map<String, ServiceFile>> fileMap) {
		String key = getKey(dto.getOrgCode4Data(), dto.getFiscalPeriod());
		if (!fileMap.containsKey(key)) {
			fileMap.put(key, new HashMap<>());
		}
		
		Map<String, ServiceFile> typeMap = fileMap.get(key);
		if (typeMap.containsKey(type)) {
			log.info(key+"文件重复, 原文件"+typeMap.get(type).getFilename()+",新文件"+file.getFilename());
			return false;
		} else {
			typeMap.put(type, file);
			return true;
		}
	}
	
	/**
	 * 上传并保存
	 * @param filingMap
	 * @param fileMap
	 * @return
	 */
	protected int uploadAndSaveFiling(Map<String, BasePtcFilingDTO> filingMap, Map<String, Map<String, ServiceFile>> fileMap) {
		List<BasePtcFilingDTO> saveList = new ArrayList<>();
		CoreFileService fileService = ServiceFactory.getService(CoreFileService.class);

		for (Entry<String, BasePtcFilingDTO> entry: filingMap.entrySet()) {
			String key = entry.getKey();
			BasePtcFilingDTO filing = entry.getValue();
			
			Map<String, ServiceFile> typeMap = fileMap.get(key);
			if (filing!=null&&typeMap!=null) {
				boolean needSave = false;
				for (Entry<String, ServiceFile> fileEntry: typeMap.entrySet()) {
					String type = fileEntry.getKey();
					ServiceFile file = fileEntry.getValue();
					
					// 按类型保存
					if (type.equalsIgnoreCase(TYPE_FS)) {
						log.info("上传FS文件");
						String json = JSON.toJSONString(fileService.uploadFile(file));
						log.info("上传FS文件成功："+json);
						filing.setFsFile("["+json+"]");
						needSave = true;
					} else if (type.equalsIgnoreCase(TYPE_PTC)) {
						log.info("上传PTC文件");
						String json = JSON.toJSONString(fileService.uploadFile(file));
						log.info("上传PTC文件成功："+json);
						filing.setFileList("["+json+"]");
						needSave = true;
					} 
				}
				
				// 记录需要更新
				if (needSave) {
					saveList.add(filing);
				}
			}
		}
		
		if (!saveList.isEmpty()) {
			log.info("开始更新数据"+saveList.size());
			basePtcFilingService.rawUpdate(saveList);
		}
		
		return saveList.size();
	}
	
	/*** 执行uploadFile操作
 * @param filing 参数
 * @return 返回字符串结果
 */
	@Override
	public String uploadFile(BasePtcFilingDTO filing) {
		try {
			Map<String, BasePtcFilingDTO> filingMap = new HashMap<>();
			Map<String, Map<String, ServiceFile>> fileMap = new HashMap<>();
			
			if (StringUtil.isNotEmpty(filing.getFileList())) {
				//下载文件
				List<ServiceFile> unzipFiles = downloadAndUnzip(filing.getFileList());
				
				for (ServiceFile file: unzipFiles) {
					// 处理每个文件
					BasePtcFilingDTO dto = findFiling(file.getFilename(), filingMap);
					String type = findType(file.getFilename());
					if (dto==null||type==null) {
						// 跳过
//						log.info(file.getFilename()+"名称不符合要求或未找到filing，跳过");
//						continue;
						throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORFILENAMEERROR",new Object[] {}, "档案命名规范错误。请检查。"));
					} else if (!checkAndPutFile(dto, file, type, fileMap)){
						// 检查文件重复
						throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORDUPLICATEORG",new Object[] {dto.getOrgCode4Data()}, "{0}组织存在多条数据，请确认文件"));
					}
				}
				
				// 上传并记录文件
				int cnt = uploadAndSaveFiling(filingMap, fileMap);
				return UserContext.getCurrent().getLocalization("OTHER.BASEPTCFILINGUPLOADSUCCESS",new Object[] {cnt}, "成功处理{0}个文件");
			} else {
				throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORNOFILE", "未上传文件"));
			}
		} catch (Throwable e) {
			throw new TmsRuntimeException(e);
		}
	}

	
	/*** 执行uploadJsonFile操作
 * @param filings 参数
 * @param file 文件对象
 * @return 返回字符串结果
 */
	@Override
	public String uploadJsonFile(List<BasePtcFilingDTO> filings, String file) {
		try {
			if (StringUtil.isEmpty(file)) {
				throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORNOFILE", "未上传文件"));
			} else {
				log.debug("转换为JSON数据："+file);
				JSONArray array = JSON.parseArray(file);
				if (array==null||array.isEmpty()) {
					throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORNOFILE", "未上传文件"));
				} else if (array.size()>1) {
					throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORMULTIPLEFILE", "只能上传单个文件"));
				} else {
					FileInfo info = array.getJSONObject(0).toJavaObject(FileInfo.class);
					String name = info.getName();
					if (!"json".equalsIgnoreCase(FileUtil.getFilenameExtension(name))) {
						throw new BusinessException(UserContext.getCurrent().getLocalization("ERROR.STD.BASEPTCFILINGUPLOADERRORNOTZIP", new Object[]{"Json"}, "只能上传{0}文件"));
					}
					
					List<BasePtcFilingDTO> saveList = new ArrayList<>();
					for (BasePtcFilingDTO dto: filings) {
						if (!StringUtil.isEmpty(dto.getBasePtcFilingId())) {
							for (String id: dto.getBasePtcFilingId().split("\\,")) {
								BasePtcFilingDTO tmp = (BasePtcFilingDTO) basePtcFilingService.getDataEntityRuntime().createEntity();
								tmp.setBasePtcFilingId(id);
								tmp.setJsonFile(file);
								saveList.add(tmp);
								log.debug("传入id为"+id);
							}
						} else {
							log.debug("传入id为空，跳过");
						}
					}
					
					if (!saveList.isEmpty()) {
						basePtcFilingService.rawUpdateDirectly(saveList);
					}
					return UserContext.getCurrent().getLocalization("OTHER.BASEPTCFILINGUPLOADJSONSUCCESS",new Object[] {saveList.size()}, "成功更新{0}条数据");
				}	
			}	
		} catch(Throwable e) {
			throw new TmsRuntimeException(e);
		}
	}

}
