package com.deloitte.tms.base.core.runtime;

import static com.deloitte.tms.base.core.extensions.sso.SsoAuthServcie.LOGIN_BY_SSO_ID_PROVIDER;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.BDCR;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.DSTORGID;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.DSTORGSECTORID;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.DSTSECBC;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.ISALLDATA;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.ORGDR;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.SECDR;
import static com.deloitte.tsuite.core.security.DttSystemAccessManager.USERDR;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.annotation.Priority;

import org.apache.commons.collections.map.CaseInsensitiveMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseSysConfigDTO;
import com.deloitte.tms.base.core.common.dto.LoginAccountDTO;
import com.deloitte.tms.base.core.common.dto.OrgSecUserDTO;
import com.deloitte.tms.base.core.common.dto.OrgUserDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDEFieldDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDataActionDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDataDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDataDetailDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDetailDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleResDTO;
import com.deloitte.tms.base.core.common.service.ILoginAccountService;
import com.deloitte.tms.base.core.common.service.IOrgSecUserService;
import com.deloitte.tms.base.core.common.service.IOrgUserService;
import com.deloitte.tms.base.core.common.service.IUniResService;
import com.deloitte.tms.base.core.common.service.IUserRoleDataActionService;
import com.deloitte.tms.base.core.common.service.IUserRoleDataDetailService;
import com.deloitte.tms.base.core.common.service.IUserRoleDataService;
import com.deloitte.tms.base.core.common.service.IUserRoleDetailService;
import com.deloitte.tms.base.core.common.service.IUserRoleResService;
import com.deloitte.tms.base.core.extensions.service.BaseRptTmplServiceImplEx;
import com.deloitte.tms.base.core.extensions.service.BaseSysConfigServiceImplEx;
import com.deloitte.tms.base.core.extensions.service.BaseUserServiceImplEx;
import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.SsoAuthServcie;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.cache.CacheManagerFactory;
import com.deloitte.tms.core.cache.ICacheManager;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.constants.HttpHeaderConstants;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.context.DttR8CoreContextUtil;
import com.deloitte.tms.core.context.DttTokenAdapter;
import com.deloitte.tms.core.context.handler.IUserLoginHandler;
import com.deloitte.tms.core.enums.StatusEnums;
import com.deloitte.tms.core.event.IEventListener;
import com.deloitte.tms.core.event.LogoutEvent;
import com.deloitte.tms.core.exception.AccessDeniedException;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.messagebus.service.MsbManager;
import com.deloitte.tms.core.repository.mybatis.base.BaseOrgDao;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.service.audit.LoginLogService;
import com.deloitte.tms.core.service.base.ICoreUserService;
import com.deloitte.tms.core.service.base.vo.LoginUserVo;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.session.JwtUtil;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.session.ServiceSession;
import com.deloitte.tms.core.session.ServiceSessionManager;
import com.deloitte.tms.core.session.UserInfo;
import com.deloitte.tms.core.util.bean.BeanUtil;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.security.LoginUtil;
import com.deloitte.tms.core.util.security.SecurityUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.web.WebUtil;
import com.deloitte.tms.core.vo.OrgVo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.Synchronized;
import net.ibizsys.central.ISystemGateway;
import net.ibizsys.central.r8.IR8SystemGatewayOUUtils;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthTokenUtil;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.security.UAARoleAuthority;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.dataentity.PSDataEntityImpl;
import net.ibizsys.model.dataentity.priv.PSDEOPPrivRoleImpl;
import net.ibizsys.model.dataentity.priv.PSDEUserRoleImpl;
import net.ibizsys.model.security.PSSysUserRoleDataImpl;
import net.ibizsys.model.security.PSSysUserRoleImpl;
import net.ibizsys.model.security.PSSysUserRoleResImpl;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.security.UserContext;

@Component
@Priority(100)
public class BaseSystemGatewayUAAUtils implements IR8SystemGatewayUAAUtils {
	private final ILogger log = LoggerFactory.getLogger(getClass());
	private static final String LOGIN_BY_USERNAME_KEY = "getByUsername";

	private static ICacheManager<AuthenticationUser> localAuthenticationUserCM = CacheManagerFactory
			.getLocalCacheManager(false, BaseSystemGatewayUAAUtils.class.getName() + ".AuthenticationUserCache",
					AuthenticationUser.class, 60);
	@Autowired
	IR8SystemGatewayOUUtils systemGatewayOUUtils;

	@Autowired
	CacheManager cacheManager;

	@Autowired
	ILoginAccountService loginAccountService;

	@Autowired
	IBaseUserService iBaseUserService;

	@Autowired
	IOrgUserService orgUserService;

	@Autowired
	IOrgSecUserService orgSecUserService;

	@Autowired
	BaseOrgDao baseOrgDao;

	@Autowired
	AuthTokenUtil authTokenUtil;

	@Autowired
	BaseSysConfigServiceImplEx baseSysConfigService;

	@Autowired
	BaseUserServiceImplEx baseUserServiceImplEx;
	@Autowired
	BaseRptTmplServiceImplEx baseRptTmplServiceImplEx;

	@Autowired
	private LoginLogService loginLogService;

	@Autowired
	private SsoAuthServcie ssoAuthServcie;

	@Autowired(required = false)
	private IUserLoginHandler userLoginHandler;

	@Autowired
	private DttTokenAdapter dttTokenAdapter;

	@Autowired
	CoreFileService coreFileService;
	@Autowired
	ICoreUserService coreUserService;

	@PostConstruct
	private void init() {
		MsbManager.addEventListener(LogoutEvent.class, new IEventListener<LogoutEvent>() {

			@Override
			public ServiceResponse fired(LogoutEvent event) {
				final String token = event.getToken();
				log.debug("LogoutEvent sourceAppId=" + event.getSourceAppId() + ", token=" + token);
				try {
					String username = JwtUtil.getUsernameFromToken(token);
					if (StringUtil.isNotEmpty(username)
							&& !CommonConstants.ANONYMOUS_USER_ID.equalsIgnoreCase(username)) {
						String cacheKeySuffx = LOGIN_BY_USERNAME_KEY + ":" + username;
						for (String cacheKey : new HashSet<>(localAuthenticationUserCM.keySet())) {
							if (cacheKey.endsWith(cacheKeySuffx)) {
								localAuthenticationUserCM.remove(cacheKey);
							}
						}
					}
				} catch (Exception e) {
				}
				return new ServiceResponse();
			}
		});

	}

	/*** 执行login操作
 * @param username 名称
 * @param password 字符串参数
 * @return 返回AuthenticationUser类型的对象
 */
	@Override
	public AuthenticationUser login(String username, String password) {
		try {
			LoginUtil.increaseLoginTimes(username.toLowerCase());
			String userAgent = ServiceContext.getHttpRequest() == null ? ""
					: WebUtil.getHeader(ServiceContext.getHttpRequest(), "User-Agent");

			String userIp = ServiceContext.getRequestIpAddress();

			AuthenticationUser authenticationUser = new AuthenticationUser();
			authenticationUser.setAddr(userIp);
			LoginUserVo viewUser = this.coreUserService.getUserByName(username);
			if (viewUser == null) {
				throw new AccessDeniedException("用户名密码有误");
			}

			SearchContextDTO accountCtx = new SearchContextDTO();
			accountCtx.eq(ILoginAccountService.FIELD_USERID, viewUser.getUserId());
//			accountCtx.eq(ILoginAccountService.FIELD_LOGINACCOUNTNAME, username.toLowerCase());
//			accountCtx.eq(ILoginAccountService.FIELD_ISENABLE, 1);
			List<LoginAccountDTO> findLoginAccounts;
			try {
				findLoginAccounts = loginAccountService.selectDefault(accountCtx);
			} catch (Throwable throwable) {
				loginLogService.logLogin(username, username, userIp, userAgent, StatusEnums.FAILED.name(), null);
				log.error("登录异常", throwable);
				throw new BusinessException("登录异常");
			}
			if (findLoginAccounts.isEmpty()) {
				loginLogService.logLogin(username, username, userIp, userAgent, StatusEnums.FAILED.name(), null);
				throw new AccessDeniedException("用户名密码有误");
			}
			LoginAccountDTO loginAccount = findLoginAccounts.get(0);
			// 校验密码
			if (userLoginHandler != null && StringUtil.isNotEmpty(loginAccount.getPwd())) {
				UserInfo userinfo = dttTokenAdapter.fixUserInfo(username);
				if (!userLoginHandler.verifyUserPwd(userinfo, password, loginAccount.getPwd())) {
					loginLogService.logLogin(userinfo.getUserId(), userinfo.getUsername(), userIp, userAgent,
							StatusEnums.FAILED.name(), null);
					throw new AccessDeniedException("用户名密码有误");
				}
			} else {
				String strPassword2 = SecurityUtil.hexPasswordSHA256MD5(password);
				if (!password.equals(loginAccount.getPwd()) && !strPassword2.equals(loginAccount.getPwd())) {
					loginLogService.logLogin(loginAccount.getUserId(), username, userIp, userAgent,
							StatusEnums.FAILED.name(), null);
					throw new AccessDeniedException("用户名密码有误");
				}
			}

			// 校验用户密码是否过期
			BaseUserServiceImplEx baseUserServiceImplEx = SpringContextHolder.getBean(BaseUserServiceImplEx.class);
			UserInfo userInfo = new UserInfo();
			userInfo.setUserId(loginAccount.getUserId());
			userInfo.setUsername(username);
			Boolean judge = baseUserServiceImplEx.checkPwdExpire(userInfo);
			if (!judge) {
				loginLogService.logLogin(loginAccount.getUserId(), username, userIp, userAgent,
						StatusEnums.FAILED.name(), null);
				throw new AccessDeniedException("用户密码已过期，请联系管理员!");
			}

			fillByLoginAccount(authenticationUser, loginAccount);

			// 尝试获取组织用户
			SearchContextDTO orgUserCtx = new SearchContextDTO();
			orgUserCtx.eq(IOrgUserService.FIELD_ORGUSERID, loginAccount.getUserId());
			orgUserCtx.eq(IOrgUserService.FIELD_VALIDFLAG, 1);

			try {
				List<OrgUserDTO> finOrgUsers = orgUserService.selectDefault(orgUserCtx);
				if (!finOrgUsers.isEmpty()) {
					fillByOrgUser(authenticationUser, finOrgUsers.get(0));
				}
				loginLogService.logLogin(loginAccount.getUserId(), username, userIp, userAgent,
						StatusEnums.SUCCESS.name(), null);
			} catch (Throwable throwable) {
				loginLogService.logLogin(loginAccount.getUserId(), username, userIp, userAgent,
						StatusEnums.ERROR.name(), null);
				log.error("登录异常", throwable);
				throw new BusinessException("登录异常");
			}
			LoginUtil.resetLoginTimes(username.toLowerCase());
			return authenticationUser;
		} catch (Exception e1) {
			log.error(e1);
			throw new BusinessException(e1);
		}
	}

