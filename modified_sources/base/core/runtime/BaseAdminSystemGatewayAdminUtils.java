package com.deloitte.tms.base.core.runtime;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.annotation.Priority;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.deloitte.tms.base.core.base.dto.BaseMenuDTO;
import com.deloitte.tms.base.core.base.dto.BaseMenuItemDTO;
import com.deloitte.tms.base.core.base.service.IBaseMenuItemService;
import com.deloitte.tms.base.core.base.service.IBaseMenuService;
import com.deloitte.tms.base.core.common.dto.CodeListDTO;
import com.deloitte.tms.base.core.common.dto.MsgTemplateDTO;
import com.deloitte.tms.base.core.common.dto.SystemDTO;
import com.deloitte.tms.base.core.common.dto.UniResDTO;
import com.deloitte.tms.base.core.common.service.ICodeListService;
import com.deloitte.tms.base.core.common.service.IMsgTemplateService;
import com.deloitte.tms.base.core.common.service.ISystemService;
import com.deloitte.tms.base.core.common.service.IUniResService;
import com.deloitte.tms.base.core.demodel.dto.DataEntityDTO;
import com.deloitte.tms.base.core.demodel.dto.QueryModelDTO;
import com.deloitte.tms.base.core.demodel.service.IDataEntityService;
import com.deloitte.tms.base.core.demodel.service.IQueryModelService;
import com.deloitte.tms.base.core.dev.dto.FrmTableExtDefDTO;
import com.deloitte.tms.base.core.dev.service.IFrmTableExtDefService;
import com.deloitte.tms.base.core.jobs.dto.JobsInfoDTO;
import com.deloitte.tms.base.core.jobs.dto.JobsRegistryDTO;
import com.deloitte.tms.base.core.jobs.service.IJobsInfoService;
import com.deloitte.tms.base.core.jobs.service.IJobsRegistryService;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.enums.SubSystemEnums;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.repository.mybatis.IFetchHandler;
import com.deloitte.tms.core.repository.mybatis.util.DualDao;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.service.base.ITenantService;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.bean.BeanUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tsuite.core.admin.FrmTableExtDef;
import com.deloitte.tsuite.core.admin.IDttAdminSystemGatewayAdminUtils;
import com.deloitte.tsuite.core.security.domain.Codelist;
import com.deloitte.tsuite.core.security.domain.Entity;
import com.deloitte.tsuite.core.security.domain.InstallBaseDatas;
import com.deloitte.tsuite.core.security.domain.JobsInfo;
import com.deloitte.tsuite.core.security.domain.Menu;
import com.deloitte.tsuite.core.security.domain.MenuItem;
import com.deloitte.tsuite.core.security.domain.MsgTemplate;
import com.deloitte.tsuite.core.security.domain.QueryModel;
import com.deloitte.tsuite.core.security.domain.UniRes;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGatewayWFUtils;
import net.ibizsys.central.r8.install.util.domain.System;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.util.ActionSessionManager;
import net.ibizsys.runtime.util.DBTypes;
import net.ibizsys.runtime.util.KeyValueUtils;

@Component
@Priority(50)
@Slf4j
public class BaseAdminSystemGatewayAdminUtils implements IDttAdminSystemGatewayAdminUtils {

	private final static ILogger logger = LoggerFactory.getLogger(BaseAdminSystemGatewayAdminUtils.class);

	@Autowired
	ISystemService systemService;

	@Autowired
	IDataEntityService dataEntityService;

	@Autowired
	IQueryModelService queryModelService;

	@Autowired
	IUniResService uniResService;

	@Autowired
	ICodeListService codeListService;

	@Autowired
	IMsgTemplateService msgTemplateService;

	@Autowired
	IBaseMenuService baseMenuService;

	@Autowired
	IBaseMenuItemService baseMenuItemService;

	@Autowired
	IJobsRegistryService jobsRegistryService;

	@Autowired
	IJobsInfoService jobsInfoService;

	@Autowired
	IR8SystemGatewayWFUtils ir8SystemGatewayWFUtils;

	@Autowired
	IDataEntityService dataEntityServiceImplEx;

	/*** 执行installBaseDatas操作
 * @param installBaseDatas 数据内容
 */
	@Override
	public void installBaseDatas(InstallBaseDatas installBaseDatas) {
		log.info("installBaseDatas系统安装开始");
		try {
			// 关闭乐观锁检查
			ServiceContext.setEntityOptimisticLockEnabled(false);
			// 安装系统
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installSystem(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installSystem", throwable);
				}
				return null;
			}, null);

