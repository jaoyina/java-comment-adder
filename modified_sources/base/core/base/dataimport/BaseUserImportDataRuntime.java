package com.deloitte.tms.base.core.base.dataimport;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.MediaType;

import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFFormulaEvaluator;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.flowable.common.engine.impl.util.CollectionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.util.ReflectionUtils;

import com.deloitte.tms.base.core.base.dto.BaseDeptDTO;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.service.IBaseDeptService;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.common.dto.UserRoleDTO;
import com.deloitte.tms.base.core.common.service.IUserRoleService;
import com.deloitte.tms.base.core.extensions.rule.utils.RegexUtil;
import com.deloitte.tms.base.core.extensions.service.BaseUserServiceImplEx;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.dto.BaseUserDeptOrgDTO;
import com.deloitte.tms.base.core.security.dto.BaseUserRoleOrgDTO;
import com.deloitte.tms.base.core.security.dto.RoleMemberDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserDeptOrgService;
import com.deloitte.tms.base.core.security.service.IBaseUserRoleOrgService;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.base.core.security.service.IRoleMemberService;
import com.deloitte.tms.base.core.util.EntityUtils;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.result.PageResult;
import com.deloitte.tms.core.util.bean.BeanUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tsuite.core.dataentity.dataimport.DttDEDataImportRuntime;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportDataMap;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportMsg;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportSheetData;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.model.dataentity.defield.IPSDEField;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.util.ActionSessionManager;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;

/**
 * BASEUSER 实体类名称 用户导入
 */
@Component("BASEUSER_DEDATAIMPORT_DATAIMPORT")
@Slf4j
public class BaseUserImportDataRuntime extends DttDEDataImportRuntime {

	@Value("${ibiz.filePath:/app/file/}")
	private String fileRoot;

	@Autowired
	BaseUserServiceImplEx baseUserService;

	@Autowired
	IBaseOrgService baseOrgService;

	@Autowired
	IBaseUserDeptOrgService baseUserDeptOrgService;

	@Autowired
	IRoleMemberService roleMemberService;

	@Autowired
	IUserRoleService userRoleService;

	@Autowired
	IBaseDeptService baseDeptService;

	@Autowired
	IBaseUserRoleOrgService baseUserRoleOrgService;

	protected ThreadLocal<Map<String, BaseUserDTO>> baseUserMap = new ThreadLocal<>();

	protected ThreadLocal<Map<String, String>> baseUserRoleEnableMap = new ThreadLocal<>();

	protected ThreadLocal<Map<String, BaseOrgDTO>> orghashMap = new ThreadLocal<>();

	protected ThreadLocal<Map<String, BaseOrgDTO>> orgCodehashMap = new ThreadLocal<>();

	protected ThreadLocal<Map<String, String>> baseDeptMap = new ThreadLocal<>();

	protected ThreadLocal<Map<String, String>> baseDeptIdMap = new ThreadLocal<>();

	protected ThreadLocal<Map<String, String>> baseRoleMap = new ThreadLocal<>();

	private ImportDataMap result = new ImportDataMap();

	@Autowired
	HttpServletResponse response;
	