	/*** 加载相关数据
 * @param username 名称
 * @return 返回AuthenticationUser类型的对象
 */
	@Override
	public AuthenticationUser loadUserByUsername(String username) {
		try {
			if (StringUtil.isEmpty(username) || CommonConstants.ANONYMOUS_USER_ID.equalsIgnoreCase(username)) {
				throw new AccessDeniedException("用户名密码有误");
			}
			username = username.toLowerCase();
			// 兼容 username json
			if (username.startsWith("{")) {
				JSONObject userObj = JSON.parseObject(username);
				if (userObj.containsKey("userinfo") && userObj.getJSONObject("userinfo").containsKey("username")) {
					username = userObj.getJSONObject("userinfo").getString("username");
				}
			}
			username = StringUtil.remove(username, "\"");
			String cacheKey = String.format("%s:%s", LOGIN_BY_USERNAME_KEY, username);
			AuthenticationUser authenticationUser = localAuthenticationUserCM.getValue(cacheKey);
			if (authenticationUser != null) {
				return authenticationUser;
			}

			authenticationUser = Objects.requireNonNull(cacheManager.getCache("ibzuaa_users"))
					.get(String.format("getByUsername:%s", username), AuthenticationUser.class);
			if (authenticationUser != null) {
				return authenticationUser;
			}
			authenticationUser = new AuthenticationUser();
			SearchContextDTO accountCtx = new SearchContextDTO();
			accountCtx.eq(ILoginAccountService.FIELD_LOGINACCOUNTNAME, username);
			List<LoginAccountDTO> findLoginAccounts;
			try {
				findLoginAccounts = loginAccountService.selectDefault(accountCtx);
			} catch (Throwable throwable) {
				log.error("登录异常", throwable);
				throw new SystemRuntimeException(null, "登录异常");
			}
			if (findLoginAccounts.isEmpty()) {
				throw new AccessDeniedException("用户名密码有误");
			}
			LoginAccountDTO loginAccount = findLoginAccounts.get(0);
			fillByLoginAccount(authenticationUser, loginAccount);
			// 尝试获取组织用户
			SearchContextDTO orgUserCtx = new SearchContextDTO();
			orgUserCtx.eq(IOrgUserService.FIELD_ORGUSERID, loginAccount.getUserId());
			orgUserCtx.eq(IOrgUserService.FIELD_VALIDFLAG, 1);
			try {
				final boolean isSuper = CoreConfigHelper.SUPER_USER_ID().equals(username);
				BaseSysConfigDTO baseSysConfigDTO = ServiceHelper.callAsSystemSession(() -> {
					BaseSysConfigDTO baseSysConfigDTO1 = null;
					try {
						if (isSuper) {
							baseSysConfigDTO1 = baseSysConfigService.getSysConfigData("*");
						} else {
							BaseUserDTO baseUser = iBaseUserService.get(loginAccount.getUserId());
							if (baseUser != null && !StringUtils.isEmpty(baseUser.getBaseCompanyId4Data())) {
								baseSysConfigDTO1 = baseSysConfigService
										.getSysConfigData(baseUser.getBaseCompanyId4Data());
							}
							if (baseSysConfigDTO1 == null) {
								baseSysConfigDTO1 = baseSysConfigService.getSysConfigData("*");
							}
						}
						return baseSysConfigDTO1;
					} catch (Throwable e) {
						log.error(e);
						return null;
					}
				});

				// 附加参数
				Map userSessionParams = new CaseInsensitiveMap();
				Map<String, String> map = new HashMap<>();
				if (baseSysConfigDTO != null) {
					// 加载系统主题
					authenticationUser.setTheme(baseSysConfigDTO.getSysStyleModel());
					map.put("loginbackgrd", baseSysConfigDTO.getLoginBackgrd());
					map.put("menu_direction", baseSysConfigDTO.getMenu_direction());
					map.put("loginlogo", baseSysConfigDTO.getLoginLogo());
					map.put("sysstyle", baseSysConfigDTO.getSysStyle());
					map.put("loginsysname", baseSysConfigDTO.getLoginSysname());
					map.put("homemodule", baseSysConfigDTO.getHomeModule());
					map.put("sysstylemodel", baseSysConfigDTO.getSysStyleModel());
					map.put("welcomepic", baseSysConfigDTO.getWelcomePic());
					map.put("frontpagelogo", baseSysConfigDTO.getFrontpageLogo());
					map.put("basesysconfigid", baseSysConfigDTO.getBaseSysConfigId());
					map.put("frontpagepic", baseSysConfigDTO.getFrontpagePic());
					map.put("companylogo", baseSysConfigDTO.getCompanyLogo());
					map.put("sysname", baseSysConfigDTO.getSysName());
					map.put("browsericon", baseSysConfigDTO.getBrowserIcon());
					map.put("companylogoshort", baseSysConfigDTO.getCompanyLogoShort());
					map.put("icon", getIcon(baseSysConfigDTO));
					map.put("portalbasepic", baseSysConfigDTO.getPortalBasePic());
					try {
						map.put("rpturl", JSON.toJSONString(baseRptTmplServiceImplEx.getRPTUrl()));
					} catch (Throwable e) {
						log.warn(String.format("获取rpturl系统配置异常：", e.getMessage()));
					}
				}
				userSessionParams.put("param", map);
				authenticationUser.setUserSessionParam(userSessionParams);
			} catch (Throwable e) {
				log.warn(String.format("加载系统配置异常：", e.getMessage()));
			}
			Map<String, Object> userSessionParams = authenticationUser.getSessionParams();
			try {
				List<OrgUserDTO> finOrgUsers = orgUserService.selectDefault(orgUserCtx);
				if (!finOrgUsers.isEmpty()) {
					fillByOrgUser(authenticationUser, finOrgUsers.get(0));
					// 补充用户是否 角色 隔离

					Integer uerOrgRoleIsolationField = BeanUtil.getIntPropertyField(finOrgUsers.get(0),
							CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation());
					if (uerOrgRoleIsolationField == null || uerOrgRoleIsolationField == 0) {
						userSessionParams.put(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation(), 0);
					} else {
						userSessionParams.put(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation(), 1);
					}
				}
				// 加载权限相关
				if (authenticationUser.getSuperuser() == 0) {
					fillSysUserRole(authenticationUser);
				}

				Map<String, String> map = (Map) userSessionParams.get("param");
				if (map == null) {
					map = new HashMap<>();
					userSessionParams.put("param", map);
				}
				if (!StringUtil.isEmpty(authenticationUser.getOrgid())) {
					OrgVo baseOrg = baseOrgDao.getOrgVoByOrgId(authenticationUser.getOrgid());
					if (baseOrg != null) {
						map.put("curTaxPayerId", baseOrg.getTaxPayerId());
						userSessionParams.put("curTaxPayerId", baseOrg.getTaxPayerId());

						authenticationUser.setOrgname(baseOrg.getOrgName());
						userSessionParams.put(HttpHeaderConstants.SRFORGNAME, baseOrg.getOrgName());
						authenticationUser.setOrgid(baseOrg.getOrgId());
						userSessionParams.put(HttpHeaderConstants.SRFORGID, baseOrg.getOrgId());
						Collection<String> parentOrg = systemGatewayOUUtils.getRecursionParentOrg(baseOrg.getOrgId());
						if (!ObjectUtils.isEmpty(parentOrg)) {
							authenticationUser.setPorg(String.join(",", parentOrg));
							userSessionParams.put(HttpHeaderConstants.SRFPORG, authenticationUser.getPorg());
						}

						Collection<String> childrenOrg = systemGatewayOUUtils
								.getRecursionChildrenOrg(baseOrg.getOrgId());
						if (!ObjectUtils.isEmpty(childrenOrg)) {
							authenticationUser.setSorg(String.join(",", childrenOrg));
							userSessionParams.put(HttpHeaderConstants.SRFSORG, authenticationUser.getSorg());
						}
					}
				}

			} catch (Throwable throwable) {
				log.error("登录异常", throwable);
				throw new SystemRuntimeException(null, "登录异常");
			}
			Objects.requireNonNull(cacheManager.getCache("ibzuaa_users")).put(cacheKey, authenticationUser);
			localAuthenticationUserCM.save(cacheKey, authenticationUser);
			return authenticationUser;
		} catch (Exception e1) {
			log.error(e1);
			throw new SystemRuntimeException(null, "登录异常");
		}

	}