			// 安装实体
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installEntity(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installEntity", throwable);
				}
				return null;
			}, null);

			// 安装统一资源
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installUniRes(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installUniRes", throwable);
				}
				return null;
			}, null);

			// 安装运行时代码表
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installCodelist(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installCodelist", throwable);
				}
				return null;
			}, null);

			// 安装消息模板
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installMsgTemplate(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installMsgTemplate", throwable);
				}
				return null;
			}, null);

			// 安装流程
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installWorkflows(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installWorkflows", throwable);
				}
				return null;
			}, null);

			// 安装菜单
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installMenus(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installMenus", throwable);
				}
				return null;
			}, null);

			// 安装系统任务
			ActionSessionManager.getTransactionalUtil().required_new(objects -> {
				try {
					installJobInfos(installBaseDatas);
				} catch (Throwable throwable) {
					log.error("installJobInfos", throwable);
				}
				return null;
			}, null);
		} catch (Throwable throwable) {
			log.error("installBaseDatas", throwable);
		}
		log.info("installBaseDatas系统安装结束");
	}

	/**
	 * 安装系统
	 *
	 * @param installBaseDatas
	 */
	private void installSystem(InstallBaseDatas installBaseDatas) {
		SystemDTO systemDTO = new SystemDTO();
		systemDTO.setSystemId(installBaseDatas.getSystemTag());
		systemDTO.setSystemName(installBaseDatas.getSystemName());
		systemDTO.setService(installBaseDatas.getService());
		systemDTO.setSystemParam(installBaseDatas.getSystemParam());
		try {
			systemService.save(systemDTO);
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null,
					String.format("安装系统%s失败：%s", installBaseDatas.getSystemTag(), throwable.getMessage()));
		}
	}

	/**
	 * 安装系统
	 *
	 * @param installBaseDatas
	 */
	private void installEntity(InstallBaseDatas installBaseDatas) {
		try {
			if (CollectionUtils.isNotEmpty(installBaseDatas.getEntities())) {
				List<DataEntityDTO> updateEntities = new ArrayList<>();
				List<DataEntityDTO> createEntities = new ArrayList<>();
				// 实体
				List<DataEntityDTO> existsDataEntities = dataEntityService
						.executeSelectSQL("SELECT DEID,DENAME FROM T_SRFDATAENTITY", null);
				// 查询模型
				List<QueryModelDTO> createQueryModels = new ArrayList<>();
				List<QueryModelDTO> existsQueryModels = queryModelService
						.executeSelectSQL("SELECT T2.DENAME,T.QUERYMODELNAME " + "FROM T_SRFQUERYMODEL T "
								+ "LEFT JOIN T_SRFDATAENTITY T2 ON T.DEID = T2.DEID", null);
				for (Entity entity : installBaseDatas.getEntities()) {
					boolean bCreate = true;
					Optional<DataEntityDTO> op = existsDataEntities.stream()
							.filter(ex -> ex.getDEName().equals(entity.getName())).findAny();
					if (op.isPresent()) {
						bCreate = false;
					}
					if (bCreate) {
						DataEntityDTO dataEntityDTO = new DataEntityDTO();
						dataEntityDTO.setDEId(KeyValueUtils.genUniqueId(entity.getName(), entity.getLogicName()));
						dataEntityDTO.setDEName(entity.getName());
						dataEntityDTO.setDELogicName(entity.getLogicName());
						dataEntityDTO.setDEType(entity.getType());
						dataEntityDTO.setIsLogicValid(entity.getIsLogicValid());
						dataEntityDTO.setIsSystem(0);
						dataEntityDTO.setCreateDate(new Timestamp(new Date().getTime()));
						dataEntityDTO.setUpdateDate(new Timestamp(new Date().getTime()));
						dataEntityDTO.setValidFlag(1);
						createEntities.add(dataEntityDTO);
					}
					// 查询模型
					if (CollectionUtils.isNotEmpty(entity.getQueryModels())) {
						for (QueryModel queryModel : entity.getQueryModels()) {
							Optional<QueryModelDTO> qmop = existsQueryModels.stream()
									.filter(ex -> ex.getQueryModelName().equals(queryModel.getName())
											&& ex.getDEName().equals(entity.getName()))
									.findAny();
							if (qmop.isPresent()) {
								continue;
							}
							QueryModelDTO queryModelDTO = new QueryModelDTO();
							queryModelDTO.setQueryModelName(queryModel.getName());
							queryModelDTO.setQMVersion(1);
							queryModelDTO.setCreateDate(new Timestamp(new Date().getTime()));
							queryModelDTO.setUpdateDate(new Timestamp(new Date().getTime()));
							if (bCreate) {
								queryModelDTO
										.setDEId(KeyValueUtils.genUniqueId(entity.getName(), entity.getLogicName()));
							} else {
								queryModelDTO.setDEId(op.get().getDEId());
							}
							queryModelDTO.setQueryModelId(KeyValueUtils.genUniqueId(queryModelDTO.getDEId(),
									queryModelDTO.getQueryModelName()));
							createQueryModels.add(queryModelDTO);
						}
					}
				}
				if (CollectionUtils.isNotEmpty(createEntities)) {
					dataEntityService.rawCreate(createEntities);
					// 批量初始化新增实体数据对象能力
					dataEntityServiceImplEx.initAlls(createEntities);
				}
				if (CollectionUtils.isNotEmpty(createQueryModels)) {
					queryModelService.rawCreate(createQueryModels);
				}
			}
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null,
					String.format("安装系统%s:实体失败：%s", installBaseDatas.getSystemTag(), throwable.getMessage()));
		}
	}

	/**
	 * 安装系统
	 *
	 * @param installBaseDatas
	 */
	private void installUniRes(InstallBaseDatas installBaseDatas) {
		try {
			if (CollectionUtils.isNotEmpty(installBaseDatas.getUniReses())) {
				List<UniResDTO> updateUnireses = new ArrayList<>();
				List<UniResDTO> createUniReses = new ArrayList<>();
				List<UniResDTO> existsUniReses = uniResService
						.executeSelectSQL("SELECT UNIRESID,RESOURCEID,UNIRESNAME FROM T_SRFUNIRES", null);
				for (UniRes uniRes : installBaseDatas.getUniReses()) {
					Optional<UniResDTO> op = existsUniReses.stream()
							.filter(ex -> ex.getResourceId().equals(uniRes.getResourceId())).findAny();
					if (op.isPresent()) {
						UniResDTO ex = op.get();
						if (uniRes.getName() != null && !uniRes.getName().equals(ex.getUniResName())) {
//	                        ex.setResourceId(uniRes.getResourceId());
							ex.setUniResName(uniRes.getName());
//	                        ex.setUniResType("CUSTOM");
//	                        ex.setMemo(uniRes.getMemo());
							ex.setUpdateDate(new Timestamp(new Date().getTime()));
							updateUnireses.add(ex);
						}
						continue;
					}
					UniResDTO uniResDTO = new UniResDTO();
					uniResDTO.setUniResId(KeyValueUtils.genUniqueId(uniRes.getResourceId(), uniRes.getName()));
					uniResDTO.setResourceId(uniRes.getResourceId());
					uniResDTO.setUniResName(uniRes.getName());
					uniResDTO.setUniResType("CUSTOM");
					uniResDTO.setMemo(uniRes.getMemo());
					uniResDTO.setCreateDate(new Timestamp(new Date().getTime()));
					uniResDTO.setUpdateDate(new Timestamp(new Date().getTime()));
					createUniReses.add(uniResDTO);
				}
				if (CollectionUtils.isNotEmpty(createUniReses))
					uniResService.rawCreate(createUniReses);
				if (CollectionUtils.isNotEmpty(updateUnireses))
					uniResService.rawUpdate(updateUnireses);
			}
		} catch (Throwable throwable) {
			// throw new SystemRuntimeException(null, String.format("安装系统%s:统一资源失败：%s",
			// installBaseDatas.getSystemTag(), throwable.getMessage()));
			throw new SystemRuntimeException(null,
					String.format("安装系统%s:统一资源失败：%s", installBaseDatas.getSystemTag(), throwable.getMessage()),
					throwable);
		}
	}

	private void installCodelist(InstallBaseDatas installBaseDatas) {
		try {
			if (CollectionUtils.isNotEmpty(installBaseDatas.getCodelists())) {
				List<CodeListDTO> createCodelists = new ArrayList<>();
				List<CodeListDTO> updateCodelists = new ArrayList<>();
				List<CodeListDTO> existsCodelists = codeListService.executeSelectSQL(
						"SELECT CODELISTID,CODELISTNAME,CLPATH, RESERVER2, MEMO FROM T_SRFCODELIST", null);
				for (Codelist codelist : installBaseDatas.getCodelists()) {
					Optional<CodeListDTO> op = existsCodelists.stream()
							.filter(ex -> (codelist.getId() != null && ex.getCodeListId().equals(codelist.getId()))
									|| (ex.getCLPath() != null && ex.getCLPath().equals(codelist.getCodeName())))
							.findAny();
					if (op.isPresent()) {
						CodeListDTO exist = op.get();
						String currName = codelist.getName();
						String currMemo = codelist.getMemo();
						String currSystem = codelist.getSystem();
						String existSystem = exist.getReserver2();
						if (StringUtil.nullDefaultValue(currName, "")
								.equals(StringUtil.nullDefaultValue(exist.getCodeListName(), ""))
								&& StringUtil.nullDefaultValue(currMemo, "")
										.equals(StringUtil.nullDefaultValue(exist.getMemo(), ""))) {
							currSystem = StringUtil.nullDefaultValue(currSystem, "");
							existSystem = StringUtil.nullDefaultValue(existSystem, "");
							if (currSystem.equals(existSystem)
									|| Arrays.asList(existSystem.split(",")).contains(currSystem)) {
								continue;
							}
						}

						exist.setCodeListName(codelist.getName());
						exist.setMemo(codelist.getMemo());

						if (StringUtil.isEmpty(existSystem)) {
							exist.setReserver2(currSystem);
						} else if (!Arrays.asList(existSystem.split(",")).contains(currSystem)) {
							exist.setReserver2(existSystem + "," + currSystem);
						}
//                        ex.setCreateDate(new Timestamp(new Date().getTime()));
						exist.setUpdateDate(new Timestamp(new Date().getTime()));
						updateCodelists.add(exist);
						continue;
					}
					CodeListDTO codeListDTO = new CodeListDTO();
					codeListDTO.setCodeListId(codelist.getId() != null ? codelist.getId()
							: KeyValueUtils.genUniqueId(codelist.getCodeName()));
					codeListDTO.setCodeListName(codelist.getName());
					codeListDTO.setCLPath(codelist.getCodeName());
					codeListDTO.setCLVersion(1);
					codeListDTO.setReserver2(codelist.getSystem());
					codeListDTO.setMemo(codelist.getMemo());
					codeListDTO.setCreateDate(new Timestamp(new Date().getTime()));
					codeListDTO.setUpdateDate(new Timestamp(new Date().getTime()));
					createCodelists.add(codeListDTO);
				}
				if (CollectionUtils.isNotEmpty(createCodelists)) {
					codeListService.rawCreate(createCodelists);
				}
				if (CollectionUtils.isNotEmpty(updateCodelists)) {
					codeListService.rawUpdate(updateCodelists);
				}
			}
		} catch (Throwable throwable) {
			// throw new SystemRuntimeException(null, String.format("安装系统%s:代码表失败：%s",
			// installBaseDatas.getSystemTag(), throwable.getMessage()));
			throw new SystemRuntimeException(null,
					String.format("安装系统%s:代码表失败：%s", installBaseDatas.getSystemTag(), throwable.getMessage()),
					throwable);
		}
	}

	private void installMsgTemplate(InstallBaseDatas installBaseDatas) {
		try {
			if (CollectionUtils.isNotEmpty(installBaseDatas.getMsgTemplates())) {
				String subsystem = convertSystemTag(installBaseDatas.getSystemTag());
				List<MsgTemplateDTO> createMsgTemplates = new ArrayList<>();
				List<MsgTemplateDTO> existsMsgTemplates = new ArrayList<>();
				IFetchHandler fetchHandler = new IFetchHandler() {

					@Override
					public void fetchRow(Map<String, Object> row) {
						existsMsgTemplates.add(BeanUtil.map2bean(row, MsgTemplateDTO.class));

					}

					@Override
					public void flushOnFetch() {
						// TODO Auto-generated method stub

					}

					@Override
					public void close() {
						// TODO Auto-generated method stub

					}
				};
				ServiceHelper.runAsSystemSession(new Runnable() {
					@Override
					public void run() {
						try {
							String sql = "SELECT MSGTEMPLATEID,MSGTEMPLATENAME,RESERVER3,RESERVER4,BASE_COMPANY_ID_DATA FROM T_SRFMSGTEMPLATE";

							DualDao dualDao = CoreContextUtil.getSpringBean(DualDao.class);
							dualDao.fetchByBulkSql(fetchHandler, sql);
						} catch (Throwable e) {
							throw new SystemRuntimeException(null, String.format("安装系统%s:查询消息模板失败：%s",
									installBaseDatas.getSystemTag(), e.getMessage()));
						}
					}
				});

				boolean tenantEnabled = CoreConfigHelper.isTenantFilterEnabled();
				for (MsgTemplate msgTemplate : installBaseDatas.getMsgTemplates()) {
					if (tenantEnabled) {
						ITenantService tenantServie = CoreContextUtil.getSpringBean(ITenantService.class);
						List<String> tenantIdList = new ArrayList<>(tenantServie.getTenantMap().keySet());
						tenantIdList.add(CommonConstants.ALL_STAR);
						for (String tenantId : tenantIdList) {
							if (StringUtils.isEmpty(msgTemplate.getCodeName()))
								continue;
							Optional<MsgTemplateDTO> op = existsMsgTemplates.stream()
									.filter(ex -> (subsystem.equals(ex.getReserver3())
											&& msgTemplate.getCodeName().equals(ex.getReserver4())
											&& tenantId.equals(ex.getBaseCompanyId4Data())))
									.findAny();
							if (op.isPresent()) {
								continue;
							}
							MsgTemplateDTO msgTemplateDTO = new MsgTemplateDTO();
							msgTemplateDTO.setMsgTemplateId(
									KeyValueUtils.genUniqueId(subsystem, msgTemplate.getCodeName(), tenantId));
							msgTemplateDTO.setMsgTemplateName(msgTemplate.getName());
							msgTemplateDTO.setReserver3(subsystem);
							msgTemplateDTO.setReserver4(msgTemplate.getCodeName());
							msgTemplateDTO.setBaseCompanyId4Data(tenantId);
							msgTemplateDTO.setSubject(msgTemplate.getSubject());
							msgTemplateDTO.setContentType(msgTemplate.getContentType());
							msgTemplateDTO.setContent(msgTemplate.getContent());
							msgTemplateDTO.setIMContent(msgTemplate.getImContent());
							msgTemplateDTO.setWCContent(msgTemplate.getWxContent());
							msgTemplateDTO.setMailGroupSend(0);
							msgTemplateDTO.setCreateDate(new Timestamp(new Date().getTime()));
							msgTemplateDTO.setUpdateDate(new Timestamp(new Date().getTime()));

							if (!msgTemplateService.exists(msgTemplateDTO)) {
								createMsgTemplates.add(msgTemplateDTO);
							}
						}
					} else {
						if (StringUtils.isEmpty(msgTemplate.getCodeName()))
							continue;
						Optional<MsgTemplateDTO> op = existsMsgTemplates.stream()
								.filter(ex -> (subsystem.equals(ex.getReserver3())
										&& msgTemplate.getCodeName().equals(ex.getReserver4())
										&& (StringUtils.isEmpty(ex.getBaseCompanyId4Data())
												|| CommonConstants.ALL_STAR.equals(ex.getBaseCompanyId4Data()))))
								.findAny();
						if (op.isPresent()) {
							continue;
						}
						MsgTemplateDTO msgTemplateDTO = new MsgTemplateDTO();
						msgTemplateDTO
								.setMsgTemplateId(KeyValueUtils.genUniqueId(subsystem, msgTemplate.getCodeName()));
						msgTemplateDTO.setMsgTemplateName(msgTemplate.getName());
						msgTemplateDTO.setReserver3(subsystem);
						msgTemplateDTO.setReserver4(msgTemplate.getCodeName());
						msgTemplateDTO.setSubject(msgTemplate.getSubject());
						msgTemplateDTO.setContentType(msgTemplate.getContentType());
						msgTemplateDTO.setContent(msgTemplate.getContent());
						msgTemplateDTO.setIMContent(msgTemplate.getImContent());
						msgTemplateDTO.setWCContent(msgTemplate.getWxContent());
						msgTemplateDTO.setMailGroupSend(0);
						msgTemplateDTO.setCreateDate(new Timestamp(new Date().getTime()));
						msgTemplateDTO.setUpdateDate(new Timestamp(new Date().getTime()));
						if (!msgTemplateService.exists(msgTemplateDTO)) {
							createMsgTemplates.add(msgTemplateDTO);
						}
					}
				}
				if (CollectionUtils.isNotEmpty(createMsgTemplates)) {
					msgTemplateService.rawCreate(createMsgTemplates);
				}
			}
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null,
					String.format("安装系统%s:消息模板失败：%s", installBaseDatas.getSystemTag(), throwable.getMessage()));
		}
	}

	private String convertSystemTag(String systemTag) {
		if (StringUtil.isEmpty(systemTag)) {
			return systemTag;
		}
		if (systemTag.startsWith("base")) {
			return SubSystemEnums.BASE.name();
		} else if (systemTag.startsWith("cms")) {
			return SubSystemEnums.CMS.name();
		} else if (systemTag.startsWith("dm")) {
			return SubSystemEnums.DM.name();
		} else if (systemTag.startsWith("retom")) {
			return SubSystemEnums.TOMRE.name();
		} else if (systemTag.startsWith("atf")) {
			return SubSystemEnums.ATF.name();
		} else if (systemTag.startsWith("mis")) {
			return SubSystemEnums.MIS.name();
		} else if (systemTag.startsWith("eit")) {
			return SubSystemEnums.EIT.name();
		} else if (systemTag.startsWith("vat")) {
			return SubSystemEnums.VATFP.name();
		} else if (systemTag.startsWith("vatrpt")) {
			return SubSystemEnums.VATRPT.name();
		} else if (systemTag.startsWith("tda")) {
			return SubSystemEnums.TDA.name();
		} else if (systemTag.startsWith("tra")) {
			return SubSystemEnums.TRA.name();
		} else if (systemTag.startsWith("rnd")) {
			return SubSystemEnums.RND.name();
		} else if (systemTag.startsWith("ntpf")) {
			return SubSystemEnums.NTPF.name();
		} else if (systemTag.startsWith("evr")) {
			return SubSystemEnums.EVR.name();
		} else if (systemTag.startsWith("nlat")) {
			return SubSystemEnums.NLAT.name();
		} else if (systemTag.startsWith("iit")) {
			return SubSystemEnums.IIT.name();
		} else {
			return systemTag;
		}
	}

	/**
	 * 安装工作流
	 *
	 * @param installBaseDatas
	 */
	private void installWorkflows(InstallBaseDatas installBaseDatas) {
		if (CollectionUtils.isNotEmpty(installBaseDatas.getWorkflows())) {
			ir8SystemGatewayWFUtils.wfDeploy(installBaseDatas.getWorkflows());
		}
	}

	/**
	 * 安装系统菜单
	 *
	 * @param installBaseDatas
	 */
	private void installMenus(InstallBaseDatas installBaseDatas) {
		try {
			if (CollectionUtils.isNotEmpty(installBaseDatas.getMenus())) {
				List menuQuery = new ArrayList();
				menuQuery.add(installBaseDatas.getSystemTag());
				String strDBType = baseMenuService.getDataEntityRuntime().getSysDBSchemeRuntime().getDBType();
				String sql = "";
				if (strDBType.equals(DBTypes.MYSQL5))
					sql = "SELECT BASE_MENUID FROM T_BASE_MENU WHERE `SYSTEM` = ? ";
				else
					sql = "SELECT BASE_MENUID FROM T_BASE_MENU WHERE SYSTEM = ? ";
				List<BaseMenuDTO> existsMenus = baseMenuService.executeSelectSQL(sql, menuQuery);
				List<BaseMenuItemDTO> existsMenuItems = baseMenuItemService.executeSelectSQL(
						"SELECT DISTINCT BASE_MENU_ITEMID FROM T_BASE_MENU_ITEM WHERE BASE_MENU_ID IN ("
								+ String.format("'%s'", String.join("','",
										existsMenus.stream().map(m -> m.getBaseMenuId()).collect(Collectors.toList())))
								+ ")",
						null);
				List<BaseMenuDTO> createBaseMenuDTOS = new ArrayList<>();
				List<BaseMenuDTO> updateBaseMenuDTOS = new ArrayList<>();
				List<BaseMenuItemDTO> createBaseMenuItemDTOS = new ArrayList<>();
				List<BaseMenuItemDTO> updateBaseMenuItemDTOS = new ArrayList<>();
				for (Menu menu : installBaseDatas.getMenus()) {
					BaseMenuDTO menuDTO = new BaseMenuDTO();
					menuDTO.setBaseMenuName(menu.getCaption());
					menuDTO.setBaseMenuName2(menu.getCaption2());
					menuDTO.setBaseMenuName3(menu.getCaption3());
					menuDTO.setSystem(menu.getSystem());
					menuDTO.setApp(menu.getApp());
					menuDTO.setAppName(menu.getAppName());
					menuDTO.setTag(menu.getTag());
					menuDTO.setBaseMenuId(
							KeyValueUtils.genUniqueId(menuDTO.getSystem(), menuDTO.getApp(), menuDTO.getTag()));
					menuDTO.setUpdateDate(new Timestamp(new Date().getTime()));
					logger.info("BaseMenuId:" + menuDTO.getBaseMenuId() + ", Caption:" + menu.getCaption()
							+ ", Caption2:" + menu.getCaption2() + ", Caption3:" + menu.getCaption3());
					if (existsMenus.stream().filter(ex -> ex.getBaseMenuId().equals(menuDTO.getBaseMenuId())).findAny()
							.isPresent()) {
						updateBaseMenuDTOS.add(menuDTO);
					} else {
						menuDTO.setCreateDate(new Timestamp(new Date().getTime()));
						createBaseMenuDTOS.add(menuDTO);
					}

					if (menu.getMenuItems() != null) {
						for (int i = 0; i < menu.getMenuItems().size(); i++) {
							genBaseMenuItemDTO(menu, null, i, menu.getMenuItems().get(i), existsMenuItems,
									createBaseMenuItemDTOS, updateBaseMenuItemDTOS);
						}
					}
				}

				List<Object> removedMenuItemIds = new ArrayList<>();
				for (BaseMenuItemDTO existsMenuItemDTO : existsMenuItems) {
					if (!createBaseMenuItemDTOS.stream()
							.filter(ex -> ex.getBaseMenuItemId().equals(existsMenuItemDTO.getBaseMenuItemId()))
							.findAny().isPresent()
							&& !updateBaseMenuItemDTOS.stream()
									.filter(ex -> ex.getBaseMenuItemId().equals(existsMenuItemDTO.getBaseMenuItemId()))
									.findAny().isPresent()) {
						removedMenuItemIds.add(existsMenuItemDTO.getBaseMenuItemId());
					}
				}

				List<Object> removedMenuIds = new ArrayList<>();
				for (BaseMenuDTO existsMenuDTO : existsMenus) {
					if (!createBaseMenuDTOS.stream()
							.filter(ex -> ex.getBaseMenuId().equals(existsMenuDTO.getBaseMenuId())).findAny()
							.isPresent()
							&& !updateBaseMenuDTOS.stream()
									.filter(ex -> ex.getBaseMenuId().equals(existsMenuDTO.getBaseMenuId())).findAny()
									.isPresent()) {
						removedMenuIds.add(existsMenuDTO.getBaseMenuId());
					}
				}

				if (CollectionUtils.isNotEmpty(removedMenuItemIds)) {
					baseMenuItemService.rawRemove(removedMenuItemIds);
				}

				if (CollectionUtils.isNotEmpty(removedMenuIds)) {
					baseMenuService.rawRemove(removedMenuIds);
				}

				if (CollectionUtils.isNotEmpty(createBaseMenuDTOS)) {
					baseMenuService.rawCreate(createBaseMenuDTOS);
				}
				if (CollectionUtils.isNotEmpty(updateBaseMenuDTOS)) {
					baseMenuService.rawUpdate(updateBaseMenuDTOS);
				}
				if (CollectionUtils.isNotEmpty(createBaseMenuItemDTOS)) {
					baseMenuItemService.rawCreate(createBaseMenuItemDTOS);
				}
				if (CollectionUtils.isNotEmpty(updateBaseMenuItemDTOS)) {
					baseMenuItemService.rawUpdate(updateBaseMenuItemDTOS);
				}
			}
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null, "安装菜单项失败:" + throwable.getMessage());
		}
	}

	/**
	 * @param menu
	 * @param pMenuItem
	 * @param index
	 * @param menuItem
	 * @param existsBaseMenuItemDTOS
	 * @param createBaseMenuItemDTOS
	 * @param updateBaseMenuItemDTOS
	 */
	private void genBaseMenuItemDTO(Menu menu, MenuItem pMenuItem, int index, MenuItem menuItem,
			List<BaseMenuItemDTO> existsBaseMenuItemDTOS, List<BaseMenuItemDTO> createBaseMenuItemDTOS,
			List<BaseMenuItemDTO> updateBaseMenuItemDTOS) {
		BaseMenuItemDTO baseMenuItemDTO = new BaseMenuItemDTO();
		baseMenuItemDTO.setBase_menu_id(KeyValueUtils.genUniqueId(menu.getSystem(), menu.getApp(), menu.getTag()));
		baseMenuItemDTO
				.setBaseMenuItemId(KeyValueUtils.genUniqueId(baseMenuItemDTO.getBase_menu_id(), menuItem.getTag()));
		baseMenuItemDTO.setBaseMenuItemName(menuItem.getCaption());
		baseMenuItemDTO.setBaseMenuItemName2(menuItem.getCaption2());
		baseMenuItemDTO.setBaseMenuItemName3(menuItem.getCaption3());
		baseMenuItemDTO.setIsHidden(menuItem.isHidden() ? 1 : 0);
		baseMenuItemDTO.setIcon(menuItem.getIcon());
		baseMenuItemDTO.setFuncTag(menuItem.getFuncTag());
		baseMenuItemDTO.setTag(menuItem.getTag());
		baseMenuItemDTO.setOrderValue(index * 10);
		baseMenuItemDTO.setResourceId(menuItem.getResourceId());
		baseMenuItemDTO.setConfigEx(menuItem.getConfigEx());
		baseMenuItemDTO.setUpdateDate(new Timestamp(new Date().getTime()));
		if (pMenuItem != null) {
			baseMenuItemDTO
					.setParentId(KeyValueUtils.genUniqueId(baseMenuItemDTO.getBase_menu_id(), pMenuItem.getTag()));
		} else {
			baseMenuItemDTO.setParentId(null);
		}
		if (menuItem.getChildren() != null) {
			for (int i = 0; i < menuItem.getChildren().size(); i++) {
				genBaseMenuItemDTO(menu, menuItem, i, menuItem.getChildren().get(i), existsBaseMenuItemDTOS,
						createBaseMenuItemDTOS, updateBaseMenuItemDTOS);
			}
		}
		if (existsBaseMenuItemDTOS.stream()
				.filter(ex -> ex.getBaseMenuItemId().equals(baseMenuItemDTO.getBaseMenuItemId())).findAny()
				.isPresent()) {
			updateBaseMenuItemDTOS.add(baseMenuItemDTO);
		} else {
			baseMenuItemDTO.setCreateDate(new Timestamp(new Date().getTime()));
			createBaseMenuItemDTOS.add(baseMenuItemDTO);
		}
	}

	/**
	 * 安装系统后台任务
	 *
	 * @param installBaseDatas
	 */
	private void installJobInfos(InstallBaseDatas installBaseDatas) {
		try {
			SearchContextDTO jobsRegistrySearchContext = new SearchContextDTO();
			jobsRegistrySearchContext.eq(IJobsRegistryService.FIELD_APP, installBaseDatas.getSystemTag());
			if (!jobsRegistryService.existsData(jobsRegistrySearchContext)) {
				JobsRegistryDTO jobsRegistryDTO = new JobsRegistryDTO();
				jobsRegistryDTO.setApp(installBaseDatas.getSystemTag());
				jobsRegistryDTO.setStatus(0);
				jobsRegistryDTO.setAddress("#");
				jobsRegistryService.create(jobsRegistryDTO);
			}
			if (CollectionUtils.isNotEmpty(installBaseDatas.getJobsInfos())) {
				List<JobsInfoDTO> existsJobsInfos = new ArrayList<>();
				ServiceHelper.runAsSystemSession(new Runnable() {
					@Override
					public void run() {
						try {
							List<JobsInfoDTO> jobsInfoList = jobsInfoService
									.executeSelectSQL("SELECT DISTINCT TENANT_ID,APP,HANDLER FROM JOBS_INFO", null);
							existsJobsInfos.addAll(jobsInfoList);
						} catch (Throwable e) {
							throw new SystemRuntimeException(null, String.format("安装系统%s:查询JOBS_INFO失败：%s",
									installBaseDatas.getSystemTag(), e.getMessage()));
						}
					}
				});

				boolean tenantEnabled = CoreConfigHelper.isTenantFilterEnabled();
				for (JobsInfo jobsInfo : installBaseDatas.getJobsInfos()) {
					if (tenantEnabled) {
						ITenantService tenantServie = CoreContextUtil.getSpringBean(ITenantService.class);
						List<String> tenantIdList = new ArrayList<>(tenantServie.getTenantMap().keySet());
						tenantIdList.add(CommonConstants.ALL_STAR);
						for (String tenantId : tenantIdList) {
							String handler = String.format("%s%s", jobsInfo.getHandler(), "JobHandler");
							/*
							 * SearchContextDTO jobsInfoSearchContext = new SearchContextDTO();
							 * jobsInfoSearchContext.eq(IJobsInfoService.FIELD_APP,
							 * installBaseDatas.getSystemTag());
							 * jobsInfoSearchContext.eq(IJobsInfoService.FIELD_HANDLER, handler);
							 * jobsInfoSearchContext.eq(IJobsInfoService.FIELD_TENANT_ID, tenantId);
							 */

							Optional<JobsInfoDTO> op = existsJobsInfos.stream()
									.filter(ex -> (installBaseDatas.getSystemTag().equals(ex.getApp())
											&& handler.equals(ex.getHandler()) && tenantId.equals(ex.getTenant_id())))
									.findAny();
							if (op.isPresent()) {
								continue;
							}

							ServiceHelper.runAsSystemSession(tenantId, null, new Runnable() {
								@Override
								public void run() {
									try {
										JobsInfoDTO jobsInfoDTO = new JobsInfoDTO();
										jobsInfoDTO.setApp(installBaseDatas.getSystemTag());
										jobsInfoDTO.setHandler(handler);
										jobsInfoDTO.setTaskType(jobsInfo.getTaskType());
										jobsInfoDTO.setPredefinedType(jobsInfo.getPredefinedType());
										jobsInfoDTO.setCron(jobsInfo.getCron());
										jobsInfoDTO.setStatus(1);
										jobsInfoDTO.setTimeout(10);
										jobsInfoDTO.setFail_retry_count(0);
										jobsInfoDTO.setLast_time(0L);
										jobsInfoDTO.setNext_time(0L);
										jobsInfoDTO.setTenant_id(tenantId);
										jobsInfoService.create(jobsInfoDTO);
									} catch (Throwable e) {
										throw new SystemRuntimeException(null,
												String.format("安装系统%s后台任务失败：%s", installBaseDatas.getSystemTag(), e));
									}
								}
							});

						}
					} else {
						String handler = String.format("%s%s", jobsInfo.getHandler(), "JobHandler");
						/*
						 * SearchContextDTO jobsInfoSearchContext = new SearchContextDTO();
						 * jobsInfoSearchContext.eq(IJobsInfoService.FIELD_APP,
						 * installBaseDatas.getSystemTag());
						 * jobsInfoSearchContext.eq(IJobsInfoService.FIELD_HANDLER, handler);
						 */
						Optional<JobsInfoDTO> op = existsJobsInfos.stream()
								.filter(ex -> (installBaseDatas.getSystemTag().equals(ex.getApp())
										&& handler.equals(ex.getHandler()) && StringUtils.isEmpty(ex.getTenant_id())))
								.findAny();
						if (op.isPresent()) {
							continue;
						}

						JobsInfoDTO jobsInfoDTO = new JobsInfoDTO();
						jobsInfoDTO.setApp(installBaseDatas.getSystemTag());
						jobsInfoDTO.setHandler(handler);
						jobsInfoDTO.setTaskType(jobsInfo.getTaskType());
						jobsInfoDTO.setPredefinedType(jobsInfo.getPredefinedType());
						jobsInfoDTO.setCron(jobsInfo.getCron());
						jobsInfoDTO.setStatus(1);
						jobsInfoDTO.setTimeout(10);
						jobsInfoDTO.setFail_retry_count(0);
						jobsInfoDTO.setLast_time(0L);
						jobsInfoDTO.setNext_time(0L);
						jobsInfoService.create(jobsInfoDTO);
					}
				}
			}
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null,
					String.format("安装系统%s后台任务失败：%s", installBaseDatas.getSystemTag(), throwable.getMessage()));
		}
	}

	/*** 执行installBaseDatas操作
 * @param sysPSSystem 参数
 */
	public void installBaseDatas(System sysPSSystem) {

	}

	@Autowired
	IFrmTableExtDefService frmTableExtDefService;

	Map<String, List<FrmTableExtDef>> frmTableExtDefMap = null;

	/*** 执行getExtDEF操作
 * @param strTable 字符串参数
 * @return 返回List<FrmTableExtDef>类型的列表
 */
	@Override
	public List<FrmTableExtDef> getExtDEF(String strTable) {
		// TODO 缓存处理 strTable
		SearchContextDTO ctx = new SearchContextDTO();
//        ctx.eq(IFrmTableExtDefService.FIELD_TABLE_NAME, strTable);
		ctx.eq(IFrmTableExtDefService.FIELD_IS_ENABLED, 1);
		if (frmTableExtDefMap == null) {
			try {
				frmTableExtDefMap = new HashMap<>();
				List<FrmTableExtDefDTO> frmTableExtDefDTOS = frmTableExtDefService.selectDefault(ctx);
				for (FrmTableExtDefDTO frmTableExtDefDTO : frmTableExtDefDTOS) {
					if (!frmTableExtDefMap.containsKey(frmTableExtDefDTO.getTableName())) {
						frmTableExtDefMap.put(frmTableExtDefDTO.getTableName(), new ArrayList<>());
					}
					FrmTableExtDef tableExtDef = new FrmTableExtDef();
					frmTableExtDefDTO.copyTo(tableExtDef);
					frmTableExtDefMap.get(frmTableExtDefDTO.getTableName()).add(tableExtDef);
				}
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(null,
						String.format("获取[%s]扩展字段异常：%s", strTable, throwable.getMessage()));
			}
		}
		return frmTableExtDefMap.get(strTable);
	}

}
