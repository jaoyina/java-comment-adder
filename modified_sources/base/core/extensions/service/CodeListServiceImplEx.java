package com.deloitte.tms.base.core.extensions.service;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.deloitte.tms.base.core.common.dto.CodeListDTO;
import com.deloitte.tms.base.core.common.service.ICodeListService;
import com.deloitte.tms.base.core.common.service.impl.CodeListServiceImpl;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.List;
import java.util.Objects;

@Priority(100)
@Service
public class CodeListServiceImplEx extends CodeListServiceImpl {

    java.util.Properties properties = new java.util.Properties();

    public CodeListServiceImplEx() {
        try (java.io.InputStream inputStream = this.getClass().getResourceAsStream("/codelist.properties")){
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /*** 执行captureName操作
 * @param name 名称
 * @return 返回字符串结果
 */
    public String captureName(String name) {
        char[] cs = name.toCharArray();
        if (Character.isUpperCase(cs[0])) {
            return name;
        }
        cs[0] -= 32;
        return String.valueOf(cs);
    }

    protected void onRefreshModel(CodeListDTO dto) throws Throwable {
		/*net.ibizsys.runtime.codelist.ICodeListRuntime codeListRuntime = null;
		if (properties.getProperty(dto.getCodeListId()) != null) {
		    codeListRuntime = this.getSystemRuntime().getCodeListRuntime(captureName(properties.getProperty(dto.getCodeListId())), true);
		} else {
		    dto = this.get(dto.getCodeListId());
		    if (org.apache.commons.lang3.StringUtils.isNotEmpty(dto.getCLPath()))
		        codeListRuntime = this.getSystemRuntime().getCodeListRuntime(dto.getCLPath(), true);
		}
		
		if (codeListRuntime != null && codeListRuntime instanceof com.deloitte.tms.base.core.runtime.DynamicCodeListRuntime) {
		    com.deloitte.tms.base.core.runtime.DynamicCodeListRuntime dynamicCodeListRuntime = (com.deloitte.tms.base.core.runtime.DynamicCodeListRuntime) codeListRuntime;
		    dynamicCodeListRuntime.refresh();
		}*/
    	
    	dto = this.get(dto.getCodeListId());
    	CacheManager cacheManager = SpringContextHolder.getBean(CacheManager.class);
        Objects.requireNonNull(cacheManager.getCache("r8codelist")).evict(String.format("%s||%s", ServiceContext.getTenantCode(), dto.getCodeListId()));
    	
    	if (org.apache.commons.lang3.StringUtils.isNotEmpty(dto.getCLPath())) {
            Objects.requireNonNull(cacheManager.getCache("r8codelist")).evict(String.format("%s||%s", ServiceContext.getTenantCode(), dto.getCLPath()));
    	}
    }

    @Override
    protected void onBeforeCreate(CodeListDTO dto) throws Throwable {
        checkDataBeforeEdit(null, dto);
        super.onBeforeCreate(dto);
    }

    @Override
    protected void onBeforeUpdate(CodeListDTO dto) throws Throwable {
        String codeListId = dto.getCodeListId();
        checkDataBeforeEdit(codeListId, dto);
        super.onBeforeUpdate(dto);
    }

    /**
     * 编辑之前的check
     * @param codeListId
     * @throws Exception
     */
    private void checkDataBeforeEdit(String codeListId, CodeListDTO dto) throws Throwable{
//		String isStaticCode = this.getWebContext().getPostOrParamValue(CodeList.FIELD_RESERVER);
        String sysCode = dto.getReserver2();

        String isOuterRingCode = dto.getReserver3();

        if(StringUtils.isNotBlank(codeListId)){
            //更新模式，从数据库取更新前的信息
            String oldSysCode, oldIsOuterRingCode;

            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(FIELD_CODELISTID, codeListId);
            CodeListDTO cl = this.selectOne(searchContextDTO, true);
            if(ObjectUtils.isNotEmpty(cl)){
                oldSysCode = cl.getReserver2();
                oldIsOuterRingCode = cl.getReserver3();
            }else{
                //如果传入id有误没有找到数据的话，退出check，交由框架的更新逻辑去做处理
                return;
            }

            //BASE这边只允许修改外围系统、和BASE系统的代码表
            if(("1".equals(oldIsOuterRingCode) &&
                    "1".equals(isOuterRingCode))
                    ||
                    (StaticDict.SystemCodeCodeList.BASE.getValue().equals(oldSysCode) &&
                            StaticDict.SystemCodeCodeList.BASE.getValue().equals(sysCode))){

            }else if(StringUtils.isBlank(oldIsOuterRingCode) && StringUtils.isBlank(oldSysCode)){
                //更新模式，对应既有数据的首次更新（更新之前，所属子系统编码、是否外围系统这样的字段没有值），这种场景也不抛异常

            }else{
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(),"平台系统只允许修改外围系统和平台系统的代码表。");
            }

        }else{
            //新增模式

            //BASE这边只允许添加外围系统、和BASE系统的代码表
            if("1".equals(isOuterRingCode) || StaticDict.SystemCodeCodeList.BASE.getValue().equals(sysCode)){

            }else{
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "平台系统只允许添加外围系统和平台系统的代码表。");
            }
        }
    }
    /*** 执行checkCodeListNameExisted操作
 * @param codeListName 名称
 * @return 返回CodeListDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public CodeListDTO checkCodeListNameExisted(String codeListName) throws Throwable {
        List<CodeListDTO> codeListDTOList = selectDefault(new SearchContextDTO().eq(ICodeListService.FIELD_CODELISTNAME, codeListName));
        if(CollectionUtil.isEmpty(codeListDTOList)){
            return null;
        }else{
            return codeListDTOList.get(0);
        }
    }
}