	/*** 初始化相关资源
 */
	public void initMap() {
		try {
			List<BaseUserDTO> baseUsers = baseUserService.selectDefault(new SearchContextDTO());
			Map<String, BaseUserDTO> userMap = new HashMap<>();
			Map<String, String> userRoleEnableMap = new HashMap<>();
			baseUserMap.set(userMap);
			baseUserRoleEnableMap.set(userRoleEnableMap);

			for (BaseUserDTO baseUser : baseUsers) {
				userMap.put(baseUser.getBaseUserName(), baseUser);
				Integer uerOrgRoleIsolationField = BeanUtil.getIntPropertyField(baseUser,
						CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation());
				if (uerOrgRoleIsolationField != null && uerOrgRoleIsolationField == 1) {
					userRoleEnableMap.put(baseUser.getBaseUserName(), uerOrgRoleIsolationField.toString());
				}
			}
			List<BaseOrgDTO> baseOrgs = baseOrgService.selectDefault(new SearchContextDTO());
			Map<String, BaseOrgDTO> orgMap = new HashMap<>();
			Map<String, BaseOrgDTO> codehashMap = new HashMap<>();
			orghashMap.set(orgMap);
			orgCodehashMap.set(codehashMap);
			for (BaseOrgDTO baseOrg : baseOrgs) {
				orgMap.put(baseOrg.getBaseorgname(), baseOrg);
				codehashMap.put(baseOrg.getOrgCode(), baseOrg);
			}
			List<BaseDeptDTO> baseDepts = new ArrayList<>();
			int pageIndex = 1;
			long pageSize = CoreConfigHelper.getSqlMaxSelectLimit();
			while (true) {
				PageResult<BaseDeptDTO> baseDeptsPageResult = baseDeptService
						.executePageSelectSQL("SELECT t1.BASE_DEPTID,t1.DEPT_CODE,t1.BASE_DEPTNAME FROM T_BASE_DEPT t1 INNER JOIN T_BASEORG t11 ON t1.BASEORGID = t11.BASEORGID where t1.ENABLE = 1", null, pageIndex++, pageSize);
				if (CollectionUtil.isEmpty(baseDeptsPageResult.getList())) {
					break;
				}
				baseDepts.addAll(baseDeptsPageResult.getList());
			}
			Map<String, String> deptMap = new HashMap<>();
			Map<String, String> deptIdMap = new HashMap<>();
			baseDeptMap.set(deptMap);
			baseDeptIdMap.set(deptIdMap);
			for (BaseDeptDTO baseDept : baseDepts) {
				deptMap.put(baseDept.getBase_deptname(), baseDept.getBase_deptid());
				deptIdMap.put(baseDept.getBase_deptid(), baseDept.getDeptCode());
			}

			List<UserRoleDTO> userRoles = userRoleService.selectDefault(new SearchContextDTO());
			Map<String, String> roleMap = new HashMap<>();
			baseRoleMap.set(roleMap);
			for (UserRoleDTO userRole : userRoles) {
				roleMap.put(userRole.getUserRoleName(), userRole.getUserRoleId());
			}
		} catch (Throwable e) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "用户导入失败" + e.getMessage());
		}
	}

	/*** 执行importStream操作
 * @param baseEntity 实体对象
 * @param inputStream 流
 * @param bTestPriv 布尔值参数
 * @param parentDataEntityRuntime 数据内容
 * @param strParentKey 字符串参数
 * @return 返回Map<Integer,EntityError>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Map<Integer, EntityError> importStream(IEntity baseEntity, InputStream inputStream, boolean bTestPriv,
			IDataEntityRuntime parentDataEntityRuntime, String strParentKey) throws Throwable {
		// 初始化缓存
		initMap();
		ActionSessionManager.getTransactionalUtil().required_new(objects -> {
			resolveData(baseEntity, inputStream);
			return null;
		}, null);
		boolean bIgnoreError = this.isIgnoreError();
		Map<Integer, EntityError> errorMap = null;
		if (bIgnoreError) {
			errorMap = importData(baseEntity, new ArrayList<>(), bTestPriv, parentDataEntityRuntime, strParentKey);
		} else {
			// 开启事务
			PlatformTransactionManager txManager = SpringContextHolder.getBean(PlatformTransactionManager.class);
			DefaultTransactionDefinition def = new DefaultTransactionDefinition();
			def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
			TransactionStatus status = txManager.getTransaction(def);
			try {
				errorMap = importData(baseEntity, new ArrayList<>(), bTestPriv, parentDataEntityRuntime, strParentKey);
			} catch (Exception e) {
				txManager.rollback(status);
				return errorMap;
			}
			if (errorMap == null || errorMap.isEmpty())
				txManager.commit(status);
			else
				txManager.rollback(status);
		}
		return errorMap;
	}

	/*** 执行importData操作
 * @param baseEntity 实体对象
 * @param list 列表数据
 * @param bTestPriv 布尔值参数
 * @param parentDataEntityRuntime 数据内容
 * @param strParentKey 字符串参数
 * @return 返回Map<Integer,EntityError>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Map<Integer, EntityError> importData(IEntity baseEntity, List<Map<String, Object>> list, boolean bTestPriv,
			IDataEntityRuntime parentDataEntityRuntime, String strParentKey) throws Throwable {
		return result;
	}

	@Override
	protected List<Map<String, Object>> resolveData(IEntity baseEntity, InputStream inputStream) {
		// 开启事务
		// PlatformTransactionManager txManager =
		// SpringContextHolder.getBean(PlatformTransactionManager.class);
		// DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		// def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		// TransactionStatus status = txManager.getTransaction(def);
		result = new ImportDataMap();
		InputStream in = null;
		try {
			String strFileLocalPath = fileRoot;
			String strErrorFileFolder = "";
			strErrorFileFolder += "TEMP";
			strErrorFileFolder += File.separator;
			strErrorFileFolder += StringUtil.format("%1$tY-%1$tm-%1$td", new java.util.Date());
			strErrorFileFolder += File.separator;

			File dir = new File(strFileLocalPath + strErrorFileFolder);
			dir.mkdirs();

			// 判断当前用户对指定数据是否有建立能力

			DiskFileItemFactory factory = new DiskFileItemFactory();
			// 2、创建一个文件上传解析器
			ServletFileUpload upload = new ServletFileUpload(factory);
			// 解决上传文件名的中文乱码
			upload.setHeaderEncoding("UTF-8");

//            if (objBody instanceof MultipartFile) {
//                file = (MultipartFile) objBody;
//            }
			String strTempId = UuidGenerator.getUUID();

			String fileName = baseEntity.get("srfimportfilename").toString();

			fileName = fileName.substring(fileName.lastIndexOf('\\') + 1);

			String fileNameExt = fileName.substring(fileName.lastIndexOf('.') + 1);

			String strTempFilePath = StringUtil.format("%1$s%2$s.%3$s", strFileLocalPath + strErrorFileFolder,
					strTempId, fileNameExt) + File.separator;

			EntityUtils.saveUrlAs(strTempFilePath, fileName, inputStream);

			TreeMap<String, IPSDEField> deFieldImpMap = new TreeMap<>();

			List<IPSDEField> ipsdeFieldList = this.getDataEntityRuntime().getPSDataEntity().getAllPSDEFields();
			for (IPSDEField iDEField : ipsdeFieldList) {
				if (iDEField.getImportOrder() == -1)
					continue;

				if (ObjectUtils.isEmpty(iDEField.getImportTag())) {
					continue;
				}
				deFieldImpMap.put(iDEField.getImportTag().toUpperCase(), iDEField);
			}

			Workbook workbook = null;

			strTempFilePath += File.separator + fileName;

			File excleFile = new File(strTempFilePath);
			String strSuffix = EntityUtils.getFileSuffixName(excleFile.getName());
			in = new FileInputStream(strTempFilePath);
			FormulaEvaluator eva = null;
			// 加载Excel文件

			if (StringUtils.compare(strSuffix, "xls", true) == 0) {
				HSSFWorkbook hssfWorkbook = new HSSFWorkbook(in);
				eva = new HSSFFormulaEvaluator(hssfWorkbook);
				workbook = hssfWorkbook;
			} else if (StringUtils.compare(strSuffix, "xlsx", true) == 0) {
				XSSFWorkbook xssfWorkbook = new XSSFWorkbook(in);
				eva = new XSSFFormulaEvaluator(xssfWorkbook);
				workbook = xssfWorkbook;
			}

			int numberOfSheets = workbook.getNumberOfSheets();
			int current = 0;
			for (int i = 0; i < numberOfSheets; i++) {
				if (workbook.isSheetHidden(i)) {
					continue;
				}

				Sheet sheetAt = workbook.getSheetAt(i);
				String sheetName = workbook.getSheetName(i);

				ImportSheetData sheetDataMsg = new ImportSheetData();
				List<ImportMsg> importMsgList = new ArrayList<>();
				// if ("用户".equals(sheetName)) {
				if (current == 0) {
					List<String> error = new ArrayList<>();
					HashMap<String, String> baseUserMap = getBaseUserMap();
					List<IEntity> dataArrayList = getDataArrayList(sheetAt, baseUserMap, "BASEUSER", eva, error);
					if (!dataArrayList.isEmpty()) {
						doDataSave(dataArrayList, sheetName, importMsgList, sheetDataMsg, i, error, baseUserMap);
					}
				}
				if (current == 1) {
//				if ("角色成员".equals(sheetName)) {
					List<String> error = new ArrayList<>();
					HashMap<String, String> baseUserMap = getroleMemberMap();
					List<IEntity> dataArrayList = getDataArrayList(sheetAt, baseUserMap, "BASE_ROLE_MEMBER", eva,
							error);
					if (!dataArrayList.isEmpty()) {
						doDataSave(dataArrayList, sheetName, importMsgList, sheetDataMsg, i, error, baseUserMap);
					}
				}
				if (current == 2) {
//				if ("组织配置".equals(sheetName)) {
					List<String> error = new ArrayList<>();
					HashMap<String, String> baseUserMap = getUserOrgDeptMap();
					List<IEntity> dataArrayList = getDataArrayList(sheetAt, baseUserMap, "BASE_USER_DEPT_ORG", eva,
							error);
					if (!dataArrayList.isEmpty()) {
						doDataSave(dataArrayList, sheetName, importMsgList, sheetDataMsg, i, error, baseUserMap);
					}
				}
				if (current == 3) {
//				if ("角色组织".equals(sheetName)) {
					List<String> error = new ArrayList<>();
					HashMap<String, String> baseUserMap = getUserRoleOrgMap();
					List<IEntity> dataArrayList = getDataArrayList(sheetAt, baseUserMap, "BASE_USER_ROLE_ORG", eva,
							error);
					if (!dataArrayList.isEmpty()) {
						doDataSave(dataArrayList, sheetName, importMsgList, sheetDataMsg, i, error, baseUserMap);
					}
				}
				current++;
			}
			// if (!result.isError()) {
			// txManager.commit(status);
			// } else {
			// txManager.rollback(status);
			// }
		} catch (Throwable ex) {
			log.error(ExceptionHandleHelper.stackTrace(ex));
			throw new BusinessException(ex.getMessage());
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException e) {
					this.log.error(e.getMessage());
				}
			}
		}
		return new ArrayList<>();
	}

	HashMap<String, String> getBaseUserMap() {
		HashMap<String, String> hashMap = new HashMap<>();
		hashMap.put("*用户名", "BASEUSERNAME");
		hashMap.put("员工编号", "USER_CODE");
		hashMap.put("邮件地址", "EMAIL");
		hashMap.put("*中文姓名", "CNAME");
		hashMap.put("英文姓名", "ENAME");
		hashMap.put("移动电话", "MOBILE");
		hashMap.put("用户说明", "REMARK");
		hashMap.put("*所属顶级组织名称", "BASE_COMPANY_ID_DATA");
		hashMap.put("默认所属组织名称", "ORG_NAME");
		hashMap.put("*默认所属组织编码", "ORG_CODE_DATA");
		hashMap.put("是否接收邮件", "RESERVER");
		hashMap.put("默认所属部门", "DEPT_NAME");
		hashMap.put("是否启用角色组织隔离", CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation().toUpperCase());
		hashMap.put("密码", "MIMA");
		hashMap.put("默认语言", "LANGUAGE");
//		hashMap.put("*是否有效", "ENABLED_FLAG");
		return hashMap;
	}

	HashMap<String, String> getroleMemberMap() {
		HashMap<String, String> hashMap = new HashMap<>();
		hashMap.put("*用户名", "USER_NAME");
		hashMap.put("*角色名称", "ROLE_NAME");
		return hashMap;
	}

	HashMap<String, String> getUserOrgDeptMap() {
		HashMap<String, String> hashMap = new HashMap<>();
		hashMap.put("*用户名", "USER_NAME");
		hashMap.put("*组织编码", "ORG_CODE");
		hashMap.put("组织名称", "ORG_NAME");
		hashMap.put("部门名称", "DEPT_NAME");
		return hashMap;
	}

	HashMap<String, String> getUserRoleOrgMap() {
		HashMap<String, String> hashMap = new HashMap<>();
		hashMap.put("*用户名", "USER_NAME");
		hashMap.put("*角色名称", "ROLE_NAME");
		hashMap.put("*组织编码", "ORG_CODE");
		hashMap.put("组织名称", "BASEORGNAME");
		return hashMap;
	}

	/*** 执行doDataSave操作
 * @param dataArrayList 数据内容
 * @param sheetName 名称
 * @param importMsgList 列表数据
 * @param sheetDataMsg 数据内容
 * @param i 整数参数
 * @param errorList 列表数据
 * @param fieldMap 映射数据
 */
	public void doDataSave(List<IEntity> dataArrayList, String sheetName, List<ImportMsg> importMsgList,
			ImportSheetData sheetDataMsg, int i, List<String> errorList, HashMap<String, String> fieldMap) {
		try {
			List<BaseUserDTO> select = baseUserService.selectDefault(new SearchContextDTO());
			HashMap<String, String> hashMap = new HashMap<>();
			for (BaseUserDTO baseUser : select) {
				hashMap.put(baseUser.getBaseUserName(), baseUser.getBaseuserid());

			}
			boolean flag = false;
			boolean errerFlag = false;
			int count = 0;
			for (IEntity ie : dataArrayList) {
				ImportMsg importMsg = new ImportMsg(count, ie, sheetName);
				String error = errorList.get(count);

				count++;
				if (error.length() > 0) {
					errerFlag = true;
					importMsg.appendErrorMsg(error.substring(0, error.length() - 1));
				}

				if (ie instanceof BaseUserDTO) {
					BaseUserDTO baseUser = (BaseUserDTO) ie;
					Map<String, Object> dirtyParamMap = baseUser.getDirtyParamMap();
					if (dirtyParamMap.size()==0){
						continue;
					}
					baseUser.setBaseUserName(baseUser.getBaseUserName().toLowerCase());
					String baseUserName = baseUser.getBaseUserName();
					String orgName = baseUser.getOrgName();
					String orgCode = baseUser.getOrgCode4Data();
					String baseCompanyId4Data2 = baseUser.getBaseCompanyId4Data();
					baseUser.setBaseCompanyCode4Data(baseCompanyId4Data2);
					if (this.baseUserMap.get().containsKey(baseUserName)) {
						BaseUserDTO tmp = (BaseUserDTO) baseUserService.getDataEntityRuntime().createEntity();
						this.baseUserMap.get().get(baseUserName).copyTo(tmp);
						for (String field : fieldMap.values()) {
							// 不允许修改密码
							if (IBaseUserService.FIELD_MIMA.equals(field) && StringUtil.isEmpty(baseUser.get(field))) {
								continue;
							} else {
								tmp.set(field, baseUser.get(field));
							}
						}
						baseUser = tmp;

						// 30692 【主干R8】用户导入，支持更新用户基本信息
//						errerFlag = true;
//						importMsg.appendErrorMsg("用户名不能重复");
					}
					if (StringUtils.isBlank(baseUserName)) {
						errerFlag = true;
						importMsg.appendErrorMsg("用户名不能为空");
					}
					if (StringUtils.isBlank(baseUser.getCname())) {
						errerFlag = true;
						importMsg.appendErrorMsg("中文姓名不能为空");
					}
					if (StringUtils.isBlank(orgCode)) {
						errerFlag = true;
						importMsg.appendErrorMsg("默认所属组织不能为空");
					}

					// 记录用户是否启用组织角色隔离供角色组织标签校验是否导入
//				baseUserRoleEnableMap = new HashMap<>();
					Integer uerOrgRoleIsolationField = BeanUtil.getIntPropertyField(baseUser,
							CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation());
					if (uerOrgRoleIsolationField != null && uerOrgRoleIsolationField == 1) {
						baseUserRoleEnableMap.get().put(baseUserName, uerOrgRoleIsolationField.toString());
					} else if (baseUserRoleEnableMap.get().containsKey(baseUserName)) {
						baseUserRoleEnableMap.get().remove(baseUserName);
					}

					BaseOrgDTO topOrg = orghashMap.get().get(baseUser.getBaseCompanyId4Data());
					if (topOrg != null) {
						if (!"10".equals(topOrg.getOrgType())) {
							errerFlag = true;
							importMsg.appendErrorMsg("所属顶级组织类型不正确");
						}

						baseUser.setBaseCompanyId4Data(topOrg.getBaseorgid());
						baseUser.setBaseCompanyCode4Data(baseCompanyId4Data2);

						if (StringUtil.isNotEmpty(topOrg.getSso()) && (StringUtil.isEmpty(baseUser.getBaseUserName())
								|| !RegexUtil.checkEmailAddress(baseUser.getBaseUserName()))) {
							errerFlag = true;
							importMsg.appendErrorMsg("用户名必须是邮箱地址");
						}
					} else {
						errerFlag = true;
						importMsg.appendErrorMsg("所属顶级组织名称不存在");
					}

					// 先判断是否填写
					if (StringUtils.isNotBlank(orgCode)) {
						BaseOrgDTO baseOrg = orgCodehashMap.get().get(orgCode);
						if (baseOrg != null) {
							if (topOrg != null) {
								if (!topOrg.getBaseorgid().equals(baseOrg.getBaseCompanyId4Data())
										&& !topOrg.getBaseorgid().equals(baseOrg.getBaseorgid())) {
									errerFlag = true;
									importMsg.appendErrorMsg(
											"所属组织 " + orgName + " 不在所属顶级组织 " + baseCompanyId4Data2 + " 下存在");
								}
							}

							if (!"20".equals(baseOrg.getOrgType())) {
								errerFlag = true;
								importMsg.appendErrorMsg("默认所属组织类型不正确");
							}

							baseUser.setOrg_id(baseOrg.getBaseorgid());
							baseUser.setOrgName(orgName);
						} else {
							errerFlag = true;
							importMsg.appendErrorMsg("默认所属组织编码不存在");
						}
					}

					if (StringUtils.isNotBlank(baseUser.getDeptName())) {
						if (StringUtils.isBlank(baseDeptMap.get().get(baseUser.getDeptName()))) {
							errerFlag = true;
							importMsg.appendErrorMsg("默认所属部门不存在");
						} else {
							baseUser.setDept_id(baseDeptMap.get().get(baseUser.getDeptName()));
						}
					}

					if (StringUtils.isBlank(importMsg.getErrorInfo())) {
						baseUserService.save(baseUser);
						// 不报错才记录
						this.baseUserMap.get().put(baseUserName, baseUser);
					}
				}
				if (ie instanceof RoleMemberDTO) {
					RoleMemberDTO roleMember = (RoleMemberDTO) ie;
					roleMember.setUserName(roleMember.getUserName().toLowerCase());
					String userName = roleMember.getUserName();
					String roleName = roleMember.getRoleName();

					if (StringUtils.isBlank(roleName)) {
						errerFlag = true;
						importMsg.appendErrorMsg("角色名称未输入");
					} else {
						if (StringUtils.isBlank(baseRoleMap.get().get(roleName))) {
							errerFlag = true;
							importMsg.appendErrorMsg("角色名称 " + roleName + " 不存在");
						} else {
							roleMember.setRole_id(baseRoleMap.get().get(roleName));
						}
					}

					if (StringUtils.isBlank(userName)) {
						errerFlag = true;
						importMsg.appendErrorMsg("用户名未输入");
					} else {
						if (!this.baseUserMap.get().containsKey(userName)) {
							errerFlag = true;
							importMsg.appendErrorMsg("用户名 " + userName + " 不存在");
						} else {
							roleMember.setUser_id(this.baseUserMap.get().get(userName).getBaseuserid());
						}
					}

					if (StringUtils.isBlank(importMsg.getErrorInfo())
							&& StringUtils.isNotBlank(roleMember.getUser_id())) {
						doSaveRoleMemeber(roleMember);
						baseRoleMap.get().put(roleMember.getRoleName(), roleMember.getBase_role_memberid());
					}
				}
				if (ie instanceof BaseUserDeptOrgDTO) {
					BaseUserDeptOrgDTO baseUserDeptOrg = (BaseUserDeptOrgDTO) ie;
					baseUserDeptOrg.setUserName(baseUserDeptOrg.getUserName().toLowerCase());
					String orgCode = baseUserDeptOrg.getOrgCode();
					String deptName = baseUserDeptOrg.getDeptName();
					String userName = baseUserDeptOrg.getUserName();

					if (StringUtils.isBlank(userName)) {
						errerFlag = true;
						importMsg.appendErrorMsg("用户名未输入");
					} else {
						if (!this.baseUserMap.get().containsKey(userName)) {
							errerFlag = true;
							importMsg.appendErrorMsg("用户名 " + userName + " 不存在");
						} else {
							baseUserDeptOrg.setUser_id(this.baseUserMap.get().get(userName).getBaseuserid());
						}
					}

					BaseUserDTO user = this.baseUserMap.get().get(userName);

					if (StringUtils.isBlank(orgCode)) {
						errerFlag = true;
						importMsg.appendErrorMsg("组织编码未输入");
					} else {
						BaseOrgDTO baseOrg = orgCodehashMap.get().get(orgCode);
						if (baseOrg != null) {
							if (user != null) {
								if (!user.getBaseCompanyId4Data().equals(baseOrg.getBaseCompanyId4Data())
										&& !baseOrg.getBaseorgid().equals(user.getBaseCompanyId4Data())) {
									errerFlag = true;
									importMsg.appendErrorMsg("组织编码 " + orgCode + " 不在用户 " + userName + " 所属顶级组织 "
											+ user.getBaseCompanyCode4Data() + " 下存在");
								}

								if (baseOrg.getBaseorgid().equals(user.getOrg_id())) {
									errerFlag = true;
									importMsg.appendErrorMsg("用户已分配该组织");
								}
							}
							baseUserDeptOrg.setBaseorgid(baseOrg.getBaseorgid());
							baseUserDeptOrg.setOrgName(baseOrg.getBaseorgname());
						} else {
							errerFlag = true;
							importMsg.appendErrorMsg("组织编码 " + orgCode + " 在系统不存在");
						}
					}

					if (StringUtils.isNotBlank(deptName)) {
						if (StringUtils.isBlank(baseDeptMap.get().get(deptName))) {
							errerFlag = true;
							importMsg.appendErrorMsg("织配置里的" + deptName + " 部门不存在");
						} else {
							baseUserDeptOrg.setDept_id(baseDeptMap.get().get(deptName));
						}
					}

					if (StringUtils.isBlank(importMsg.getErrorInfo())
							&& StringUtils.isNotBlank(baseUserDeptOrg.getUser_id())) {
						doSaveBaseUserDeptOrg(baseUserDeptOrg);
					}
				}
				if (ie instanceof BaseUserRoleOrgDTO) {
					BaseUserRoleOrgDTO baseUserRoleOrg = (BaseUserRoleOrgDTO) ie;
					baseUserRoleOrg.setUserName(baseUserRoleOrg.getUserName().toLowerCase());
					String userName = baseUserRoleOrg.getUserName();
					String roleName = baseUserRoleOrg.getRoleName();
					String orgCode = baseUserRoleOrg.getOrgCode();
					if (StringUtils.isBlank(userName)) {
						errerFlag = true;
						importMsg.appendErrorMsg("用户名未输入");
					} else {
						if (!this.baseUserMap.get().containsKey(userName)) {
							errerFlag = true;
							importMsg.appendErrorMsg("用户名 " + userName + " 不存在");
						} else {
							baseUserRoleOrg.setUserId(this.baseUserMap.get().get(userName).getBaseuserid());
						}
					}
					if (StringUtils.isBlank(roleName)) {
						errerFlag = true;
						importMsg.appendErrorMsg("角色名称未输入");
					} else {
						if (StringUtils.isBlank(baseRoleMap.get().get(roleName))) {
							errerFlag = true;
							importMsg.appendErrorMsg("角色名称 " + roleName + " 不存在");
						} else {
							String roleId = getRoleMemberId(userName, roleName);
							if (StringUtils.isEmpty(roleId)) {
								errerFlag = true;
								importMsg.appendErrorMsg("用户" + userName + "未分配角色 " + roleName);
							} else {
								baseUserRoleOrg.setRoleId(roleId);
							}
						}
					}
					if (StringUtils.isBlank(orgCode)) {
						errerFlag = true;
						importMsg.appendErrorMsg("组织编码未输入");
					} else {
						BaseUserDeptOrgDTO deptOrg = getBaseUserDeptOrgId(userName, orgCode);
						if (deptOrg == null) {
							errerFlag = true;
							importMsg.appendErrorMsg("组织编码 " + orgCode + "不存在");
						} else {
							baseUserRoleOrg.setDeptOrgId(deptOrg.getBase_user_dept_orgid());
							baseUserRoleOrg.setBaseorgname(deptOrg.getOrgName());
						}
					}

					if (!"1".equals(baseUserRoleEnableMap.get().get(userName))) {
						log.warn("用户 " + userName + " 是否启用角色组织隔离未启用，不导入角色组织数据");
						flag = true;
						importMsg.appendWarningMsg("是否启用角色组织隔离未启用，不导入角色组织数据");
					} else if (StringUtils.isBlank(importMsg.getErrorInfo())
							&& StringUtils.isNotBlank(baseUserRoleOrg.getUserId())) {
						doSaveBaseUserRoleOrg(baseUserRoleOrg);
					}
				}
				importMsgList.add(importMsg);
				sheetDataMsg.setSheetName(sheetName);
				sheetDataMsg.setImportMsgList(importMsgList);
			}
			if (!org.springframework.util.ObjectUtils.isEmpty(sheetDataMsg)
					&& !org.springframework.util.CollectionUtils.isEmpty(sheetDataMsg.getImportMsgList())) {
				if (!result.isError()) {
					result.setError(errerFlag);
				}
				result.setWarn(flag);
				result.put(i, sheetDataMsg);
			}
		} catch (Throwable e) {
			log.error("导入失败：" + e.getMessage());
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
		}
	}

	List<IEntity> getDataArrayList(Sheet sheetAt, HashMap<String, String> hashMap, String entityName,
			FormulaEvaluator eva, List<String> errorList) throws Exception {
		StringBuilder error = new StringBuilder();
		this.setDataEntityRuntimeBase(getSystemRuntime().getDataEntityRuntime(entityName));
		ArrayList<IEntity> arrayList = new ArrayList<>();
		int firstRowNum = sheetAt.getFirstRowNum();
		int lastRowNum = sheetAt.getLastRowNum();
		Row row = sheetAt.getRow(0);
		List<IPSDEField> deFields = this.getDataEntityRuntime().getPSDataEntity().getAllPSDEFields();
		Map<String, ICodeListRuntime> codeItemMap = new HashMap<>(16);
		for (IPSDEField ideField : deFields) {

			String name = ideField.getName();
			String id = ideField.getId();
			/*
			 * String importTag = next.getImportTag(); int importOrder =
			 * next.getImportOrder();
			 */

			if (ObjectUtils.isNotEmpty(ideField.getPSCodeList())) {
				String codeListName = ideField.getPSCodeList().getId();
				if (!StringUtil.isEmpty(codeListName)) {
					ICodeListRuntime codelist = this.getSystemRuntime().getCodeListRuntime(codeListName);
					codeItemMap.put(name, codelist);
				}
			}
		}
		// codeListConfig.get
		short firstCellNum = row.getFirstCellNum();
		short lastCellNum = row.getLastCellNum();

		// 校验字段名
		for (int cellIndex = firstCellNum; cellIndex < lastCellNum; cellIndex++) {
			String columnName = EntityUtils.getCellValue(row.getCell(cellIndex), eva);
			if (!hashMap.containsKey(columnName)) {
				// 报错
				error.append("无法获取指定标记[" + columnName + "]对应的导入项;");
			}
		}

		for (int rowAt = firstRowNum + 1; rowAt <= lastRowNum; rowAt++) {
			Row row2 = sheetAt.getRow(rowAt);
			if (row2 == null) {
				continue;
			}
			IEntity dataEntity = this.getDataEntityRuntime().createEntity();
			String rowErr = error.toString();
			for (int cellIndex = firstCellNum; cellIndex < lastCellNum; cellIndex++) {
				Cell cell = row2.getCell(cellIndex);
				String cellValue = EntityUtils.getCellValue(cell, eva);
				String columnName = EntityUtils.getCellValue(row.getCell(cellIndex), eva);
				String fideName = hashMap.get(columnName);

				if (!hashMap.containsKey(columnName)) {
					continue;
				}

				if (StringUtil.isEmpty(cellValue)) {
					continue;
				}

				// 代码表字段处理
				if (codeItemMap.containsKey(fideName)) {
					ICodeListRuntime iCodeListModel = codeItemMap.get(fideName);
					IPSCodeItem codeItemByText = iCodeListModel.getPSCodeItemByText(cellValue, true);
					if (codeItemByText != null) {
						cellValue = codeItemByText.getValue();
					} else {
						rowErr += String.format("[%s][%s]无法被代码表[%s]识别;",
								EntityUtils.getCellValue(row.getCell(cellIndex), eva), cellValue,
								iCodeListModel.getName());
						continue;
					}
				} else {
					// 有的子段没挂代码表也是是否逻辑，处理一下
					if ("是".equals(cellValue)) {
						cellValue = "1";
					} else if ("否".equals(cellValue)) {
						cellValue = "0";
					}
				}

				dataEntity.set(fideName, cellValue);
			}
			errorList.add(rowErr);
			arrayList.add(dataEntity);
		}
		return arrayList;
	}

	/*** 执行doSaveRoleMemeber操作
 * @param roleMember 角色
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public void doSaveRoleMemeber(RoleMemberDTO roleMember) throws Throwable {
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(roleMemberService.FIELD_USER_NAME, roleMember.getUserName());
		sc.eq(roleMemberService.FIELD_ROLE_NAME, roleMember.getRoleName());
		List<RoleMemberDTO> roleMembers = roleMemberService.selectDefault(sc);
		if (!roleMembers.isEmpty()) {
			String base_role_memberid = roleMembers.get(0).getBase_role_memberid();
			roleMember.setBase_role_memberid(base_role_memberid);
		}
		SearchContextDTO sc2 = new SearchContextDTO();
		sc2.eq(baseUserService.FIELD_BASEUSERNAME, roleMember.getUserName());

		List<BaseUserDTO> baseUsers = baseUserService.selectDefault(sc2);
		if (!baseUsers.isEmpty()) {
			String baseuserid = baseUsers.get(0).getBaseuserid();
			roleMember.setUser_id(baseuserid);
		}
		sc2 = new SearchContextDTO();
		sc2.eq(userRoleService.FIELD_USERROLENAME, roleMember.getRoleName());
		List<UserRoleDTO> userRoles = userRoleService.selectDefault(sc2);
		if (!userRoles.isEmpty()) {
			roleMember.setRole_id(userRoles.get(0).getUserRoleId());

		}
		String base_role_memberid = roleMember.getBase_role_memberid();
		if (base_role_memberid != null) {
			roleMemberService.update(roleMember);
		} else {
			roleMemberService.create(roleMember);
		}
	}

	/*** 执行doSaveBaseUserDeptOrg操作
 * @param baseUserDeptOrg 用户对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public void doSaveBaseUserDeptOrg(BaseUserDeptOrgDTO baseUserDeptOrg) throws Throwable {
		SearchContextDTO sc2 = new SearchContextDTO();
		sc2.eq(baseUserDeptOrgService.FIELD_USER_NAME, baseUserDeptOrg.getUserName());
		sc2.eq(baseUserDeptOrgService.FIELD_ORG_CODE, baseUserDeptOrg.getOrgCode());
		if (StringUtil.isNotEmpty(baseUserDeptOrg.getDeptName())) {
			sc2.eq(baseUserDeptOrgService.FIELD_DEPT_NAME, baseUserDeptOrg.getDeptName());
		}
		List<BaseUserDeptOrgDTO> baseOrgDepts = baseUserDeptOrgService.selectDefault(sc2);
		if (!baseOrgDepts.isEmpty()) {
			baseUserDeptOrg.setBase_user_dept_orgid(baseOrgDepts.get(0).getBase_user_dept_orgid());
		}
		List<BaseUserDeptOrgDTO> baseUserDeptOrgList = new ArrayList<>();
		baseUserDeptOrgList.add(baseUserDeptOrg);
		baseUserDeptOrgService.rawSave(baseUserDeptOrgList);
	}

	private String getRoleMemberId(String userName, String roleName) throws Throwable {
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(roleMemberService.FIELD_USER_NAME, userName);
		searchContextDTO.eq(roleMemberService.FIELD_ROLE_NAME, roleName);
		RoleMemberDTO roleMember = roleMemberService.selectOne(searchContextDTO, true);
		return ObjectUtils.isNotEmpty(roleMember) ? roleMember.getBase_role_memberid() : "";
	}

	private BaseUserDeptOrgDTO getBaseUserDeptOrgId(String userName, String orgCode) throws Throwable {
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(baseUserDeptOrgService.FIELD_USER_NAME, userName);
		searchContextDTO.eq(baseUserDeptOrgService.FIELD_ORG_CODE, orgCode);
		BaseUserDeptOrgDTO baseUserDeptOrg = baseUserDeptOrgService.selectOne(searchContextDTO, true);
		if (ObjectUtils.isNotEmpty(baseUserDeptOrg)) {
			return baseUserDeptOrg;
		}
		return null;
	}

	/*** 执行doSaveBaseUserRoleOrg操作
 * @param baseUserRoleOrg 用户对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public void doSaveBaseUserRoleOrg(BaseUserRoleOrgDTO baseUserRoleOrg) throws Throwable {
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(baseUserRoleOrgService.FIELD_USER_NAME, baseUserRoleOrg.getUserName());
		sc.eq(baseUserRoleOrgService.FIELD_ORG_CODE, baseUserRoleOrg.getOrgCode());
		sc.eq(baseUserRoleOrgService.FIELD_ROLE_NAME, baseUserRoleOrg.getRoleName());
		List<BaseUserRoleOrgDTO> baseUserRoleOrgs = baseUserRoleOrgService.selectDefault(sc);
		if (!baseUserRoleOrgs.isEmpty()) {
			baseUserRoleOrg.setBaseUserRoleOrgId(baseUserRoleOrgs.get(0).getBaseUserRoleOrgId());
		}
		baseUserRoleOrgService.save(baseUserRoleOrg);
	}

	/*** 执行getImportTemplate操作
 * @param baseEntity 实体对象
 * @param strImportTag 标签
 * @param bTestPriv 布尔值参数
 * @return 返回Object类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Object getImportTemplate(IEntity baseEntity, String strImportTag, boolean bTestPriv) throws Throwable {
		try {
			try (InputStream fileInputStream = this.getClass().getResourceAsStream("/template/user.xlsx");
					BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream)) {

				byte[] bytes = new byte[fileInputStream.available()];
				String strTemplateName = "用户导入数据模板.xlsx";
				response.setContentType(MediaType.APPLICATION_OCTET_STREAM);
				String strFileName = new String(URLEncoder.encode(strTemplateName, "utf-8").getBytes("utf-8"),
						"iso8859-1");
				response.setHeader("Content-Disposition", String.format("attachment;filename=%s;filename*=utf-8''%s",
						strFileName, URLEncoder.encode(strTemplateName, "utf-8")));
				response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
				try (OutputStream outputStream = response.getOutputStream()) {
					int length;
					while ((length = bufferedInputStream.read(bytes)) != -1) {
						outputStream.write(bytes, 0, length);
					}
					outputStream.flush();
				}
			} catch (Exception e) {
				log.error("文件下载失败", e);
			}
			return "success";

		} catch (Exception var11) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
					String.format("生成导入模板发生异常：%s", var11.getMessage()));
		}
	}

	/**
	 * 实体对象转成Map
	 *
	 * @param obj 实体对象
	 * @return
	 */
	public static Map<String, Object> object2Map(Object obj) {
		Map<String, Object> map = new HashMap<String, Object>();
		if (obj == null) {
			return map;
		}
		Class clazz = obj.getClass();
		Field[] fields = clazz.getDeclaredFields();
		for (Field field : fields) {
			// field.setAccessible(true);
			ReflectionUtils.makeAccessible(field);
			try {
				map.put(field.getName(), field.get(obj));
			} catch (IllegalAccessException e) {
				throw new RuntimeException(e);
			}
		}
		return map;
	}
}
