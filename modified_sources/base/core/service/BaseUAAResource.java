package com.deloitte.tms.base.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseMenuDTO;
import com.deloitte.tms.base.core.base.dto.BaseMenuItemDTO;
import com.deloitte.tms.base.core.base.dto.BaseSubSystemDTO;
import com.deloitte.tms.base.core.base.dto.BaseSysConfigDTO;
import com.deloitte.tms.base.core.base.service.IBaseMenuItemService;
import com.deloitte.tms.base.core.base.service.IBaseMenuService;
import com.deloitte.tms.base.core.base.service.IBaseSubSystemService;
import com.deloitte.tms.base.core.base.service.IBaseSysConfigService;
import com.deloitte.tms.base.core.common.dto.LoginAccountDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDataDTO;
import com.deloitte.tms.base.core.common.service.ILoginAccountService;
import com.deloitte.tms.base.core.common.service.IUserRoleDataService;
import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.runtime.BaseSystemGatewayUAAUtils;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.cache.CacheManagerFactory;
import com.deloitte.tms.core.cache.ICacheManager;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tsuite.core.security.domain.Menu;
import com.deloitte.tsuite.core.security.domain.MenuItem;
import com.fasterxml.jackson.databind.node.ArrayNode;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.security.AuthorizationLogin;
import net.ibizsys.central.r8.service.R8UAAResourceBase;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.central.util.SearchGroupCond;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.util.Conditions;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户认证接口
 */
@RestController
public class BaseUAAResource extends R8UAAResourceBase {
	private static final Log log = LogFactory.getLog(BaseUAAResource.class);

	@Autowired
	BaseSystemGatewayUAAUtils ir8SystemGatewayUAAUtils;