	private String getIcon(BaseSysConfigDTO baseSysConfigDTO) {
		try {
			if (StringUtils.isNotEmpty(baseSysConfigDTO.getBrowserIcon())) {
				JSONArray array = JSON.parseArray(baseSysConfigDTO.getBrowserIcon());
				String id = array.getJSONObject(0).getString("id");
				File file = coreFileService.downloadFile(id);
				if (file == null || !file.exists()) {
					return null;
				}
				byte[] data;
				try (InputStream in = new FileInputStream(file)) {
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
				return String.format("data:image/x-icon;base64,%s", base64Str);
			} else {
				return null;
			}
		} catch (Throwable e) {
			log.error("获取Ico异常", e);
			return null;
//            throw new SystemRuntimeException(null, String.format("获取Ico异常:%s", e.getMessage()), e);
		}
	}

	/*** 执行getOrgSystem操作
 * @param srfdcsystem 字符串参数
 * @return 返回List<JSONObject>类型的列表
 */
	@Override
	public List<JSONObject> getOrgSystem(String srfdcsystem) {
		List<JSONObject> orgs = new ArrayList<>();
		try {
			SearchContextDTO dto = new SearchContextDTO();
			dto.set("srfaction", "fetchOrgs");
			List<OrgSecUserDTO> orgSecUserDTOS = orgSecUserService.selectCurUserOrgLIst(dto);
			// 未找到多组织
			if (CollectionUtils.isEmpty(orgSecUserDTOS)) {
				AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
				if (StringUtils.isNotBlank(curUser.getOrgid())) {
					JSONObject org = new JSONObject();
					org.put("systemid", srfdcsystem);
					org.put("orgid", curUser.getOrgid());
					org.put("orgname", curUser.getOrgname());
					orgs.add(org);
				}
				return orgs;
			}
			for (OrgSecUserDTO orgSecUserDTO : orgSecUserDTOS) {
				if (StringUtils.isEmpty(orgSecUserDTO.getOrgId()))
					continue;
				if (orgs.stream().anyMatch(o -> orgSecUserDTO.getOrgId().equals(o.getString("orgid")))) {
					continue;
				}
				JSONObject org = new JSONObject();
				org.put("systemid", srfdcsystem);
				org.put("orgid", orgSecUserDTO.getOrgId());
				org.put("orgname", orgSecUserDTO.getOrgName());
				orgs.add(org);
			}
		} catch (Throwable throwable) {
			log.warn(String.format("获取组织信息异常：%s", throwable.getMessage()));
			// throwable.printStackTrace();
			return orgs;
//            throw new SystemRuntimeException(null, "获取组织信息异常");
		}
		return orgs;
	}

	/*** 加载相关数据
 * @param srfsystem 字符串参数
 * @param srforgid 唯一标识符字符串
 * @param username 名称
 * @return 返回AuthenticationUser类型的对象
 */
	@Override
	public AuthenticationUser loadUserByUsername(String srfsystem, String srforgid, String username) {
		try {
			if (StringUtil.isEmpty(username) || CommonConstants.ANONYMOUS_USER_ID.equalsIgnoreCase(username)) {
				throw new AccessDeniedException("用户名密码有误");
			}
			// 兼容 username json
			if (username.startsWith("{")) {
				JSONObject userObj = JSON.parseObject(username);
				if (userObj.containsKey("userinfo") && userObj.getJSONObject("userinfo").containsKey("username")) {
					username = userObj.getJSONObject("userinfo").getString("username");
				}
			}
			username = StringUtil.remove(username, "\"");
			String cacheKey = String.format("%s:%s:%s:%s", srfsystem, srforgid, LOGIN_BY_USERNAME_KEY, username);
			AuthenticationUser authenticationUser = localAuthenticationUserCM.getValue(cacheKey);
			if (authenticationUser != null) {
				return authenticationUser;
			}

			authenticationUser = Objects.requireNonNull(cacheManager.getCache("ibzuaa_users")).get(
					String.format("%s:%s:getByUsername:%s", srfsystem, srforgid, username), AuthenticationUser.class);
			if (authenticationUser != null) {
				return authenticationUser;
			}
			authenticationUser = loadUserByUsername(username);
			AuthenticationUser authenticationUserBySystem;
			try {
				String str = MAPPER.writeValueAsString(authenticationUser);
				authenticationUserBySystem = MAPPER.readValue(str, AuthenticationUser.class);
				// 还原回来的 sessionparam map key 非忽略大小写
				Map sessionParams = new org.apache.commons.collections4.map.CaseInsensitiveMap<>();
				sessionParams.putAll(authenticationUserBySystem.getSessionParams());
				authenticationUserBySystem.setSessionParams(sessionParams);
				authenticationUserBySystem.setAuthorities(authenticationUser.getAuthorities());
				JSONObject permission = new JSONObject();
				permission.put("authorities", authenticationUser.getAuthorities());
				authenticationUserBySystem.setPermissionList(permission);
				authenticationUserBySystem.setPorg(null);
				authenticationUserBySystem.setSorg(null);
				if (StringUtil.isNotEmpty(srforgid) && !CommonConstants.ALL_STAR.equals(srforgid)) {
					if (srforgid.toLowerCase().contains("undefined") || srforgid.contains(CommonConstants.ALL_STAR)) {
						log.debug("srforgid=" + srforgid);
						List<String> srfOrgList = StringUtil.toListBySplit(srforgid);
						srfOrgList.remove("undefined");
						srfOrgList.remove("UNDEFINED");
						srfOrgList.remove(CommonConstants.ALL_STAR);
						if (CollectionUtil.isNotEmpty(srfOrgList)) {
							srforgid = srfOrgList.get(0);
						} else {
							srforgid = "";
						}
					}

					OrgVo baseOrg = baseOrgDao.getOrgVoByOrgId(srforgid);
					if (baseOrg == null) {
						throw new BusinessException("该组织不存在: " + srforgid);
					}
					authenticationUserBySystem.setOrgid(baseOrg.getOrgId());
					authenticationUserBySystem.setOrgname(baseOrg.getOrgName());
					Collection<String> parentOrg = systemGatewayOUUtils.getRecursionParentOrg(baseOrg.getOrgId());
					if (!ObjectUtils.isEmpty(parentOrg))
						authenticationUserBySystem.setPorg(String.join(",", parentOrg));
					Collection<String> childrenOrg = systemGatewayOUUtils.getRecursionChildrenOrg(baseOrg.getOrgId());
					if (!ObjectUtils.isEmpty(childrenOrg))
						authenticationUserBySystem.setSorg(String.join(",", childrenOrg));
				}
				authenticationUserBySystem.setSrfsystemid(srfsystem);
				authenticationUserBySystem.setSrfdcid(srfsystem);
				authenticationUserBySystem.setSrfdcsystemid(srfsystem);
				if (authenticationUserBySystem.getSessionParams() != null) {
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFDCID,
							authenticationUserBySystem.getSrfdcid());
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFDCSYSTEMID,
							authenticationUserBySystem.getSrfdcsystemid());
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFSYSTEMID,
							authenticationUserBySystem.getSrfsystemid());
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFORGID,
							authenticationUserBySystem.getOrgid());
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFORGNAME,
							authenticationUserBySystem.getOrgname());
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFPORG,
							authenticationUserBySystem.getPorg());
					authenticationUserBySystem.getSessionParams().put(HttpHeaderConstants.SRFSORG,
							authenticationUserBySystem.getSorg());
				}
			} catch (Throwable throwable) {
				// throw new SystemRuntimeException(this.getSystemRuntime(),
				// String.format("登录系统[%s]异常", srfsystem));
				log.warn(throwable, String.format("登录系统[%s]异常:[%s]", srfsystem, throwable.getMessage()));
				return authenticationUser;
			}
			Objects.requireNonNull(cacheManager.getCache("ibzuaa_users")).put(cacheKey, authenticationUserBySystem);
			localAuthenticationUserCM.save(cacheKey, authenticationUserBySystem);
			return authenticationUserBySystem;
		} catch (Exception e1) {
			log.error(e1);
			throw new SystemRuntimeException(null, "登录异常");
		}
	}

	/*** 重置相关状态或数据
 * @param username 名称
 */
	@Override
	public void resetByUsername(String username) {
		String dttCtxUserName = ServiceContext.getUsername();
		log.info("######### log out username:", username);
		log.info("######### log out dttCtxUserName:", dttCtxUserName);
		onBeforeLogout();
		ServiceSessionManager.logout(ServiceContext.getToken());
		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
		Objects.requireNonNull(cacheManager.getCache("r8userrolede")).evict(curUser.getUserid());
		Objects.requireNonNull(cacheManager.getCache("r8userroleres")).evict(curUser.getUserid());
		Objects.requireNonNull(cacheManager.getCache("r8deopprivs")).evict(curUser.getUserid());
		Objects.requireNonNull(cacheManager.getCache("ibzuaa_users"))
				.evict(String.format("getByUsername:%s", username));
		log.info("log out:", String.format("getByUsername:%s", username));
		if (StringUtil.isNotEqual(username, dttCtxUserName)) {
			Objects.requireNonNull(cacheManager.getCache("ibzuaa_users"))
					.evict(String.format("getByUsername:%s", dttCtxUserName));
			log.info("log out:", String.format("getByUsername:%s", dttCtxUserName));
		}
	}

	/*** 重置相关状态或数据
 * @param srfsystem 字符串参数
 * @param srforgid 唯一标识符字符串
 * @param username 名称
 */
	@Override
	public void resetByUsername(String srfsystem, String srforgid, String username) {
		String dttCtxUserName = ServiceContext.getUsername();
		log.info("######### log out srfsystem:", srfsystem + ", srforgid:" + srforgid + ", username:" + username);
		log.info("######### log out srfsystem:",
				srfsystem + ", srforgid:" + srforgid + ", dttCtxUserName:" + dttCtxUserName);
		onBeforeLogout();
		ServiceSessionManager.logout(ServiceContext.getToken());
		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
		Objects.requireNonNull(cacheManager.getCache("r8userrolede")).evict(curUser.getUserid());
		Objects.requireNonNull(cacheManager.getCache("r8userroleres")).evict(curUser.getUserid());
		Objects.requireNonNull(cacheManager.getCache("r8deopprivs")).evict(curUser.getUserid());
		Objects.requireNonNull(cacheManager.getCache("ibzuaa_users"))
				.evict(String.format("%s:%s:getByUsername:%s", srfsystem, srforgid, username));
		log.info("log out:", String.format("%s:%s:getByUsername:%s", srfsystem, srforgid, username));
		if (StringUtil.isNotEqual(username, dttCtxUserName)) {
			Objects.requireNonNull(cacheManager.getCache("ibzuaa_users"))
					.evict(String.format("%s:%s:getByUsername:%s", srfsystem, srforgid, dttCtxUserName));
			log.info("log out:", String.format("%s:%s:getByUsername:%s", srfsystem, srforgid, dttCtxUserName));
		}
	}

	protected void onBeforeLogout() {
		ServiceSession session = ServiceSessionManager.getSession();
		log.info("session.serviceToken={}", session.getServiceToken());
		log.info("session.getmap={}", session.getSessionAttributeMap());

		AbstractIdProvider idp = (AbstractIdProvider) ServiceSessionManager.getSession()
				.getAttribute(LOGIN_BY_SSO_ID_PROVIDER);
		log.info("idp=", idp);
		if (idp != null) {
			ssoAuthServcie.doBeforeLogout(idp);
		}
	}

	/**
	 * 填充账户信息
	 *
	 * @param authenticationUser
	 * @param loginAccount
	 */
	private void fillByLoginAccount(AuthenticationUser authenticationUser, LoginAccountDTO loginAccount) {
		authenticationUser.setUserid(loginAccount.getUserId());
		authenticationUser.setUsername(loginAccount.getLoginAccountName());
		authenticationUser.setPersonid(loginAccount.getUserId());
		authenticationUser.setPersonname(loginAccount.getUserData());
		authenticationUser.setLoginname(loginAccount.getLoginAccountName());
		authenticationUser.setLang(loginAccount.getLanguage());
		if (loginAccount.get(LoginAccountDTO.FIELD_SUPERUSER) != null
				&& Integer.parseInt(String.valueOf(loginAccount.get(LoginAccountDTO.FIELD_SUPERUSER))) == 1) {
			authenticationUser.setSuperuser(1);
		}
		if (loginAccount.getOrgAdmin() != null && loginAccount.getOrgAdmin() == 1) {

		}
	}

	/**
	 * 填充组织用户信息
	 *
	 * @param authenticationUser
	 * @param orgUser
	 */
	private void fillByOrgUser(AuthenticationUser authenticationUser, OrgUserDTO orgUser) {
		String currOrgId = UserContext.getCurrent() != null ? UserContext.getCurrent().getOrgid() : null;
		if (StringUtil.isEmpty(currOrgId)) {
			authenticationUser.setOrgid(orgUser.getOrgId());
			authenticationUser.setOrgname(orgUser.getOrgName());
		}
		if (StringUtils.isNotEmpty(orgUser.getUserData())) {
			authenticationUser.setPersonname(orgUser.getUserData());
		}
		authenticationUser.setDeptid(orgUser.getOrgSectorId());
		authenticationUser.setDeptname(orgUser.getOrgSectorName());

		if (StringUtil.isEmpty(currOrgId)) {
			Collection parentOrg = systemGatewayOUUtils.getRecursionParentOrg(orgUser.getOrgId());
			if (!ObjectUtils.isEmpty(parentOrg))
				authenticationUser.setPorg(String.join(",", parentOrg));

			Collection childrenOrg = systemGatewayOUUtils.getRecursionChildrenOrg(orgUser.getOrgId());
			if (!ObjectUtils.isEmpty(childrenOrg))
				authenticationUser.setSorg(String.join(",", childrenOrg));
		}

		Collection parentDept = systemGatewayOUUtils.getParentDept(orgUser.getOrgSectorId());
		if (!ObjectUtils.isEmpty(parentDept))
			authenticationUser.setPdept(String.join(",", parentDept));

		Collection childrenDept = systemGatewayOUUtils.getRecursionChildrenDept(orgUser.getOrgSectorId());
		if (!ObjectUtils.isEmpty(childrenDept))
			authenticationUser.setSdept(String.join(",", childrenDept));
//        iWebContext.setSessionValue("SRFORGSECTORBC", orgUser.getBizCode());
	}

	@Autowired
	IUserRoleDataActionService userRoleDataActionService;

	@Autowired
	IUserRoleDataService userRoleDataService;

	@Autowired
	IUserRoleDetailService userRoleDetailService;

	@Autowired
	IUniResService uniResService;

	private void fillSysUserRole(AuthenticationUser authenticationUser) throws Throwable {
		SearchContextDTO ctx = new SearchContextDTO();
		ctx.eq(IUserRoleDetailService.FIELD_USEROBJECTID, authenticationUser.getUserid());
		List<UserRoleDetailDTO> userRoleDetails = userRoleDetailService.selectDefault(ctx);
		Set<GrantedAuthority> authorities = new HashSet<>();
		for (UserRoleDetailDTO userRoleDetail : userRoleDetails) {
			UAARoleAuthority roleAuthority = new UAARoleAuthority();
			if (authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
					&& authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation())
							.equals(1)) {
				// 隔离角色
				if (userRoleDetail.getIsolation() != null && userRoleDetail.getIsolation() == 1) {
					roleAuthority.setAuthority(userRoleDetail.getUserRoleId());
					authorities.add(roleAuthority);
				}
			} else {
				roleAuthority.setAuthority(userRoleDetail.getUserRoleId());
				authorities.add(roleAuthority);
			}

		}
		authenticationUser.setAuthorities(authorities);
		JSONObject permission = new JSONObject();
		permission.put("authorities", authorities);
		authenticationUser.setPermissionList(permission);
	}

	protected static ObjectMapper MAPPER = new ObjectMapper();

	/*** 获取SysUserRoleInfos的值
 * @return 返回ArrayNode类型的对象
 */
	@Override
	public ArrayNode getSysUserRoleInfos() {
		AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
		ArrayNode sysUserRoles = MAPPER.createArrayNode();
		if (CollectionUtils.isNotEmpty(authenticationUser.getAuthorities())) {
			for (GrantedAuthority grantedAuthority : authenticationUser.getAuthorities()) {
				sysUserRoles
						.add(prepareSysUserRole(authenticationUser.getSrfsystemid(), grantedAuthority.getAuthority()));
			}
		}
		return sysUserRoles;
	}

	/*** 执行getDEUserRoleInfos操作
 * @param dataentity 数据内容
 * @return 返回ArrayNode类型的对象
 */
	@Override
	public ArrayNode getDEUserRoleInfos(String dataentity) {
		AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
		// 隔离组织获取能力
		if (authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
				&& authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()).equals(1)) {
			return getDEUserRoleInfos2(dataentity);
		}
		// 构建数据对象能力
		ArrayNode userRoleDatasNode = MAPPER.createArrayNode();
		String strRoleIds = "''";
		if (CollectionUtils.isNotEmpty(authenticationUser.getAuthorities())) {
			strRoleIds = authenticationUser.getAuthorities().stream().map(GrantedAuthority::getAuthority)
					.collect(Collectors.joining("','"));
			strRoleIds = String.format("'%s'", strRoleIds);
		}
		try {
			// 用户数据对象能力 范围
			List param = new ArrayList();
			param.add(dataentity);
			Map<String, List<String>> userRoleDetailMap = new HashMap<>();
			String strUserRoleDataDetailSql = "SELECT T1.USERROLEDATAID,T21.QUERYMODELNAME\n"
					+ "FROM T_SRFUSERROLEDATADETAIL T1\n"
					+ "LEFT JOIN T_SRFUSERROLEDATA T11 ON T1.USERROLEDATAID = T11.USERROLEDATAID\n"
					+ "LEFT JOIN T_SRFQUERYMODEL T21 ON T1.QUERYMODELID = T21.QUERYMODELID\n"
					+ "LEFT JOIN T_SRFDATAENTITY T31 ON T21.DEID = T31.DEID\n"
					+ "WHERE T31.DENAME = ? AND EXISTS(SELECT 1 FROM T_SRFUSERROLEDATAS T2\n"
					+ "WHERE T11.USERROLEDATAID = T2.USERROLEDATAID AND T2.USERROLEID IN (" + strRoleIds + "))";
			IUserRoleDataDetailService userRoleDataDetailService = this.getSystemRuntime()
					.getUserRoleDataDetailService();
			List<UserRoleDataDetailDTO> details = userRoleDataDetailService.executeSelectSQL(strUserRoleDataDetailSql,
					param);
			for (UserRoleDataDetailDTO detail : details) {
				if (!userRoleDetailMap.containsKey(detail.getUserRoleDataId())) {
					userRoleDetailMap.put(detail.getUserRoleDataId(), new ArrayList<>());
				}
				userRoleDetailMap.get(detail.getUserRoleDataId()).add(detail.getQueryModelName());
			}

			// 实体属性访问控制 0 无 1 读 2写
			Map<String, Integer> defieldOPPrivMap = new HashMap<>();
			String strUserRoleDEFieldSql = "SELECT * FROM T_SRFUSERROLEDEFIELD T1\n"
					+ "WHERE T1.DENAME=? AND EXISTS (SELECT 1 FROM T_SRFUSERROLEDEFIELDS T2 WHERE T1.USERROLEDEFIELDID = T2.USERROLEDEFIELDID AND T2.USERROLEID IN ("
					+ strRoleIds + "))";
			List<UserRoleDEFieldDTO> userRoleDEFieldDTOS = this.getSystemRuntime().getUserRoleDEFieldService()
					.executeSelectSQL(strUserRoleDEFieldSql, param);
			for (UserRoleDEFieldDTO userRoleDEFieldDTO : userRoleDEFieldDTOS) {
				if (!defieldOPPrivMap.containsKey(userRoleDEFieldDTO.getRelatedDEField()))
					defieldOPPrivMap.put(userRoleDEFieldDTO.getRelatedDEField(), 0);
				if (userRoleDEFieldDTO.getDEFAction().equals("READ")) {
					defieldOPPrivMap.put(userRoleDEFieldDTO.getRelatedDEField(),
							defieldOPPrivMap.get(userRoleDEFieldDTO.getRelatedDEField()) | 1);
				} else if (userRoleDEFieldDTO.getDEFAction().equals("UPDATE")) {
					defieldOPPrivMap.put(userRoleDEFieldDTO.getRelatedDEField(),
							defieldOPPrivMap.get(userRoleDEFieldDTO.getRelatedDEField()) | 2);
				}
			}

			// 用户数据对象能力 操作 Action
			Map<String, UserRoleDataDTO> userRoleDataMap = new HashMap<>();
			Map<String, List<UserRoleDataActionDTO>> userRoleDataActionMap = new HashMap<>();
			IUserRoleDataActionService userRoleDataActionService = this.getSystemRuntime()
					.getUserRoleDataActionService();
			String strUserRoleDataActionSql = "SELECT t1.USERROLEDATAACTIONNAME, t1.USERROLEDATAID, t11.USERROLEDATANAME, t21.DENAME,t11.USERROLEDATANAME,t11.ISALLDATA,t11.ORGDR,t11.DSTORGID,t11.SECDR,t11.DSTORGSECTORID,t11.BCDR,t11.DSTSECBC,t11.USERDR\n"
					+ "FROM T_SRFUSERROLEDATAACTION t1 LEFT JOIN T_SRFUSERROLEDATA t11 ON t1.USERROLEDATAID = t11.USERROLEDATAID\n"
					+ "LEFT JOIN T_SRFDATAENTITY t21 on t11.DEID = t21.DEID\n"
					+ "WHERE t21.DENAME = ? AND EXISTS(SELECT 1 FROM T_SRFUSERROLEDATAS T2\n"
					+ "WHERE T11.USERROLEDATAID = T2.USERROLEDATAID AND T1.ISALLOW = 1 AND T2.USERROLEID IN ("
					+ strRoleIds + ") )";
			List<UserRoleDataActionDTO> actions = userRoleDataActionService.executeSelectSQL(strUserRoleDataActionSql,
					param);
			for (UserRoleDataActionDTO action : actions) {
				if (!userRoleDataMap.containsKey(action.getUserRoleDataId())) {
					UserRoleDataDTO userRoleDataDTO = new UserRoleDataDTO();
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_USERROLEDATAID,
							action.get(UserRoleDataDTO.FIELD_USERROLEDATAID));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_USERROLEDATANAME,
							action.get(UserRoleDataDTO.FIELD_USERROLEDATANAME));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DENAME, action.get(UserRoleDataDTO.FIELD_DENAME));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_ISALLDATA, action.get(UserRoleDataDTO.FIELD_ISALLDATA));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_ORGDR, action.get(UserRoleDataDTO.FIELD_ORGDR));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DSTORGID, action.get(UserRoleDataDTO.FIELD_DSTORGID));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_SECDR, action.get(UserRoleDataDTO.FIELD_SECDR));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DSTORGSECTORID,
							action.get(UserRoleDataDTO.FIELD_DSTORGSECTORID));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_BCDR, action.get(UserRoleDataDTO.FIELD_BCDR));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DSTSECBC, action.get(UserRoleDataDTO.FIELD_DSTSECBC));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_USERDR, action.get(UserRoleDataDTO.FIELD_USERDR));
					userRoleDataMap.put(action.getUserRoleDataId(), userRoleDataDTO);
				}
				if (!userRoleDataActionMap.containsKey(action.getUserRoleDataId())) {
					userRoleDataActionMap.put(action.getUserRoleDataId(), new ArrayList<>());
				}
				userRoleDataActionMap.get(action.getUserRoleDataId()).add(action);
			}
			for (UserRoleDataDTO userRoleData : userRoleDataMap.values()) {
				// 对象能力
				ObjectNode userRoleDataNode = MAPPER.createObjectNode();
				// 实体
				ObjectNode entityNode = MAPPER.createObjectNode();
				entityNode.put(PSDataEntityImpl.ATTR_GETID, userRoleData.getDEName());
				entityNode.put(PSDataEntityImpl.ATTR_GETNAME, userRoleData.getDEName());

				userRoleDataNode.put(PSSysUserRoleDataImpl.ATTR_GETPSDATAENTITY, entityNode);
				userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETID, userRoleData.getUserRoleDataId());
				userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETNAME, userRoleData.getUserRoleDataName());
				userRoleDataNode.put(ORGDR, userRoleData.getOrgDR());
				userRoleDataNode.put(DSTORGID, userRoleData.getDstOrgId());
				userRoleDataNode.put(SECDR, userRoleData.getSecDR());
				userRoleDataNode.put(DSTORGSECTORID, userRoleData.getDstOrgSectorId());
				userRoleDataNode.put(BDCR, userRoleData.getBCDR());
				userRoleDataNode.put(DSTSECBC, userRoleData.getDstSecBC());
				userRoleDataNode.put(USERDR, userRoleData.getUserDR());
				userRoleDataNode.put(ISALLDATA, userRoleData.getIsAllData());
				if (userRoleDetailMap.containsKey(userRoleData.getUserRoleDataId())) {
					userRoleDataNode.put("DATASCOPE",
							String.join(",", userRoleDetailMap.get(userRoleData.getUserRoleDataId())));
				}

				// 对象能力操作
				if (userRoleDataActionMap.containsKey(userRoleData.getUserRoleDataId())) {
					ArrayNode userRoleDataActionsNode = MAPPER.createArrayNode();
					for (UserRoleDataActionDTO action : userRoleDataActionMap.get(userRoleData.getUserRoleDataId())) {
						ObjectNode userRoleDataActionNode = MAPPER.createObjectNode();
						userRoleDataActionNode.put(PSDEOPPrivRoleImpl.ATTR_GETDATAACCESSACTION,
								action.getUserRoleDataActionName());
						userRoleDataActionsNode.add(userRoleDataActionNode);
					}
					userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETPSDEUSERROLEOPPRIVS, userRoleDataActionsNode);
				}

				// 属性控制
				ArrayNode userRoleDataDEFieldsNode = MAPPER.createArrayNode();
				for (Map.Entry<String, Integer> entry : defieldOPPrivMap.entrySet()) {
					ObjectNode userRoleDataDEFieldNode = MAPPER.createObjectNode();
					userRoleDataDEFieldNode.put(entry.getKey(), entry.getValue());
					userRoleDataDEFieldsNode.add(userRoleDataDEFieldNode);
				}
				userRoleDataNode.put("_DEFIELDOPPRIV", userRoleDataDEFieldsNode);

				userRoleDatasNode.add(userRoleDataNode);
			}
		} catch (Throwable throwable) {
			log.error(throwable.getMessage());
		}
		return userRoleDatasNode;
	}

	/**
	 * 组织隔离 查询实体能力
	 *
	 * @param dataentity
	 * @return
	 */
	public ArrayNode getDEUserRoleInfos2(String dataentity) {
		AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
		// 构建数据对象能力
		ArrayNode userRoleDatasNode = MAPPER.createArrayNode();
		String strRoleIds = "''";
		if (CollectionUtils.isNotEmpty(authenticationUser.getAuthorities())) {
			strRoleIds = authenticationUser.getAuthorities().stream().map(GrantedAuthority::getAuthority)
					.collect(Collectors.joining("','"));
			strRoleIds = String.format("'%s'", strRoleIds);
		}
		try {
			// 角色隔离对应的组织
			Map<String, Set<String>> roleOrgMap = new HashMap<>();
			String strUserRoleDetailSql = String.format(
					"SELECT  USERROLEID,ISOLATION,ORGID FROM T_SRFUSERROLEDETAIL WHERE USEROBJECTID = '%s'",
					authenticationUser.getPersonid());
			List<UserRoleDetailDTO> userRoleDetailDTOS = userRoleDetailService.executeSelectSQL(strUserRoleDetailSql,
					null);
			for (UserRoleDetailDTO userRoleDetailDTO : userRoleDetailDTOS) {
				if (userRoleDetailDTO.getIsolation() != null && userRoleDetailDTO.getIsolation() == 1
						&& userRoleDetailDTO.getOrgId() != null) {
					if (!roleOrgMap.containsKey(userRoleDetailDTO.getUserRoleId())) {
						roleOrgMap.put(userRoleDetailDTO.getUserRoleId(), new HashSet<>());
					}
					roleOrgMap.get(userRoleDetailDTO.getUserRoleId())
							.addAll(Arrays.asList(userRoleDetailDTO.getOrgId().split(",")));
				}
			}
			// 用户数据对象能力 范围
			List param = new ArrayList();
			param.add(dataentity);
			Map<String, List<String>> userRoleDetailMap = new HashMap<>();
			String strUserRoleDataDetailSql = "SELECT T1.USERROLEDATAID,T21.QUERYMODELNAME\n"
					+ "FROM T_SRFUSERROLEDATADETAIL T1\n"
					+ "LEFT JOIN T_SRFUSERROLEDATA T11 ON T1.USERROLEDATAID = T11.USERROLEDATAID\n"
					+ "LEFT JOIN T_SRFQUERYMODEL T21 ON T1.QUERYMODELID = T21.QUERYMODELID\n"
					+ "LEFT JOIN T_SRFDATAENTITY T31 ON T21.DEID = T31.DEID\n"
					+ "WHERE T31.DENAME = ? AND EXISTS(SELECT 1 FROM T_SRFUSERROLEDATAS T2\n"
					+ "WHERE T11.USERROLEDATAID = T2.USERROLEDATAID AND T2.USERROLEID IN (" + strRoleIds + "))";
			IUserRoleDataDetailService userRoleDataDetailService = this.getSystemRuntime()
					.getUserRoleDataDetailService();
			List<UserRoleDataDetailDTO> details = userRoleDataDetailService.executeSelectSQL(strUserRoleDataDetailSql,
					param);
			for (UserRoleDataDetailDTO detail : details) {
				if (!userRoleDetailMap.containsKey(detail.getUserRoleDataId())) {
					userRoleDetailMap.put(detail.getUserRoleDataId(), new ArrayList<>());
				}
				userRoleDetailMap.get(detail.getUserRoleDataId()).add(detail.getQueryModelName());
			}

			// 用户数据对象能力
			Map<String, List<UserRoleDataActionDTO>> userRoleDataActionMap = new HashMap<>();
			IUserRoleDataActionService userRoleDataActionService = this.getSystemRuntime()
					.getUserRoleDataActionService();
			String strUserRoleDataSql = "SELECT T1.USERROLEID,T4.DENAME,T1.USERROLEDATAID,T3.USERROLEDATANAME,T3.ISALLDATA,T3.ORGDR,T3.DSTORGID,T3.SECDR,T3.DSTORGSECTORID,T3.BCDR,T3.DSTSECBC,T3.USERDR \n"
					+ "FROM T_SRFUSERROLEDATAS T1\n" + "LEFT JOIN T_SRFUSERROLE T2 ON T1.USERROLEID = T2.USERROLEID\n"
					+ "LEFT JOIN T_SRFUSERROLEDATA T3 ON T1.USERROLEDATAID = T3.USERROLEDATAID\n"
					+ "LEFT JOIN T_SRFDATAENTITY T4 ON T3.DEID = T4.DEID\n"
					+ "WHERE T4.DENAME = ? AND t1.USERROLEID IN (" + strRoleIds + ")";
			List<UserRoleDataDTO> userRoleDataDTOS = userRoleDataService.executeSelectSQL(strUserRoleDataSql, param);

			for (UserRoleDataDTO userRoleDataDTO : userRoleDataDTOS) {
				if (userRoleDataActionMap.containsKey(userRoleDataDTO.getUserRoleDataId()))
					continue;
				userRoleDataActionMap.put(userRoleDataDTO.getUserRoleDataId(), new ArrayList<>());
			}

			// 用户数据对象能力 操作 Action
			String strRoleDataIds = "''";
			if (CollectionUtils.isNotEmpty(userRoleDataActionMap.keySet())) {
				strRoleDataIds = String.join("','", userRoleDataActionMap.keySet());
				strRoleDataIds = String.format("'%s'", strRoleDataIds);
			}
			String strUserRoleDataActionSql = String.format(
					"SELECT T1.USERROLEDATAACTIONNAME, T1.USERROLEDATAID FROM T_SRFUSERROLEDATAACTION T1 WHERE T1.USERROLEDATAID IN (%s)",
					strRoleDataIds);
			List<UserRoleDataActionDTO> userRoleDataActionDTOS = userRoleDataActionService
					.executeSelectSQL(strUserRoleDataActionSql, null);
			for (UserRoleDataActionDTO userRoleDataActionDTO : userRoleDataActionDTOS) {
				userRoleDataActionMap.get(userRoleDataActionDTO.getUserRoleDataId()).add(userRoleDataActionDTO);
			}

			// 实体属性访问控制 0 无 1 读 2写
			Map<String, Integer> defieldOPPrivMap = new HashMap<>();
			String strUserRoleDEFieldSql = "SELECT * FROM T_SRFUSERROLEDEFIELD T1\n"
					+ "WHERE T1.DENAME=? AND EXISTS (SELECT 1 FROM T_SRFUSERROLEDEFIELDS T2 WHERE T1.USERROLEDEFIELDID = T2.USERROLEDEFIELDID AND T2.USERROLEID IN ("
					+ strRoleIds + "))";
			List<UserRoleDEFieldDTO> userRoleDEFieldDTOS = this.getSystemRuntime().getUserRoleDEFieldService()
					.executeSelectSQL(strUserRoleDEFieldSql, param);
			for (UserRoleDEFieldDTO userRoleDEFieldDTO : userRoleDEFieldDTOS) {
				if (!defieldOPPrivMap.containsKey(userRoleDEFieldDTO.getRelatedDEField()))
					defieldOPPrivMap.put(userRoleDEFieldDTO.getRelatedDEField(), 0);
				if (userRoleDEFieldDTO.getDEFAction().equals("READ")) {
					defieldOPPrivMap.put(userRoleDEFieldDTO.getRelatedDEField(),
							defieldOPPrivMap.get(userRoleDEFieldDTO.getRelatedDEField()) | 1);
				} else if (userRoleDEFieldDTO.getDEFAction().equals("UPDATE")) {
					defieldOPPrivMap.put(userRoleDEFieldDTO.getRelatedDEField(),
							defieldOPPrivMap.get(userRoleDEFieldDTO.getRelatedDEField()) | 2);
				}
			}

			for (UserRoleDataDTO userRoleData : userRoleDataDTOS) {
				// 对象能力
				ObjectNode userRoleDataNode = MAPPER.createObjectNode();
				// 实体
				ObjectNode entityNode = MAPPER.createObjectNode();
				entityNode.put(PSDataEntityImpl.ATTR_GETID, userRoleData.getDEName());
				entityNode.put(PSDataEntityImpl.ATTR_GETNAME, userRoleData.getDEName());

				userRoleDataNode.put(PSSysUserRoleDataImpl.ATTR_GETPSDATAENTITY, entityNode);
				userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETID, userRoleData.getUserRoleDataId());
				userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETNAME, userRoleData.getUserRoleDataName());
				userRoleDataNode.put(ORGDR, userRoleData.getOrgDR());
				userRoleDataNode.put(DSTORGID, userRoleData.getDstOrgId());
				userRoleDataNode.put(SECDR, userRoleData.getSecDR());
				userRoleDataNode.put(DSTORGSECTORID, userRoleData.getDstOrgSectorId());
				userRoleDataNode.put(BDCR, userRoleData.getBCDR());
				userRoleDataNode.put(DSTSECBC, userRoleData.getDstSecBC());
				userRoleDataNode.put(USERDR, userRoleData.getUserDR());
				userRoleDataNode.put(ISALLDATA, userRoleData.getIsAllData());
				userRoleDataNode.put("_ISOLATIONROLEID", String.valueOf(userRoleData.get("userroleid")));
				if (roleOrgMap.containsKey(String.valueOf(userRoleData.get("userroleid")))) {
					String strisolationOrg = String.join(",",
							roleOrgMap.get(String.valueOf(userRoleData.get("userroleid"))));
					userRoleDataNode.put("_ISOLATIONORGID", strisolationOrg);
				} else {
					userRoleDataNode.put("_ISOLATIONORGID", authenticationUser.getOrgid());
				}

				if (userRoleDetailMap.containsKey(userRoleData.getUserRoleDataId())) {
					userRoleDataNode.put("DATASCOPE",
							String.join(",", userRoleDetailMap.get(userRoleData.getUserRoleDataId())));
				}

				// 对象能力操作
				if (userRoleDataActionMap.containsKey(userRoleData.getUserRoleDataId())) {
					ArrayNode userRoleDataActionsNode = MAPPER.createArrayNode();
					for (UserRoleDataActionDTO action : userRoleDataActionMap.get(userRoleData.getUserRoleDataId())) {
						ObjectNode userRoleDataActionNode = MAPPER.createObjectNode();
						userRoleDataActionNode.put(PSDEOPPrivRoleImpl.ATTR_GETDATAACCESSACTION,
								action.getUserRoleDataActionName());
						userRoleDataActionsNode.add(userRoleDataActionNode);
					}
					userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETPSDEUSERROLEOPPRIVS, userRoleDataActionsNode);
				}

				// 属性控制
				ArrayNode userRoleDataDEFieldsNode = MAPPER.createArrayNode();
				for (Map.Entry<String, Integer> entry : defieldOPPrivMap.entrySet()) {
					ObjectNode userRoleDataDEFieldNode = MAPPER.createObjectNode();
					userRoleDataDEFieldNode.put(entry.getKey(), entry.getValue());
					userRoleDataDEFieldsNode.add(userRoleDataDEFieldNode);
				}
				userRoleDataNode.put("_DEFIELDOPPRIV", userRoleDataDEFieldsNode);
				userRoleDatasNode.add(userRoleDataNode);
			}
		} catch (Throwable throwable) {
			log.error(throwable.getMessage());
		}
		return userRoleDatasNode;
	}

	/*** 执行testSysUnires操作
 * @param uniReses 参数
 * @return 返回List<Boolean>类型的列表
 */
	@Override
	public List<Boolean> testSysUnires(List<String> uniReses) {
		if (uniReses == null)
			return null;
		List<String> sysUnireses = this.getSysUnireses();
		List<Boolean> result = new ArrayList<>();
		for (String uniRes : uniReses) {
			try {
				if (sysUnireses.contains(uniRes))
					result.add(true);
				else {
					result.add(false);
				}
			} catch (Exception e) {
				result.add(false);
			}
		}
		return result;
	}

	/*** 获取SysUnireses的值
 * @return 返回List<String>类型的列表
 */
	@Override
	public List<String> getSysUnireses() {
		List<String> sysUnireses = null;
		try {
			DttR8CoreContextUtil.checkRequestUserContext();
			AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
			sysUnireses = Objects.requireNonNull(cacheManager.getCache("r8userroleres"))
					.get(authenticationUser.getUserid(), new ArrayList<String>().getClass());
			if (CollectionUtils.isNotEmpty(sysUnireses)) {
				return sysUnireses;
			} else if (sysUnireses != null) {
				log.warn("用户" + authenticationUser.getUserid() + "资源权限的缓存为空list");
			}
			sysUnireses = new ArrayList<>();
			IUserRoleResService userRoleResService = this.getSystemRuntime().getUserRoleResService();
			List param = new ArrayList();

			String strRoleIds = "''";
			if (CollectionUtils.isNotEmpty(authenticationUser.getAuthorities())) {
				strRoleIds = authenticationUser.getAuthorities().stream().map(a -> a.getAuthority())
						.collect(Collectors.joining("','"));
				strRoleIds = String.format("'%s'", strRoleIds);
			}
			param.add(strRoleIds);
			// 统一资源组织隔离 附带角色标识
			if (authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
					&& authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation())
							.equals(1)) {
				String sql = "SELECT  t21.RESOURCEID,T31.ISOLATION,T31.ORGID,T1.USERROLEID\n"
						+ "FROM T_SRFUSERROLERES t1\n" + "LEFT JOIN T_SRFUNIRES t21 ON t1.UNIRESID = t21.UNIRESID \n"
						+ "LEFT JOIN T_SRFUSERROLEDETAIL T31 ON T1.USERROLEID = T31.USERROLEID AND t31.USEROBJECTID = '"
						+ authenticationUser.getUserid() + "'\n" + "WHERE (t1.USERROLEID IN (" + strRoleIds + "))";
				List<UserRoleResDTO> userRoleReses = userRoleResService.executeSelectSQL(sql, param);
				Map<String, Set<String>> isloationUnires = new HashMap<>();
				Map<String, Set<String>> isloationUniresOrg = new HashMap<>();
				for (UserRoleResDTO userRoleRes : userRoleReses) {
					if (userRoleRes.get("isolation") != null && userRoleRes.get("isolation").toString().equals("1")) {
						if (!isloationUnires.containsKey(userRoleRes.getResourceId())) {
							isloationUnires.put(userRoleRes.getResourceId(), new HashSet<>());
						}
						if (!isloationUniresOrg.containsKey(userRoleRes.getResourceId())) {
							isloationUniresOrg.put(userRoleRes.getResourceId(), new HashSet<>());
						}
						isloationUnires.get(userRoleRes.getResourceId())
								.addAll(Arrays.asList(String.valueOf(userRoleRes.get("userroleid")).split(",")));
						isloationUniresOrg.get(userRoleRes.getResourceId())
								.add(String.valueOf(userRoleRes.get("orgid")));
					}
					if (sysUnireses.contains(userRoleRes.getResourceId())) {
						continue;
					}
					sysUnireses.add(userRoleRes.getResourceId());
				}
				// 添加额外UNIRES隔离标记|隔离组织标识
				for (Map.Entry<String, Set<String>> entry : isloationUnires.entrySet()) {
					sysUnireses.add(
							String.format("SRFISOLATION|%s|%s|%s", entry.getKey(), String.join(",", entry.getValue()),
									String.join(",", isloationUniresOrg.get(entry.getKey()))));
				}
			} else {
				String sql = "SELECT DISTINCT t21.RESOURCEID\n" + "FROM T_SRFUSERROLERES t1\n"
						+ "LEFT JOIN T_SRFUNIRES t21 ON t1.UNIRESID = t21.UNIRESID WHERE (t1.USERROLEID IN ("
						+ strRoleIds + "))";
				List<UserRoleResDTO> userRoleReses = userRoleResService.executeSelectSQL(sql, param);
				for (UserRoleResDTO userRoleRes : userRoleReses) {
					sysUnireses.add(userRoleRes.getResourceId());
				}
			}
			if (CollectionUtils.isEmpty(sysUnireses)) {
				log.warn("用户" + authenticationUser.getUserid() + "资源权限的查询结果为空");
			}
			Objects.requireNonNull(cacheManager.getCache("r8userroleres")).put(authenticationUser.getUserid(),
					sysUnireses);
		} catch (Throwable throwable) {
			log.error(throwable.getMessage());
		}
		return sysUnireses;
	}

	// 全部初始化

	// 刷新能力

	/*** 执行prepareSysUserRole操作
 * @param systemid 唯一标识符字符串
 * @param strUserRoleId 唯一标识符字符串
 * @return 返回ObjectNode类型的对象
 */
	@Synchronized
	public ObjectNode prepareSysUserRole(String systemid, String strUserRoleId) {
		try {
			String exists = Objects.requireNonNull(cacheManager.getCache("r8userrole"))
					.get(String.format("%s:%s", systemid, strUserRoleId), String.class);
			if (exists != null)
				return MAPPER.readValue(exists, ObjectNode.class);
			IUserRoleResService userRoleResService = this.getSystemRuntime().getUserRoleResService();
			List param = new ArrayList();
			param.add(strUserRoleId);
			// 系统角色
			ObjectNode userRoleNode = MAPPER.createObjectNode();
			userRoleNode.put(PSSysUserRoleImpl.ATTR_GETID, strUserRoleId);
			// 角色资源
			SearchContextDTO userRoleResCtx = new SearchContextDTO();
			userRoleResCtx.eq(IUserRoleResService.FIELD_USERROLEID, strUserRoleId);
			String sql = "SELECT t21.RESOURCEID, t1.USERROLERESID, t1.USERROLERESNAME\n" + "FROM T_SRFUSERROLERES t1\n"
					+ "LEFT JOIN T_SRFUNIRES t21 ON t1.UNIRESID = t21.UNIRESID WHERE (t1.USERROLEID = ?)";
			List<UserRoleResDTO> userRoleReses = userRoleResService.executeSelectSQL(sql, param);
			ArrayNode resesNode = MAPPER.createArrayNode();
			for (UserRoleResDTO userRoleRes : userRoleReses) {
				ObjectNode userRoleResNode = MAPPER.createObjectNode();
				userRoleResNode.put(PSSysUserRoleResImpl.ATTR_GETID, userRoleRes.getUserRoleResId());
				userRoleResNode.put(PSSysUserRoleResImpl.ATTR_GETNAME, userRoleRes.getUserRoleResName());
				userRoleResNode.put(PSSysUserRoleResImpl.ATTR_GETSYSUNIRESCODE, userRoleRes.getResourceId());
				resesNode.add(userRoleResNode);
			}
			userRoleNode.put(PSSysUserRoleImpl.ATTR_GETPSSYSUSERROLERESES, resesNode);

			// 用户数据对象能力 范围
			Map<String, List<String>> userRoleDetailMap = new HashMap<>();
			String strUserRoleDataDetailSql = "SELECT T1.USERROLEDATAID,T21.QUERYMODELNAME\n"
					+ "FROM T_SRFUSERROLEDATADETAIL T1\n"
					+ "LEFT JOIN T_SRFUSERROLEDATA T11 ON T1.USERROLEDATAID = T11.USERROLEDATAID\n"
					+ "LEFT JOIN T_SRFQUERYMODEL T21 ON T1.QUERYMODELID = T21.QUERYMODELID\n"
					+ "WHERE EXISTS(SELECT 1 FROM T_SRFUSERROLEDATAS T2\n"
					+ "WHERE T11.USERROLEDATAID = T2.USERROLEDATAID AND T2.USERROLEID= ?)";
			IUserRoleDataDetailService userRoleDataDetailService = this.getSystemRuntime()
					.getUserRoleDataDetailService();
			List<UserRoleDataDetailDTO> details = userRoleDataDetailService.executeSelectSQL(strUserRoleDataDetailSql,
					param);
			for (UserRoleDataDetailDTO detail : details) {
				if (!userRoleDetailMap.containsKey(detail.getUserRoleDataId())) {
					userRoleDetailMap.put(detail.getUserRoleDataId(), new ArrayList<>());
				}
				userRoleDetailMap.get(detail.getUserRoleDataId()).add(detail.getQueryModelName());
			}

			// 用户数据对象能力 操作 Action
			Map<String, UserRoleDataDTO> userRoleDataMap = new HashMap<>();
			Map<String, List<UserRoleDataActionDTO>> userRoleDataActionMap = new HashMap<>();
			IUserRoleDataActionService userRoleDataActionService = this.getSystemRuntime()
					.getUserRoleDataActionService();
			String strUserRoleDataActionSql = "SELECT t1.USERROLEDATAACTIONNAME, t1.USERROLEDATAID, t11.USERROLEDATANAME, t21.DENAME,t11.USERROLEDATANAME,t11.ISALLDATA,t11.ORGDR,t11.DSTORGID,t11.SECDR,t11.DSTORGSECTORID,t11.BCDR,t11.DSTSECBC,t11.USERDR\n"
					+ "FROM T_SRFUSERROLEDATAACTION t1 LEFT JOIN T_SRFUSERROLEDATA t11 ON t1.USERROLEDATAID = t11.USERROLEDATAID\n"
					+ "LEFT JOIN T_SRFDATAENTITY t21 on t11.DEID = t21.DEID\n"
					+ "WHERE EXISTS(SELECT 1 FROM T_SRFUSERROLEDATAS T2\n"
					+ "WHERE T11.USERROLEDATAID = T2.USERROLEDATAID AND T1.ISALLOW = 1 AND T2.USERROLEID= ? ) AND (t21.RESERVER = ? OR  t21.RESERVER IS NULL)";
			param.add(systemid);
			List<UserRoleDataActionDTO> actions = userRoleDataActionService.executeSelectSQL(strUserRoleDataActionSql,
					param);
			for (UserRoleDataActionDTO action : actions) {
				if (!userRoleDataMap.containsKey(action.getUserRoleDataId())) {
					UserRoleDataDTO userRoleDataDTO = new UserRoleDataDTO();
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_USERROLEDATAID,
							action.get(UserRoleDataDTO.FIELD_USERROLEDATAID));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_USERROLEDATANAME,
							action.get(UserRoleDataDTO.FIELD_USERROLEDATANAME));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DENAME, action.get(UserRoleDataDTO.FIELD_DENAME));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_ISALLDATA, action.get(UserRoleDataDTO.FIELD_ISALLDATA));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_ORGDR, action.get(UserRoleDataDTO.FIELD_ORGDR));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DSTORGID, action.get(UserRoleDataDTO.FIELD_DSTORGID));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_SECDR, action.get(UserRoleDataDTO.FIELD_SECDR));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DSTORGSECTORID,
							action.get(UserRoleDataDTO.FIELD_DSTORGSECTORID));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_BCDR, action.get(UserRoleDataDTO.FIELD_BCDR));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_DSTSECBC, action.get(UserRoleDataDTO.FIELD_DSTSECBC));
					userRoleDataDTO.set(UserRoleDataDTO.FIELD_USERDR, action.get(UserRoleDataDTO.FIELD_USERDR));
					userRoleDataMap.put(action.getUserRoleDataId(), userRoleDataDTO);
				}
				if (!userRoleDataActionMap.containsKey(action.getUserRoleDataId())) {
					userRoleDataActionMap.put(action.getUserRoleDataId(), new ArrayList<>());
				}
				userRoleDataActionMap.get(action.getUserRoleDataId()).add(action);
			}

			// 构建数据对象能力
			ArrayNode userRoleDatasNode = MAPPER.createArrayNode();
			for (UserRoleDataDTO userRoleData : userRoleDataMap.values()) {
				// 对象能力
				ObjectNode dataNode = MAPPER.createObjectNode();
//                data.put(PSSysUserRoleDataImpl.ATTR_GETID, userRoleRes.getUserRoleResId());
				dataNode.put(PSSysUserRoleDataImpl.ATTR_GETNAME, userRoleData.getUserRoleDataName());

				// 实体
				ObjectNode entityNode = MAPPER.createObjectNode();
				entityNode.put(PSDataEntityImpl.ATTR_GETID, userRoleData.getDEName());
				entityNode.put(PSDataEntityImpl.ATTR_GETNAME, userRoleData.getDEName());

				dataNode.put(PSSysUserRoleDataImpl.ATTR_GETPSDATAENTITY, entityNode);

				ObjectNode userRoleDataNode = MAPPER.createObjectNode();
				userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETID, userRoleData.getUserRoleDataId());
				userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETNAME, userRoleData.getUserRoleDataName());
				userRoleDataNode.put(ORGDR, userRoleData.getOrgDR());
				userRoleDataNode.put(DSTORGID, userRoleData.getDstOrgId());
				userRoleDataNode.put(SECDR, userRoleData.getSecDR());
				userRoleDataNode.put(DSTORGSECTORID, userRoleData.getDstOrgSectorId());
				userRoleDataNode.put(BDCR, userRoleData.getBCDR());
				userRoleDataNode.put(DSTSECBC, userRoleData.getDstSecBC());
				userRoleDataNode.put(USERDR, userRoleData.getUserDR());
				userRoleDataNode.put(ISALLDATA, userRoleData.getIsAllData());
				if (userRoleDetailMap.containsKey(userRoleData.getUserRoleDataId())) {
					userRoleDataNode.put("DATASCOPE",
							String.join(",", userRoleDetailMap.get(userRoleData.getUserRoleDataId())));
				}

				// 对象能力操作
				if (userRoleDataActionMap.containsKey(userRoleData.getUserRoleDataId())) {
					ArrayNode userRoleDataActionsNode = MAPPER.createArrayNode();
					for (UserRoleDataActionDTO action : userRoleDataActionMap.get(userRoleData.getUserRoleDataId())) {
						ObjectNode userRoleDataActionNode = MAPPER.createObjectNode();
						userRoleDataActionNode.put(PSDEOPPrivRoleImpl.ATTR_GETDATAACCESSACTION,
								action.getUserRoleDataActionName());
						userRoleDataActionsNode.add(userRoleDataActionNode);
					}
					userRoleDataNode.put(PSDEUserRoleImpl.ATTR_GETPSDEUSERROLEOPPRIVS, userRoleDataActionsNode);
				}

				dataNode.put(PSSysUserRoleDataImpl.ATTR_GETPSDEUSERROLE, userRoleDataNode);

				userRoleDatasNode.add(dataNode);
			}
			userRoleNode.put(PSSysUserRoleImpl.ATTR_GETPSSYSUSERROLEDATAS, userRoleDatasNode);
			Objects.requireNonNull(cacheManager.getCache("r8userrole"))
					.put(String.format("%s:%s", systemid, strUserRoleId), userRoleNode.toString());
			return userRoleNode;
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(),
					String.format("加载系统角色[%s]错误：%s", strUserRoleId, throwable.getMessage()));
		}
	}

	/*** 执行changePassword操作
 * @param oldPwd 字符串参数
 * @param newPwd 字符串参数
 * @return 返回布尔值结果
 */
	@Override
	public Boolean changePassword(String oldPwd, String newPwd) {
		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
		SearchContextDTO accountCtx = new SearchContextDTO();
		accountCtx.eq(ILoginAccountService.FIELD_LOGINACCOUNTNAME, curUser.getUsername().toLowerCase());
		accountCtx.eq(ILoginAccountService.FIELD_ISENABLE, 1);
		List<LoginAccountDTO> findLoginAccounts;
		try {
			findLoginAccounts = loginAccountService.selectDefault(accountCtx);
		} catch (Throwable throwable) {
			throw new BusinessException("用户数据查询异常！");
		}
		if (findLoginAccounts.isEmpty()) {
			throw new BusinessException("用户数据没找到！");
		}
		LoginAccountDTO loginAccount = findLoginAccounts.get(0);

		String strPassword2 = SecurityUtil.hexPasswordSHA256MD5(oldPwd);
		if (!strPassword2.equals(loginAccount.getPwd())) {
			throw new BusinessException("旧密码有误！");
		}
		baseUserServiceImplEx.checkPwdhis(curUser.getUserid(), newPwd);
		loginAccount.setPwd(SecurityUtil.hexPasswordSHA256MD5(newPwd));
		try {
			loginAccountService.update(loginAccount);
			baseUserServiceImplEx.cleanUserSessions(curUser.getUserid());
		} catch (Throwable e) {
			throw new RuntimeException(e);
		}
		return true;
	}

	@Autowired
	ISystemGateway systemGateway;

	private ISystemRuntime getSystemRuntime() {
		return systemGateway.getSystemRuntime(ISystemRuntime.class, false);
	}

	// 获取组织隔离统一资源
	public List<String> getSysUniresesByIsolation() {
		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
		if (curUser == null) {
			return new ArrayList<>();
		}

		List<String> sysUnireses = getSysUnireses();
		List<String> isolationUnireses = new ArrayList<>();
		List<String> allowUniReses = new ArrayList<>();
		for (String sysUnires : sysUnireses) {
			if (sysUnires.toUpperCase().contains("SRFISOLATION|")) {
				isolationUnireses.add(sysUnires);
			} else {
				allowUniReses.add(sysUnires);
			}
		}

		// 针对隔离用户
		if (curUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
				&& curUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()).equals(1)) {
			// 移除隔离时不包含当前组织的统一资源
			boolean isUserIsolationRoleByDefaultOrgEnabled = CoreContextUtil.getBooleanContextProperty(
					"user.isolation.roleByDefaultOrg", false, "是否启用\"开启隔离时，根据用户当前组织获取角色能力\"");
			if (isUserIsolationRoleByDefaultOrgEnabled) {
				for (String isolationUnires : isolationUnireses) {
					String[] infos = isolationUnires.split("\\|");
					List<String> ownerOrgs = Arrays.asList(infos[3].split(","));
					if (!ownerOrgs.contains(curUser.getOrgid())) {
						allowUniReses.remove(infos[1]);
					}
				}
			}
		}
		return allowUniReses;
	}
}
