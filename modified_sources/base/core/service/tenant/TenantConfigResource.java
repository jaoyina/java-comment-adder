package com.deloitte.tms.base.core.service.tenant;

import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.DynaConfigDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.base.service.IDynaConfigService;
import com.deloitte.tms.base.core.common.dto.SystemDTO;
import com.deloitte.tms.base.core.common.service.ISystemService;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.session.ServiceContext;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.PageRequest;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.KeyValueUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 租户动态配置
 */
@RestController
public class TenantConfigResource {
    protected final ILogger logger =  LoggerFactory.getLogger(getClass());

    @Autowired
    ISystemService systemService;

    @Autowired
    IBaseOrgService baseOrgService;

    @Autowired
    IR8SystemGatewayUAAUtils ir8SystemGatewayUAAUtils;

    @Autowired
    IDynaConfigService iDynaConfigService;

    /**
     * 判断是否有 租户管理权限 的统一资源标识
     */
    private void validAuth() {
        AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
        List<String> unireses = ir8SystemGatewayUAAUtils.getSysUnireses();
        if (curUser.getSuperuser() != 1 && (unireses == null || !unireses.contains("TENANT_ADMIN"))) {
            throw new RuntimeException("无租户管理权限");
        }
    }

    /**
     * 获取租户列表
     */
    @RequestMapping(method = RequestMethod.GET, value = {"/tenant/configs"})
    public ResponseEntity<?> getTenantConfig() {
        validAuth();
        try {
            Map<String, List<Map<String, String>>> configs = new HashMap<>();

            List<Map<String, String>> systemConfigs = new ArrayList<>();
            List<Map<String, String>> tenantConfigs = new ArrayList<>();

            configs.put("systems", systemConfigs);
            configs.put("tenants", tenantConfigs);

            String systemIds = CoreContextUtil.getCommonContextProperty("tenant.configs.systemids",
                    "base;vatrpt;vat;dm;tra;atf;efiling;mis;rnd;eit;tda;retom;ntpf;evr",
                    "租户可配置系统ID集合");

            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.in(ISystemService.FIELD_SYSTEMID, systemIds);
            searchContextDTO.nn(ISystemService.FIELD_SYSTEMPARAM);
            searchContextDTO.setPageSort(Sort.by(Sort.Direction.DESC, ISystemService.FIELD_UPDATEDATE));
            List<SystemDTO> systems = systemService.selectDefault(searchContextDTO);
            Set<String> systemNameSet = new HashSet<>();
            for (SystemDTO system : systems) {
                if (!systemNameSet.contains(system.getSystemName())) {
                    Map<String, String> config = new HashMap<>();
                    config.put("id", system.getSystemId());
                    config.put("name", system.getSystemName());
                    systemConfigs.add(config);
                    systemNameSet.add(system.getSystemName());
                }
            }

            searchContextDTO = new SearchContextDTO();
            searchContextDTO.setCount(false);
            searchContextDTO.setPageable(PageRequest.of(0, Integer.MAX_VALUE));
            if (AuthenticationUser.getAuthenticationUser().getSuperuser() != 1) {
                // 只查询当前用户租户
                searchContextDTO.eq(IBaseOrgService.FIELD_ORG_CODE, ServiceContext.getTenantCode());
            }
            Page<BaseOrgDTO> orgs = baseOrgService.fetchBaseOrgRootResult(searchContextDTO);
            for (BaseOrgDTO org : orgs) {
                Map<String, String> config = new HashMap<>();
                config.put("id", org.getOrgCode());
                config.put("name", org.getBaseorgname());
                tenantConfigs.add(config);
            }

            return ResponseEntity.ok(configs);
        } catch (Throwable throwable) {
            return ResponseEntity.badRequest().body(false);
        }
    }

    /*** 保存或存储数据
 * @param systemid 唯一标识符字符串
 * @param entity 实体对象
 * @param control 字符串参数
 * @param codeName 名称
 * @param config 配置信息
 * @param request 请求对象
 * @return 返回ResponseEntity<Boolean>类型的对象
 */
    @RequestMapping(method = RequestMethod.PUT, value = {"/tenant/configs/{systemid}/{entity}/{control}_dynaconfig/{codeName}"})
    public ResponseEntity<Boolean> saveTenantControlConfig(@PathVariable("systemid") String systemid, @PathVariable("entity") String entity,
                                                           @PathVariable("control") String control, @PathVariable("codeName") String codeName,
                                                           @RequestBody JSONObject config, HttpServletRequest request) {
        validAuth();
        try {
            String tenant = request.getHeader("tenant");
            if (StringUtils.isEmpty(tenant))
                throw new RuntimeException("未指定租户");
            DynaConfigDTO dynaConfigDTO = new DynaConfigDTO();
            String strConfigId = KeyValueUtils.genUniqueId(tenant, systemid, entity, control, codeName);
            dynaConfigDTO.setDynaConfigName(AuthenticationUser.getAuthenticationUser().getUsername());
            dynaConfigDTO.setUserId(AuthenticationUser.getAuthenticationUser().getUserid());
            dynaConfigDTO.setModelId(String.format("%s||%s||%s||%s||%s", tenant, systemid, entity, control, codeName));
            dynaConfigDTO.setModel(config.toString());
            dynaConfigDTO.setDynaConfigId(strConfigId);
            IEntityDTO existedDto = iDynaConfigService.getDataEntityRuntime().get(strConfigId, true);
            if (existedDto == null) {
                logger.info("新增个性化配置：" + dynaConfigDTO.getModelId());
                iDynaConfigService.create(dynaConfigDTO);
            } else {
                logger.info("更新个性化配置：" + dynaConfigDTO.getModelId());
                iDynaConfigService.update(dynaConfigDTO);
            }
        } catch (Throwable throwable) {
            return ResponseEntity.badRequest().body(false);
        }
        return ResponseEntity.ok(true);
    }

    /*** 移除TenantControlConfig
 * @param systemid 唯一标识符字符串
 * @param entity 实体对象
 * @param control 字符串参数
 * @param codeName 名称
 * @param request 请求对象
 * @return 返回ResponseEntity<Boolean>类型的对象
 */
    @RequestMapping(method = RequestMethod.DELETE, value = {"/tenant/configs/{systemid}/{entity}/{control}_dynaconfig/{codeName}"})
    public ResponseEntity<Boolean> removeTenantControlConfig(@PathVariable("systemid") String systemid, @PathVariable("entity") String entity,
                                                             @PathVariable("control") String control, @PathVariable("codeName") String codeName,
                                                             HttpServletRequest request) {
        validAuth();
        try {
            String tenant = request.getHeader("tenant");
            if (StringUtils.isEmpty(tenant))
                throw new RuntimeException("未指定租户");
            String strConfigId = KeyValueUtils.genUniqueId(tenant, systemid, entity, control, codeName);
            iDynaConfigService.remove(strConfigId);
        } catch (Throwable throwable) {
            return ResponseEntity.badRequest().body(false);
        }
        return ResponseEntity.ok(true);
    }
}