	/*** 执行onLogin操作
 * @param authorizationLogin 参数
 * @return 返回AuthenticationUser类型的对象
 */
	@Override
	public AuthenticationUser onLogin(@Validated @RequestBody AuthorizationLogin authorizationLogin) {
		try {
			return ir8SystemGatewayUAAUtils.login(authorizationLogin.getUsername(), authorizationLogin.getPassword());
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	protected AuthenticationUser onLoginByUsername(String system, String orgid, String username) {
		AuthenticationUser user = null;
		if (StringUtils.isEmpty(system) || "undefined".equals(system)) {
			user = ir8SystemGatewayUAAUtils.loadUserByUsername(username);
		} else {
			user = ir8SystemGatewayUAAUtils.loadUserByUsername(system, orgid, username);
		}
		return user;
	}

	protected List<JSONObject> onGetOrgSystem(String srfdcsystem) {
		return ir8SystemGatewayUAAUtils.getOrgSystem(srfdcsystem);
	}

	@Override
	protected ArrayNode onGetSysUserRoleInfos() {
		return ir8SystemGatewayUAAUtils.getSysUserRoleInfos();
	}

	@Override
	protected List<Boolean> onTestSysUnires(List<String> uniReses) {
		return ir8SystemGatewayUAAUtils.testSysUnires(uniReses);
	}

	@Override
	protected List<String> onGetSysUnireses() {
		return ir8SystemGatewayUAAUtils.getSysUnireses();
	}

	@Autowired
	IBaseMenuItemService baseMenuItemService;

	@Autowired
	IBaseMenuService baseMenuService;

	@Autowired
	ILoginAccountService loginAccountService;

	@Autowired
	IBaseUserService baseUserService;

	/**
	 * 保存用户默认语言
	 * @param lang
	 * @return
	 */
	@GetMapping({"/uaa/switchlang/{lang}"})
	public ResponseEntity<Boolean> switchLanguage(@PathVariable("lang") String lang) {
		try {
			// 校验语言代码是否有效
			boolean isValidated = false;
			for (StaticDict.CodeList56 value : StaticDict.CodeList56.values()) {
				if (value.getValue().equalsIgnoreCase(lang)) {
					lang = value.getValue();
					isValidated = true;
				}
			}
			if (!isValidated) {
				log.error("语言代码无效：" + lang);
				throw new BusinessException("语言代码无效：" + lang);
			}

			AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();

			// 保存用户默认语言
			SearchContextDTO sc = new SearchContextDTO();
			sc.eq(ILoginAccountService.FIELD_USERID, curUser.getUserid());
			LoginAccountDTO loginAccountDTO = loginAccountService.selectOne(sc, true);
			if (loginAccountDTO != null) {
				if (!lang.equals(loginAccountDTO.getLanguage())) {
					String id = loginAccountDTO.getLoginAccountId();
					loginAccountDTO = new LoginAccountDTO();
					loginAccountDTO.setLoginAccountId(id);
					loginAccountDTO.setLanguage(lang);
					loginAccountService.update(loginAccountDTO);
				}
			} else {
				log.error("无法获取LoginAccount数据：" + curUser.getUserid());
			}

			sc = new SearchContextDTO();
			sc.eq(IBaseUserService.FIELD_BASEUSERID, curUser.getUserid());
			BaseUserDTO baseUserDTO = baseUserService.selectOne(sc, true);
			if (baseUserDTO != null) {
				if (!lang.equals(baseUserDTO.getLanguage())) {
					baseUserDTO = new BaseUserDTO();
					baseUserDTO.setBaseuserid(curUser.getUserid());
					baseUserDTO.setLanguage(lang);
					baseUserService.update(baseUserDTO);
				}
			} else {
				log.error("无法获取BaseUser数据：" + curUser.getUserid());
			}
		} catch (Throwable throwable) {
			log.error(throwable);
//			return ResponseEntity.badRequest().body(false);
		}
		return ResponseEntity.ok(true);
	}

	/**
	 * 获取全部系统用户菜单
	 *
	 * @return 全部系统用户菜单
	 */
	@GetMapping(value = { "/uaa/allmenus" })
	public ResponseEntity<?> getAllMenus() {
		return ResponseEntity.ok().body(getAllMenuItems());
	}

	/**
	 * 获取全部系统用户一级根菜单
	 * @return 全部系统用户一级根菜单
	 */
	@GetMapping(value = { "/uaa/allrootmenus" })
	public ResponseEntity<?> getAllRootMenus() {
		return ResponseEntity.ok().body(getAllMenuItems(false, true, true));
	}


	/*** 查找或查询相关数据
 * @param name 名称
 * @return 返回ResponseEntity<?>类型的对象
 */
	@GetMapping(value = { "/uaa/queryleafmenus" })
	public ResponseEntity<?> queryLeafMenus(@RequestParam(name = "name") String name) {
		return ResponseEntity.ok().body(queryMenuItems(name));
	}

	/**
	 * 获取全部应用菜单(一级菜单如果没有child，将自身设为自己的child)
	 *
	 * @return 全部应用菜单
	 */
	@GetMapping(value = { "/uaa/allappmenus" })
	public ResponseEntity<?> getAllAppMenus() {
		List<Menu> allMenus = getAllMenuItems();
		allMenus.forEach(menu -> menu.getMenuItems().forEach(menuItem -> {
			if (CollectionUtil.isNullOrEmpty(menuItem.getChildren())) {
				menuItem.setChildren(Collections.singletonList(menuItem));
			}
		}));
		return ResponseEntity.ok().body(getAllMenuItems());
	}

	/*** 获取AllMenuItems的值
 * @return 返回List<Menu>类型的列表
 */
	public List<Menu> getAllMenuItems() {
		return getAllMenuItems(false, true);
	}

	/**
	 * 获取菜单信息
	 * @param isBySuperuser 是否以超级管理员权限进行查询
	 * @param isContainNoResourceid 是否返回无资源id的菜单
	 */
	public List<Menu> getAllMenuItems(boolean isBySuperuser, boolean isContainNoResourceid) {
		return getAllMenuItems(isBySuperuser, isContainNoResourceid, false);
	}

	ICacheManager<Set> _menuAllParentIdsCM = CacheManagerFactory.getLocalCacheManager(false,
			BaseUAAResource.class.getName() + ".menuAllParentIds", Set.class, 2 * 60 * 60); // 2小时
	private Set<String> getAllMenuParentIds() throws Throwable {
		final String MENU_ALL_PARENT_IDS_CACHE_KEY = "MENU_ALL_PARENT_IDS_CACHE_KEY";
		Set<String> parentIds = null;
		if (_menuAllParentIdsCM.exists(MENU_ALL_PARENT_IDS_CACHE_KEY)) {
			parentIds = _menuAllParentIdsCM.getValue(MENU_ALL_PARENT_IDS_CACHE_KEY);
		}

		if (CollectionUtil.isEmpty(parentIds)) {
			SearchContextDTO sc = new SearchContextDTO();
			sc.nn(IBaseMenuItemService.FIELD_PARENT_ID);
			List<BaseMenuItemDTO> baseMenuItemDTOS = baseMenuItemService.selectDefault(sc);
			parentIds = baseMenuItemDTOS.stream().map(BaseMenuItemDTO::getParentId).collect(Collectors.toSet());
			_menuAllParentIdsCM.save(MENU_ALL_PARENT_IDS_CACHE_KEY, parentIds);
		}
		return parentIds;
	}

	/*** 查找或查询相关数据
 * @param menuName 名称
 * @return 返回List<MenuItem>类型的列表
 */
	public List<MenuItem> queryMenuItems(String menuName) {
		try {
			// 是否英语
			boolean isEn = IbzSysUtils.isEnglish();
			// 是否繁体中文
			boolean isTraCn = IbzSysUtils.isTraditionalChinese();

			List<BaseMenuDTO> baseMenuDTOS = baseMenuService.selectDefault(new SearchContextDTO());
			Map<String, BaseMenuDTO> baseMenuMap =
					baseMenuDTOS.stream().collect(Collectors.toMap(BaseMenuDTO::getBaseMenuId, baseMenuDTO -> baseMenuDTO, (a, b) -> b));

			SearchContextDTO sc = new SearchContextDTO();
			SearchGroupCond group = new SearchGroupCond(sc);
			group.setCondOp(Conditions.OR);
			group.eq(IBaseMenuItemService.FIELD_ISHIDDEN, 0);
			group.nvl(IBaseMenuItemService.FIELD_ISHIDDEN);
			sc.getSearchCondsIf().add(group);
			if (StringUtil.isNotEmpty(menuName)) {
				menuName = "%" + menuName + "%";
				if (isEn) {
					sc.like(IBaseMenuItemService.FIELD_BASE_MENU_ITEMNAME2, menuName);
				} else if (isTraCn) {
					sc.like(IBaseMenuItemService.FIELD_BASE_MENU_ITEMNAME3, menuName);
				} else {
					sc.like(IBaseMenuItemService.FIELD_BASE_MENU_ITEMNAME, menuName);

				}
			}
			sc.setPageSort(Sort.by(IBaseMenuItemService.FIELD_ORDERVALUE));
			List<BaseMenuItemDTO> baseMenuItemDTOS = baseMenuItemService.selectDefault(sc);

			// 所有父节点ID
			Set<String> parentIds = getAllMenuParentIds();
			// 查询所有叶节点
			List<BaseMenuItemDTO> allLeafMenus =
					baseMenuItemDTOS.stream().filter(o->!parentIds.contains(o.getBaseMenuItemId())).collect(Collectors.toList());

			// 是否超级管理员
			AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
			boolean isSuperUser = curUser.isSuperuser();

			// 获取用户统一资源
			List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUniresesByIsolation();
			List<MenuItem> resultMenus = new ArrayList<>();
			for (BaseMenuItemDTO baseMenuItem : allLeafMenus) {
				if (isSuperUser || StringUtil.isEmpty(baseMenuItem.getResourceId())
						|| sysUnireses.contains(baseMenuItem.getResourceId())) {
					if (!baseMenuMap.containsKey(baseMenuItem.getBase_menu_id())) {
						continue;
					}
					MenuItem menuItem = new MenuItem();
					menuItem.setConfigEx(baseMenuMap.get(baseMenuItem.getBase_menu_id()).getSystem());
					menuItem.setCaption(baseMenuItem.getBaseMenuItemName());
					menuItem.setCaption2(baseMenuItem.getBaseMenuItemName2());
					menuItem.setCaption3(baseMenuItem.getBaseMenuItemName3());
					if (isEn) {
						// 英语
						menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName2());
					} else {
						if (isTraCn) {
							// 繁体中文
							menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName3());
						} else {
							// 简体中文
							menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName());
						}
					}
					if (StringUtil.isEmpty(menuItem.getCaptionLocale())) {
						menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName());
					}
					menuItem.setTag(baseMenuItem.getTag());
					menuItem.setResourceId(baseMenuItem.getResourceId());
					menuItem.setFuncTag(baseMenuItem.getFuncTag());
					menuItem.setIcon(baseMenuItem.getIcon());
					resultMenus.add(menuItem);
				}
			}
			return resultMenus;
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null, "获取菜单信息失败：", throwable);
		}
	}

	/**
	 * 获取菜单信息
	 * @param isBySuperuser 是否以超级管理员权限进行查询
	 * @param isContainNoResourceid 是否返回无资源id的菜单
	 * @param isRootOnly 是否只查询一级根菜单
	 */
	public List<Menu> getAllMenuItems(boolean isBySuperuser, boolean isContainNoResourceid, boolean isRootOnly) {
		try {
			// 获取实体访问能力缓存map
			HashMap<String, JSONArray> entityNameUserRoleDataMap = null;
			if (!isRootOnly) {
				entityNameUserRoleDataMap = getUserRoleDataCacheMap();
			}

			boolean isSuperUser;
			if (isBySuperuser) {
				isSuperUser = true;
			} else {
				AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
				isSuperUser = curUser.isSuperuser();
			}

			List<Menu> menus = new ArrayList<>();
			SearchContextDTO ctx = new SearchContextDTO();
			ctx.setPageSort(Sort.by("ORDERVALUE"));
			List<BaseMenuDTO> baseMenuDTOS = baseMenuService.selectDefault(ctx);

			Map<String, BaseMenuDTO> baseMenuMap = new LinkedHashMap<>();
			// 根菜单
			Map<String, List<BaseMenuItemDTO>> rootBaseMenuItemMap = new LinkedHashMap<>();
			for (BaseMenuDTO baseMenuDTO : baseMenuDTOS) {
				baseMenuMap.put(baseMenuDTO.getBaseMenuId(), baseMenuDTO);
				rootBaseMenuItemMap.put(baseMenuDTO.getBaseMenuId(), new ArrayList<>());
			}

			Map<String, Set<BaseMenuItemDTO>> children = new LinkedHashMap<>();
			// 下级菜单
			SearchGroupCond group = new SearchGroupCond(ctx);
			group.setCondOp(Conditions.OR);
			group.eq(IBaseMenuItemService.FIELD_ISHIDDEN, 0);
			group.nvl(IBaseMenuItemService.FIELD_ISHIDDEN);
			ctx.getSearchCondsIf().add(group);
			List<BaseMenuItemDTO> baseMenuItemDTOS = baseMenuItemService.selectDefault(ctx);

			for (BaseMenuItemDTO baseMenuItemDTO : baseMenuItemDTOS) {
				if (!rootBaseMenuItemMap.containsKey(baseMenuItemDTO.getBase_menu_id()))
					continue;
				if (!StringUtils.isEmpty(baseMenuItemDTO.getParentId())) {
					if (!children.containsKey(baseMenuItemDTO.getParentId())) {
						children.put(baseMenuItemDTO.getParentId(), new LinkedHashSet<>());
					}
					children.get(baseMenuItemDTO.getParentId()).add(baseMenuItemDTO);
				} else {
					// 根 菜单项
					rootBaseMenuItemMap.get(baseMenuItemDTO.getBase_menu_id()).add(baseMenuItemDTO);
				}
			}

			// 获取一级菜单图标资源
			SearchContextDTO sc = new SearchContextDTO();
			List<BaseSubSystemDTO> subSystemList = baseSubSystemService.selectDefault(sc);
			Map<String, String> systemIconMap = new HashMap<>();
			subSystemList.forEach(
					sybSystem -> systemIconMap.put(sybSystem.getSub_sys_code().toUpperCase(), sybSystem.getIcon()));

			// 获取用户统一资源
			List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUniresesByIsolation();

			for (Map.Entry<String, List<BaseMenuItemDTO>> entry : rootBaseMenuItemMap.entrySet()) {
				BaseMenuDTO menuDTO = baseMenuMap.get(entry.getKey());
				Menu menu = new Menu();
				menu.setSystem(menuDTO.getSystem());
				menu.setApp(menuDTO.getApp());
				menu.setAppName(menuDTO.getAppName());
				menu.setCaption(menuDTO.getBaseMenuName());
				menu.setCaption2(menuDTO.getBaseMenuName2());
				menu.setCaption3(menuDTO.getBaseMenuName3());

				if (IbzSysUtils.isEnglish()) {
					// 英语
					menu.setCaptionLocale(menuDTO.getBaseMenuName2());
				} else {
					if (IbzSysUtils.isTraditionalChinese()) {
						// 繁体中文
						menu.setCaptionLocale(menuDTO.getBaseMenuName3());
					} else {
						// 简体中文
						menu.setCaptionLocale(menuDTO.getBaseMenuName());
					}
				}
				if (StringUtil.isEmpty(menu.getCaptionLocale())) {
					menu.setCaptionLocale(menuDTO.getBaseMenuName());
				}

				menu.setTag(menuDTO.getTag());
				// 获取一级菜单图标
				if (!StringUtils.isEmpty(menuDTO.getSystem())) {
					menu.setIcon(systemIconMap.get(menuDTO.getSystem().toUpperCase()));
				}
				List<MenuItem> menuItems = new ArrayList<>();
				for (BaseMenuItemDTO baseMenuItem : entry.getValue()) {
					if (isSuperUser) {
						menuItems.add(recursionChild(menuDTO, children, baseMenuItem, isSuperUser, sysUnireses,
								entityNameUserRoleDataMap));
					} else {
						// 无资源ID的菜单只有SuperUser能获得
						if (isContainNoResourceid && StringUtils.isEmpty(baseMenuItem.getResourceId()))
							menuItems.add(recursionChild(menuDTO, children, baseMenuItem, isSuperUser, sysUnireses, entityNameUserRoleDataMap));
						else
						if (!StringUtils.isEmpty(baseMenuItem.getResourceId())
								&& sysUnireses.contains(baseMenuItem.getResourceId()))
							menuItems.add(recursionChild(menuDTO, children, baseMenuItem, isSuperUser, sysUnireses,
									entityNameUserRoleDataMap));
					}

					if (isRootOnly && menuItems.size() > 0) {
						// 查根菜单只需判断是否存在有权限的子菜单
						break;
					}
				}
				if (menuItems.size() > 0) {
					if (!isRootOnly) {
						menu.setMenuItems(menuItems);
						makeMenuConfigEx(menu);
					}
					menus.add(menu);
				}
			}
			return menus;
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null, "获取菜单信息失败：", throwable);
		}
	}

	/**
	 * 获取当前用户菜单
	 *
	 * @return
	 */
	@GetMapping(value = { "/uaa/menus/{system}/{app}/{menutag}" })
	public ResponseEntity getSystemMenuItems(@PathVariable("system") String system, @PathVariable("app") String app,
											 @PathVariable("menutag") String menutag) {
		try {
			List<MenuItem> menuItems = new ArrayList<>();
			AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
			boolean isSuperUser = curUser.isSuperuser();
			SearchContextDTO menuCtx = new SearchContextDTO();
			menuCtx.eq(IBaseMenuService.FIELD_SYSTEM, system);
			menuCtx.eq(IBaseMenuService.FIELD_APP, app);
			if (!StringUtils.isEmpty(menutag)) {
				menuCtx.eq(IBaseMenuService.FIELD_TAG, menutag);
			}
			List<BaseMenuDTO> baseMenuDTOS = baseMenuService.selectDefault(menuCtx);
			if (baseMenuDTOS.size() == 0)
				return ResponseEntity.ok().body(menuItems);
			String baseMenuIds = String.join(",",
					baseMenuDTOS.stream().map(baseMenuDTO -> baseMenuDTO.getBaseMenuId()).collect(Collectors.toList()));
			BaseMenuDTO menuDTO = baseMenuDTOS.get(0);
			SearchContextDTO menuItemCtx = new SearchContextDTO();
			menuItemCtx.in(IBaseMenuItemService.FIELD_BASE_MENU_ID, baseMenuIds);
			SearchGroupCond group = new SearchGroupCond(menuItemCtx);
			group.setCondOp(Conditions.OR);
			group.eq(IBaseMenuItemService.FIELD_ISHIDDEN, 0);
			group.nvl(IBaseMenuItemService.FIELD_ISHIDDEN);
			menuItemCtx.getSearchCondsIf().add(group);
			menuItemCtx.setPageSort(Sort.by(Sort.Direction.ASC, IBaseMenuItemService.FIELD_ORDERVALUE));
			List<BaseMenuItemDTO> baseMenuItemDTOS = baseMenuItemService.selectDefault(menuItemCtx);
			// 根菜单
			List<BaseMenuItemDTO> rootBaseMenuItems = new ArrayList<>();
			// 下级菜单
			Map<String, Set<BaseMenuItemDTO>> children = new LinkedHashMap<>();
			for (BaseMenuItemDTO baseMenuItemDTO : baseMenuItemDTOS) {
				if (!StringUtils.isEmpty(baseMenuItemDTO.getParentId())) {
					if (!children.containsKey(baseMenuItemDTO.getParentId())) {
						children.put(baseMenuItemDTO.getParentId(), new LinkedHashSet<>());
					}
					children.get(baseMenuItemDTO.getParentId()).add(baseMenuItemDTO);
				} else {
					// 根 菜单项
					rootBaseMenuItems.add(baseMenuItemDTO);
				}
			}

			// 获取用户统一资源
			List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUniresesByIsolation();

			for (BaseMenuItemDTO baseMenuItem : rootBaseMenuItems) {
				if (isSuperUser) {
					menuItems.add(recursionChild(menuDTO, children, baseMenuItem, isSuperUser, sysUnireses, null));
				} else {
					if (StringUtils.isEmpty(baseMenuItem.getResourceId()))
						menuItems.add(recursionChild(menuDTO, children, baseMenuItem, isSuperUser, sysUnireses, null));
					else
					if (!StringUtils.isEmpty(baseMenuItem.getResourceId())
							&& sysUnireses.contains(baseMenuItem.getResourceId()))
						menuItems.add(recursionChild(menuDTO, children, baseMenuItem, isSuperUser, sysUnireses, null));
				}
			}

			return ResponseEntity.ok().body(menuItems);
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(null, "获取用户菜单信息失败：", throwable);
		}
	}

	/**
	 * 添加子 递归
	 *
	 * @param childrenMap
	 * @param baseMenuItem
	 * @param isSuperUser
	 * @param sysUnireses
	 * @param entityNameUserRoleDataMap 实体访问能力缓存map
	 * @return
	 */
	private MenuItem recursionChild(BaseMenuDTO menu, Map<String, Set<BaseMenuItemDTO>> childrenMap,
									BaseMenuItemDTO baseMenuItem, boolean isSuperUser, List<String> sysUnireses,
									HashMap<String, JSONArray> entityNameUserRoleDataMap) {
		MenuItem menuItem = new MenuItem();
		menuItem.setCaption(baseMenuItem.getBaseMenuItemName());
		menuItem.setCaption2(baseMenuItem.getBaseMenuItemName2());
		menuItem.setCaption3(baseMenuItem.getBaseMenuItemName3());
		if (IbzSysUtils.isEnglish()) {
			// 英语
			menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName2());
		} else {
			if (IbzSysUtils.isTraditionalChinese()) {
				// 繁体中文
				menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName3());
			} else {
				// 简体中文
				menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName());
			}
		}
		if (StringUtil.isEmpty(menuItem.getCaptionLocale())) {
			menuItem.setCaptionLocale(baseMenuItem.getBaseMenuItemName());
		}
		menuItem.setTag(baseMenuItem.getTag());
		menuItem.setResourceId(baseMenuItem.getResourceId());
		menuItem.setFuncTag(baseMenuItem.getFuncTag());
		menuItem.setIcon(baseMenuItem.getIcon());
		if (entityNameUserRoleDataMap != null) {
			menuItem.setConfigEx(extendConfigEx(baseMenuItem.getConfigEx(), entityNameUserRoleDataMap));
		}
