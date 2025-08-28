package com.deloitte.tms.base.core.extensions.custom.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.extensions.custom.IEntitySearchService;
import com.deloitte.tms.base.dto.CodeItemBean;
import com.deloitte.tms.base.dto.DataEntityBean;
import com.deloitte.tms.base.dto.DataEntityFieldBean;
import com.deloitte.tms.base.service.IDataEntitySearchService;
import com.deloitte.tms.base.service.util.DataEntitySearchServiceUtil;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;

import net.ibizsys.central.r8.util.domain.DataObject;

@Service("EntitySearchServiceImpl")
public class EntitySearchServiceImpl extends AbstractCoreServiceImpl implements IEntitySearchService {
	protected final static Set<String> COMMON = new HashSet<>();
	
	static {
		if (COMMON.isEmpty()) {
			COMMON.add("BASE_COMPANY_CODE_DATA");
			COMMON.add("BASE_COMPANY_ID_DATA");
			COMMON.add("CREATEDATE");
			COMMON.add("CREATEMAN");
			COMMON.add("DELETEDTIME");
			COMMON.add("DELETED_FLAG");
			COMMON.add("DELETEMAN");
			COMMON.add("ORGSECTOR_CODE_DATA");
			COMMON.add("ORGSECTOR_ID_DATA");
			COMMON.add("ORG_CODE_DATA");
			COMMON.add("ORG_ID_DATA");
			COMMON.add("UPDATEDATE");
			COMMON.add("UPDATEMAN");
		}
	}

	/*** 查找或查询相关数据
 * @param subSystem 字符串参数
 * @param entityName 名称
 * @param isFiltered 过滤条件
 * @return 返回List<Map<String,Object>>类型的列表
 */
	@Override
	public List<Map<String, Object>> findFieldsBySystemAndEntity(String subSystem, String entityName, boolean isFiltered) {
		// 查找字段
        DataEntityBean data = findEntityBySystem(subSystem, entityName, isFiltered);
        
        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> entityMap;
        for (DataEntityFieldBean dataEntityFieldBean : data.getFields()) {
            entityMap = new HashMap<>();
            entityMap.put("value", dataEntityFieldBean.getFieldTableName());
            entityMap.put("puretext", dataEntityFieldBean.getFieldName());
            entityMap.put("text", makeEntityText(dataEntityFieldBean));

            // 代码表信息
            List<CodeItemBean> codeItemList = dataEntityFieldBean.getCodeItemList();
            if (!CollectionUtil.isNullOrEmpty(codeItemList)) {
                entityMap.put("codelist", codeItemList);
            }

            dataList.add(entityMap);
        }
        return dataList;
	}
	
	/**
	 * 获取忽略字段
	 * @param entityName
	 * @return
	 */
	protected Set<String> getCommonFields(String entityName) {
		Set<String> common = new HashSet<>();
		common.addAll(COMMON);
		common.add(entityName+"ID");
		return common;
	}
	
	/**
	 * 生成文本提示
	 * @param dataEntityFieldBean
	 * @return
	 */
    protected String makeEntityText(DataEntityFieldBean dataEntityFieldBean) {
        return DataObject.getStringValue(dataEntityFieldBean.getFieldTableName(), "")
                + "（" + DataObject.getStringValue(dataEntityFieldBean.getFieldName(), "") + "）";
    }

	/*** 查找或查询相关数据
 * @param subSystem 字符串参数
 * @param entityName 名称
 * @param isFiltered 过滤条件
 * @return 返回DataEntityBean类型的对象
 */
	@Override
	public DataEntityBean findEntityBySystem(String subSystem, String entityName, boolean isFiltered) {
        IDataEntitySearchService service = DataEntitySearchServiceUtil.getCallbackService(subSystem);
        // 信息不全
		if (StringUtil.isEmpty(subSystem)||StringUtil.isEmpty(entityName)||service==null) {
			return null;
		}
		
		// 通用字段
		Set<String> commonField = getCommonFields(entityName);
		DataEntityBean data = service.getDataEntity(entityName);
		// 过滤字段
		if (isFiltered) {
			data.setFields(data.getFields().stream().filter(e->!commonField.contains(e.getFieldTableName())).collect(Collectors.toList()));
		}
		
        return data;
	}


}
