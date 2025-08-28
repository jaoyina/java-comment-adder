package com.deloitte.tms.base.core.base.dataimport;

import cn.hutool.core.util.ObjectUtil;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.extensions.service.BaseOrgServiceImplEx;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.event.CoreContextInitedEvent;
import com.deloitte.tms.core.event.IEventListener;
import com.deloitte.tms.core.messagebus.service.EventManager;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.base.BaseOrgService;
import com.deloitte.tms.core.vo.OrgVo;
import com.deloitte.tsuite.core.dataentity.dataimport.DttDEDataImportRuntime;
import com.deloitte.tsuite.core.security.DttSystemAccessManager;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.IPSModelObjectRuntime;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImportItem;
import net.ibizsys.model.dataentity.defield.IPSDEField;
import net.ibizsys.model.dataentity.defield.IPSLinkDEField;
import net.ibizsys.model.dataentity.der.IPSDER1N;
import net.ibizsys.model.dataentity.der.IPSDERBase;
import net.ibizsys.model.dataentity.priv.IPSDEUserRole;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.dataentity.defield.DEFDataTypes;
import net.ibizsys.runtime.util.Conditions;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;

import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 组织导入
 */
@Component("BASEORG_DEDATAIMPORT_DATAIMPORT")
@Slf4j
public class BaseOrgImportDataRuntime extends DttDEDataImportRuntime implements IEventListener<CoreContextInitedEvent> {

	protected Map<String, String> orghashMap;

	protected Map<String, BaseOrgDTO> hashMap;

	protected Map<String, BaseOrgDTO> orgCodeHashMap;

	@Autowired
	IBaseOrgService baseOrgService;

	@Autowired
	BaseOrgServiceImplEx baseOrgServiceImplEx;

	Map<String, IPSDEField> uniquePSDEFieldMap = new HashMap<>();

	public BaseOrgImportDataRuntime() {
		EventManager.addListener(CoreContextInitedEvent.class, this);
	}

	Set<String> uniqueKeySet = new HashSet<>();