//        menuItem.setLinkUrl(String.format("%s/%s", menu.getAddress(), baseMenuItem.getLinkurl()));
		if (childrenMap.containsKey(baseMenuItem.getBaseMenuItemId())) {
			List<MenuItem> children = new ArrayList<>();
			for (BaseMenuItemDTO child : childrenMap.get(baseMenuItem.getBaseMenuItemId())) {
				if (isSuperUser) {
					children.add(recursionChild(menu, childrenMap, child, isSuperUser, sysUnireses,
							entityNameUserRoleDataMap));
				} else {
					// 无资源ID的菜单只有SuperUser能获得
//					if (StringUtils.isEmpty(child.getResourceId()))
//						children.add(recursionChild(menu, childrenMap, child, isSuperUser, sysUnireses, entityNameUserRoleDataMap));
//					else
					if (!StringUtils.isEmpty(child.getResourceId()) && sysUnireses.contains(child.getResourceId()))
						children.add(recursionChild(menu, childrenMap, child, isSuperUser, sysUnireses,
								entityNameUserRoleDataMap));
				}
			}
			menuItem.setChildren(children);
		}
		return menuItem;
	}

	ICacheManager<HashMap> _userRoleDataCM = CacheManagerFactory.getLocalCacheManager(false,
			BaseUAAResource.class.getName() + ".extendConfigEx", HashMap.class, 2 * 60 * 60); // 2小时

	private String extendConfigEx(String configEx, HashMap<String, JSONArray> entityNameUserRoleDataMap) {
		if (StringUtil.isEmptyByTrim(configEx)) {
			return configEx;
		}
		try {
			JSONObject configExJSONObject = JSONObject.parseObject(configEx);
			JSONArray oldArr = configExJSONObject.getJSONArray(CONFIG_EX_REF_ENTITIES);
			JSONObject newRefEntities = new JSONObject();
			for (Object o : oldArr) {
				String entityName = (String) o;
				newRefEntities.put(entityName, entityNameUserRoleDataMap.getOrDefault(entityName, null));
			}
			configExJSONObject.put(CONFIG_EX_REF_ENTITIES, newRefEntities);
			return configExJSONObject.toJSONString();
		} catch (Throwable e) {
			return configEx;
		}
	}

	private void makeMenuConfigEx(Menu menu) {
		JSONObject menuConfigEx = new JSONObject();
		for (MenuItem menuItem : menu.getMenuItems()) {
			appendSubConfigEx(menuConfigEx, getConfigEx(menuItem));
		}
		menu.setConfigEx(menuConfigEx.toJSONString());
	}

	private static final String CONFIG_EX_REF_ENTITIES = "refEntities";
	private static final String CONFIG_EX_REF_UNIRESES = "refUniReses";
	private static final String CONFIG_EX_REF_UNIRESES_RESOURCE_ID = "resourceId";

	private void appendSubConfigEx(JSONObject configEx, JSONObject subConfigEx) {
		if (subConfigEx.containsKey(CONFIG_EX_REF_ENTITIES)) {
			JSONObject refEntities = subConfigEx.getJSONObject(CONFIG_EX_REF_ENTITIES);
			if (configEx.containsKey(CONFIG_EX_REF_ENTITIES)) {
				configEx.getJSONObject(CONFIG_EX_REF_ENTITIES).putAll(refEntities);
			} else {
				configEx.put(CONFIG_EX_REF_ENTITIES, refEntities);
			}
		}

		if (subConfigEx.containsKey(CONFIG_EX_REF_UNIRESES)) {
			Map<String, JSONObject> refUniResesMap = new HashMap<>();

			JSONArray refUniReses = configEx.getJSONArray(CONFIG_EX_REF_UNIRESES);
			if (refUniReses != null) {
				for (int i = 0; i < refUniReses.size(); i++) {
					JSONObject refUniRes = refUniReses.getJSONObject(i);
					refUniResesMap.put(refUniRes.getString(CONFIG_EX_REF_UNIRESES_RESOURCE_ID), refUniRes);
				}
			}

			JSONArray subRefUniReses = subConfigEx.getJSONArray(CONFIG_EX_REF_UNIRESES);
			if (subRefUniReses != null) {
				for (int i = 0; i < subRefUniReses.size(); i++) {
					JSONObject subRefUniRes = subRefUniReses.getJSONObject(i);
					refUniResesMap.put(subRefUniRes.getString(CONFIG_EX_REF_UNIRESES_RESOURCE_ID), subRefUniRes);
				}
			}

			if (refUniResesMap.size() > 0) {
				refUniReses = new JSONArray();
				refUniReses.addAll(refUniResesMap.values());
				configEx.put(CONFIG_EX_REF_UNIRESES, refUniReses);
			}
		}
	}

	private JSONObject getConfigEx(MenuItem menuItem) {
		JSONObject menuItemConfigEx;
		if (StringUtil.isNotEmptyByTrim(menuItem.getConfigEx())) {
			menuItemConfigEx = JSONObject.parseObject(menuItem.getConfigEx());
		} else {
			menuItemConfigEx = new JSONObject();
		}

		if (CollectionUtil.isNotEmpty(menuItem.getChildren())) {
			for (MenuItem child : menuItem.getChildren()) {
				appendSubConfigEx(menuItemConfigEx, getConfigEx(child));
			}
		}
		menuItem.setConfigEx(menuItemConfigEx.toJSONString());
		return menuItemConfigEx;
	}

	private HashMap<String, JSONArray> getUserRoleDataCacheMap() throws Throwable {
		final String USER_ROLE_DATA_CACHE_KEY = "USER_ROLE_DATA_CACHE_KEY";
		HashMap<String, JSONArray> cacheMap = null;
		if (_userRoleDataCM.exists(USER_ROLE_DATA_CACHE_KEY)) {
			cacheMap = _userRoleDataCM.getValue(USER_ROLE_DATA_CACHE_KEY);
		}
		if (cacheMap != null) {
			log.debug("实体访问能力，已存在缓存：" + cacheMap.size());
			return cacheMap;
		} else {
			HashMap<String, JSONArray> map = new HashMap<>();
			IUserRoleDataService userRoleDataService = SpringContextHolder.getBean(IUserRoleDataService.class);
			List<UserRoleDataDTO> allList = userRoleDataService.selectDefault(new SearchContextDTO());
			for (UserRoleDataDTO userRoleDataDTO : allList) {
				// 排除掉无用的权限类型
				if (!userRoleDataDTO.getUserRoleDataName().contains("]下级部门[")
						&& !userRoleDataDTO.getUserRoleDataName().contains("]当前部门[")
						&& !userRoleDataDTO.getUserRoleDataName().contains("]当前用户[")) {

					if (!map.containsKey(userRoleDataDTO.getDEName())) {
						map.put(userRoleDataDTO.getDEName(), new JSONArray());
					}

					JSONObject jo = new JSONObject();
//					jo.put("deId", userRoleDataDTO.getDEId());
//					jo.put("deName", userRoleDataDTO.getDEName());
					jo.put("userRoleDataId", userRoleDataDTO.getUserRoleDataId());
					jo.put("userRoleDataName", userRoleDataDTO.getUserRoleDataName());
					map.get(userRoleDataDTO.getDEName()).add(jo);
				}
			}
			_userRoleDataCM.save(USER_ROLE_DATA_CACHE_KEY, map);
			log.debug("实体访问能力，创建缓存：" + map.size());
			return map;
		}
	}

	@Value("${ibiz.filePath:/app/file/}")
	private String fileRoot;

	@Autowired
	IBaseSysConfigService baseSysConfigService;

	@Autowired
	IBaseSubSystemService baseSubSystemService;

	@Autowired
	CoreFileService coreFileService;

	/*** 获取Icon的值
 * @return 返回ResponseEntity类型的对象
 */
	@GetMapping(value = "/uaa/ico")
	public ResponseEntity getIcon() {
		try {
			BaseSysConfigDTO baseSysConfigDTO = baseSysConfigService.getData("");
			if (!StringUtils.isEmpty(baseSysConfigDTO.getBrowserIcon())) {
				File file = null;
				JSONArray array = JSON.parseArray(baseSysConfigDTO.getBrowserIcon());
				String id = array.getJSONObject(0).getString("id");
				file = coreFileService.downloadFile(id);
				if(file==null||!file.exists()) {
					return ResponseEntity.notFound().build();
				}
				byte[] data = null;
				try(InputStream in = new FileInputStream(file)) {
					data = new byte[in.available()];
					while (true) {
						int count = in.read(data);
						if (count == -1) {
							break;
						}
					}
				}
				// 对字节数组进行Base64编码，得到Base64编码的字符串
				Base64.Encoder encoder = Base64.getEncoder();
				// 去除换行
				String base64Str = encoder.encodeToString(data).replaceAll("\r|\n", "");
				return ResponseEntity.ok().body(String.format("data:image/x-icon;base64,%s", base64Str));
			} else {
				return ResponseEntity.ok().body(null);
			}
		} catch (Throwable e) {
			throw new SystemRuntimeException(null, String.format("获取Ico异常:%s", e.getMessage()), e);
		}
	}

	/*** 获取CurUserAccess的值
 * @return 返回ResponseEntity类型的对象
 */
	@GetMapping(value = "/uaa/cua")
	public ResponseEntity getCurUserAccess() {
		try {
			SearchContextDTO dto = new SearchContextDTO();
			dto.set("srfaction", "fetch");
			Page<BaseSubSystemDTO> subSystemDTOPage = baseSubSystemService.fetchCurUserAccess(dto);
			if (subSystemDTOPage != null) {
				return ResponseEntity.ok().body(subSystemDTOPage);
			}
			throw new SystemRuntimeException(null, String.format("获取下拉菜单异常"));
		} catch (Throwable e) {
			throw new SystemRuntimeException(null, String.format("获取下拉菜单异常:%s", e.getMessage()), e);
		}
	}

	// 组织隔离 迁移到BaseSystemGatewayUAAUtils
