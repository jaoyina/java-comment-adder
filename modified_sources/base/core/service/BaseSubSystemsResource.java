package com.deloitte.tms.base.core.service;

import com.deloitte.tms.base.core.base.dto.BaseSubSystemDTO;
import com.deloitte.tms.base.core.base.service.IBaseSubSystemService;
import com.deloitte.tms.base.core.common.dto.UserRoleResDTO;
import com.deloitte.tms.base.core.extensions.service.BaseUserServiceImplEx;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.service.dto.BaseSubSystemMode;
import com.deloitte.tms.base.core.service.dto.BaseSubSystemResponse;
import com.deloitte.tms.core.cache.CacheManagerFactory;
import com.deloitte.tms.core.cache.ICacheManager;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.IEntity;
import net.ibizsys.central.util.PageRequest;
import net.ibizsys.central.util.SearchContextDTO;
import net.sf.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@RestController
public class BaseSubSystemsResource {
    private static final ReadWriteLock locker = new ReentrantReadWriteLock();

    private static final ICacheManager<BaseSubSystemResponse> subsysCM;
    private static final int CACHE_DURATION_SENCODS = 60;

    static {
        if (CoreConfigHelper.existsRedisConfig()) {
            subsysCM = CacheManagerFactory.getRemoteGlobalCacheManager(false,
                    BaseSubSystemsResource.class.getName() + ".f", BaseSubSystemResponse.class,
                    CACHE_DURATION_SENCODS);
        } else {
            subsysCM = CacheManagerFactory.getLocalGlobalCacheManager(false,
                    BaseSubSystemsResource.class.getName() + ".subsystems", BaseSubSystemResponse.class,
                    CACHE_DURATION_SENCODS);
        }
    }

    private static ILogger log = LoggerFactory.getLogger(BaseSubSystemsResource.class);

    /*** 执行getBaseSubSystemList操作
 * @param jsonStr JSON数据
 * @return 返回BaseSubSystemResponse类型的对象
 */
    @PostMapping(value = "/showBaseSubSystem.do")
    public BaseSubSystemResponse getBaseSubSystemList(@RequestBody String jsonStr) {
        BaseSubSystemResponse baseSubSystemResponse = new BaseSubSystemResponse();
        List<UserRoleResDTO> resIds = new ArrayList<>();

        log.debug("Request body ===========================" + jsonStr);
        locker.readLock().lock();
        try {
            baseSubSystemResponse = subsysCM.getValue(jsonStr);
            if (baseSubSystemResponse != null) {
                return baseSubSystemResponse;
            }
        } finally {
            locker.readLock().unlock();
        }

        locker.writeLock().lock();
        try {
            baseSubSystemResponse = subsysCM.getValue(jsonStr);
            if (baseSubSystemResponse != null) {
                return baseSubSystemResponse;
            }

            baseSubSystemResponse = new BaseSubSystemResponse();
            IBaseSubSystemService baseSubSystem = SpringContextHolder.getBean(IBaseSubSystemService.class);
            BaseUserServiceImplEx baseUserService = SpringContextHolder.getBean(BaseUserServiceImplEx.class);
            SearchContextDTO sxt = new SearchContextDTO();
            sxt.eq(baseSubSystem.FIELD_ENABLE, StaticDict.YesNo.ITEM_1.getValue());
            sxt.eq(baseSubSystem.FIELD_IS_VALID, StaticDict.YesNo.ITEM_1.getValue());
            // 如果请求的body里传了userid，则根据改用户拥有的统一资源进行过滤，要求至少包含一个改子系统代码的资源才会显示。如果是后台接口请求，不要传userid，传一个空的body就行。
            if (jsonStr.contains("userid") && !ServiceContext.isAdminUser()) {
                JSONObject paramJson = JSONObject.fromString(jsonStr);
                resIds = baseUserService.getUserRes(paramJson.getString("userid"));
                sxt.set(baseSubSystem.FIELD_IS_SHOW, StaticDict.YesNo.ITEM_1.getValue());
            }
            sxt.setPageable(PageRequest.of(0, 99));
            sxt.setPageSort(Sort.by(Sort.Order.asc(IBaseSubSystemService.FIELD_SORT_ORDER)));
//            sxt.setPaging(true);
//            sxt.setStartRow(0);
//            sxt.setPageSize(99);
//            sxt.setSort(BaseSubSystem.FIELD_SORTORDER);
//            sxt.setSortDir(" ASC");
            Page<BaseSubSystemDTO> baseSubSystems = baseSubSystem.fetchDefault(sxt);
            ArrayList<BaseSubSystemMode> baseSubSystemModes = new ArrayList<>();
            baseSubSystemResponse.setCode(HttpStatus.OK.value()+"");
            baseSubSystemResponse.setMessage("成功");
            for (BaseSubSystemDTO system : baseSubSystems.getContent()) {
                BaseSubSystemMode baseSubSystemMode = new BaseSubSystemMode();
                baseSubSystemMode.setBase_sub_systemname(system.getBase_sub_systemname());
                baseSubSystemMode.setDescription(system.getDescription());
                baseSubSystemMode.setFullUrl(fixSubSystemFullUrl(system));
                baseSubSystemMode.setSub_sys_code(system.getSub_sys_code());
                if (resIds.isEmpty() || ServiceContext.isAdminUser()) {
                    baseSubSystemModes.add(baseSubSystemMode);
                } else {
                    for (IEntity resid : resIds) {
                        //加上_为了有些统一资源里会误包含其他子系统代码问题
                        if (String.valueOf(resid.get("RESOURCEID")).contains(system.getSub_sys_code() + "_")) {
                            baseSubSystemModes.add(baseSubSystemMode);
                            break;
                        }
                    }
                }
                baseSubSystemResponse.setBaseSubSystemList(baseSubSystemModes);
            }
            subsysCM.save(jsonStr, baseSubSystemResponse);
            return baseSubSystemResponse;
        } catch (Throwable e) {
            baseSubSystemResponse.setCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            baseSubSystemResponse.setMessage(e.getMessage());

            subsysCM.save(jsonStr, baseSubSystemResponse);
        } finally {
            locker.writeLock().unlock();
        }
        return baseSubSystemResponse;
    }

    private String fixSubSystemFullUrl(BaseSubSystemDTO subsystem) {
        String url = subsystem.getFullUrl();
        if (StringUtil.isEmpty(url)) {
            url = subsystem.getSysUrl() + ":" + subsystem.getPort() + "/" + subsystem.getRootPath();
            subsystem.setFullUrl(url);
        }
        return url;
    }
}