	/*** 判断IgnoreError是否为真
 * @return 返回布尔值结果
 */
	@Override
	public boolean isIgnoreError() {
		return SpringContextHolder.getApplicationContext().getEnvironment().getProperty(String.format(
				"ibiz.entities.%s.imports.%s.is-ignore-error", this.getDataEntityRuntime().getName().toLowerCase(),
				this.getPSDEDataImport().getCodeName().toLowerCase()), Boolean.class, super.isIgnoreError());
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
	public Map<Integer, EntityError> importStream(IEntity baseEntity, InputStream inputStream, boolean bTestPriv, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) throws Throwable {
		List<Map<String, Object>> data = resolveData(baseEntity, inputStream);
		return importData(baseEntity, data, bTestPriv, parentDataEntityRuntime, strParentKey);
	}


	protected List<Map<String, Object>> resolveData(IEntity baseEntity, InputStream inputStream) {
		List<Map<String, Object>> importDatas = new ArrayList<>();
		try (Workbook wb = WorkbookFactory.create(inputStream)){
			//根据页面index 获取sheet页
			FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
			Sheet sheet = wb.getSheetAt(0);
			if (sheet.getPhysicalNumberOfRows() == 0) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("未定义导入标识"));
			}
			//获取导入标题
			Map<Integer, String> captionMap = new HashMap<>();
			Row captionRow = sheet.getRow(0);
			String errer = new String();
			for (int i = 0; i < captionRow.getPhysicalNumberOfCells(); i++) {
				String cell = DataObject.getStringValue(captionRow.getCell(i), "");
				if (StringUtils.isNotBlank(cell)) {
					captionMap.put(i, captionRow.getCell(i).getStringCellValue());
				} else {
					if (StringUtils.isBlank(errer)) {
						errer+=(i+1);
					} else {
						errer+= ","+(i+1);
					}
				}
			}
			if (StringUtils.isNotBlank(errer)){
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("第"+errer+"列，标题为空无法识别"));
			}
			//循环sesheet页中数据从第二行开始，第一行是标题
			for (int i = 1; i < sheet.getPhysicalNumberOfRows(); i++) {
				//获取每一行数据
				Row row = sheet.getRow(i);
				if (row == null)
					continue;
				Map<String, Object> data = new HashMap<>();
				for (int j = 0; j < captionMap.size(); j++) {
					data.put(captionMap.get(j), getCellValue(row.getCell(j), evaluator));
				}
				importDatas.add(data);
			}
		} catch (Exception e) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("解析导入Excel发生异常：%s", e.getMessage()));
		}
		return importDatas;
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
		if (ObjectUtils.isEmpty(list)) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, "没有传入导入数据");
		}
		Map<Integer, EntityError> entityErrorMap = new TreeMap<>();
		// 德勤调整，errormap全部出现
		boolean bIgnoreError = true;

		Map<String, IPSDEDataImportItem> psDEDataImportItemMap = getPSDEDataImportItems();
		if (psDEDataImportItemMap == null || psDEDataImportItemMap.size() == 0) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, String.format("没有定义任何导入项"));
		}
		Map<String, ICodeListRuntime> codeListRuntimeMap = new HashMap<>();
		Map<String, IPSDERBase> psDERBaseMap = new HashMap<>();
		Map<String, IPSLinkDEField> relatedPSDEFieldMap = new HashMap<>();

		Map<String, IPSDEField> psDEFieldMap = new HashMap<>();

		for (java.util.Map.Entry<String, IPSDEDataImportItem> entry : psDEDataImportItemMap.entrySet()) {
			psDEFieldMap.put(entry.getValue().getPSDEFieldMust().getLowerCaseName(),
					entry.getValue().getPSDEFieldMust());
			if (entry.getValue().isUniqueItem()) {
				uniquePSDEFieldMap.put(entry.getValue().getPSDEFieldMust().getLowerCaseName(),
						entry.getValue().getPSDEFieldMust());
			}
		}

		// 准备导入项配置
		for (java.util.Map.Entry<String, IPSDEDataImportItem> entry : psDEDataImportItemMap.entrySet()) {
			if (entry.getValue().getPSCodeList() == null) {
				continue;
			}

			ICodeListRuntime iCodeListRuntime = this.getSystemRuntimeBase()
					.getCodeListRuntime(entry.getValue().getPSCodeList());
			codeListRuntimeMap.put(entry.getKey(), iCodeListRuntime);
		}

		// 准备外键
		for (java.util.Map.Entry<String, IPSDEDataImportItem> entry : psDEDataImportItemMap.entrySet()) {
			IPSDEField iPSDEField = entry.getValue().getPSDEFieldMust();
			if (!(iPSDEField instanceof IPSLinkDEField)) {
				continue;
			}
			IPSLinkDEField iPSLinkDEField = (IPSLinkDEField) iPSDEField;
			IPSDERBase iPSDERBase = null;
			if (DEFDataTypes.INHERIT.equals(iPSLinkDEField.getDataType())) {
				IPSDEField relatedPSDEField = iPSLinkDEField.getRelatedPSDEFieldMust();
				while (relatedPSDEField != null) {
					if (relatedPSDEField instanceof IPSLinkDEField) {
						if (DEFDataTypes.INHERIT.endsWith(relatedPSDEField.getDataType())) {
							// 继续递归
							relatedPSDEField = ((IPSLinkDEField) relatedPSDEField).getRelatedPSDEFieldMust();
						} else {
							iPSDERBase = ((IPSLinkDEField) relatedPSDEField).getPSDERMust();
							psDERBaseMap.put(entry.getKey(), iPSDERBase);
							relatedPSDEFieldMap.put(entry.getKey(), (IPSLinkDEField) relatedPSDEField);
							break;
						}
					} else {
						break;
					}
				}
			} else {
				iPSDERBase = iPSLinkDEField.getPSDERMust();
				psDERBaseMap.put(entry.getKey(), iPSDERBase);
				relatedPSDEFieldMap.put(entry.getKey(), iPSLinkDEField);
			}
		}

		Map<String, Object> fieldValueCacheMap = new HashMap<>();
		Map<String, EntityError> errorFieldValueCacheMap = new HashMap<>();

		Map<Integer, IEntity> entityMap = new HashMap<>();
		for (int i = 0; i < list.size(); i++) {
			boolean bError = false;
			IEntity iEntity = this.getDataEntityRuntime().createEntity();
			Map<String, Object> map = list.get(i);
			for (Map.Entry<String, Object> entry : map.entrySet()) {
				// 模板数据空，如果userTag = allowSetEmpty需允许对应字段数据落库置空
				/*
				 * if (ObjectUtils.isEmpty(entry.getValue())) { continue; }
				 */
				String strTag = entry.getKey();
				if (StringUtils.isEmpty(strTag)) {
					if (bIgnoreError) {
						bError = true;
						EntityError entityError = null;
						if (entityErrorMap.containsKey(i + 2)) {
							entityError = entityErrorMap.get(i + 2);
						} else {
							entityError = new EntityError();
							entityErrorMap.put(i + 2, entityError);
						}
						if (org.apache.commons.lang3.StringUtils.isNotEmpty(entityError.getErrorInfo())) {
							entityError
									.setErrorInfo(String.format("%1$s;没有指定导入标记", strTag, entityError.getErrorInfo()));
						} else {
							entityError.setErrorInfo(String.format("没有指定导入标记"));
						}
						continue;
					} else {
						throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
								String.format("导入数据[%1$s]没有导入标记", i + 2));
					}
				}

				strTag = strTag.toUpperCase();
				IPSDEDataImportItem iPSDEDataImportItem = psDEDataImportItemMap.get(strTag);
				if (iPSDEDataImportItem == null) {
					if (bIgnoreError) {
						bError = true;
						EntityError entityError = null;
						if (entityErrorMap.containsKey(i + 2)) {
							entityError = entityErrorMap.get(i + 2);
						} else {
							entityError = new EntityError();
							entityErrorMap.put(i + 2, entityError);
						}
						if (org.apache.commons.lang3.StringUtils.isNotEmpty(entityError.getErrorInfo())) {
							entityError.setErrorInfo(
									String.format("%2$s;无法获取指定标记[%1$s]对应的导入项", strTag, entityError.getErrorInfo()));
						} else {
							entityError.setErrorInfo(String.format("无法获取指定标记[%1$s]对应的导入项", strTag));
						}
						continue;
					} else {
						throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
								String.format("导入数据[%1$s]指定标记[%2$s]无法识别", i + 2, strTag));
					}
				}

				IPSDEField iPSDEField = iPSDEDataImportItem.getPSDEFieldMust();
				// ibiz平台配置的用户标记，userTag = allowSetEmpty - 允许置空
				if (ObjectUtil.isEmpty(entry.getValue())) {
					if (iPSDEDataImportItem.getUserTag() != null
							&& "allowSetEmpty".equals(iPSDEDataImportItem.getUserTag())) {
						// 设置字段null
						this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, null);
					}
					continue;
				}
				String strContent = String.valueOf(entry.getValue());
				ICodeListRuntime iCodeListRuntime = codeListRuntimeMap.get(strTag);
				if (iCodeListRuntime != null) {

					String strCacheTag = String.format("%1$s|%2$s", iPSDEField.getLowerCaseName(), strContent);
					if (fieldValueCacheMap.containsKey(strCacheTag)) {
						Object objRealValue = fieldValueCacheMap.get(strCacheTag);
						this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, objRealValue);
						continue;
					}

					// 进一步判断代码项的类型
					String strDataType = iPSDEField.getDataType();
					if (DEFDataTypes.NMCODELIST.equals(strDataType) || DEFDataTypes.SMCODELIST.equals(strDataType)) {
						boolean bNumberMode = DEFDataTypes.NMCODELIST.equals(strDataType);
						int nRealValue = 0;
						String strRealValue = "";
						// 数值多选，判断有没有分割符号
						String strNewContent = strContent;
						strNewContent = strNewContent.replace("|", ";");
						strNewContent = strNewContent.replace(",", ";");
						strNewContent = strNewContent.replace("，", ";");
						strNewContent = strNewContent.replace("、", ";");

						String[] items = strNewContent.split("[;]");
						boolean bValueMode = false;
						for (int l = 0; l < items.length; l++) {
							String strText = items[l];
							IPSCodeItem iPSCodeItem = iCodeListRuntime.getPSCodeItemByText(strText,
									this.getUserContext(), true);
							if (iPSCodeItem == null) {
								// 没有办法找到对应的文本
								bValueMode = true;
								break;
							} else {
								if (bNumberMode) {
									nRealValue |= Integer.parseInt(iPSCodeItem.getValue());
								} else {
									if (!StringUtils.isEmpty(strRealValue)) {
										strRealValue += iCodeListRuntime.getValueSeparator();
									}
									strRealValue += iPSCodeItem.getValue();
								}
							}

							if (bValueMode) {
								if (bNumberMode) {
									nRealValue = Integer.parseInt(String.valueOf(entry.getValue()));
									this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, nRealValue);
									fieldValueCacheMap.put(strCacheTag, nRealValue);
								} else {
									strRealValue = strNewContent.replace(";", iCodeListRuntime.getValueSeparator());
									this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, strRealValue);
									fieldValueCacheMap.put(strCacheTag, strRealValue);
								}
							} else {
								if (bNumberMode) {
									this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, nRealValue);
									fieldValueCacheMap.put(strCacheTag, nRealValue);
								} else {
									iEntity.set(iPSDEField.getLowerCaseName(), strRealValue);
									this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, strRealValue);
									fieldValueCacheMap.put(strCacheTag, strRealValue);
								}
							}

						}
					} else {
						IPSCodeItem iPSCodeItem = iCodeListRuntime.getPSCodeItemByText(strContent,
								this.getUserContext(), true);
						if (iPSCodeItem == null) {
							iPSCodeItem = iCodeListRuntime.getPSCodeItem(strContent, true);
							if (iPSCodeItem == null) {
								// 判断是否为空值
								if (!strContent.equalsIgnoreCase(iCodeListRuntime.getEmptyText())) {
									if (bIgnoreError) {
										bError = true;
										EntityError entityError = null;
										if (entityErrorMap.containsKey(i + 2)) {
											entityError = entityErrorMap.get(i + 2);
										} else {
											entityError = new EntityError();
											entityErrorMap.put(i + 2, entityError);
										}
										if (org.apache.commons.lang3.StringUtils
												.isNotEmpty(entityError.getErrorInfo())) {
											entityError.setErrorInfo(
													String.format("%4$s;[%1$s][%2$s]无法被代码表[%3$s]识别", strTag, strContent,
															iCodeListRuntime.getName(), entityError.getErrorInfo()));
										} else {
											entityError.setErrorInfo(String.format("[%1$s][%2$s]无法被代码表[%3$s]识别", strTag,
													strContent, iCodeListRuntime.getName()));
										}
										continue;
									} else {
										throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
												String.format("[%1$s][%2$s]无法被代码表[%3$s]识别", strTag, strContent,
														iCodeListRuntime.getName()));
									}
								}
							}
						} else {
							Object objRealValue = this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(),
									iPSCodeItem.getValue());
							this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, objRealValue);
							fieldValueCacheMap.put(strCacheTag, objRealValue);

						}
					}
					continue;
				}

				// 外键处理
				IPSDERBase iPSDERBase = psDERBaseMap.get(strTag);
				if (iPSDERBase != null) {

					IPSLinkDEField iPSLinkPSDEField = relatedPSDEFieldMap.get(strTag);
					if (DEFDataTypes.PICKUP.equals(iPSLinkPSDEField.getDataType())) {
						this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField,
								this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), strContent));
					} else if (DEFDataTypes.PICKUPTEXT.equals(iPSLinkPSDEField.getDataType())
							|| (isEnablePickupDataField()
							&& DEFDataTypes.PICKUPDATA.equals(iPSLinkPSDEField.getDataType()))) {
						if (iPSDERBase instanceof IPSDER1N) {
							IPSDER1N iPSDER1N = (IPSDER1N) iPSDERBase;

							if (isFillPickupTextField()) {
								this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, this
										.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), strContent));
							}

							// 判断导入数据是否包括外键
							if (psDEFieldMap.containsKey(iPSDER1N.getPSPickupDEFieldMust().getLowerCaseName())) {
								continue;
							}

							// 枚举全部属性

							IDataEntityRuntime majorDataEntityRuntime = this.getSystemRuntime()
									.getDataEntityRuntime(iPSDER1N.getMajorPSDataEntityMust().getId());
							ISearchContextDTO iSearchContextDTO = majorDataEntityRuntime.createSearchContext();
							// 增加过滤条件
							SearchContextDTO.addSearchFieldCond(iSearchContextDTO,
									iPSLinkPSDEField.getRelatedPSDEFieldMust().getLowerCaseName(), Conditions.EQ,
									strContent, null);
							// 放入额外条件
							for (java.util.Map.Entry<String, IPSDERBase> entry2 : psDERBaseMap.entrySet()) {
								if (entry2.getKey().equals(strTag)) {
									continue;
								}
								if (entry2.getValue().getId().equals(iPSDERBase.getId())) {
									IPSLinkDEField iPSLinkPSDEField2 = relatedPSDEFieldMap.get(entry2.getKey());
									if (iPSLinkPSDEField2 != null) {
										Object conten2 = map.get(entry2.getKey());
										if (org.springframework.util.StringUtils.isEmpty(conten2)) {
											continue;
										}
										String strContent2 = String.valueOf(conten2);
										if (codeListRuntimeMap.containsKey(entry2.getKey())) {
											IPSCodeItem iPSCodeItem = codeListRuntimeMap.get(entry2.getKey())
													.getPSCodeItemByText(strContent2, true);
											if (iPSCodeItem != null) {
												Object objRealValue = this.getDataEntityRuntime().convertValue(
														iPSLinkPSDEField2.getStdDataType(), iPSCodeItem.getValue());
												strContent2 = String.valueOf(objRealValue);
											}
										}
										SearchContextDTO.addSearchFieldCond(iSearchContextDTO,
												iPSLinkPSDEField2.getRelatedPSDEFieldMust().getLowerCaseName(),
												Conditions.EQ, strContent2, null);
									}
								}
							}

							// 计算外键标记
							String strCacheTag = iPSDER1N.getPSPickupDEFieldMust().getLowerCaseName() + ";";
							Assert.notNull(iSearchContextDTO.any(), "搜索过滤器直接变量对象无效");
							for (java.util.Map.Entry<String, Object> entry2 : iSearchContextDTO.any().entrySet()) {
								strCacheTag += String.format("%1$s|%2$s;", entry2.getKey(), entry2.getValue());
							}

							if (fieldValueCacheMap.containsKey(strCacheTag)) {
								Object objRealValue = fieldValueCacheMap.get(strCacheTag);
								this.getDataEntityRuntime().setFieldValue(iEntity, iPSDER1N.getPSPickupDEFieldMust(),
										objRealValue);
								continue;
							}

							// 设置最大查询2条
							majorDataEntityRuntime.setSearchPaging(iSearchContextDTO, ISearchContextDTO.STARTPAGE, 2);

							List<IEntityDTO> entityList = new ArrayList<>();
							if (errorFieldValueCacheMap.get(strCacheTag) == null) {
								entityList = majorDataEntityRuntime.select(iSearchContextDTO);
								if (entityList.isEmpty()) {
									continue;
									/*if (bIgnoreError) {
										bError = true;
										EntityError entityError = null;
										if (entityErrorMap.containsKey(i + 2)) {
											entityError = entityErrorMap.get(i + 2);
										} else {
											entityError = new EntityError();
											entityErrorMap.put(i + 2, entityError);
										}
										if (org.apache.commons.lang3.StringUtils
												.isNotEmpty(entityError.getErrorInfo())) {
											entityError.setErrorInfo(
													String.format("%4$s;[%1$s][%2$s]无法被实体[%3$s]识别", strTag, strContent,
															majorDataEntityRuntime.getPSDataEntity().getLogicName(),
															entityError.getErrorInfo()));
										} else {
											entityError.setErrorInfo(
													String.format("[%1$s][%2$s]无法被实体[%3$s]识别", strTag, strContent,
															majorDataEntityRuntime.getPSDataEntity().getLogicName()));
										}

										errorFieldValueCacheMap.put(strCacheTag, entityError);
										continue;
									} else {
										throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
												String.format("[%1$s][%2$s]无法被实体[%3$s]识别", strTag, strContent,
														majorDataEntityRuntime.getPSDataEntity().getLogicName()));
									}*/
								}
							} else {
								if (bIgnoreError) {
									EntityError entityError = (EntityError) errorFieldValueCacheMap.get(strCacheTag);
									entityErrorMap.put(i + 2, entityError);
									continue;
								} else {
									throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
											String.format("[%1$s][%2$s]无法被实体[%3$s]识别", strTag, strContent,
													majorDataEntityRuntime.getPSDataEntity().getLogicName()));
								}
							}

							Object objRealValue = majorDataEntityRuntime.getFieldValue(entityList.get(0),
									majorDataEntityRuntime.getKeyPSDEField());
							// 隔离组织
							AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
							if (authenticationUser
									.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
									&& authenticationUser
									.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation())
									.equals(1)) {
								if (majorDataEntityRuntime.getPSDataEntity().getName().equals("BASEORG")) {
									Set<String> isolationOrgSet = new HashSet<>();
									BaseOrgService coreBaseOrgService = SpringContextHolder
											.getBean(BaseOrgService.class);
									IR8SystemGatewayUAAUtils systemGatewayUAAUtils = SpringContextHolder
											.getBean(IR8SystemGatewayUAAUtils.class);
									// 查询组织跟随实体对应的数据能力
									ArrayNode arrayNode = systemGatewayUAAUtils.getDEUserRoleInfos(
											this.getDataEntityRuntime().getPSDataEntity().getName());
									if (arrayNode != null) {
										for (int k = 0; k < arrayNode.size(); k++) {
											ObjectNode objectNode = (ObjectNode) arrayNode.get(k);
											IPSDEUserRole iPSDEUserRole = this.getDataEntityRuntime().getSystemRuntime()
													.getPSSystemService().createAndInitPSModelObject(
															(IPSModelObjectRuntime) this.getDataEntityRuntime()
																	.getPSDataEntity(),
															IPSDEUserRole.class, objectNode);
											// 包含读写时 才包含机构数据
											if (iPSDEUserRole.getPSDEUserRoleOPPrivs() != null) {
												if (iPSDEUserRole.getPSDEUserRoleOPPrivs().stream()
														.anyMatch(ipsdeUserRoleOPPriv -> ipsdeUserRoleOPPriv
																.getDataAccessAction().equals("UPDATE"))) {
													if (iPSDEUserRole.getObjectNode().has("_ISOLATIONORGID")) {
														List<String> opprivIsolationOrg = Arrays
																.asList(iPSDEUserRole.getObjectNode()
																		.get("_ISOLATIONORGID").asText("").split(","));
														// 全部数据
														if (iPSDEUserRole.getObjectNode()
																.has(DttSystemAccessManager.ISALLDATA)
																&& iPSDEUserRole.getObjectNode()
																.get(DttSystemAccessManager.ISALLDATA)
																.asInt(0) == 1) {
															isolationOrgSet.addAll(opprivIsolationOrg);
															for (String isolationOrg : opprivIsolationOrg) {
																OrgVo orgVo = coreBaseOrgService
																		.getOrgVoByOrgId(isolationOrg);
																if (orgVo != null) {
																	isolationOrgSet
																			.addAll(OrgVo.getAllChildOrgIdSet(orgVo));
																}
															}
															break;
														}
														// 当前组织
														if (iPSDEUserRole.getObjectNode()
																.has(DttSystemAccessManager.ORGDR)
																&& iPSDEUserRole.getObjectNode()
																.get(DttSystemAccessManager.ORGDR)
																.asInt(0) == 1) {
															isolationOrgSet.addAll(opprivIsolationOrg);
														}
														// 下级组织
														if (iPSDEUserRole.getObjectNode()
																.has(DttSystemAccessManager.ORGDR)
																&& iPSDEUserRole.getObjectNode()
																.get(DttSystemAccessManager.ORGDR)
																.asInt(0) == 4) {
															for (String isolationOrg : opprivIsolationOrg) {
																OrgVo orgVo = coreBaseOrgService
																		.getOrgVoByOrgId(isolationOrg);
																if (orgVo != null) {
																	isolationOrgSet
																			.addAll(OrgVo.getAllChildOrgIdSet(orgVo));
																}
															}
														}
													}
												}
											}
										}
									}
									OrgVo orgVo = coreBaseOrgService.getOrgVoByOrgId(String.valueOf(objRealValue));
									if (!isolationOrgSet.contains(String.valueOf(objRealValue)) || !orgVo.isValidFlag()
											|| orgVo.isVirtualFlag()) {
										if (bIgnoreError) {
											bError = true;
											EntityError entityError = null;
											if (entityErrorMap.containsKey(i + 2)) {
												entityError = entityErrorMap.get(i + 2);
											} else {
												entityError = new EntityError();
												entityErrorMap.put(i + 2, entityError);
											}
											if (org.apache.commons.lang3.StringUtils
													.isNotEmpty(entityError.getErrorInfo())) {
												entityError.setErrorInfo(String.format("%3$s;[%1$s][%2$s]无该组织权限",
														strTag, strContent, entityError.getErrorInfo()));
											} else {
												entityError.setErrorInfo(
														String.format("[%1$s][%2$s]无该组织权限", strTag, strContent));
											}
											continue;
										} else {
											throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
													String.format("[%1$s]值[%2$s]无该组织权限", strTag, strContent));
										}
									}
								}
							}
							this.getDataEntityRuntime().setFieldValue(iEntity, iPSDER1N.getPSPickupDEFieldMust(),
									objRealValue);
							fieldValueCacheMap.put(strCacheTag, objRealValue);
						}
					}

					continue;
				}
				try {
					if (DEFDataTypes.INT.equals(iPSDEField.getDataType())
							|| DEFDataTypes.BIGINT.equals(iPSDEField.getDataType())) {
						if (strContent.indexOf(".") > -1) {
							strContent = strContent.substring(0, strContent.indexOf("."));
						}
					}
					Object objRealValue = this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(),
							strContent);
					this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, objRealValue);
				} catch (Exception e) {
					if (bIgnoreError) {
						bError = true;
						EntityError entityError = null;
						if (entityErrorMap.containsKey(i + 2)) {
							entityError = entityErrorMap.get(i + 2);
						} else {
							entityError = new EntityError();
							entityErrorMap.put(i + 2, entityError);
						}
						if (org.apache.commons.lang3.StringUtils.isNotEmpty(entityError.getErrorInfo())) {
							entityError.setErrorInfo(String.format("%3$s;[%1$s][%2$s]数据转换异常", strTag, strContent,
									entityError.getErrorInfo()));
						} else {
							entityError.setErrorInfo(String.format("[%1$s][%2$s]数据转换异常", strTag, strContent));
						}
						continue;
					} else {
						throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this,
								String.format("[%1$s][%2$s]数据转换异常", strTag, strContent));
					}
				}
			}
			if (bError) {
				continue;
			}

			entityMap.put(i + 2, iEntity);

		}

		onImportData(baseEntity, entityMap, bTestPriv, bIgnoreError, entityErrorMap, parentDataEntityRuntime,
				strParentKey);

		if (entityErrorMap.size() == 0) {
			return entityErrorMap;
		}

		return entityErrorMap;
	}

	@Override
	protected void onImportData(IEntity baseEntity, Map<Integer, IEntity> entityMap, boolean bTestPriv,
			boolean bIgnoreError, Map<Integer, EntityError> entityErrorMap, IDataEntityRuntime parentDataEntityRuntime,
			String strParentKey) {

		// 检查初始化
		if (orghashMap==null||orgCodeHashMap==null||hashMap==null) {
			init();
		}

		try {
			boolean isNull = true;
			List<String> pCodeListInSheet = new ArrayList<>();
			DateFormat formatter = new SimpleDateFormat("yyyyMMDD");
			for (Integer i : entityMap.keySet()) {
				IEntity item = entityMap.get(i);
				if (!ObjectUtils.isEmpty(item.get("ORG_CODE"))) {
					pCodeListInSheet.add((String) item.get("ORG_CODE"));
				}
				if (!ObjectUtils.isEmpty(item.get("BASEORGNAME"))) {
					pCodeListInSheet.add((String) item.get("BASEORGNAME"));
				}
			}

			for (Integer i : entityMap.keySet()) {
				IEntity item = entityMap.get(i);
				StringBuilder stringBuilder = new StringBuilder();
				// 组织校验 方便其他地方复用
				stringBuilder = orgVerif(stringBuilder, (BaseOrgDTO) item, pCodeListInSheet, formatter);

				// 校验账套 因其他地方的校验有差异所以拆分开
				stringBuilder = verifSetbook(stringBuilder, (BaseOrgDTO) item,
						DataObject.getStringValue(item.get("ORG_CODE"), ""));

				if (!ObjectUtils.isEmpty(stringBuilder)) {
					isNull = false;
					EntityError entityError = new EntityError();
					Object errInfo = entityErrorMap.get(i);
					if (ObjectUtils.isEmpty(errInfo)) {
						entityError.setErrorInfo(stringBuilder.toString());
					} else {
						entityError.setErrorInfo(errInfo + "" + stringBuilder);
					}
					entityErrorMap.put(i, entityError);
				}
			}

			for (Integer integer : entityErrorMap.keySet()) {
				String errInfo = DataObject.getStringValue(entityErrorMap.get(integer), "");
				int index = errInfo.lastIndexOf("，");
				if (StringUtils.isNotBlank(errInfo) && index != -1) {
					errInfo = errInfo.substring(0, index);
					EntityError entityError = new EntityError();
					entityError.setErrorInfo(errInfo);
					entityErrorMap.put(integer, entityError);
				}
			}

			if (isNull) {
				Vector<IEntity> dataEntities = new Vector<>();
				for (IEntity ie : entityMap.values()) {
					dataEntities.add(ie);
				}
				doSave(dataEntities);
			}
		} catch (Throwable e) {
			log.error("导入失败：" + e);
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), this, e.getMessage());
		}
	}

	/*** 执行doSave操作
 * @param dataEntities 数据内容
 * @return 返回布尔值结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public boolean doSave(Vector<IEntity> dataEntities) throws Throwable {
		String refreshOrg = CoreContextUtil.getContextProperty("refreshOrg", "1");
		String topOrgId = "";
		Set<String> pOrgIdSet = new HashSet<String>();
		for (IEntity item : dataEntities) {
			BaseOrgDTO baseOrg = new BaseOrgDTO();
			item.copyTo(baseOrg);
			String baseCompanyCode4Data = baseOrg.getBaseCompanyCode4Data();
			if (StringUtils.isBlank(topOrgId)) {
				topOrgId = baseOrg.getBaseCompanyId4Data();
			}
			BaseOrgDTO topOrg = hashMap.get(baseCompanyCode4Data);

			String pOrgId = orghashMap.get(baseOrg.getParentCode());

			// 查找上级组织ID
			if (StringUtils.isBlank(pOrgId)) {
				baseOrg.setParentId(getOrgIdByCode(baseOrg.getParentCode()));
			}

			// 查找所属总机构和所属二级分支机构
			if ("1".equals(baseOrg.getIsEITConsolidated())) {
				if (StringUtils.isNotBlank(baseOrg.getHeadOrg()) && hashMap.get(baseOrg.getHeadOrg()) == null) {
					baseOrg.setHeadOrgId(getOrgIdByName(baseOrg.getHeadOrg()));
				}

				if (StringUtils.isNotBlank(baseOrg.getBranchHeadName())
						&& hashMap.get(baseOrg.getBranchHeadName()) == null) {
					baseOrg.setBranchHeadOrgId(getOrgIdByName(baseOrg.getBranchHeadName()));
				}
			}

			baseOrg.setOrgCode(baseOrg.getOrgCode());
			baseOrg.setBaseCompanyId4Data(topOrg.getBaseCompanyId4Data());
			baseOrg.setAttribute10("import");
			baseOrg.setOrgType(StaticDict.OrgType.ITEM_20.getValue());
			if (baseOrg.getIsEnable() == null) {
				baseOrg.setIsEnable(1);
			}
			baseOrgService.save(baseOrg);
			pOrgIdSet.add(baseOrg.getParentId());
		}

		// 刷新当前导入组织所属上级组织下的所有组织的level code
		if ("1".equals(refreshOrg)) {
			for (String pOrgId : pOrgIdSet) {
				baseOrgServiceImplEx.updateLevelCode(pOrgId);
			}
		}
		return true;
	}

	private String getOrgIdByName(String orgName) throws Throwable {
		SearchContextDTO cond = new SearchContextDTO();
		cond.eq(IBaseOrgService.FIELD_BASEORGNAME, orgName);
		List<BaseOrgDTO> orgList = baseOrgService.selectDefault(cond);
		if (!orgList.isEmpty()) {
			BaseOrgDTO pOrg = orgList.get(0);
			return pOrg.getBaseorgid();
		} else {
			log.warn(orgName + "这个组织没找到！");
			return "";
		}
	}

	private String getOrgIdByCode(String orgCode) throws Throwable {
		SearchContextDTO cond = new SearchContextDTO();
		cond.eq(IBaseOrgService.FIELD_ORG_CODE, orgCode);
		List<BaseOrgDTO> orgList = baseOrgService.selectDefault(cond);
		if (!orgList.isEmpty()) {
			BaseOrgDTO pOrg = orgList.get(0);
			return pOrg.getBaseorgid();
		} else {
			log.warn(orgCode + "这个组织没找到！");
			return "";
		}
	}

	/**
	 * 组织校验
	 * 
	 * @param stringBuilder
	 * @param item
	 * @param pCodeListInSheet
	 * @param formatter
	 * @return
	 */
	public StringBuilder orgVerif(StringBuilder stringBuilder, BaseOrgDTO item, List<String> pCodeListInSheet,
			DateFormat formatter) {
		// 校验组织代码必输和重复
		String orgCode = "";
		if (!ObjectUtils.isEmpty(item.get("ORG_CODE"))) {
			orgCode = (String) item.get("ORG_CODE");
			String baseOrg = orghashMap.get(orgCode);
			if (StringUtils.isNotBlank(baseOrg)) {
				stringBuilder.append(orgCode + " 的组织编码已存在，");
			}
		} else {
			stringBuilder.append("组织编码必填，");
		}
		log.info("BASE_COMPANY_CODE_DATA::" + item.get("BASE_COMPANY_CODE_DATA"));
		log.info("BASE_COMPANY_ID_DATA::" + item.get("BASE_COMPANY_ID_DATA"));
		// 校验所属顶级组织是否存在
		if (ObjectUtils.isEmpty(item.get("BASE_COMPANY_CODE_DATA"))
				&& ObjectUtils.isEmpty(item.get("BASE_COMPANY_ID_DATA"))) {
			stringBuilder.append(orgCode + " 的所属顶级组织名称未输入，");
		} else if (!ObjectUtils.isEmpty(item.get("BASE_COMPANY_CODE_DATA"))) {
			if (hashMap.get(item.get("BASE_COMPANY_CODE_DATA")) == null) {
				stringBuilder.append(orgCode + " 的所属顶级组织名称在系统中不存在，");
			} else if (!StaticDict.OrgType.TOPORG.getValue()
					.equals(hashMap.get(item.get("BASE_COMPANY_CODE_DATA")).getOrgType())) {
				stringBuilder.append(orgCode + " 的所属顶级组织名称在系统中不是顶级组织，");
			}
		}
		BaseOrgDTO topOrg = hashMap.get(item.get("BASE_COMPANY_CODE_DATA"));
		if (topOrg != null) {
			if (!StaticDict.OrgType.TOPORG.getValue().equals(topOrg.getOrgType())) {
				stringBuilder.append(orgCode + " 的所属顶级组织的类型不是顶级组织，");
			}
		}

		// 校验上级是否存在
		if (ObjectUtils.isEmpty(item.get("PARENT_CODE"))) {
			stringBuilder.append(orgCode + " 的上级组织编码未输入，");
		} else {
			String pOrgCode = (String) item.get("PARENT_CODE");
			String pOrgId = orghashMap.get(pOrgCode);
			if (ObjectUtils.isEmpty(pOrgId) && !pCodeListInSheet.contains(pOrgCode)) {
				stringBuilder.append(orgCode + " 的上级组织编码在系统中不存在，");
			}
			item.set("PARENT_ID", pOrgId);
		}

		// 校验组织名称必输
		if (item.get("BASEORGNAME") == null) {
			stringBuilder.append(orgCode + " 的组织名称必填，");
		}
		// 校验纳税主体是否存在
		if (ObjectUtils.isEmpty(item.get("TAX_PAYER_ID")) && !ObjectUtils.isEmpty(item.get("TAX_PAYER_NAME"))) {
			stringBuilder.append(orgCode + " 的关联纳税主体名称在系统中不存在，");
		}

		// 校验启用日期
		if (!ObjectUtils.isEmpty(item.getStartDate())) {
			try {
				formatter.parse(formatter.format(item.getStartDate()));
			} catch (Exception e) {
				stringBuilder.append(orgCode + " 的启用日期不符合日期格式（YYYYMMDD），" + item.get("START_DATE"));
			}
		} else {
			stringBuilder.append(orgCode + " 的启用日期必填，");
		}
		// 校验停用日期
		if (!ObjectUtils.isEmpty(item.getDeactivateDate())) {
			try {
				formatter.parse(formatter.format(item.getDeactivateDate()));
			} catch (Exception e) {
				stringBuilder.append(orgCode + " 的停用日期不符合日期格式（YYYYMMDD），" + item.get("DEACTIVATE_DATE") + "，");
			}
		}
		// 企业所得税相关校验
		if (item.get("IS_EIT_CONSOLIDATED") != null && ("1".equals(item.get("IS_EIT_CONSOLIDATED")))) {
			if (ObjectUtils.isEmpty(item.get("EIT_COMPANY_TYPE"))) {
				stringBuilder.append(orgCode + " 的企业所得税机构类型未填或格式不对，");
			} else if (!ObjectUtils.isEmpty(item.get("EIT_COMPANY_TYPE"))) {
				String eitCompanyType = (String) item.get("EIT_COMPANY_TYPE");
				if (eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_10.getValue())
						|| eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_50.getValue())) {
					if (!ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("HEAD_ORG"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“总机构”或者“总机构具有主体生产经营职能的部门”，所属总机构无需填写，");
					}
					if (!ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID"))
							&& !ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“总机构”或者“总机构具有主体生产经营职能的部门”，所属二级机构无需填写，");
					}
				} else if (eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_30.getValue())) {
					if (!ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID"))
							&& !ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“二级分支机构”，所属二级机构无需填写，");
					}
					if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && ObjectUtils.isEmpty(item.get("HEAD_ORG"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“二级分支机构”，所属总机构未输入，");
					} else if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID"))
							&& !ObjectUtils.isEmpty(item.get("HEAD_ORG"))
							&& !pCodeListInSheet.contains(item.get("HEAD_ORG"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“二级分支机构”，所属总机构在系统中不存在，");
					}
				} else if (eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_40.getValue())) {
					if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && ObjectUtils.isEmpty(item.get("HEAD_ORG"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“三级及以下分支机构”，所属总机构未输入，");
					} else if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID"))
							&& !ObjectUtils.isEmpty(item.get("HEAD_ORG"))
							&& !pCodeListInSheet.contains(item.get("HEAD_ORG"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“三级及以下分支机构”，所属总机构在系统中不存在，");
					}
					if (ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID"))
							&& ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“三级及以下分支机构”，所属二级机构未输入，");
					} else if (ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID"))
							&& !ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))
							&& !pCodeListInSheet.contains(item.get("BRANCH_HEAD_NAME"))) {
						stringBuilder.append(orgCode + " 的企业所得税机构类型为“三级及以下分支机构”，所属二级机构在系统中不存在，");
					}
				}
			}

			// 校验设立时间
			if (ObjectUtils.isEmpty(item.getSetupDate())) {
				stringBuilder.append(orgCode + " 的设立时间必填，");
			} else {
				try {
					formatter.parse(formatter.format(item.getSetupDate()));
				} catch (Exception e) {
					stringBuilder.append(orgCode + " 的设立时间不符合日期格式（YYYYMMDD），" + item.get("SETUP_DATE") + "，");
				}
			}
		} else if (item.get("IS_EIT_CONSOLIDATED") == null) {
			stringBuilder.append(orgCode + " 的是否企业所得税汇总缴纳企业未填或格式不对，");
		}
		return stringBuilder;
	}

	/**
	 * 校验账套
	 *
	 * @return
	 */
	public StringBuilder verifSetbook(StringBuilder stringBuilder, BaseOrgDTO item, String orgCode) {
		if (ObjectUtils.isEmpty(item.get("SET_BOOKS_ID")) && ObjectUtils.isEmpty(item.get("SET_BOOK_CODE"))) {
			stringBuilder.append(orgCode + " 的账套编码未输入，");
		} else if (ObjectUtils.isEmpty(item.get("SET_BOOKS_ID")) && !ObjectUtils.isEmpty(item.get("SET_BOOK_CODE"))) {
			stringBuilder.append(orgCode + " 的账套编码在系统中不存在，");
		}
		return stringBuilder;
	}

	/*** 执行fired操作
 * @param event 参数
 * @return 返回ServiceResponse类型的对象
 */
	@Override
	public ServiceResponse fired(CoreContextInitedEvent event) {
		//init();
		return new ServiceResponse<>();
	}

	protected void init() {
		SearchContextDTO selectCond = new SearchContextDTO();
		try {
			List<BaseOrgDTO> select = SpringContextHolder.getBean(IBaseOrgService.class).selectDefault(selectCond);
			hashMap = new HashMap<>();
			orghashMap = new HashMap<>();
			orgCodeHashMap = new HashMap<>();
			for (BaseOrgDTO baseOrg : select) {
				hashMap.put(baseOrg.getBaseorgname(), baseOrg);
				orghashMap.put(baseOrg.getOrgCode(), baseOrg.getBaseorgid());
				orgCodeHashMap.put(baseOrg.getOrgCode(), baseOrg);
			}
		} catch (Throwable e) {
			log.error(e.getMessage());
		}
	}

	@Override
	protected void onInit() throws Exception {
		init();
		super.onInit();
	}	
}