//	private List<String> getSysUniresesByIsolation() {
//		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
//		if (curUser == null) {
//			return new ArrayList<>();
//		}
//
//		List<String> sysUnireses = ir8SystemGatewayUAAUtils.getSysUnireses();
//		List<String> isolationUnireses = new ArrayList<>();
//		List<String> allowUniReses = new ArrayList<>();
//		for (String sysUnires : sysUnireses) {
//			if (sysUnires.toUpperCase().contains("SRFISOLATION|")) {
//				isolationUnireses.add(sysUnires);
//			} else {
//				allowUniReses.add(sysUnires);
//			}
//		}
//
//		// 针对隔离用户
//		if (curUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
//				&& curUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()).equals(1)) {
//			// 移除隔离时不包含当前组织的统一资源
//			boolean isUserIsolationRoleByDefaultOrgEnabled= CoreContextUtil.getBooleanContextProperty("user.isolation.roleByDefaultOrg", false,
//					"是否启用\"开启隔离时，根据用户当前组织获取角色能力\"");
//			if (isUserIsolationRoleByDefaultOrgEnabled) {
//				for (String isolationUnires : isolationUnireses) {
//					String[] infos = isolationUnires.split("\\|");
//					List<String> ownerOrgs = Arrays.asList(infos[3].split(","));
//					if (!ownerOrgs.contains(curUser.getOrgid())) {
//						allowUniReses.remove(infos[1]);
//					}
//				}
//			}
//		}
//		return allowUniReses;
//	}
}
