package com.deloitte.tms.base.core.service.tenant;

import com.deloitte.tms.base.core.common.dto.SystemDTO;
import com.deloitte.tms.base.core.common.service.ISystemService;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.StringUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.zuul.ZuulFilter;
import com.netflix.zuul.context.RequestContext;
import com.netflix.zuul.exception.ZuulException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.netflix.zuul.filters.support.FilterConstants;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ProxyDynaModelFilter extends ZuulFilter {

    public static final String PREFIX_PATH = "/dynamicmodel";


    public static final String PREFIX_CONTROLS_PATH = "/tenant/controls";

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, String> systemAppMap = new HashMap<>();

    private final Map<String, String> systemServiceMap = new HashMap<>();

    /*** 过滤数据集合
 * @return 返回字符串结果
 */
    @Override
    public String filterType() {
        return FilterConstants.ROUTE_TYPE;
    }

    /*** 过滤数据集合
 * @return 返回整数结果
 */
    @Override
    public int filterOrder() {
        return FilterConstants.PRE_DECORATION_FILTER_ORDER + 1;
    }

    /*** 执行shouldFilter操作
 * @return 返回布尔值结果
 */
    @Override
    public boolean shouldFilter() {
        RequestContext ctx = RequestContext.getCurrentContext();
        String originalRequestPath = (String) ctx.get(FilterConstants.REQUEST_URI_KEY);
        return originalRequestPath.contains(PREFIX_PATH) || originalRequestPath.contains(PREFIX_CONTROLS_PATH);
    }

    /*** 执行run操作
 * @return 返回Object类型的对象
 * @throws ZuulException 当发生Zuul相关错误时抛出
 */
    @Override
    public Object run() throws ZuulException {
        modifiedRequestPath();
        return null;
    }

    @Autowired
    ISystemService systemService;

    /*** 执行modifiedRequestPath操作
 */
    public void modifiedRequestPath() {
        RequestContext ctx = RequestContext.getCurrentContext();
        String originalRequestPath = (String) ctx.get(FilterConstants.REQUEST_URI_KEY);
        log.debug("ProxyDynaModelFilter.originalRequestPath: " + originalRequestPath);
        try {
            String systemId = null;
            if (originalRequestPath.contains(PREFIX_PATH)) {
                systemId = originalRequestPath.substring(1, originalRequestPath.indexOf(PREFIX_PATH));
            } else if (originalRequestPath.contains(PREFIX_CONTROLS_PATH)) {
                systemId = originalRequestPath.substring(1, originalRequestPath.indexOf(PREFIX_CONTROLS_PATH));
            }
            log.debug("ProxyDynaModelFilter.systemId: " + systemId);
            String serviceId = systemServiceMap.getOrDefault(systemId, systemId);

            String app;
            if (systemAppMap.containsKey(systemId)) {
                app = systemAppMap.get(systemId);
            } else {
                SystemDTO system = systemService.get(systemId);
                String strSystemParam = system.getSystemParam();
                if (StringUtils.isEmpty(strSystemParam))
                    throw new RuntimeException(String.format("无法获取系统[%s]应用配置", systemId));
                Map systemParam = objectMapper.readValue(strSystemParam, Map.class);
                if (!systemParam.containsKey("apps") || !(systemParam.get("apps") instanceof List)) {
                    throw new RuntimeException(String.format("无法获取系统[%s]应用配置", systemId));
                }
                List apps = (List) systemParam.get("apps");
                if (apps.size() == 0)
                    throw new RuntimeException(String.format("无法获取系统[%s]应用配置", systemId));
                systemAppMap.put(systemId, String.valueOf(apps.get(0)));
                app = systemAppMap.get(systemId);

                if (systemParam.containsKey("serviceid")) {
                    serviceId = StringUtil.toLowerCase((String) systemParam.get("serviceid"));
                    log.debug("获取" + systemId + "的serviceid:" + serviceId);
                    systemServiceMap.put(systemId, serviceId);
                }
            }

            String requestPath = originalRequestPath.replaceFirst("/" + systemId, "");
            if (originalRequestPath.contains(PREFIX_PATH)) {
                requestPath = requestPath.replace(PREFIX_PATH, PREFIX_PATH + "/" + app);
            }

            ctx.put(FilterConstants.SERVICE_ID_KEY, serviceId);
            ctx.put(FilterConstants.REQUEST_URI_KEY, requestPath);
            ServiceContext.putThreadMap(CommonConstants.SPRING_CLOUD_LB_SERVICE_NAME_KEY, serviceId);
        } catch (Throwable throwable) {
            throw new RuntimeException(String.format("动态获取系统模型错误：%s", throwable.getMessage()));
        }
    }
}
