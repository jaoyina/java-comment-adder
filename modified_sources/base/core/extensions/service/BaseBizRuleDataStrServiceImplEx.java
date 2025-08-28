package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.extensions.custom.IEntitySearchService;
import com.deloitte.tms.base.core.extensions.rule.IEitBizRuleDatastrService;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizDatastrDtlDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizRuleDataStrDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizDatastrDtlService;
import com.deloitte.tms.base.core.rulesetting.service.impl.BaseBizRuleDataStrServiceImpl;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import net.sf.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Priority(100)
@Service
public class BaseBizRuleDataStrServiceImplEx extends BaseBizRuleDataStrServiceImpl {

    private static final ThreadLocal<Map<String,String>> threadLocal = new ThreadLocal<>();

    @Autowired
    IEitBizRuleDatastrService iEitBizRuleDatastrService;


    /*** 执行getParam操作
 * @param key 字符串参数
 * @return 返回字符串结果
 */
    public static String getParam(String key){
        return threadLocal.get().get(key);
    }

    /*** 执行setParam操作
 * @param key 字符串参数
 * @param value 字符串参数
 */
    public static void setParam(String key,String value){
        Map<String,String> map = threadLocal.get();
        if(map == null || map.isEmpty()){
            map = new HashMap<>();
        }
        map.put(key,value);
        threadLocal.set(map);
    }

    @Override
    protected void onCopyRule(BaseBizRuleDataStrDTO dto) throws Throwable {
        try{
            iEitBizRuleDatastrService.copyEitBizRuleDataStr(dto.getId());
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }

    }


    /*** 执行fetchResultFieldCodeList操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseBizRuleDataStrDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseBizRuleDataStrDTO> fetchResultFieldCodeList(ISearchContextDTO dto) throws Throwable {
        List<BaseBizRuleDataStrDTO> result = new ArrayList<>();
        try {
            String taxType = (String) dto.get("tax_type");
            List<JSONObject> list = iEitBizRuleDatastrService.fetchResultFieldCodeList(taxType);
            if(list != null && !list.isEmpty()){
                for(JSONObject jo : list){
                    BaseBizRuleDataStrDTO eitBizRuleDataStrDTO = new BaseBizRuleDataStrDTO();
                    eitBizRuleDataStrDTO.set("text",jo.get("text"));
                    eitBizRuleDataStrDTO.set("value",jo.get("value"));
                    eitBizRuleDataStrDTO.set("pureText",jo.get("pureText"));
                    result.add(eitBizRuleDataStrDTO);
                }
            }

        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
        return new PageImpl<>(result);
    }

    /*** 执行create操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void create(BaseBizRuleDataStrDTO dto) throws Throwable {
        convEmptyOrg(dto);
        super.create(dto);
    }

    /*** 更新相关数据
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void update(BaseBizRuleDataStrDTO dto) throws Throwable {
        convEmptyOrg(dto);
        super.update(dto);
    }

    @Override
    protected void onBeforeCreate(BaseBizRuleDataStrDTO dto) throws Throwable {
        convEmptyOrg(dto);
        if (StringUtils.isEmpty(dto.getOrgId4Data())
                && StringUtils.isEmpty(dto.getSetBooksID())) {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.EMPTY_ORG_AND_SETBOOK", "组织和账套至少要指定一个"));
        }
        super.onBeforeCreate(dto);
    }

    @Override
    protected void onBeforeUpdate(BaseBizRuleDataStrDTO dto) throws Throwable {
        convEmptyOrg(dto);
        if (StringUtils.isEmpty(dto.getOrgId4Data())
                && StringUtils.isEmpty(dto.getSetBooksID())) {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(),UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.EMPTY_ORG_AND_SETBOOK", "组织和账套至少要指定一个"));
        }
        super.onBeforeUpdate(dto);
    }

    /*** 移除
 * @param keys 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void remove(List<String> keys) throws Throwable {
        // https://zentao.digital-tsuite.com.cn/zentao/index.php?m=bug&f=view&bugID=7445
        // 删除匹配规则时，调用维度关联删除值集定义的逻辑，删除值集相关的数据。
        if (CollectionUtil.isEmpty(keys)) {
            return;
        }
        IBaseBizDatastrDtlService dtlService = SpringContextHolder.getBean(IBaseBizDatastrDtlService.class);
        SearchContextDTO sc =new SearchContextDTO();
        sc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_RULE_DATASTRID, String.join(",", keys));
        List<BaseBizDatastrDtlDTO> dtls = dtlService.selectDefault(sc);
        dtlService.remove(dtls.stream().map(BaseBizDatastrDtlDTO::getEitBizDatastrDtlId).collect(Collectors.toList()));
        super.remove(keys);
        threadLocal.remove();
    }

    private void convEmptyOrg(BaseBizRuleDataStrDTO dto) {
//        if ("*".equals(dto.getOrgId4Data())) {
//            dto.setOrgId4Data(null);
//        }
    }

    /*** 执行fetchOrgFilter操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseBizRuleDataStrDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseBizRuleDataStrDTO> fetchOrgFilter(ISearchContextDTO dto) throws Throwable {
        String orgId = UserContext.getCurrent().getOrgid();
        if(StringUtils.isEmpty(orgId)){
            Page<BaseBizRuleDataStrDTO> page = this.fetchDefault(dto);
            List<BaseBizRuleDataStrDTO> list = page.getContent();
            BigDecimal total = new BigDecimal(page.getTotalElements());
            return new PageImpl<>(list,dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), total.longValue());
        }
        Page<BaseBizRuleDataStrDTO> page = super.fetchOrgFilter(dto);
        List<BaseBizRuleDataStrDTO> list = page.getContent();
        BigDecimal total = new BigDecimal(page.getTotalElements());
        return new PageImpl<>(list,dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), total.longValue());
    }

    protected BaseBizRuleDataStrDTO onQueryEntityInfo(BaseBizRuleDataStrDTO dto) {
        try {
            String subSystem = DataObject.getStringValue(dto.get("sub_system"), null);
            if (StringUtil.isEmpty(subSystem)) {
                throw new RuntimeException("缺少请求参数sub_system");
            }
            String entityName = DataObject.getStringValue(dto.get("entity_name"), null);
            if (StringUtil.isEmpty(entityName)) {
                throw new RuntimeException("缺少请求参数entity_name");
            }
            
            IEntitySearchService service = ServiceFactory.getService(IEntitySearchService.class);
            BaseBizRuleDataStrDTO result = new BaseBizRuleDataStrDTO();
            result.set("result", service.findFieldsBySystemAndEntity(subSystem, entityName, true));
            return result;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
