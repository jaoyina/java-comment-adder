package com.deloitte.tms.base.core.extensions.service.usr;


import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.common.dto.CodeItemDTO;
import com.deloitte.tms.base.core.common.dto.CodeListDTO;
import com.deloitte.tms.base.core.common.dto.MsgAccountDTO;
import com.deloitte.tms.base.core.common.dto.MsgTemplateDTO;
import com.deloitte.tms.base.core.common.service.ICodeItemService;
import com.deloitte.tms.base.core.common.service.ICodeListService;
import com.deloitte.tms.base.core.common.service.IMsgAccountService;
import com.deloitte.tms.base.core.common.service.IMsgTemplateService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.service.dto.EndPointDef;
import com.deloitte.tms.base.core.util.BaseBusinessHelper;
import com.deloitte.tms.base.core.util.CodeListUtils;
import com.deloitte.tms.base.core.util.RouteParser;
import com.deloitte.tms.base.srv.rest.RestResult;
import com.deloitte.tms.base.srv.rest.RestServiceHeaders;
import com.deloitte.tms.base.srv.rest.util.RestServiceHelper;
import com.deloitte.tms.base.srv.util.JSONHelper;
import com.deloitte.tms.core.exception.TmsApplicationException;
import io.netty.util.internal.StringUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BaseRestfulService {

	private Logger log = LoggerFactory.getLogger(BaseRestfulService.class);

	/*** 执行userAuth操作
 * @throws Exception 当发生相关错误时抛出
 */
	public void userAuth() throws Exception{

	}

	/**
	 *
	 * @param systemCode
	 * @return
	 * @throws Exception
	 */
	public RestResult getSubSystemInfo(String systemCode) throws Throwable{
		RestResult restResult = new RestResult();
		IBaseSubSystemService subSystemService = SpringContextHolder.getBean(IBaseSubSystemService.class);
		SearchContextDTO selectCond = new SearchContextDTO();
		selectCond.eq(subSystemService.FIELD_SUB_SYS_CODE, systemCode.trim());
		List<BaseSubSystemDTO> subSystems = subSystemService.selectDefault(selectCond);
		if (subSystems.size()>0){
			restResult.setResultList(subSystems);
		}else {
			throw new TmsApplicationException("不存在名为["+systemCode+"]的子系统");
		}
		return restResult;
	}

	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult getMsgTemplateInfo(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			MsgTemplateDTO temp = new MsgTemplateDTO();
			temp.setSubject("通知消息");
			temp.setContent("获取消息模板时参数缺失，没有获取到对应的消息模板。");
			restResult.setResultList(temp);
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		String bizProcessCode = jsonHelper.getString("bizProcessCode");
		String msgAccountId = jsonHelper.getString("msgAccountId");
		String orgId = jsonHelper.getString("orgId");

		//检查必须的参数
		if(StringUtil.isNullOrEmpty(bizProcessCode)){
			MsgTemplateDTO temp = new MsgTemplateDTO();
			temp.setSubject("通知消息");
			temp.setContent("获取消息模板时参数缺失，没有获取到对应的消息模板。");
			restResult.setResultList(temp);
			return restResult;
		}
		IBaseMsgTempRelService relService = SpringContextHolder.getBean(IBaseMsgTempRelService.class);
		IMsgTemplateService msgTemplateService = SpringContextHolder.getBean(IMsgTemplateService.class);
		if(!StringUtil.isNullOrEmpty(orgId)&&!"*".equals(orgId)) {
			// 重写优先级为 组织优先，其次纳税主体，其次全局
			SearchContextDTO sc;
			List<BaseMsgTempRelDTO> rels ;

			// 获取组织信息
			IBaseOrgService baseOrgService = SpringContextHolder.getBean(IBaseOrgService.class);
			sc = new SearchContextDTO();

			sc.eq(baseOrgService.FIELD_BASEORGID, orgId);
			List<BaseOrgDTO> select = baseOrgService.selectDefault(sc);
			if (!select.isEmpty()) {
				BaseOrgDTO org = select.get(0);

				// 组织
				sc = new SearchContextDTO();
				sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
				sc.eq(relService.FIELD_ORG_ID_DATA, orgId);
				sc.eq(relService.FIELD_ADAPT_ORG_TAXPAYER, StaticDict.MsgRelAdapt.ORG.getValue());
				if(!StringUtil.isNullOrEmpty(msgAccountId)){
					sc.eq(relService.FIELD_MSGACCOUNTID, msgAccountId);
				}
				rels = relService.selectDefault(sc);
				if(!rels.isEmpty()) {
					restResult.setResultList(taxPayerMsgTmpRel(rels.get(0)));
				}else {
					// 纳税主体
					sc = new SearchContextDTO();
					sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
					sc.eq(relService.FIELD_TAX_PAYER_ID, org.getTax_payer_id());
					sc.eq(relService.FIELD_ADAPT_ORG_TAXPAYER, StaticDict.MsgRelAdapt.TAXPAYER.getValue());
					if(!StringUtil.isNullOrEmpty(msgAccountId)){
						sc.eq(relService.FIELD_MSGACCOUNTID, msgAccountId);
					}
					rels = relService.selectDefault(sc);
					if(!rels.isEmpty()) {
						restResult.setResultList(taxPayerMsgTmpRel(rels.get(0)));
					}else {
						// 全局
						sc = new SearchContextDTO();
						sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
						sc.eq(relService.FIELD_ADAPT_ORG_TAXPAYER, StaticDict.MsgRelAdapt.ALL.getValue());
						if(!StringUtil.isNullOrEmpty(msgAccountId)){
							sc.eq(relService.FIELD_MSGACCOUNTID, msgAccountId);
						}
						rels = relService.selectDefault(sc);
						if(!rels.isEmpty()) {
							restResult.setResultList(taxPayerMsgTmpRel(rels.get(0)));
						} else {
							sc = new SearchContextDTO();
							sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
							sc.nvl(relService.FIELD_ADAPT_ORG_TAXPAYER);
							if(!StringUtil.isNullOrEmpty(msgAccountId)){
								sc.eq(relService.FIELD_MSGACCOUNTID, msgAccountId);
							}
							if(!rels.isEmpty()) {
								restResult.setResultList(taxPayerMsgTmpRel(rels.get(0)));
							} else if(!StringUtil.isNullOrEmpty(msgAccountId)){
								//如果刚刚是用业务模块编码+消息账户ID查询没有查询到模板的话，就再只用业务模块编码查询尝试一下
								sc = new SearchContextDTO();
								sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
								sc.nvl(relService.FIELD_MSGACCOUNTID);

//								sc.nvl(relService.FIELD_ADAPT_ORG_TAXPAYER);

								rels = relService.selectDefault(sc);
								if(rels != null && rels.size() > 0){
									restResult.setResultList(msgTemplateService.get(rels.get(0).getMsgTemplateId()));
								}else{
									//仍然没有查到
									MsgTemplateDTO temp = new MsgTemplateDTO();
									temp.setSubject("通知消息");
									temp.setContent("业务模块编码 [" + bizProcessCode + "] 中针对账户ID[" + msgAccountId + "] 没有设置对应的消息模板。");
									restResult.setResultList(temp);
								}
							} else {
								MsgTemplateDTO temp = new MsgTemplateDTO();
								temp.setSubject("通知消息");
								temp.setContent("组织编码[" + orgId + "] 没有找到["+bizProcessCode+"]对应的模板信息。");
								restResult.setResultList(temp);
							}
						}
					}
				}
			} else {
				MsgTemplateDTO temp = new MsgTemplateDTO();
				temp.setSubject("通知消息");
				temp.setContent("组织编码[" + orgId + "] 没有找到对应的组织信息。");
				restResult.setResultList(temp);
			}
		}else {
			// 只找全局
			SearchContextDTO sc = new SearchContextDTO();
			sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
			sc.eq(relService.FIELD_ADAPT_ORG_TAXPAYER, StaticDict.MsgRelAdapt.ALL.getValue());
			if(!StringUtil.isNullOrEmpty(msgAccountId)){
				sc.eq(relService.FIELD_MSGACCOUNTID, msgAccountId);
			}
			List<BaseMsgTempRelDTO> rels = relService.selectDefault(sc);
			if(!rels.isEmpty()) {
				restResult.setResultList(taxPayerMsgTmpRel(rels.get(0)));
			} else {
				sc = new SearchContextDTO();
				sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
				sc.nvl(relService.FIELD_ADAPT_ORG_TAXPAYER);
				if(!StringUtil.isNullOrEmpty(msgAccountId)){
					sc.eq(relService.FIELD_MSGACCOUNTID, msgAccountId);
				}
				if(!rels.isEmpty()) {
					restResult.setResultList(taxPayerMsgTmpRel(rels.get(0)));
				} else if(!StringUtil.isNullOrEmpty(msgAccountId)){
					//如果刚刚是用业务模块编码+消息账户ID查询没有查询到模板的话，就再只用业务模块编码查询尝试一下
					sc = new SearchContextDTO();
					sc.eq(relService.FIELD_BIZ_PROCESS_CODE, bizProcessCode);
					sc.nvl(relService.FIELD_MSGACCOUNTID);

//								sc.nvl(relService.FIELD_ADAPT_ORG_TAXPAYER);

					rels = relService.selectDefault(sc);
					if(rels != null && rels.size() > 0){
						restResult.setResultList(msgTemplateService.get(rels.get(0).getMsgTemplateId()));
					}else{
						//仍然没有查到
						MsgTemplateDTO temp = new MsgTemplateDTO();
						temp.setSubject("通知消息");
						temp.setContent("业务模块编码 [" + bizProcessCode + "] 中针对账户ID[" + msgAccountId + "] 没有设置对应的消息模板。");
						restResult.setResultList(temp);
					}
				} else {
					MsgTemplateDTO temp = new MsgTemplateDTO();
					temp.setSubject("通知消息");
					temp.setContent("没有找到["+bizProcessCode+"]对应的模板信息。");
					restResult.setResultList(temp);
				}
			}
		}
		return restResult;
	}

	/*** 执行taxPayerMsgTmpRel操作
 * @param baseOrgMsgTempRel 参数
 * @return 返回BaseMsgTempRelDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public BaseMsgTempRelDTO taxPayerMsgTmpRel(BaseMsgTempRelDTO baseOrgMsgTempRel) throws Throwable{

		if (StringUtils.isNotBlank(baseOrgMsgTempRel.getMsgTemplateId())) {
			IMsgTemplateService msgTemplateService = SpringContextHolder.getBean(IMsgTemplateService.class);
			MsgTemplateDTO msgTemplateDTO = (MsgTemplateDTO) msgTemplateService.getDataEntityRuntime().createEntity();
			msgTemplateDTO.setMsgTemplateId(baseOrgMsgTempRel.getMsgTemplateId());
			msgTemplateService.get(msgTemplateDTO, true);
			baseOrgMsgTempRel.set("msgTemplateIdRel", msgTemplateDTO);
		}

		if (StringUtils.isNotBlank(baseOrgMsgTempRel.getTax_payer_id())) {
			IBaseTaxPayerService baseTaxPayerService = SpringContextHolder.getBean(IBaseTaxPayerService.class);
			BaseTaxPayerDTO taxpayermsgtmprel = (BaseTaxPayerDTO) baseTaxPayerService.getDataEntityRuntime().createEntity();
			taxpayermsgtmprel.setBase_tax_payerid(baseOrgMsgTempRel.getTax_payer_id());
			baseTaxPayerService.get(taxpayermsgtmprel, true);
			baseOrgMsgTempRel.set("taxPayerMsgTmpRel", taxpayermsgtmprel);
		}

		if (StringUtils.isNotBlank(baseOrgMsgTempRel.getMsgAccountId())) {
			IMsgAccountService msgAccountService = SpringContextHolder.getBean(IMsgAccountService.class);
			MsgAccountDTO msgaccountidrel = (MsgAccountDTO) msgAccountService.getDataEntityRuntime().createEntity();
			msgaccountidrel.setMsgAccountId(baseOrgMsgTempRel.getMsgAccountId());
			msgAccountService.get(msgaccountidrel, true);
			baseOrgMsgTempRel.set("msgAccountIdRel", msgaccountidrel);
		}
		return baseOrgMsgTempRel;
	}


	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult getMsgTemplateInfoById(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			MsgTemplateDTO temp = new MsgTemplateDTO();
			temp.setSubject("通知消息");
			temp.setContent("获取消息模板时参数缺失，没有获取到对应的消息模板。");
			temp.setContentType(StaticDict.MsgContentType.TEXT.getValue());
			restResult.setResultList(temp);
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		String templateId = jsonHelper.getString("templateId");
		String sourceSystemCode = baseRestServiceHeaders.getSourceSystemCode();

		//检查必须的参数
		if(StringUtil.isNullOrEmpty(templateId)){
			MsgTemplateDTO temp = new MsgTemplateDTO();
			temp.setSubject("通知消息");
			temp.setContent("获取消息模板时参数缺失，没有获取到对应的消息模板。");
			temp.setContentType(StaticDict.MsgContentType.TEXT.getValue());
			restResult.setResultList(temp);
			return restResult;
		}

		//查询
		IMsgTemplateService templateService = SpringContextHolder.getBean(IMsgTemplateService.class);
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(templateService.FIELD_MSGTEMPLATEID, templateId);
		if(!StringUtil.isNullOrEmpty(sourceSystemCode)){
			sc.eq(templateService.FIELD_RESERVER3, sourceSystemCode); //子系统编码
		}

		//检查查询结果，构造返回值
		List<MsgTemplateDTO> templates = templateService.selectDefault(sc);
		if(templates != null && templates.size() > 0){
			restResult.setResultList(templates.get(0));
		}else{
			//没有查到
			MsgTemplateDTO temp = new MsgTemplateDTO();
			temp.setSubject("通知消息");
			temp.setContent("没有Id为 [" + templateId + "] 的消息模板。");
			temp.setContentType(StaticDict.MsgContentType.TEXT.getValue());
			restResult.setResultList(temp);
		}
		return restResult;
	}

	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult putMsgTemplateInfo(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			//不返回错误，只忽略本次执行
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		String templates = jsonHelper.getString("templates");
//		String sourceSystemIp = paramJson.has("sub_sys_ip") ? paramJson.getString("sub_sys_ip") : null;
//		String sourceSystemPort = paramJson.has("sub_sys_port") ? paramJson.getString("sub_sys_port") : null;
		String sourceSystemCode = baseRestServiceHeaders.getSourceSystemCode();

		//检查必须的参数
		if(StringUtil.isNullOrEmpty(templates)){
			//不返回错误，只忽略本次执行
			return restResult;
		}

//		//先根据ip和端口查找子系统节点，确定子系统Id
		SearchContextDTO sc;
//		BaseSubSystem sys = null;
//		String sysId = null;
//		if(!StringUtil.isNullOrEmpty(sourceSystemCode)){
//			BaseSubSystemNodeService nodeService = (BaseSubSystemNodeService) ServiceGlobal.getService(BaseSubSystemNodeService.class);
//			BaseSubSystemService sysService = (BaseSubSystemService) ServiceGlobal.getService(BaseSubSystemService.class);
//
//			//先查找子系统节点
//			sc = new SearchContextDTO();
//			sc.eq()(BaseSubSystemNode.FIELD_IPADDRESS, sourceSystemIp);
//			sc.eq()(BaseSubSystemNode.FIELD_PORT, sourceSystemPort);
//			List<BaseSubSystemNode> nodeList = nodeService.select(sc);
//
//			if(nodeList != null && nodeList.size() > 0){
//				for(BaseSubSystemNode node : nodeList){
//
//					//再查找子系统
//					sys = new BaseSubSystem();
//					sys.setBaseSubSystemId(node.getBase_sub_system_id());
//
//					if(sysService.get(sys, true) && sourceSystemCode.equalsIgnoreCase(sys.getSub_sys_code())){
//						//找到匹配的子系统Id
//						sysId = sys.getBaseSubSystemId();
//						break;
//					}
//				}
//			}
//		}

		//传入的所有模板
		JSONArray templateList = RestServiceHelper.parseToJSONArray(templates);
		if(templateList == null || templateList.length() == 0){
			//不返回错误，只忽略本次执行
			return restResult;
		}
		JSONObject singleTemplate;
		String singleTemplateId, singleTemplateSubject, singleTemplateContent, singleTemplateContentType;

		IMsgTemplateService templateService = SpringContextHolder.getBean(IMsgTemplateService.class);
		List<MsgTemplateDTO> existTemplates;
        MsgTemplateDTO createTemplate;

		for(int x = 0; x < templateList.length(); x++){
			singleTemplate = templateList.getJSONObject(x);
			jsonHelper = new JSONHelper(singleTemplate);

			singleTemplateId = jsonHelper.getString("msgtemplateid");
			singleTemplateSubject = jsonHelper.getString("msgtemplatename", "标题");
			singleTemplateContent = jsonHelper.getString("content", "内容");
//			singleTemplateContentType = MsgContentTypeCodeListModel.TEXT;
			singleTemplateContentType = jsonHelper.getString("contenttype", StaticDict.MsgContentType.TEXT.getValue());

			if(!StringUtil.isNullOrEmpty(singleTemplateId)){

				//校验模板
				sc = new SearchContextDTO();
				sc.eq(templateService.FIELD_MSGTEMPLATEID, singleTemplateId);
				if(!StringUtil.isNullOrEmpty(sourceSystemCode)){
					sc.eq(templateService.FIELD_RESERVER3, sourceSystemCode);
				}
				existTemplates = templateService.selectDefault(sc);

				if(existTemplates != null && existTemplates.size() > 0){
					//如果模板在平台已经存在，则跳过（不能执行更新操作，否则平台这边维护好的消息模板内容总是会被覆盖掉）
					log.warn("由于消息模板{id:" + singleTemplateId + ", sysCode:" + sourceSystemCode + "}已经在平台系统存在，忽略本次同步。");
					continue;
				}else{
					//不存在则创建
					createTemplate = new MsgTemplateDTO();
					createTemplate.setMsgTemplateId(singleTemplateId);
					createTemplate.setMsgTemplateName(singleTemplateSubject);
					createTemplate.setSubject(singleTemplateSubject);
					createTemplate.setContent(singleTemplateContent);
					createTemplate.setContentType(singleTemplateContentType);
					createTemplate.setMailGroupSend(0); //默认不支持组邮件
//					createTemplate.setEnable(1);
					if(!StringUtil.isNullOrEmpty(sourceSystemCode)){
						createTemplate.setReserver3(sourceSystemCode);
					}
//					if(!StringUtil.isNullOrEmpty(sysId)){
//						createTemplate.setReserver(sysId);
//						createTemplate.setReserver2(sys.getBase_sub_systemname());
//					}
					templateService.create(createTemplate);
					log.info("消息模板{id:" + singleTemplateId + ", sysCode:" + sourceSystemCode + "}同步到平台系统。");
				}
			}
		}

		return restResult;
	}

	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult getMappingCodeBySourceCodeListIdAndTargetSysCode(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("传入的参数缺少[原系统编码]、[原代码表ID]、[原代码项值]、[目标系统编码]");
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		String sourceSysCode = jsonHelper.getString("sourceSysCode");
		String sourceCodeListId = jsonHelper.getString("sourceCodeListId");
		String sourceCodeItemValue = jsonHelper.getString("sourceCodeItemValue");
		String targetSysCode = jsonHelper.getString("targetSysCode");

		//检查必须的参数
		if(StringUtil.isNullOrEmpty(sourceSysCode) ||
				StringUtil.isNullOrEmpty(sourceCodeListId) ||
				StringUtil.isNullOrEmpty(sourceCodeItemValue) ||
				StringUtil.isNullOrEmpty(targetSysCode)){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("传入的参数缺少[原系统编码]、[原代码表ID]、[原代码项值]、[目标系统编码]");
			return restResult;
		}

		//找CodeList
		CodeListDTO sourceCodeList = getCodeListBySystemCodeAndId(sourceCodeListId, sourceSysCode);
		if(sourceCodeList == null){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("没有找到匹配的代码项");
			return restResult;
		}

		//找CodeItem
		CodeItemDTO sourceCodeItem = CodeListUtils.isValidCode(sourceCodeItemValue, sourceCodeList.getCodeListId());
		if(sourceCodeItem == null){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("没有找到匹配的代码项");
			return restResult;
		}

		//找匹配的目标系统的CodeItem
		CodeItemDTO targetCodeItem =
				BaseBusinessHelper.getMappingCodeItemBySourceCodeItemIdAndTargetSysCode(
						sourceCodeItem.getCodeItemId(),
						targetSysCode);
		if(targetCodeItem == null){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("没有找到匹配的代码项");
			return restResult;
		}

		//设定返回值
		restResult.setResultList(targetCodeItem);
		return restResult;
	}

	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult getMappingCodeBySourceCodeItemAndTargetCodeListId(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("传入的参数缺少[原系统编码]、[原代码项值]、[目标系统编码]、[目标代码表ID]");
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		String sourceSysCode = jsonHelper.getString("sourceSysCode");
		String sourceCodeItemValue = jsonHelper.getString("sourceCodeItemValue");
		String targetSysCode = jsonHelper.getString("targetSysCode");
		String targetCodeListId = jsonHelper.getString("targetCodeListId");

		//检查必须的参数
		if(StringUtil.isNullOrEmpty(sourceSysCode) ||
				StringUtil.isNullOrEmpty(sourceCodeItemValue) ||
				StringUtil.isNullOrEmpty(targetSysCode) ||
				StringUtil.isNullOrEmpty(targetCodeListId)){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("传入的参数缺少[原系统编码]、[原代码项值]、[目标系统编码]、[目标代码表ID]");
			return restResult;
		}

		//这个方法因为一开始无法确定原系统代码表，需要进行反向查找
		//找目标系统CodeList
		CodeListDTO targetCodeList = getCodeListBySystemCodeAndId(targetCodeListId, targetSysCode);
		if(targetCodeList == null){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("没有找到匹配的代码项");
			return restResult;
		}

		//找目标系统该代码表的所有CodeItem
		List<CodeItemDTO> targetCodeItems = CodeListUtils.getCodeItems(targetCodeList.getCodeListId());
		if(targetCodeItems == null || targetCodeItems.size() == 0){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("没有找到匹配的代码项");
			return restResult;
		}

		//根据上面获得的目标CodeItem，逐个查找其匹配的原系统的CodeItem
		CodeItemDTO mapSrcCodeItem = null;
		boolean found = false;
		for(CodeItemDTO tgtCi : targetCodeItems){
			mapSrcCodeItem =
					BaseBusinessHelper.getMappingCodeItemBySourceCodeItemIdAndTargetSysCode(
							tgtCi.getCodeItemId(),
							sourceSysCode);

			//并且找到的原系统的CodeItem是跟传入参数一致的话，说明当前循环的目标CodeItem是需要返回的代码项
			if(mapSrcCodeItem != null && sourceCodeItemValue.equals(mapSrcCodeItem.getCodeItemValue())){
				found = true;
				break;
			}
		}
		if(!found){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("没有找到匹配的代码项");
			return restResult;
		}

		//设定返回值
		restResult.setResultList(mapSrcCodeItem);
		return restResult;
	}

	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult putInfMethodInvokeMonitorInfo(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			//不返回错误，只忽略本次执行
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		String reqHSourceSystemCode = jsonHelper.getString("reqHSourceSystemCode");
		String reqHTargetServiceCode = jsonHelper.getString("reqHTargetServiceCode");
		String reqHTargetServiceVersion = jsonHelper.getString("reqHTargetServiceVersion");
		String reqHBusinessValue = jsonHelper.getString("reqHBusinessValue");
		String reqHResultCode = jsonHelper.getString("reqHResultCode");
		String reqHUsername = jsonHelper.getString("reqHUsername");
		String reqMessage = jsonHelper.getString("reqMessage");
		String respMessage = jsonHelper.getString("respMessage");
		String serviceType = jsonHelper.getString("serviceType");

		//将监控信息写入数据库
		IBaseInfMethodMonService methodMonService = SpringContextHolder.getBean(IBaseInfMethodMonService.class);
		BaseInfMethodMonDTO mon = new BaseInfMethodMonDTO();
		mon.setReqHSourceSystemCode(reqHSourceSystemCode);
		mon.setReqHTargetServiceCode(reqHTargetServiceCode);
		mon.setReqHTargetServiceVersion(reqHTargetServiceVersion);
		mon.setReqHBusinessValue(reqHBusinessValue);
		mon.setReqHResultCode(reqHResultCode);
		mon.setReqHUsername(reqHUsername);
		mon.setReqMessage(reqMessage);
		mon.setRepMessage(respMessage);
		mon.setServiceType(serviceType);
		methodMonService.create(mon);

		return restResult;
	}

	/**
	 *
	 * @param baseRestServiceHeaders
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult putAllCodeInfo(RestServiceHeaders baseRestServiceHeaders, String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			//不返回错误，只忽略本次执行
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		//全部代码表
		String allCodeLists = jsonHelper.getString("allCodeLists");
		//全部代码项
		String allCodeItems = jsonHelper.getString("allCodeItems");

		if(!StringUtil.isNullOrEmpty(allCodeLists)){

			//先保存代码表
			JSONArray allCodeListsArray = RestServiceHelper.parseToJSONArray(allCodeLists);
			JSONObject listJson;
			CodeListDTO listEntity;
			String listId;
			Set<String> cachedAllCodeListIds = new HashSet<String>();

			ICodeListService listService = SpringContextHolder.getBean(ICodeListService.class);
			String key;
			for(int i = 0; i < allCodeListsArray.length(); i++){
				listJson = allCodeListsArray.getJSONObject(i);
				log.debug(listJson.toString());

				jsonHelper = new JSONHelper(listJson, JSONHelper.KEY_LOWERCASE);

				key = listService.FIELD_CODELISTID.toLowerCase();
				listId = jsonHelper.getString(key);

				//缓存代码表标识
				if(cachedAllCodeListIds.contains(listId)){
					continue;
				}
				cachedAllCodeListIds.add(listId);

				listEntity = new CodeListDTO();
				//代码表标识
				listEntity.setCodeListId(listId);
				//代码表名称
				key = listService.FIELD_CODELISTNAME.toLowerCase();
				listEntity.setCodeListName(jsonHelper.getString(key));
				//是否是静态代码表
				key = listService.FIELD_RESERVER.toLowerCase();
				listEntity.setReserver(jsonHelper.getString(key));
				//代码表所属系统编码
				key = listService.FIELD_RESERVER2.toLowerCase();
				listEntity.setReserver2(jsonHelper.getString(key));
				//是否是外围系统代码表
				key = listService.FIELD_RESERVER3.toLowerCase();
				listEntity.setReserver3(jsonHelper.getString(key));
				//值分割符号
				key = listService.FIELD_VALUESEPERATOR.toLowerCase();
				listEntity.setValueSeperator(jsonHelper.getString(key));
				//代码表版本
				key = listService.FIELD_CLVERSION.toLowerCase();
				listEntity.setCLVersion(jsonHelper.getInteger(key));
				//系统数据
				key = listService.FIELD_ISSYSTEM.toLowerCase();
				listEntity.setIsSystem(jsonHelper.getInteger(key));

				//有则更新，无则新建
				listService.save(listEntity);
			}

			//再保存代码项
			JSONArray allCodeItemsArray = RestServiceHelper.parseToJSONArray(allCodeItems);
			JSONObject itemJson;
			CodeItemDTO itemEntity;

			ICodeItemService itemService = SpringContextHolder.getBean(ICodeItemService.class);
			for(int i = 0; i < allCodeItemsArray.length(); i++){
				itemJson = allCodeItemsArray.getJSONObject(i);
				log.debug(itemJson.toString());

				jsonHelper = new JSONHelper(itemJson, JSONHelper.KEY_LOWERCASE);

				key = itemService.FIELD_CODELISTID.toLowerCase();
				listId = jsonHelper.getString(key);

				//校验代码表标识
				if(!cachedAllCodeListIds.contains(listId)){
					continue;
				}

				itemEntity = new CodeItemDTO();
				//代码表标识
				itemEntity.setCodeListId(listId);
				//代码项标识（静态代码表的代码项标识会为空，用代码表ID+codeitemvalue补齐）
				key = itemService.FIELD_CODEITEMID.toLowerCase();
				itemEntity.setCodeItemId(jsonHelper.getString(key));
				//代码项名称
				key = itemService.FIELD_CODEITEMNAME.toLowerCase();
				itemEntity.setCodeItemName(jsonHelper.getString(key));
				//代码项值
				key = itemService.FIELD_CODEITEMVALUE.toLowerCase();
				itemEntity.setCodeItemValue(jsonHelper.getString(key));
				//代码项备注
				key = itemService.FIELD_MEMO.toLowerCase();
				itemEntity.setMemo(jsonHelper.getString(key));
				//父代码项标识
				key = itemService.FIELD_PCODEITEMID.toLowerCase();
				itemEntity.setPCodeItemId(jsonHelper.getString(key));

				//有则更新，无则新建
				try{
					itemService.save(itemEntity);
				}catch(Exception e){
					log.error(itemJson.toString(), e);
					continue;
				}

			}
		}

		return restResult;
	}


	/**
	 *
	 * @param requestBodyString
	 * @param requestBodyString
	 * @return
	 * @throws Exception
	 */
	public RestResult getFileTransferRoutePathInfoByBizCode(String requestBodyString) throws Throwable{
		RestResult restResult = new RestResult();

		//检查处理传入的参数
		if(StringUtil.isNullOrEmpty(requestBodyString)){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("传入的参数缺少[业务模块编码]");
			return restResult;
		}

		JSONObject paramJson = RestServiceHelper.parseToJSONObject(requestBodyString);
		JSONHelper jsonHelper = new JSONHelper(paramJson);
		//业务模块编码
		String bizCode = jsonHelper.getString("bizCode");
		//源地址/目标地址
		String srcOrDest = jsonHelper.getString("srcOrDest");
		//输出文件夹/输入文件夹
		String inOrOut = jsonHelper.getString("inOrOut");

		//检查必须的参数
		if(StringUtil.isNullOrEmpty(bizCode)){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("传入的参数缺少[业务模块编码]");
			return restResult;
		}

		//查询
		IBaseFileTransferRouteService routeService = SpringContextHolder.getBean(IBaseFileTransferRouteService.class);
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(routeService.FIELD_BIZ_PROCESS_CODE, bizCode);
		List<BaseFileTransferRouteDTO> routes = routeService.selectDefault(sc);

		if(routes == null || routes.size() == 0){
			restResult.setCodeIntValue(HttpStatus.BAD_REQUEST.value());
			restResult.setMessage("不存在[" + bizCode + "]对应的路由配置。");
			return restResult;
		}

		Map<String, List<EndPointDef>> addressList = new HashMap<>();
		//源输出目录
		addressList.put("SRC_OUT", new ArrayList<>());
		//源输入目录
		addressList.put("SRC_IN", new ArrayList<>());
		//目标输出目录
		addressList.put("DEST_OUT", new ArrayList<>());
		//目标输入目录
		addressList.put("DEST_IN", new ArrayList<>());

		EndPointDef ept;
		for(BaseFileTransferRouteDTO route : routes){

			//源输出目录
			if(!StringUtil.isNullOrEmpty(route.getSrcFolderOut())){
				ept = RouteParser.packEndPoint(
						route.getSrcAddrType(), route.getSrcFtpId(), route.getSrcFolderOut());

				if(ept != null){
					if(!RouteParser.checkEndPointAlreadyExisted(addressList.get("SRC_OUT"), ept)){
						addressList.get("SRC_OUT").add(ept);
					}
				}
			}

			//源输入目录
			if(!StringUtil.isNullOrEmpty(route.getSrcFolderIn())){
				ept = RouteParser.packEndPoint(
						route.getSrcAddrType(), route.getSrcFtpId(), route.getSrcFolderIn());

				if(ept != null){
					if(!RouteParser.checkEndPointAlreadyExisted(addressList.get("SRC_IN"), ept)){
						addressList.get("SRC_IN").add(ept);
					}
				}
			}

			//目标输出目录
			if(!StringUtil.isNullOrEmpty(route.getDestFolderOut())){
				ept = RouteParser.packEndPoint(
						route.getDestAddrType(), route.getDestFtpId(), route.getDestFolderOut());

				if(ept != null){
					if(!RouteParser.checkEndPointAlreadyExisted(addressList.get("DEST_OUT"), ept)){
						addressList.get("DEST_OUT").add(ept);
					}
				}
			}

			//目标输入目录
			if(!StringUtil.isNullOrEmpty(route.getDestFolderIn())){
				ept = RouteParser.packEndPoint(
						route.getDestAddrType(), route.getDestFtpId(), route.getDestFolderIn());

				if(ept != null){
					if(!RouteParser.checkEndPointAlreadyExisted(addressList.get("DEST_IN"), ept)){
						addressList.get("DEST_IN").add(ept);
					}
				}
			}
		}

		//返回结果
		if(StringUtil.isNullOrEmpty(srcOrDest) && StringUtil.isNullOrEmpty(inOrOut)){
			//全结果返回
			restResult.setResultList(addressList);
			return restResult;
		}

		if(!StringUtil.isNullOrEmpty(srcOrDest) && !StringUtil.isNullOrEmpty(inOrOut)){
			//指定结果返回
			restResult.setResultList(addressList.get(srcOrDest + "_" + inOrOut));
			return restResult;
		}else{
			//全结果返回
			restResult.setResultList(addressList);
			return restResult;
		}
	}

    /**
     * 根据codelistid和系统编码取符合条件的codelist
     * @param codeListId
     * @param systemCode
     * @return
     * @throws Exception
     */
    public static CodeListDTO getCodeListBySystemCodeAndId(String codeListId, String systemCode) throws Throwable{
        ICodeListService listService = SpringContextHolder.getBean(ICodeListService.class);
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(listService.FIELD_CODELISTID, codeListId);
        if(!StringUtil.isNullOrEmpty(systemCode)){
            sc.set(listService.FIELD_RESERVER2, systemCode);
        }
        List<CodeListDTO> codeList = listService.selectDefault(sc);

        if(codeList != null && !codeList.isEmpty()){
            return codeList.get(0);
        }

        return null;
    }
}
