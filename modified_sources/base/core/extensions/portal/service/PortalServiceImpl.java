package com.deloitte.tms.base.core.extensions.portal.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.common.dto.LoginAccountDTO;
import com.deloitte.tms.base.core.common.service.ILoginAccountService;
import com.deloitte.tms.base.core.extensions.portal.dto.*;
import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.runtime.BaseSystemGatewayUAAUtils;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.service.BaseUAAResource;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.generic.DateUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tms.tominterface.entity.TomTaxCaseBean;
import com.deloitte.tms.tominterface.iservice.ITomLawNewsDataRpcService;
import com.deloitte.tsuite.core.security.domain.Menu;
import com.deloitte.tsuite.core.security.domain.MenuItem;
import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.PageRequest;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.security.UserContext;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.BoundListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("PortalServiceImpl")
public class PortalServiceImpl extends AbstractCoreServiceImpl implements IPortalService {

    // 代办
    private final static String MSG_TYPE_TODO = "0";
    // 已办
    private final static String MSG_TYPE_DONE = "1";
    // 待阅
    private final static String MSG_TYPE_NOT_READ = "2";
    // 已阅
    private final static String MSG_TYPE_READ = "3";

    // 政策指引
    private final static String NEWS_TYPE_LAW = "0";
    // 内部案例
    private final static String NEWS_TYPE_CASE = "1";

    // 历史记录reids前缀
    public static final String REDIS_KEY_PREFIX_MENU_HISTORY = "menu:history:";
    // 历史记录最大保存数
    public static final int MENU_HISTORY_MAX_SIZE = 64;
    // 历史记录过期时间
    public static final int MENU_HISTORY_DAYS = 7;
    // 菜单排序单位长度
    public static final int MENU_INDEX_UNIT = 6144;

    // 菜单关联用户ID前缀
    private static final String MENU_USERID_PREFIX = "G_";
//    // 默认菜单配置管理员用户名
//    static final String ADMIN_USER_NAME = CoreContextUtil.getContextProperty("portal.menu.user.name", "ibzadmin", "默认菜单配置管理员用户名");

    public static final String OPEN_MY_MENU_CONFIG_NAME_PREFIX = "openMyMenuConfig_";

    @Autowired
    IBaseSysConfigService baseSysConfigService;

    @Autowired
    BaseSystemGatewayUAAUtils ir8SystemGatewayUAAUtils;

    @Autowired
    BaseUAAResource baseUAAResource;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired(required = false)
    IR8SystemGateway systemGateway;

    ISystemRuntime iSystemRuntime;

    /*** 获取SystemRuntime的值
 * @return 返回ISystemRuntime类型的对象
 */
    public ISystemRuntime getSystemRuntime() {
        if (this.iSystemRuntime == null)
            this.iSystemRuntime = systemGateway.getSystemRuntime(ISystemRuntime.class, false);
        return this.iSystemRuntime;
    }

