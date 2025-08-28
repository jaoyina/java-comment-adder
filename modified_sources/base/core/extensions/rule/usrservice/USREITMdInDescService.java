package com.deloitte.tms.base.core.extensions.rule.usrservice;

import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.extensions.service.BaseBizRuleDataStrServiceImplEx;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMDValueSetDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMDValueSetSubDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMdInDescDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetSubService;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.IEntity;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 实体[EITMdInDesc] 服务对象
 */

@Component
public class USREITMdInDescService {

	@Autowired
	IBaseMDValueSetService iEitMDValueSetService;
	@Autowired
	IBaseMDValueSetSubService iEitMDValueSetSubService;

	/*** 处理相关业务逻辑
 * @param inDescVec 参数
 * @param locale 参数
 * @param index 索引
 * @return 返回Map<Integer,String>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public Map<Integer,String> processImportInDesc(Vector<IEntity> inDescVec, Locale locale, int index) throws Throwable {
		Map<Integer,String> errList = new LinkedHashMap<>();
		String valueSetId = BaseBizRuleDataStrServiceImplEx.getParam("parentSrfkey");
		SearchContextDTO cond = new SearchContextDTO();
		cond.eq(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SET_SUBID,valueSetId);
		BaseMDValueSetSubDTO dto = iEitMDValueSetSubService.selectOne(cond,true);
		if(dto != null){
			valueSetId = dto.getValueSetID();
		}

		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseMDValueSetService.FIELD_EIT_MD_VALUE_SETID, valueSetId);
		List<BaseMDValueSetDTO> valueSetList = iEitMDValueSetService.selectDefault(searchContextDTO);
		if(valueSetList.isEmpty()) {
			errList.put(index,IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.VALUE_SET_NOTEXIST", "数据项值%1$s不存在;", ""));
			return errList;
		}
		List<BaseMDValueSetSubDTO> baseMDValueSetSubDTOList = new ArrayList<>();
		HashMap<String, BaseMDValueSetSubDTO> valueSetSubMap = new HashMap<>();
		for (IEntity iEntity : inDescVec) {
			index++;
			StringBuilder rowmsg = new StringBuilder();
 
			BaseMdInDescDTO inDesc = (BaseMdInDescDTO) iEntity;
			BaseMDValueSetSubDTO valueSetSub;

			if(StringUtils.isEmpty(inDesc.getEitMdValueSetSubname())) {
				rowmsg.append(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.VALUE_SET_SUB_NAME_NOTEMPTY", "值集全集名称不能为空;"));
			}
			
			if(inDesc.getIsValueSetSubEnable()==null) {
				rowmsg.append(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.VALUE_SET_SUB_ENABLE_NOTEMPTY", "是否启用不能为空;"));
			}
			if(StringUtils.isEmpty(inDesc.getInCode())) {
				rowmsg.append(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.VALUE_SET_SUB_ENABLE_NOTEMPTY", "枚举编码不能为空;"));
			}

			if(!StringUtils.isEmpty(rowmsg.toString())) {
            	errList.put(index,IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.UPLOADCHECK_FAILED", "验证失败, %1$s", rowmsg.toString()));
            	continue;
            }
			if(!valueSetSubMap.containsKey(inDesc.getEitMdValueSetname()+"_"+inDesc.getEitMdValueSetSubCode()+"_"+inDesc.getEitMdValueSetSubname())) {
				valueSetSub = new BaseMDValueSetSubDTO();
				valueSetSub.setEitMdValueSetSubCode(inDesc.getEitMdValueSetSubCode());
				valueSetSub.setEitMdValueSetSubname(inDesc.getEitMdValueSetSubname());
				valueSetSub.setIsEnable(inDesc.getIsValueSetSubEnable());
				valueSetSub.setSubValueSetType("IN");
				valueSetSub.setValueSetID(valueSetList.get(0).getEIT_MD_VALUE_SETID());
				valueSetSub.setEIT_MD_VALUE_SET_SUBID(UuidGenerator.getUUID());
				SearchContextDTO sc = new SearchContextDTO();
				sc.eq(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SETID, valueSetSub.getValueSetID());
				sc.eq(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SET_SUBNAME, valueSetSub.getEitMdValueSetSubname());
				sc.eq(IBaseMDValueSetSubService.FIELD_SUB_VALUE_SET_TYPE, valueSetSub.getSubValueSetType());
				//EitMDValueSetSubService valueSetSubService = (EitMDValueSetSubService)ServiceGlobal.getService(EitMDValueSetSubService.class);
				List<BaseMDValueSetSubDTO> valSetSubList = iEitMDValueSetSubService.selectDefault(sc);
				if(valSetSubList.size()>0) {
					valueSetSub = valSetSubList.get(0);
				}
				else{
					baseMDValueSetSubDTOList.add(valueSetSub);
//					iEitMDValueSetSubService.create(valueSetSub);
					//valueSetSubService.executeAction(EitMDValueSetSubService.ACTION_CREATE,valueSetSub);
				}
				valueSetSubMap.put(inDesc.getEitMdValueSetname()+"_"
						+inDesc.getEitMdValueSetSubCode()+"_"+inDesc.getEitMdValueSetSubname(), valueSetSub);
			
			}
			else {
				valueSetSub = valueSetSubMap.get(inDesc.getEitMdValueSetname()+"_"+inDesc.getEitMdValueSetSubCode()
					+"_"+inDesc.getEitMdValueSetSubname());
			}
			inDesc.setValue_set_sub_id(valueSetSub.getEIT_MD_VALUE_SET_SUBID());
		}
		iEitMDValueSetSubService.rawCreate(baseMDValueSetSubDTOList,100);
		return errList;
	} 
}