    /*** 获取PortalCalendar的值
 * @return 返回PortalCalendarDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalCalendarDto getPortalCalendar() throws Throwable {
        PortalCalendarDto result = new PortalCalendarDto();
//        String orgId = UserContext.getCurrent().getOrgid();
        List<String> baseTaxPayerIds = ServiceContext.getUserTaxPayerIdList();
        if (CollectionUtil.isNotEmpty(baseTaxPayerIds)) {
//        List<String> orgIds = ServiceContext.getUserOrgIdList();
//        if (CollectionUtil.isNotEmpty(orgIds)) {
////        if (StringUtil.isNotEmpty(orgId)) {
//            SearchContextDTO sc = new SearchContextDTO();
//            sc.in(IBaseOrgService.FIELD_BASEORGID, String.join(",", orgIds));
//            IBaseOrgService baseOrgService = getSystemRuntime().getBaseOrgService();
//            List<BaseOrgDTO> baseOrgDTOs = baseOrgService.selectDefault(sc);
//            if (CollectionUtil.isNotEmpty(baseOrgDTOs)) {
//                Set<String> baseTaxPayerIds = baseOrgDTOs.stream().map(BaseOrgDTO::getTax_payer_id).collect(Collectors.toSet());
                IBasecollectionperiodRuleService ruleService = getSystemRuntime().getBasecollectionperiodRuleService();
                SearchContextDTO sc = new SearchContextDTO();
                sc.in(IBasecollectionperiodRuleService.FIELD_BASE_TAX_PAYERID, String.join(",", baseTaxPayerIds));
                List<BasecollectionperiodRuleDTO> ruleDtos = ruleService.selectDefault(sc);
                List<PortalCalendarDetailDto> detailList = new ArrayList<>();
                for (BasecollectionperiodRuleDTO ruleDto : ruleDtos) {
                    if (Integer.parseInt(StaticDict.YesNo.ITEM_1.getValue()) == DataObject.getIntegerValue(ruleDto.getIsComplete(), 0)) {
                        // 已完成的不显示
                        continue;
                    }

                    Timestamp from = ruleDto.getReminderFrom();
                    Timestamp to = ruleDto.getReminderTo();

                    if (from == null) {
                        addReminderDay(detailList, ruleDto, ruleDto.getRuleDeadline(), false);
                    } else {
                        if (to == null) {
                            to = ruleDto.getRuleDeadline();
                        }

                        if (to == null) {
                            addReminderDay(detailList, ruleDto, from, false);
                        } else {
                            Timestamp day = from;
                            while (day.compareTo(to) <= 0) {
                                addReminderDay(detailList, ruleDto, day, day.equals(to));
                                day = new Timestamp(DateUtil.addDay(day, 1).getTime());
                            }
                        }
                    }
                }
                result.setPortalCalendarDetails(detailList);
//            }
        }
        return result;
    }

    private void addReminderDay(List<PortalCalendarDetailDto> detailList, BasecollectionperiodRuleDTO ruleDto, Timestamp day, boolean endDay) {
        PortalCalendarDetailDto detailDto = new PortalCalendarDetailDto();
        detailDto.setBaseTaxPayername(ruleDto.getBaseTaxPayername());
        detailDto.setTaxType(ruleDto.getTaxType());
        detailDto.setRuleDeadline(day);
        if(endDay){
            detailDto.setEndDay("1");
        }else {
            detailDto.setEndDay("0");
        }
        detailList.add(detailDto);
    }

    /*** 执行getTodoMsg操作
 * @param todoMsgType 类型
 * @param count 数量
 * @return 返回JSONArray类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public JSONArray getTodoMsg(String todoMsgType, int count) throws Throwable {
        IMsgIntNotificationService msgIntNotificationServcie = getSystemRuntime().getMsgIntNotificationService();
        String userId = UserContext.getCurrent().getUserid();

        SearchContextDTO sc = new SearchContextDTO();
        sc.setPageable(PageRequest.of(0, count, Sort.by(Sort.Direction.DESC, IMsgIntNotificationService.FIELD_CREATEDATE)));
        sc.eq(IMsgIntNotificationService.FIELD_DSTUSERS, userId);

        switch (todoMsgType) {
            case MSG_TYPE_TODO:
                // 待办
                sc.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "10");
                sc.or().nvl(IMsgIntNotificationService.FIELD_ISDONE).eq(IMsgIntNotificationService.FIELD_ISDONE, 0);
                break;
            case MSG_TYPE_DONE:
                // 已办
                sc.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "10");
                sc.eq(IMsgIntNotificationService.FIELD_ISDONE, 1);
                break;
            case MSG_TYPE_NOT_READ:
                // 待阅
                sc.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "20");
                sc.or().nvl(IMsgIntNotificationService.FIELD_ISREAD).eq(IMsgIntNotificationService.FIELD_ISREAD, 0);
                break;
            case MSG_TYPE_READ:
                // 已阅
                sc.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "20");
                sc.eq(IMsgIntNotificationService.FIELD_ISREAD, 1);
                break;
            default:
                throw new BusinessException("消息类型错误：" + todoMsgType);
        }
        Page<MsgIntNotificationDTO> page = msgIntNotificationServcie.fetchDefault(sc);

        JSONArray jsonArray = new JSONArray();
        for (MsgIntNotificationDTO dto : page.getContent()) {
            JSONObject jo = new JSONObject();
            String content = dto.getContent();
            if(StringUtils.isEmpty(content)) {
                continue;
            }
            jo.put("id", dto.getMsgIntNotificationId());
            jo.put("content", content);
            jo.put("create", dto.getCreateDate());
            jsonArray.add(jo);
        }
        return jsonArray;
    }

    /*** 执行getTaxNews操作
 * @param type 类型
 * @return 返回JSONObject类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public JSONObject getTaxNews(String type) throws Throwable {
        JSONObject jsonObject = new JSONObject();

        IBaseSubSystemService baseSubSystemService = getSystemRuntime().getBaseSubSystemService();
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseSubSystemService.FIELD_ENABLE, StaticDict.YesNo.ITEM_1.getValue());
        sc.eq(IBaseSubSystemService.FIELD_IS_VALID, StaticDict.YesNo.ITEM_1.getValue());
        sc.eq(IBaseSubSystemService.FIELD_SUB_SYS_CODE, StaticDict.SystemCodeCodeList.TOM.getValue());
        List<BaseSubSystemDTO> subSystems = baseSubSystemService.selectDefault(sc);

        if (CollectionUtil.isNullOrEmpty(subSystems)) {
            return jsonObject;
        }

        String fullUrl = subSystems.get(0).getFullUrl();
        ITomLawNewsDataRpcService tomLawNewsDataRpcService = ServiceFactory.getService(ITomLawNewsDataRpcService.class);
        List<TomTaxCaseBean> lawNewsDataList;
        if (NEWS_TYPE_LAW.equals(type)) {
            lawNewsDataList = tomLawNewsDataRpcService.getTomLawNewsData();
        } else if (NEWS_TYPE_CASE.equals(type)){
            lawNewsDataList = tomLawNewsDataRpcService.getTomLawCaseData();
        } else {
            throw new BusinessException("类型错误：" + type);
        }

        String body = JSONObject.toJSONString(lawNewsDataList);
        Object parse;
        try {
            parse = JSON.parse(body);
        } catch (Exception e) {
            parse = "";
        }

        if (parse instanceof JSONArray) {
            jsonObject.put("list", body);
        } else {
            jsonObject.put("list", "null");
        }

        if (NEWS_TYPE_LAW.equals(type)) {
            jsonObject.put("url", fullUrl + "/#/index/tomtaxcases/views/lawsearchgridview?srfmenuname%3Dmenuitem62%3Bsrfisolation%3DTOM_LEGAL_CASE_SEARCH");
            jsonObject.put("fullUrl", fullUrl);
        } else {
            jsonObject.put("url", fullUrl + "/#/index/tomtaxcases/views/searchgridview?srfmenuname%3Dmenuitem19%3Bsrfisolation%3DTOM_LEGAL_SEARCH");
            jsonObject.put("list", body);
        }
        return jsonObject;
    }

    /*** 获取OpenMyMenu的值
 * @return 返回整数结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Integer getOpenMyMenu() throws Throwable {
        BaseSysConfigDTO baseSysConfigDTO = getBaseSysConfigDTO();
        if (baseSysConfigDTO == null) {
            return 0;
        }
        return baseSysConfigDTO.getOpenMyMenu();
    }

    /*** 获取OpenHomePageLink的值
 * @return 返回整数结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Integer getOpenHomePageLink() throws Throwable {
        BaseSysConfigDTO baseSysConfigDTO = getBaseSysConfigDTO();
        if (baseSysConfigDTO == null) {
            return 1;
        }
        return baseSysConfigDTO.getOpenHomePageLink();
    }

    private BaseSysConfigDTO getBaseSysConfigDTO() throws Throwable {
        String openMyMenuConfigName = OPEN_MY_MENU_CONFIG_NAME_PREFIX + ServiceContext.getTenantCode();
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseSysConfigService.FIELD_BASE_SYS_CONFIGNAME, openMyMenuConfigName);
        List<BaseSysConfigDTO> baseSysConfigDTOs = baseSysConfigService.selectDefault(sc);
        if (CollectionUtil.isEmpty(baseSysConfigDTOs)) {
            return null;
        }
        return baseSysConfigDTOs.stream().sorted(Comparator.comparing(BaseSysConfigDTO::getUpdateDate).reversed()).collect(Collectors.toList()).get(0);
    }

    /*** 保存或存储数据
 * @param openMyMenu 整数参数
 * @param openHomePageLink 分页参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void saveOpenFlag(Integer openMyMenu, Integer openHomePageLink) throws Throwable {
        String openMyMenuConfigName = OPEN_MY_MENU_CONFIG_NAME_PREFIX + ServiceContext.getTenantCode();
        BaseSysConfigDTO dto;
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseSysConfigService.FIELD_BASE_SYS_CONFIGNAME, openMyMenuConfigName);
        List<BaseSysConfigDTO> baseSysConfigDTOs = baseSysConfigService.selectDefault(sc);
        if (CollectionUtil.isEmpty(baseSysConfigDTOs)) {
            BaseSysConfigDTO baseSysConfigDTO = baseSysConfigService.getData("");
            dto = new BaseSysConfigDTO();
            baseSysConfigDTO.copyTo(dto);
            dto.setBaseSysConfigId(UuidGenerator.getUUID());
            dto.setBaseSysConfigName(openMyMenuConfigName);
        } else {
            dto = baseSysConfigDTOs.stream().sorted(Comparator.comparing(BaseSysConfigDTO::getUpdateDate).reversed()).collect(Collectors.toList()).get(0);
        }
        if (openMyMenu != null) {
            dto.setOpenMyMenu(openMyMenu);
        }
        if (openHomePageLink != null) {
            dto.setOpenHomePageLink(openHomePageLink);
        }
        baseSysConfigService.save(dto);
    }

    /*** 获取UserFavoriteMenuGroup的值
 * @return 返回PortalUserFavoriteGroupListDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalUserFavoriteGroupListDto getUserFavoriteMenuGroup() throws Throwable {
        return getUserFavoriteMenuGroup(true, false, false, null);
    }

    /*** 获取AllMenuGroup的值
 * @return 返回PortalUserFavoriteGroupListDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalUserFavoriteGroupListDto getAllMenuGroup() throws Throwable {
        return getUserFavoriteMenuGroup(false, true, false, null);
    }

    /*** 获取RootMenuGroup的值
 * @return 返回PortalUserFavoriteGroupListDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalUserFavoriteGroupListDto getRootMenuGroup() throws Throwable {
        return getUserFavoriteMenuGroup(true, false, true, null);
    }

    /*** 执行getMenuGroupByGroupId操作
 * @param rootGroupId 唯一标识符字符串
 * @return 返回PortalUserFavoriteGroupListDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalUserFavoriteGroupListDto getMenuGroupByGroupId(String rootGroupId) throws Throwable {
        return getUserFavoriteMenuGroup(true, false, false, rootGroupId);
    }

    /*** 执行getMenusByMenuName操作
 * @param menuName 名称
 * @return 返回PortalFavoriteGroupDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalFavoriteGroupDto getMenusByMenuName(String menuName) throws Throwable {
        // 默认菜单配置管理员用户名
        // 支持动态修改配置参数并生效
        final String ADMIN_USER_NAME = CoreContextUtil.getContextProperty(
                "portal.menu.user.name", "ibzadmin", "默认菜单配置管理员用户名");

        boolean isSuperUser = UserContext.getCurrent().isSuperuser();

        //获取用户统一资源
        List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUniresesByIsolation();
        if (!isSuperUser && CollectionUtil.isNullOrEmpty(sysUnireses)) {
            log.error("用户无任何资源权限");
            return new PortalFavoriteGroupDto();
        }

        boolean isEn = IbzSysUtils.isEnglish();
        boolean isTraCn = IbzSysUtils.isTraditionalChinese();

        IBaseMenuFavoriteService menuFavoriteService = getSystemRuntime().getBaseMenuFavoriteService();
        IBaseGroupMenuService groupMenuService = getSystemRuntime().getBaseGroupMenuService();
        SearchContextDTO sc;
        String userId = MENU_USERID_PREFIX + UserContext.getCurrent().getUserid();

        // 获取用户菜单信息
        sc = new SearchContextDTO();
        sc.eq(IBaseMenuFavoriteService.FIELD_USER_ID, userId);
        sc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseMenuFavoriteService.FIELD_POS));
        if (StringUtil.isNotEmpty(menuName)) {
            menuName = "%" + menuName + "%";
            if (isEn) {
                sc.like(IBaseMenuFavoriteService.FIELD_CAPTION2, menuName);
            } else if (isTraCn) {
                sc.like(IBaseMenuFavoriteService.FIELD_CAPTION3, menuName);
            } else {
                sc.like(IBaseMenuFavoriteService.FIELD_CAPTION, menuName);

            }
        }
        List<BaseMenuFavoriteDTO> menuDTOS = menuFavoriteService.selectDefault(sc);

        if (CollectionUtil.isNullOrEmpty(menuDTOS)) {
            ILoginAccountService userService = getSystemRuntime().getLoginAccountService();
            // 获取管理员用户信息
            sc = new SearchContextDTO();
            sc.eq(ILoginAccountService.FIELD_LOGINACCOUNTNAME, ADMIN_USER_NAME);
            List<LoginAccountDTO> users = userService.selectDefault(sc);
            if (users.isEmpty()) {
                log.error("管理员用户" + ADMIN_USER_NAME + "不存在");
                return new PortalFavoriteGroupDto();
            }
            String adminUserId = MENU_USERID_PREFIX + users.get(0).getUserId();

            // 用户未配置菜单或分组信息，使用admin用户的信息
            // 获取用户菜单信息
            sc = new SearchContextDTO();
            sc.eq(IBaseMenuFavoriteService.FIELD_USER_ID, adminUserId);
            if (StringUtil.isNotEmpty(menuName)) {
                menuName = "%" + menuName + "%";
                if (isEn) {
                    sc.like(IBaseMenuFavoriteService.FIELD_CAPTION2, menuName);
                } else if (isTraCn) {
                    sc.like(IBaseMenuFavoriteService.FIELD_CAPTION3, menuName);
                } else {
                    sc.like(IBaseMenuFavoriteService.FIELD_CAPTION, menuName);

                }
            }
            sc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseMenuFavoriteService.FIELD_POS));
            menuDTOS = menuFavoriteService.selectDefault(sc);
        }
        PortalFavoriteGroupDto resultDto = new PortalFavoriteGroupDto();

        List<PortalFavoriteMenuDto> menuDtoList = new ArrayList<>();
        for (BaseMenuFavoriteDTO menuDTO : menuDTOS) {
            menuDtoList.add(makeMenuResDto(menuDTO, isEn, isTraCn));
        }
        resultDto.setMenus(menuDtoList);
        return resultDto;
    }

    /**
     * 获取自定义菜单
     * @param isRemoveEmptyGroup 是否移除空组
     * @param isUnAuthMenuContained 是否返回无资源权限的菜单
     * @param isRootOnly 是否只返回根节点
     * @param rootGroupId 根节点ID，如果为空则查询所有根节点
     */
    private PortalUserFavoriteGroupListDto getUserFavoriteMenuGroup(
            boolean isRemoveEmptyGroup, boolean isUnAuthMenuContained,
            boolean isRootOnly, String rootGroupId) throws Throwable {
        // 默认菜单配置管理员用户名
        // 支持动态修改配置参数并生效
        final String ADMIN_USER_NAME = CoreContextUtil.getContextProperty(
                "portal.menu.user.name", "ibzadmin", "默认菜单配置管理员用户名");

        boolean isSuperUser = UserContext.getCurrent().isSuperuser();

        //获取用户统一资源
        List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUniresesByIsolation();
        if (!isSuperUser && CollectionUtil.isNullOrEmpty(sysUnireses)) {
            log.error("用户无任何资源权限");
            return new PortalUserFavoriteGroupListDto();
        }

        IBaseMenuFavoriteService menuFavoriteService = getSystemRuntime().getBaseMenuFavoriteService();
        IBaseGroupMenuService groupMenuService = getSystemRuntime().getBaseGroupMenuService();
        SearchContextDTO sc;
        String userId = MENU_USERID_PREFIX + UserContext.getCurrent().getUserid();

        // 获取用户菜单信息
        sc = new SearchContextDTO();
        sc.eq(IBaseMenuFavoriteService.FIELD_USER_ID, userId);
        sc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseMenuFavoriteService.FIELD_POS));
        List<BaseMenuFavoriteDTO> menuDTOS = menuFavoriteService.selectDefault(sc);

        // 获取用户菜单分组信息
        sc = new SearchContextDTO();
        sc.eq(IBaseGroupMenuService.FIELD_USER_ID, userId);
        sc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseGroupMenuService.FIELD_ORDERVALUE));
        List<BaseGroupMenuDTO> groupMenuDTOS = groupMenuService.selectDefault(sc);

        if (CollectionUtil.isNullOrEmpty(menuDTOS) || CollectionUtil.isNullOrEmpty(groupMenuDTOS)) {
            ILoginAccountService userService = getSystemRuntime().getLoginAccountService();
            // 获取管理员用户信息
            sc = new SearchContextDTO();
            sc.eq(ILoginAccountService.FIELD_LOGINACCOUNTNAME, ADMIN_USER_NAME);
            List<LoginAccountDTO> users = userService.selectDefault(sc);
            if (users.isEmpty()) {
                log.error("管理员用户" + ADMIN_USER_NAME + "不存在");
                return new PortalUserFavoriteGroupListDto();
            }
            String adminUserId = MENU_USERID_PREFIX + users.get(0).getUserId();

            // 用户未配置菜单或分组信息，使用admin用户的信息
            // 获取用户菜单信息
            sc = new SearchContextDTO();
            sc.eq(IBaseMenuFavoriteService.FIELD_USER_ID, adminUserId);
            sc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseMenuFavoriteService.FIELD_POS));
            menuDTOS = menuFavoriteService.selectDefault(sc);

            // 获取用户菜单分组信息
            sc = new SearchContextDTO();
            sc.eq(IBaseGroupMenuService.FIELD_USER_ID, adminUserId);
            sc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseGroupMenuService.FIELD_ORDERVALUE));
            groupMenuDTOS = groupMenuService.selectDefault(sc);
        }


        boolean isEn = IbzSysUtils.isEnglish();
        boolean isTraCn = IbzSysUtils.isTraditionalChinese();
        List<PortalFavoriteMenuDto> rootMenus = new ArrayList<>();
        // 将菜单数据按照groupId分组
        Map<String, List<PortalFavoriteMenuDto>> menuGroupMenuMap = new HashMap<>();
        for (BaseMenuFavoriteDTO menuDTO : menuDTOS) {
            if (!isUnAuthMenuContained && !isSuperUser && !sysUnireses.contains(menuDTO.getMenuId())
                    && StringUtil.isEmpty(menuDTO.getExternalLink())) {
                // 外链地址非空的不控制统一资源权限
                // 剔除没有权限的菜单
                continue;
            }

            PortalFavoriteMenuDto menuResDto = makeMenuResDto(menuDTO, isEn, isTraCn);
            if (isSuperUser || sysUnireses.contains(menuDTO.getMenuId())) {
                menuResDto.setUnauthFlag("0");
            } else {
                menuResDto.setUnauthFlag("1");
            }

            if (StringUtil.isEmpty(menuDTO.getBaseGroupMenuId())) {
                rootMenus.add(makeMenuResDto(menuDTO, isEn, isTraCn));
                continue;
            }

            if (menuGroupMenuMap.containsKey(menuDTO.getBaseGroupMenuId())) {
                menuGroupMenuMap.get(menuDTO.getBaseGroupMenuId()).add(menuResDto);
            } else {
                List<PortalFavoriteMenuDto> menuList = new ArrayList<>();
                menuList.add(menuResDto);
                menuGroupMenuMap.put(menuDTO.getBaseGroupMenuId(), menuList);
            }

//            if (isUnAuthMenuContained) {
//                PortalFavoriteMenuDto menuResDto = makeMenuResDto(menuDTO, isEn, isTraCn);
//                if (isSuperUser || sysUnireses.contains(menuDTO.getMenuId())) {
//                    menuResDto.setUnauthFlag("0");
//                } else {
//                    menuResDto.setUnauthFlag("1");
//                }
//                if (menuGroupMenuMap.containsKey(menuDTO.getBaseGroupMenuId())) {
//                    menuGroupMenuMap.get(menuDTO.getBaseGroupMenuId()).add(menuResDto);
//                } else {
//                    List<PortalFavoriteMenuDto> menuList = new ArrayList<>();
//                    menuList.add(menuResDto);
//                    menuGroupMenuMap.put(menuDTO.getBaseGroupMenuId(), menuList);
//                }
//            } else if (isSuperUser || sysUnireses.contains(menuDTO.getMenuId())) {
//                // 剔除没有权限的菜单
//                PortalFavoriteMenuDto menuResDto = makeMenuResDto(menuDTO, isEn, isTraCn);
//                if (menuGroupMenuMap.containsKey(menuDTO.getBaseGroupMenuId())) {
//                    menuGroupMenuMap.get(menuDTO.getBaseGroupMenuId()).add(menuResDto);
//                } else {
//                    List<PortalFavoriteMenuDto> menuList = new ArrayList<>();
//                    menuList.add(menuResDto);
//                    menuGroupMenuMap.put(menuDTO.getBaseGroupMenuId(), menuList);
//                }
//            }
        }

        PortalUserFavoriteGroupListDto resultDto = new PortalUserFavoriteGroupListDto();
        List<PortalFavoriteGroupDto> groups = new ArrayList<>();
        for (BaseGroupMenuDTO groupMenuDTO : groupMenuDTOS) {
            List<PortalFavoriteMenuDto> menuList;
            if (menuGroupMenuMap.containsKey(groupMenuDTO.getBaseGroupMenuId())) {
                menuList = menuGroupMenuMap.get(groupMenuDTO.getBaseGroupMenuId());
            } else {
                menuList = new ArrayList<>();
            }
            PortalFavoriteGroupDto group = makeGroupResDto(groupMenuDTO, menuList);
            // 只显示有子节点的组
            groups.add(group);
        }

        // group树形化
        List<PortalFavoriteGroupDto> rootGroups = new ArrayList<>();
        for (PortalFavoriteGroupDto group : groups) {
            if (StringUtil.isEmpty(group.getParentGroupId())) {
                if (StringUtil.isEmpty(rootGroupId) || rootGroupId.equals(group.getGroupMenuId())) {
                    // 如果指定了根节点，则只查询该根节点下的分组和菜单信息
                    
                    // 从根节点开始递归
                    addChildGroup(group, groups);
                    rootGroups.add(group);
                }
            }
        }

        if (isRemoveEmptyGroup) {
            rootGroups = removeEmptyGroup(rootGroups);
        }
        
        if (isRootOnly) {
            for (PortalFavoriteGroupDto rootGroup : rootGroups) {
                rootGroup.setMenus(null);
                rootGroup.setChildrenGroups(null);
            }
        }
        resultDto.setMenus(rootMenus);
        resultDto.setGroups(rootGroups);
        return resultDto;
    }

    // 移除菜单为空的组
    private List<PortalFavoriteGroupDto> removeEmptyGroup(List<PortalFavoriteGroupDto> rootGroups) {
        List<PortalFavoriteGroupDto> validGroups = new ArrayList<>();
        for (PortalFavoriteGroupDto rootGroup : rootGroups) {
            if (isExistMenu(rootGroup)) {
                if (CollectionUtil.isNotEmpty(rootGroup.getChildrenGroups())) {
                    rootGroup.setChildrenGroups(removeEmptyGroup(rootGroup.getChildrenGroups()));
                }
                validGroups.add(rootGroup);
            }
        }
        return validGroups;
    }

    // 当前组的所有子级节点中是否含有menu
    private boolean isExistMenu(PortalFavoriteGroupDto group) {
        if (CollectionUtil.isNotEmpty(group.getChildrenGroups())) {
            for (PortalFavoriteGroupDto childrenGroup : group.getChildrenGroups()) {
                if (isExistMenu(childrenGroup)) {
                    return true;
                }
            }
        }
        return CollectionUtil.isNotEmpty(group.getMenus());
    }

    private void addChildGroup(PortalFavoriteGroupDto dto, List<PortalFavoriteGroupDto> groups) {
        for (PortalFavoriteGroupDto group : groups) {
            if (dto.getGroupMenuId().equals(group.getParentGroupId())) {
                if (CollectionUtil.isNullOrEmpty(dto.getChildrenGroups())) {
                    dto.setChildrenGroups(new ArrayList<>());
                }
                dto.getChildrenGroups().add(group);
                // 递归处理
                addChildGroup(group, groups);
            }
        }
    }

    /*** 执行menuGroupFavoriteDel操作
 * @param delIds 唯一标识符字符串
 * @return 返回PortalUserFavoriteGroupListDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalUserFavoriteGroupListDto menuGroupFavoriteDel(String delIds) throws Throwable {
        IBaseGroupMenuService groupMenuService = getSystemRuntime().getBaseGroupMenuService();
        List<String> ids = Arrays.asList(delIds.split(","));
        groupMenuService.remove(ids);
        IBaseMenuFavoriteService menuFavoriteService = getSystemRuntime().getBaseMenuFavoriteService();
        menuFavoriteService.remove(ids);
        return new PortalUserFavoriteGroupListDto();
    }

    /*** 保存或存储数据
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void saveUserFavoriteMenuGroup(PortalUserFavoriteGroupListDto dto) throws Throwable {
        IBaseMenuFavoriteService menuFavoriteService = getSystemRuntime().getBaseMenuFavoriteService();
        IBaseGroupMenuService groupMenuService = getSystemRuntime().getBaseGroupMenuService();
        SearchContextDTO sc;
        String userId =  MENU_USERID_PREFIX + UserContext.getCurrent().getUserid();

        // 获取原收藏数据
        sc = new SearchContextDTO();
        sc.eq(IBaseMenuFavoriteService.FIELD_USER_ID, userId);
        List<BaseMenuFavoriteDTO> oldMenuList = menuFavoriteService.selectDefault(sc);
        sc = new SearchContextDTO();
        sc.eq(IBaseGroupMenuService.FIELD_USER_ID, userId);
        List<BaseGroupMenuDTO> oldGroupList = groupMenuService.selectDefault(sc);
        // 删除原收藏数据
        if (!oldMenuList.isEmpty()) {
            List<String> removeIds = oldMenuList.stream()
                    .map(BaseMenuFavoriteDTO::getBaseMenuFavoriteId)
                    .collect(Collectors.toList());
            log.info("删除旧菜单：" + removeIds.size());
            menuFavoriteService.remove(removeIds);
        }
        if (!oldGroupList.isEmpty()) {
            List<String> removeIds = oldGroupList.stream()
                    .map(BaseGroupMenuDTO::getBaseGroupMenuId)
                    .collect(Collectors.toList());
            log.info("删除旧分组：" + removeIds.size());
            groupMenuService.remove(removeIds);
        }

        List<PortalFavoriteGroupDto> groups = dto.getGroups();
        // 保存根层菜单
        if (CollectionUtil.isNotEmpty(dto.getMenus())) {
            List<BaseMenuFavoriteDTO> creatRootMenuList = new ArrayList<>();
            for (PortalFavoriteMenuDto menu : dto.getMenus()) {
                log.info("添加根层菜单：" + menu.getMenuId());
                creatRootMenuList.add(makeMenuFavoriteDTO(menu, userId, null));
            }
            log.info("保存根层菜单数：" + dto.getMenus().size());
            menuFavoriteService.rawCreate(creatRootMenuList, false);
        }
        log.info("保存根节点分组数：" + groups.size());
        if (!CollectionUtil.isNullOrEmpty(groups)) {
            List<BaseGroupMenuDTO> creatGroupList = new ArrayList<>();
            List<BaseMenuFavoriteDTO> creatMenuList = new ArrayList<>();
//            BaseGroupMenuDTO groupMenuDTO;
            AtomicInteger orderValue = new AtomicInteger(0);
            for (PortalFavoriteGroupDto group : groups) {
                makeGroupMenuTree(group, creatGroupList, null, orderValue, userId, creatMenuList);
//                // 汇总分组信息
//                groupMenuDTO = new BaseGroupMenuDTO();
//                groupMenuDTO.setBaseGroupMenuId(UuidGenerator.getUUID());
//                groupMenuDTO.setBaseGroupMenuName(group.getGroupMenuName());
////                groupMenuDTO.setOrderValue(group.getOrderValue());
//                groupMenuDTO.setParentGroupid(group.getParentGroupId());
//                groupMenuDTO.setOrderValue(orderValue++);
//                groupMenuDTO.setUserId(userId);
//                creatGroupList.add(groupMenuDTO);
//
//                // 汇总菜单信息
//                List<PortalFavoriteMenuDto> menus = group.getMenus();
//                if (!CollectionUtil.isNullOrEmpty(menus)) {
//                    BaseMenuFavoriteDTO menuFavoriteDTO;
//                    for (PortalFavoriteMenuDto menu : menus) {
//                        menuFavoriteDTO = new BaseMenuFavoriteDTO();
//                        menuFavoriteDTO.setBaseMenuFavoriteId(UuidGenerator.getUUID());
//                        menuFavoriteDTO.setMenuId(menu.getMenuId());
//                        menuFavoriteDTO.setBaseGroupMenuId(groupMenuDTO.getBaseGroupMenuId());
//                        menuFavoriteDTO.setPos(menu.getPos() * MENU_INDEX_UNIT);
//                        menuFavoriteDTO.setUserId(userId);
//                        menuFavoriteDTO.setIconClass(menu.getIconClass());
//                        menuFavoriteDTO.setColor(menu.getColor());
//                        menuFavoriteDTO.setSrc(menu.getSrc());
//                        menuFavoriteDTO.setCaption(menu.getCaption());
//                        menuFavoriteDTO.setPath(menu.getPath());
//                        menuFavoriteDTO.setApptag(menu.getApptag());
//                        menuFavoriteDTO.setCaption2(menu.getCaption2());
//                        menuFavoriteDTO.setCaption3(menu.getCaption3());
//                        menuFavoriteDTO.setFuncTag(menu.getFuncTag());
//                        menuFavoriteDTO.setTag(menu.getTag());
//                        creatMenuList.add(menuFavoriteDTO);
//                    }
//                }
            }
            log.info("保存分组数：" + creatGroupList.size());
            if (!creatGroupList.isEmpty()) {
                groupMenuService.rawCreate(creatGroupList, false);
            }
            log.info("保存菜单数：" + creatMenuList.size());
            if (!creatMenuList.isEmpty()) {
                menuFavoriteService.rawCreate(creatMenuList, false);
            }
        }
    }

    private void makeGroupMenuTree(PortalFavoriteGroupDto group, List<BaseGroupMenuDTO> creatGroupList, String parentId, AtomicInteger orderValue, String userId, List<BaseMenuFavoriteDTO> creatMenuList) {
        log.info("添加分组：" + group.getGroupMenuName());
        BaseGroupMenuDTO groupMenuDTO = new BaseGroupMenuDTO();
        groupMenuDTO.setBaseGroupMenuId(UuidGenerator.getUUID());
        groupMenuDTO.setBaseGroupMenuName(group.getGroupMenuName());
        groupMenuDTO.setBaseGroupMenuNameEn(group.getGroupMenuNameEn());
        groupMenuDTO.setParentGroupid(parentId);
//        groupMenuDTO.setOrderValue(orderValue.getAndIncrement());
        groupMenuDTO.setOrderValue(group.getOrderValue());
        groupMenuDTO.setUserId(userId);
        groupMenuDTO.setIconClass(group.getIconclass());
        creatGroupList.add(groupMenuDTO);

        // 汇总菜单信息
        List<PortalFavoriteMenuDto> menus = group.getMenus();
        if (!CollectionUtil.isNullOrEmpty(menus)) {
            BaseMenuFavoriteDTO menuFavoriteDTO;
            for (PortalFavoriteMenuDto menu : menus) {
                log.info("添加菜单：" + menu.getMenuId());
//                menuFavoriteDTO = new BaseMenuFavoriteDTO();
//                menuFavoriteDTO.setBaseMenuFavoriteId(UuidGenerator.getUUID());
//                menuFavoriteDTO.setMenuId(menu.getMenuId());
//                menuFavoriteDTO.setBaseGroupMenuId(groupMenuDTO.getBaseGroupMenuId());
////                menuFavoriteDTO.setPos((long)orderValue.getAndIncrement());
//                menuFavoriteDTO.setPos(menu.getPos());
//                menuFavoriteDTO.setUserId(userId);
//                menuFavoriteDTO.setIconClass(menu.getIconClass());
//                menuFavoriteDTO.setColor(menu.getColor());
//                menuFavoriteDTO.setSrc(menu.getSrc());
//                menuFavoriteDTO.setMyCaption(menu.getMyCaption());
//                menuFavoriteDTO.setMyCaptionEn(menu.getMyCaptionEn());
//                menuFavoriteDTO.setCaption(menu.getCaption());
//                menuFavoriteDTO.setPath(menu.getPath());
//                menuFavoriteDTO.setApptag(menu.getApptag());
//                menuFavoriteDTO.setCaption2(menu.getCaption2());
//                menuFavoriteDTO.setCaption3(menu.getCaption3());
//                menuFavoriteDTO.setFuncTag(menu.getFuncTag());
//                menuFavoriteDTO.setTag(menu.getTag());
//                creatMenuList.add(menuFavoriteDTO);
                creatMenuList.add(makeMenuFavoriteDTO(menu, userId, groupMenuDTO.getBaseGroupMenuId()));
            }
        }

        if (!CollectionUtil.isNullOrEmpty(group.getChildrenGroups())) {
            log.info("获取分组【" + groupMenuDTO.getBaseGroupMenuName() + "】的子分组数：" + group.getChildrenGroups().size());
            for (PortalFavoriteGroupDto childGroup : group.getChildrenGroups()) {
                makeGroupMenuTree(childGroup, creatGroupList, groupMenuDTO.getBaseGroupMenuId(), orderValue, userId, creatMenuList);
            }
        }
    }

    private BaseMenuFavoriteDTO makeMenuFavoriteDTO(PortalFavoriteMenuDto inputDto, String userId, String groupMenuId) {
        BaseMenuFavoriteDTO menuFavoriteDTO = new BaseMenuFavoriteDTO();
        menuFavoriteDTO.setBaseMenuFavoriteId(UuidGenerator.getUUID());
        menuFavoriteDTO.setMenuId(inputDto.getMenuId());
        menuFavoriteDTO.setBaseGroupMenuId(groupMenuId);
        menuFavoriteDTO.setPos(inputDto.getPos());
        menuFavoriteDTO.setUserId(userId);
        menuFavoriteDTO.setIconClass(inputDto.getIconClass());
        menuFavoriteDTO.setColor(inputDto.getColor());
        menuFavoriteDTO.setSrc(inputDto.getSrc());
        menuFavoriteDTO.setMyCaption(inputDto.getMyCaption());
        menuFavoriteDTO.setMyCaptionEn(inputDto.getMyCaptionEn());
        menuFavoriteDTO.setCaption(inputDto.getCaption());
        menuFavoriteDTO.setPath(inputDto.getPath());
        menuFavoriteDTO.setApptag(inputDto.getApptag());
        menuFavoriteDTO.setCaption2(inputDto.getCaption2());
        menuFavoriteDTO.setCaption3(inputDto.getCaption3());
        menuFavoriteDTO.setFuncTag(inputDto.getFuncTag());
        menuFavoriteDTO.setTag(inputDto.getTag());
        menuFavoriteDTO.setExternalLink(inputDto.getExternalLink());
        menuFavoriteDTO.setPortalSign(inputDto.getPortalSign());
        return menuFavoriteDTO;
    }

    /*** 获取MenuFavoriteList的值
 * @return 返回List<BaseMenuFavoriteDTO>类型的列表
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public List<BaseMenuFavoriteDTO> getMenuFavoriteList() throws Throwable {
        IBaseMenuFavoriteService menuFavoriteService = getSystemRuntime().getBaseMenuFavoriteService();
        String userId = "F_"+UserContext.getCurrent().getUserid();
        SearchContextDTO query = new SearchContextDTO();
        query.eq(IBaseMenuFavoriteService.FIELD_USER_ID, userId);
        query.setPageSort(Sort.by(Sort.Direction.ASC, IBaseMenuFavoriteService.FIELD_POS));
        return menuFavoriteService.selectDefault(query);
    }

    /*** 保存或存储数据
 * @param list 列表数据
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void saveMenuFavoriteList(List<BaseMenuFavoriteDTO> list) throws Throwable {
        IBaseMenuFavoriteService menuFavoriteService = getSystemRuntime().getBaseMenuFavoriteService();
        String userId = "F_"+UserContext.getCurrent().getUserid();
        // 获取原收藏数据
        SearchContextDTO query = new SearchContextDTO();
        query.eq(IBaseMenuFavoriteService.FIELD_USER_ID,userId);
        List<BaseMenuFavoriteDTO> favoriteList = menuFavoriteService.selectDefault(query);
        // 删除原收藏数据
        if (CollectionUtils.isNotEmpty(favoriteList)) {
            List<String> removeIds = favoriteList.stream()
                    .map(BaseMenuFavoriteDTO::getBaseMenuFavoriteId)
                    .collect(Collectors.toList());
            menuFavoriteService.remove(removeIds);
        }

        if (CollectionUtils.isNotEmpty(list)) {
            // 保存
            List<BaseMenuFavoriteDTO> creatList = list.stream().map(convertToDbDto(userId)).collect(Collectors.toList());
            menuFavoriteService.rawCreate(creatList);
        }
    }

    /*** 获取MenuHistory的值
 * @return 返回List<BaseMenuFavoriteDTO>类型的列表
 */
    @Override
    public List<BaseMenuFavoriteDTO> getMenuHistory() {
        String key = REDIS_KEY_PREFIX_MENU_HISTORY + UserContext.getCurrent().getUserid();
        BoundListOperations<String, Object> listOps = redisTemplate.boundListOps(key);

        List<Object> range = listOps.range(0, -1);
        if (CollectionUtil.isNullOrEmpty(range)) {
            return new ArrayList<>();
        }
        return range.stream()
                .map(Object::toString)
                .distinct()
                .limit(16)
                .map(it -> JSONObject.parseObject(it, BaseMenuFavoriteDTO.class))
                .collect(Collectors.toList());
    }

    /*** 保存或存储数据
 * @param menu 参数
 */
    @Override
    public void saveMenuHistory(BaseMenuFavoriteDTO menu) {
        String key = REDIS_KEY_PREFIX_MENU_HISTORY + UserContext.getCurrent().getUserid();
        BoundListOperations<String, Object> listOps = redisTemplate.boundListOps(key);
        // 限制集合长度，避免占用过多内存
        Long size = listOps.size();
        if (size != null && size > MENU_HISTORY_MAX_SIZE) {
            listOps.rightPop();
        }
        listOps.leftPush(JSONObject.toJSONString(menu));
        listOps.expire(MENU_HISTORY_DAYS, TimeUnit.DAYS);
    }

    /*** 获取PortalImages的值
 * @return 返回PortalImageDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalImageDto getPortalImages() throws Throwable {
        BaseSysConfigDTO baseSysConfigDTO = baseSysConfigService.getData("");
        PortalImageDto imageDto = new PortalImageDto();
        imageDto.setLoginbackgrd(baseSysConfigDTO.getLoginBackgrd());
        imageDto.setLoginlogo(baseSysConfigDTO.getLoginLogo());
        imageDto.setCompanyLogo(baseSysConfigDTO.getCompanyLogo());
        imageDto.setLoginsysname(baseSysConfigDTO.getLoginSysname());
        imageDto.setPortalBasePic(baseSysConfigDTO.getPortalBasePic());
        return imageDto;
    }

    /*** 执行importMenuGroup操作
 * @param file 文件对象
 * @return 返回PortalUserFavoriteGroupListDto类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public PortalUserFavoriteGroupListDto importMenuGroup(MultipartFile file) throws Throwable {
        List<PortalMenuExcelDto> dataList = EasyExcel.read(file.getInputStream()).head(PortalMenuExcelDto.class)
                .sheet("我的菜单").doReadSync();

        final String rootMenusKey = "rootMenus";
        PortalUserFavoriteGroupListDto dto = new PortalUserFavoriteGroupListDto();
        Map<Integer, List<String>> errMsgMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(dataList)) {
            // 组菜单编号Set
            Set<String> groupNoSet = dataList.stream().filter(data -> StringUtil.isEmptyByTrim(data.getResourceId()))
                    .map(PortalMenuExcelDto::getMenuNo).collect(Collectors.toSet());

            Map<String, List<PortalMenuExcelDto>> dataMap = new HashMap<>();
            List<PortalFavoriteGroupDto> rootGroups = new ArrayList<>();
            List<PortalFavoriteMenuDto> rootMenus = new ArrayList<>();

            // 菜单编号唯一校验Set
            Set<String> menuNoSet = new HashSet<>();
            // excel行号
            int rowNum = 2;
            for (PortalMenuExcelDto data : dataList) {
                data.setRowNum(rowNum++);
                if (StringUtil.isEmptyByTrim(data.getMenuNo())) {
                    addErrMsg(errMsgMap, data.getRowNum(), "菜单编码不能为空");
                    continue;
                }
                if (menuNoSet.contains(data.getMenuNo())) {
                    addErrMsg(errMsgMap, data.getRowNum(), "菜单编码不能重复");
                    continue;
                } else {
                    menuNoSet.add(data.getMenuNo());
                }
                if (data.getMenuNo().equals(data.getParentMenuNo())) {
                    addErrMsg(errMsgMap, data.getRowNum(), "菜单编号与上级菜单编号不可以相同");
                    continue;
                }
                if (StringUtil.isEmptyByTrim(data.getMenuName()) && StringUtil.isEmptyByTrim(data.getResourceId())) {
                    addErrMsg(errMsgMap, data.getRowNum(), "自定义菜单名称和统一资源编码不能都为空");
                } else {
                    if (StringUtil.isEmptyByTrim(data.getParentMenuNo())) {
                        // 处理根节点
                        if (StringUtil.isEmptyByTrim(data.getResourceId())) {
                            // 根层group
                            PortalFavoriteGroupDto rootGroup = new PortalFavoriteGroupDto();
                            rootGroup.setGroupMenuId(data.getMenuNo());
                            rootGroup.setGroupMenuName(data.getMenuName());
                            rootGroup.setGroupMenuNameEn(data.getMenuNameEn());
                            if (IbzSysUtils.isEnglish()) {
                                rootGroup.setGroupMenuNameLocale(data.getMenuNameEn());
                            } else {
                                rootGroup.setGroupMenuNameLocale(data.getMenuName());
                            }
                            if (StringUtil.isEmpty(rootGroup.getGroupMenuNameLocale())) {
                                rootGroup.setGroupMenuNameLocale(data.getMenuName());
                            }
                            rootGroup.setOrderValue(data.getOrderValue());
                            rootGroup.setIconclass(data.getIconClass());
                            rootGroups.add(rootGroup);
                        } else {
                            // 根层菜单
                            if (!dataMap.containsKey(rootMenusKey)) {
                                dataMap.put(rootMenusKey, new ArrayList<>());
                            }
                            dataMap.get(rootMenusKey).add(data);
                        }
                    } else {
                        if (!groupNoSet.contains(data.getParentMenuNo())) {
                            addErrMsg(errMsgMap, data.getRowNum(), "上级菜单编号【" + data.getParentMenuNo() + "】在导入数据中不存在或不是分组的编号");
                        } else {
                            // 子节点map
                            if (!dataMap.containsKey(data.getParentMenuNo())) {
                                dataMap.put(data.getParentMenuNo(), new ArrayList<>());
                            }
                            dataMap.get(data.getParentMenuNo()).add(data);
                        }
                    }
                }
            }
            if (!errMsgMap.isEmpty()) {
                dto.setErrMsgMap(errMsgMap);
                return dto;
            }

            // 资源id为key的MenuItem MAP
            Map<String, MenuItem> menuItemMap = new HashMap<>();
            List<Menu> allMenus =  baseUAAResource.getAllMenuItems(true, false);
            if (CollectionUtil.isNotEmpty(allMenus)) {
                allMenus.forEach(menu -> addToMenuItemMap(menuItemMap, menu.getMenuItems(), menu));
            }

            // 获取用户统一资源
            List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUniresesByIsolation();

            // 组装子节点数据
            rootGroups.forEach(group -> addToMenuExcel(group, dataMap, errMsgMap, menuItemMap, sysUnireses));
//            dto.setGroups(removeEmptyGroup(rootGroups));
            dto.setGroups(rootGroups);

            // 组装根层菜单数据
            if (dataMap.containsKey(rootMenusKey) && CollectionUtil.isNotEmpty(dataMap.get(rootMenusKey))) {
                dataMap.get(rootMenusKey).forEach(menu -> addToPortalFavoriteMenuDtoList(menu, rootMenus, null,
                        errMsgMap, menuItemMap, sysUnireses));
            }
            dto.setMenus(rootMenus);
        }
        return dto;
    }

    private void addToMenuItemMap(Map<String, MenuItem> menuItemMap, List<MenuItem> menuItems, Menu menu) {
        if (CollectionUtil.isEmpty(menuItems)) {
            return;
        }

        menuItems.forEach(menuItem -> {
            // linkUrl保存根菜单app
            menuItem.setLinkUrl(menu.getApp());
            // mobLinkUrl保存根菜单system
            menuItem.setMobLinkUrl(menu.getSystem());
            menuItemMap.put(menuItem.getResourceId(), menuItem);
            // 递归
            addToMenuItemMap(menuItemMap, menuItem.getChildren(), menu);
        });
    }

    private void addToMenuExcel(PortalFavoriteGroupDto group, Map<String, List<PortalMenuExcelDto>> dataMap,
                                Map<Integer, List<String>> errMsgMap, Map<String, MenuItem> menuItemMap, List<String> sysUnireses) {

        List<PortalFavoriteMenuDto> childMenus = new ArrayList<>();
        List<PortalFavoriteGroupDto> childGroups = new ArrayList<>();
        List<PortalMenuExcelDto> childDatas = dataMap.get(group.getGroupMenuId());
        if (CollectionUtil.isNotEmpty(childDatas)) {

            childDatas.forEach(childData -> {
                if (StringUtil.isNotEmptyByTrim(childData.getResourceId())) {
                    // 获取菜单信息
                    addToPortalFavoriteMenuDtoList(childData, childMenus, group.getGroupMenuId(),
                            errMsgMap, menuItemMap, sysUnireses);
//                    if (menuItemMap.containsKey(childData.getResourceId())) {
//                        // 添加组内菜单
//                        PortalFavoriteMenuDto childMenu = new PortalFavoriteMenuDto();
//
//                        // 用户是否拥有该菜单的权限
//                        if (sysUnireses.contains(childData.getResourceId())) {
//                            childMenu.setUnauthFlag("0");
//                        } else {
//                            childMenu.setUnauthFlag("1");
//                        }
//
//                        childMenu.setMenuId(childData.getResourceId());
//                        childMenu.setGroupMenuId(group.getGroupMenuId());
//                        childMenu.setMyCaption(childData.getMenuName());
//                        childMenu.setMyCaptionEn(childData.getMenuNameEn());
//                        childMenu.setPos(childData.getOrderValue() == null ? null : childData.getOrderValue().longValue());
//
//                        // 获取菜单信息
//                        MenuItem menuItem = menuItemMap.get(childData.getResourceId());
//                        childMenu.setCaption(menuItem.getCaption());
//                        childMenu.setCaption2(menuItem.getCaption2());
//                        childMenu.setCaption3(menuItem.getCaption3());
//                        childMenu.setTag(menuItem.getTag());
//                        childMenu.setFuncTag(menuItem.getFuncTag());
//                        childMenu.setIconClass(childData.getIconClass());
//                        // linkUrl保存的是根菜单的app
//                        childMenu.setApptag(menuItem.getLinkUrl());
//                        // mobLinkUrl保存的是根菜单的system
//                        childMenu.setPath(menuItem.getMobLinkUrl());
//                        childMenu.setColor("");
//                        childMenu.setSrc("");
//
//                        childMenus.add(childMenu);
//                    } else {
//                        addErrMsg(errMsgMap, childData.getRowNum(), "统一资源编码【" + childData.getResourceId() + "】不存在或没有权限");
//                    }
                } else {
                    // 添加子组
                    PortalFavoriteGroupDto childGroup = new PortalFavoriteGroupDto();
                    childGroup.setGroupMenuId(childData.getMenuNo());
                    childGroup.setParentGroupId(group.getGroupMenuId());
                    childGroup.setGroupMenuName(childData.getMenuName());
                    childGroup.setGroupMenuNameEn(childData.getMenuNameEn());
                    if (IbzSysUtils.isEnglish()) {
                        childGroup.setGroupMenuNameLocale(childData.getMenuNameEn());
                    } else {
                        childGroup.setGroupMenuNameLocale(childData.getMenuName());
                    }
                    if (StringUtil.isEmpty(childGroup.getGroupMenuNameLocale())) {
                        childGroup.setGroupMenuNameLocale(childData.getMenuName());
                    }
                    childGroup.setOrderValue(childData.getOrderValue());
                    childGroup.setIconclass(childData.getIconClass());
                    childGroups.add(childGroup);
                    // 递归处理子组数据
                    addToMenuExcel(childGroup, dataMap, errMsgMap, menuItemMap, sysUnireses);
                }
            });

            group.setMenus(childMenus);
            group.setChildrenGroups(childGroups);
        }
    }

    private void addToPortalFavoriteMenuDtoList(PortalMenuExcelDto menu, List<PortalFavoriteMenuDto> menus, String groupMenuId,
                         Map<Integer, List<String>> errMsgMap, Map<String, MenuItem> menuItemMap, List<String> sysUnireses) {
        // 获取菜单信息
        if (menuItemMap.containsKey(menu.getResourceId()) || StringUtil.isNotEmpty(menu.getExternalLink())) {
            // 添加组内菜单
            PortalFavoriteMenuDto childMenu = new PortalFavoriteMenuDto();

            // 用户是否拥有该菜单的权限
            if (sysUnireses.contains(menu.getResourceId()) || StringUtil.isNotEmpty(menu.getExternalLink())) {
                childMenu.setUnauthFlag("0");
            } else {
                childMenu.setUnauthFlag("1");
            }

            childMenu.setMenuId(menu.getResourceId());
            childMenu.setGroupMenuId(groupMenuId);
            childMenu.setMyCaption(menu.getMenuName());
            childMenu.setMyCaptionEn(menu.getMenuNameEn());
            childMenu.setPos(menu.getOrderValue() == null ? null : menu.getOrderValue().longValue());

            // 获取菜单信息
            if (menuItemMap.containsKey(menu.getResourceId())) {
                MenuItem menuItem = menuItemMap.get(menu.getResourceId());
                childMenu.setCaption(menuItem.getCaption());
                childMenu.setCaption2(menuItem.getCaption2());
                childMenu.setCaption3(menuItem.getCaption3());
                childMenu.setTag(menuItem.getTag());
                childMenu.setFuncTag(menuItem.getFuncTag());
                // linkUrl保存的是根菜单的app
                childMenu.setApptag(menuItem.getLinkUrl());
                // mobLinkUrl保存的是根菜单的system
                childMenu.setPath(menuItem.getMobLinkUrl());
            }
            childMenu.setColor("");
            childMenu.setSrc("");
            childMenu.setIconClass(menu.getIconClass());
            childMenu.setExternalLink(menu.getExternalLink());
            childMenu.setPortalSign(menu.getPortalSign());

            menus.add(childMenu);
        } else {
            addErrMsg(errMsgMap, menu.getRowNum(), "统一资源编码【" + menu.getResourceId() + "】不存在或没有权限");
        }
    }

    private void addErrMsg(Map<Integer, List<String>> errMsgMap, int rowIndex, String msg) {
        if (!errMsgMap.containsKey(rowIndex)) {
            errMsgMap.put(rowIndex, new ArrayList<>());
        }
        errMsgMap.get(rowIndex).add("第" + rowIndex + "行，" + msg + "\n");
    }

    /*** 执行exportMenuGroup操作
 * @param response 响应对象
 * @param isMyMenu 布尔值参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void exportMenuGroup(HttpServletResponse response, boolean isMyMenu) throws Throwable {
        PortalUserFavoriteGroupListDto menuGroupData;
        if (isMyMenu) {
            // https://zentao.digital-tsuite.com.cn/zentao/index.php?m=story&f=view&storyID=5918
            // 导出数据包括有权限和没权限的菜单项以及空
            menuGroupData =  getUserFavoriteMenuGroup(false, true, false, null);
        } else {
            menuGroupData =  getUserAllMenus();
        }

        List<PortalMenuExcelDto> dataList = new ArrayList<>();
        AtomicInteger menuNo = new AtomicInteger(1);

        // 根级菜单
        if (CollectionUtil.isNotEmpty(menuGroupData.getMenus())) {
            for (PortalFavoriteMenuDto menu : menuGroupData.getMenus()) {
                dataList.add(makeMenuExcel(menu, menuNo, null));
            }
        }

        if (CollectionUtil.isNotEmpty(menuGroupData.getGroups())) {
            for (PortalFavoriteGroupDto group : menuGroupData.getGroups()) {
                makeGroupMenuExcel(menuNo, group, dataList, null);
            }
        }

        response.setContentType("application/octet-stream; charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=PORTAL_MY_MENU.xlsx");
        try(InputStream fileInputStream = this.getClass().getResourceAsStream("/template/PORTAL_MY_MENU.xlsx")) {
            EasyExcel.write(response.getOutputStream()).withTemplate(fileInputStream)
                    .excelType(ExcelTypeEnum.XLSX).sheet("我的菜单").doWrite(dataList);
        }
    }

    private PortalUserFavoriteGroupListDto getUserAllMenus() {

        PortalUserFavoriteGroupListDto resultDto = new PortalUserFavoriteGroupListDto();

        // 资源id为key的MenuItem MAP
        List<Menu> sourceMenus =  baseUAAResource.getAllMenuItems(false, false);

        List<PortalFavoriteGroupDto> groups = new ArrayList<>();
        PortalFavoriteGroupDto groupDto;
        int orderValue = 0;
        for (Menu sourceMenu : sourceMenus) {
            groupDto = new PortalFavoriteGroupDto();
            groupDto.setGroupMenuName(sourceMenu.getCaption());
            groupDto.setGroupMenuNameEn(sourceMenu.getCaption2());
            groupDto.setOrderValue(orderValue++);
            groupDto.setIconclass(sourceMenu.getIcon());

            fillGroupMenuDatas(groupDto, sourceMenu.getMenuItems());

            groups.add(groupDto);
        }
        resultDto.setGroups(groups);
        return resultDto;
    }

    private void fillGroupMenuDatas(PortalFavoriteGroupDto groupDto, List<MenuItem> sourceMenuItems) {

        List<PortalFavoriteGroupDto> childGroupDtos = new ArrayList<>();
        PortalFavoriteGroupDto childGroupDto;

        int orderValue = 0;
        List<PortalFavoriteMenuDto> menuDtos = new ArrayList<>();
        PortalFavoriteMenuDto menuDto;
        for (MenuItem sourceMenuItem : sourceMenuItems) {
            if (CollectionUtil.isNullOrEmpty(sourceMenuItem.getChildren())) {
                // 是叶节点，保存为菜单
                menuDto = new PortalFavoriteMenuDto();
                menuDto.setCaption(sourceMenuItem.getCaption());
                menuDto.setMyCaption(sourceMenuItem.getCaption());
                menuDto.setCaption2(sourceMenuItem.getCaption2());
                menuDto.setMyCaptionEn(sourceMenuItem.getCaption2());
                menuDto.setMenuId(sourceMenuItem.getResourceId());
                menuDto.setPos((long) orderValue++);
                menuDto.setIconClass(sourceMenuItem.getIcon());

                menuDtos.add(menuDto);
            } else {
                // 不是叶节点，保存为分组
                childGroupDto = new PortalFavoriteGroupDto();
                childGroupDto.setGroupMenuName(sourceMenuItem.getCaption());
                childGroupDto.setGroupMenuNameEn(sourceMenuItem.getCaption2());
                childGroupDto.setOrderValue(orderValue++);
                childGroupDto.setIconclass(sourceMenuItem.getIcon());

                childGroupDtos.add(childGroupDto);

                // 递归处理子节点
                fillGroupMenuDatas(childGroupDto, sourceMenuItem.getChildren());
            }
        }

        if (!menuDtos.isEmpty()) {
            groupDto.setMenus(menuDtos);
        }

        if (!childGroupDtos.isEmpty()) {
            groupDto.setChildrenGroups(childGroupDtos);
        }
    }

    private void makeGroupMenuExcel(AtomicInteger menuNo, PortalFavoriteGroupDto group, List<PortalMenuExcelDto> dataList, String parentMenuNo) {
        PortalMenuExcelDto groupDTO = new PortalMenuExcelDto();
        groupDTO.setMenuNo(String.valueOf(menuNo.getAndIncrement()));
        groupDTO.setMenuName(group.getGroupMenuName());
        groupDTO.setMenuNameEn(group.getGroupMenuNameEn());
        groupDTO.setParentMenuNo(parentMenuNo);
        groupDTO.setResourceId(null);
        groupDTO.setOrderValue(group.getOrderValue());
        groupDTO.setIconClass(group.getIconclass());
        dataList.add(groupDTO);

        // 汇总菜单信息
        List<PortalFavoriteMenuDto> menus = group.getMenus();
        if (!CollectionUtil.isNullOrEmpty(menus)) {
//            PortalMenuExcelDto menuDTO;
            for (PortalFavoriteMenuDto menu : menus) {
//                menuDTO = new PortalMenuExcelDto();
//                String menuName = menu.getMyCaption();
//                if (StringUtil.isEmptyByTrim(menuName)) {
//                    menuName = menu.getCaption();
//                }
//                String menuNameEn = menu.getMyCaptionEn();
//                if (StringUtil.isEmptyByTrim(menuNameEn)) {
//                    menuNameEn = menu.getCaption2();
//                }
//                menuDTO.setMenuNo(String.valueOf(menuNo.getAndIncrement()));
//                menuDTO.setMenuName(menuName);
//                menuDTO.setMenuNameEn(menuNameEn);
//                menuDTO.setParentMenuNo(groupDTO.getMenuNo());
//                menuDTO.setResourceId(menu.getMenuId());
//                menuDTO.setOrderValue(menu.getPos() == null ? null : menu.getPos().intValue());
//                menuDTO.setIconClass(menu.getIconClass());
//                menuDTO.setExternalLink(menu.getExternalLink());
//                dataList.add(menuDTO);
                dataList.add(makeMenuExcel(menu, menuNo, groupDTO.getMenuNo()));
            }
        }

        if (!CollectionUtil.isNullOrEmpty(group.getChildrenGroups())) {
            for (PortalFavoriteGroupDto childGroup : group.getChildrenGroups()) {
                makeGroupMenuExcel(menuNo, childGroup, dataList, groupDTO.getMenuNo());
            }
        }
    }

    private PortalMenuExcelDto makeMenuExcel(PortalFavoriteMenuDto menu, AtomicInteger menuNo, String parentMenuNo) {
        PortalMenuExcelDto menuDTO = new PortalMenuExcelDto();
        String menuName = menu.getMyCaption();
        if (StringUtil.isEmptyByTrim(menuName)) {
            menuName = menu.getCaption();
        }
        String menuNameEn = menu.getMyCaptionEn();
        if (StringUtil.isEmptyByTrim(menuNameEn)) {
            menuNameEn = menu.getCaption2();
        }
        menuDTO.setMenuNo(String.valueOf(menuNo.getAndIncrement()));
        menuDTO.setMenuName(menuName);
        menuDTO.setMenuNameEn(menuNameEn);
        menuDTO.setParentMenuNo(parentMenuNo);
        menuDTO.setResourceId(menu.getMenuId());
        menuDTO.setOrderValue(menu.getPos() == null ? null : menu.getPos().intValue());
        menuDTO.setIconClass(menu.getIconClass());
        menuDTO.setExternalLink(menu.getExternalLink());
        menuDTO.setPortalSign(menu.getPortalSign());
        return menuDTO;
    }

    private static Function<BaseMenuFavoriteDTO, BaseMenuFavoriteDTO> convertToDbDto(String userId) {
        return it -> {
            BaseMenuFavoriteDTO dto = new BaseMenuFavoriteDTO();
            dto.setRemarkName(it.getRemarkName());
            dto.setMenuId(it.getMenuId());
            dto.setUserId(userId);
            if (it.getPos() != null) {
                dto.setPos(it.getPos() * MENU_INDEX_UNIT);
            }
            dto.setBaseMenuFavoriteId(UuidGenerator.getUUID());
            return dto;
        };
    }

    private PortalFavoriteGroupDto makeGroupResDto(BaseGroupMenuDTO groupMenuDTO, List<PortalFavoriteMenuDto> menus) {
        PortalFavoriteGroupDto group = new PortalFavoriteGroupDto();
        group.setParentGroupId(groupMenuDTO.getParentGroupid());
        group.setGroupMenuId(groupMenuDTO.getBaseGroupMenuId());
        group.setGroupMenuName(groupMenuDTO.getBaseGroupMenuName());
        group.setGroupMenuNameEn(groupMenuDTO.getBaseGroupMenuNameEn());
        if (IbzSysUtils.isEnglish()) {
            group.setGroupMenuNameLocale(groupMenuDTO.getBaseGroupMenuNameEn());
        } else {
            group.setGroupMenuNameLocale(groupMenuDTO.getBaseGroupMenuName());
        }
        if (StringUtil.isEmpty(group.getGroupMenuNameLocale())) {
            group.setGroupMenuNameLocale(groupMenuDTO.getBaseGroupMenuName());
        }
        group.setOrderValue(groupMenuDTO.getOrderValue());
        group.setIconclass(groupMenuDTO.getIconClass());
//        group.setUserId(groupMenuDTO.getUserId());
        groupMenuDTO.setParentGroupid(group.getParentGroupId());
        group.setMenus(menus);
        return group;
    }

    private PortalFavoriteMenuDto makeMenuResDto(BaseMenuFavoriteDTO menuDTO, boolean isEn, boolean isTraCn) {
        PortalFavoriteMenuDto menu = new PortalFavoriteMenuDto();
        menu.setBaseMenuFavoriteId(menuDTO.getBaseMenuFavoriteId());
        menu.setMenuId(menuDTO.getMenuId());
        menu.setPos(menuDTO.getPos());
        menu.setGroupMenuId(menuDTO.getBaseGroupMenuId());
        menu.setSrc(menuDTO.getSrc());
        menu.setMyCaption(menuDTO.getMyCaption());
        menu.setMyCaptionEn(menuDTO.getMyCaptionEn());
        if (isEn) {
            // 英语
            menu.setMyCaptionLocale(menuDTO.getMyCaptionEn());
            menu.setCaptionLocale(menuDTO.getCaption2());
        } else {
            menu.setMyCaptionLocale(menuDTO.getMyCaption());
            if (isTraCn) {
                // 繁体中文
                menu.setCaptionLocale(menuDTO.getCaption3());
            } else {
                // 简体中文
                menu.setCaptionLocale(menuDTO.getCaption());
            }
        }
        if (StringUtil.isEmpty(menu.getCaptionLocale())) {
            menu.setCaptionLocale(menuDTO.getCaption());
        }
        menu.setIconClass(menuDTO.getIconClass());
        menu.setColor(menuDTO.getColor());
        menu.setPath(menuDTO.getPath());
        menu.setApptag(menuDTO.getApptag());
        menu.setCaption(menuDTO.getCaption());
        menu.setCaption2(menuDTO.getCaption2());
        menu.setCaption3(menuDTO.getCaption3());
        menu.setFuncTag(menuDTO.getFuncTag());
        menu.setTag(menuDTO.getTag());
        menu.setExternalLink(menuDTO.getExternalLink());
        menu.setPortalSign(menuDTO.getPortalSign());
        return menu;
    }
}
