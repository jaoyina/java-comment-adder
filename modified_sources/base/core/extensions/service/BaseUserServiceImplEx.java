package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.BaseUserPwdHistDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.base.service.IBaseUserPwdHistService;
import com.deloitte.tms.base.core.common.dto.*;
import com.deloitte.tms.base.core.common.service.*;
import com.deloitte.tms.base.core.extensions.rule.utils.RegexUtil;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.dto.BaseUserDeptOrgDTO;
import com.deloitte.tms.base.core.security.dto.RoleMemberDTO;
import com.deloitte.tms.base.core.security.mapper.BaseUserDeptOrgMapperEx;
import com.deloitte.tms.base.core.security.service.IBaseUserDeptOrgService;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.base.core.security.service.IRoleMemberService;
import com.deloitte.tms.base.core.security.service.impl.BaseUserServiceImpl;
import com.deloitte.tms.core.cache.CacheManagerFactory;
import com.deloitte.tms.core.cache.ICacheManager;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.event.MailEvent;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.messagebus.service.MsbManager;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.base.BaseOrgService;
import com.deloitte.tms.core.session.ServiceSession;
import com.deloitte.tms.core.session.ServiceSessionManager;
import com.deloitte.tms.core.session.UserInfo;
import com.deloitte.tms.core.util.security.SecurityUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import net.ibizsys.runtime.util.KeyValueUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.regex.Pattern;

@Priority(100)
@Service
public class BaseUserServiceImplEx extends BaseUserServiceImpl {
	@Autowired
	ILoginAccountService loginAccountService;

	@Autowired
	IOrgUserService orgUserService;

	@Autowired
	IBaseOrgService baseOrgService;

	@Autowired
	IBaseUserDeptOrgService baseUserDeptOrgService;

	@Autowired
	IBaseUserPwdHistService baseUserPwdHistService;

	@Autowired
	BaseUserDeptOrgMapperEx mapperEx;

	@Autowired
	IRoleMemberService roleMemberService;

	@Autowired
	IUserRoleService userRoleService;

	@Autowired
	BaseOrgService coreBaseOrgService;

	private static final ReadWriteLock locker = new ReentrantReadWriteLock();

	private static final ICacheManager<ArrayList> userResourceCM = CacheManagerFactory.getLocalCacheManager(false,
			BaseUserServiceImplEx.class.getName() + ".res", ArrayList.class,
			CoreConfigHelper.DEFAULT_CACHE_DURATION_MINUTES() * 60);

	private static final ICacheManager<String> userRandomCM = CacheManagerFactory.getLocalCacheManager(false,
			BaseUserServiceImplEx.class.getName() + ".user", String.class,
			CoreConfigHelper.DEFAULT_CACHE_DURATION_MINUTES() * 6000);

	/*** 执行checkPassWord操作
 * @param mima 字符串参数
 */
	public void checkPassWord(String mima) {
		boolean checkPass = CoreConfigHelper.isBaseUerCheckPasswordEnabled();
		if (checkPass) {
			int passMinLength = CoreConfigHelper.getBaseUserPassMinLen();
			if (mima.length() < passMinLength) {
				throw new BusinessException("密码长度不能小于"+passMinLength);
			}
			String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*\\W).+$";
			if (!Pattern.matches(PASSWORD_PATTERN, mima)) {
				throw new BusinessException("密码必须包含小写字母、大写字母、数字和特殊符号");
			}
		}
	}

	/*** 执行checkPwdhis操作
 * @param userId 唯一标识符字符串
 * @param mima 字符串参数
 */
	public void checkPwdhis(String userId, String mima) {
		String pwdCount = CoreContextUtil.getContextProperty("base.user.pwdCount", "5");
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseUserPwdHistService.FIELD_USER_ID, userId);
		searchContextDTO.setPageSort(Sort.by(Sort.Direction.DESC, IBaseUserPwdHistService.FIELD_UPDATEDATE));
		List<BaseUserPwdHistDTO> pwdHisList;
		try {
			pwdHisList = baseUserPwdHistService.selectDefault(searchContextDTO);
			if (pwdHisList != null && pwdHisList.size() > Integer.parseInt(pwdCount)) {
				pwdHisList = pwdHisList.subList(0, Integer.parseInt(pwdCount));
				for (BaseUserPwdHistDTO entity : pwdHisList) {
					if (mima.equals(entity.getUserHistPwd())) {
						throw new BusinessException("当前新密码与最近" + pwdCount + "次历史密码重复!");
					}
				}
			}
			BaseUserPwdHistDTO baseUserPwdHistDTO = new BaseUserPwdHistDTO();
			baseUserPwdHistDTO.setUserId(userId);
			baseUserPwdHistDTO.setUserHistPwd(mima);
			baseUserPwdHistService.save(baseUserPwdHistDTO);
		} catch (Throwable e) {
			throw new RuntimeException(e);
		}
	}

	/*** 执行cleanUserSessions操作
 * @param userId 唯一标识符字符串
 */
	public void cleanUserSessions(String userId) {
		List<ServiceSession> userSessionList = ServiceSessionManager.getSessionByUserId(userId);
		for (ServiceSession srv : userSessionList) {
			ServiceSessionManager.logout(srv);
		}
	}

	@Override
	protected void onBeforeCreate(BaseUserDTO et) throws Throwable {
		if(StringUtil.isEmptyByTrim(et.getMima())){
			throw new BusinessException("用户密码为空！");
		}
		et.setMima(SecurityUtil.decryptAES128(et.getMima()));
		boolean isActivation = CoreContextUtil.getCommonBooleanContextProperty("base.user.activation", false,
				"开启用户创建后需要激活！");
		//是否是SSO自动创建方式
		Integer isSSOCreateFlag = et.getReserver11();
		isSSOCreateFlag = isSSOCreateFlag!=null?isSSOCreateFlag:0;
		if(isSSOCreateFlag == 1){
			String defaultOrgName = CoreContextUtil.getContextProperty("base.user.default.orgName");
			if (StringUtil.isNotEmptyByTrim(defaultOrgName)) {
				et.setOrg_id(coreBaseOrgService.getBaseOrgByOrgName(defaultOrgName).getBaseorgid());
			}
		}
		String mima = et.getMima();
		if (!ObjectUtils.isEmpty(mima)) {
			checkPassWord(mima);
		}
		encryptPWD(et);
		checkSso(et);
        //更新密码过期时间
		et.setReserver19(new Timestamp(System.currentTimeMillis()));
		et.setBaseUserName(et.getBaseUserName().toLowerCase());
		if (isActivation) {
			String tempKey = RandomStringUtils.randomAlphabetic(8);
			et.setEnabledFlag(0);
			et.setReserver1(tempKey);
			userRandomCM.save(et.getBaseUserName(), tempKey);
			if (!ObjectUtils.isEmpty(et.getEmail()) && StaticDict.Receiptmsg.ALLOW_MSG.getValue().equals(et.getReserver())) {
				if (!ObjectUtils.isEmpty(et.getEmail())) {
					String content = CoreContextUtil.getContextProperty("base.user.activation.url",
							"http://localhost:8080/#/activation?userName=", "用户账户激活url sample");
					content = content + et.getBaseUserName() + "&initStr=" + tempKey;
					String subject = "账户激活链接";
					sendPasswordNotification(et, subject, content);
				}
			}
		}
		super.onBeforeCreate(et);
	}

	@Override
	protected void onBeforeUpdate(BaseUserDTO et) throws Throwable {
		String deMima = SecurityUtil.decryptAES128(et.getMima());
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(ILoginAccountService.FIELD_LOGINACCOUNTID, et.getBaseuserid());
		LoginAccountDTO loginAccount = loginAccountService.selectOne(searchContextDTO, true);

		if (!ObjectUtils.isEmpty(et.getMima()) && !deMima.equals(loginAccount.getPwd())) {
			checkPassWord(deMima);
			et.setMima(deMima);
			encryptPWD(et);
			//标记要发送密码更改邮件通知
			et.setReserver4("1");
			//更新密码过期时间
			et.setReserver19(new Timestamp(System.currentTimeMillis()));
		}else{
            //密码如果没更新，就去掉parameterMap里的密码，防止密码被保存。
            et.any().remove("mima");
        }
		checkSso(et);
		super.onBeforeUpdate(et);
	}

	/**
	 * 检查sso
	 * 
	 * @param et BaseUserDTO
	 * @throws Throwable exception
	 */
	protected void checkSso(BaseUserDTO et) throws Throwable {
		String topOrgId = et.getBaseCompanyId4Data();
		if (topOrgId != null) {
			BaseOrgDTO org = baseOrgService.get(topOrgId);
			if (org != null && StringUtil.isNotEmpty(org.getSso()) && (StringUtil.isEmpty(et.getBaseUserName())
					|| !RegexUtil.checkEmailAddress(et.getBaseUserName()))) {
				throw new BusinessException("用户名必须是邮箱地址");
			}
		}
	}

	protected void onActivate(BaseUserDTO et) throws Throwable {
		activateUser(et);
	}

	@Override
	protected void onAfterUpdate(BaseUserDTO et) throws Throwable {
		//发送邮件条件，密码改过，用户信息有填email，用户开启是否接受邮件
		if ("1".equals(et.getReserver4()) && !ObjectUtils.isEmpty(et.getEmail()) && StaticDict.Receiptmsg.ALLOW_MSG.getValue().equals(et.getReserver())) {
			String subject = "用户密码修改通知";
			String content = "用户："+et.getBaseUserName() +"的密码已修改。";
			sendPasswordNotification(et, subject, content);
		}
		//邮件发送完去掉标记
		et.setReserver4("");
		super.onAfterUpdate(et);
	}

	@Override
	protected void onAfterCreate(BaseUserDTO et) throws Throwable {
		//super.onAfterCreate(et);
		// 刷新云系统操作者代码表
		CodeListServiceImplEx codeListService = ServiceFactory.getService(CodeListServiceImplEx.class);
		CodeListDTO dto = (CodeListDTO) codeListService.getDataEntityRuntime().createEntity();
		dto.setCodeListId("14030ff9a11f791829108b42be032ab2");
		codeListService.onRefreshModel(dto);
		//是否是SSO自动创建方式
		Integer isSSOCreateFlag = et.getReserver11();
		isSSOCreateFlag = isSSOCreateFlag!=null?isSSOCreateFlag:0;
		if(isSSOCreateFlag == 1){
			String defaultRoleName = CoreContextUtil.getContextProperty("base.user.default.roleName");
			if (StringUtil.isNotEmptyByTrim(defaultRoleName)) {
				SearchContextDTO searchContextDTO = new SearchContextDTO();
				searchContextDTO.eq(IUserRoleService.FIELD_USERROLENAME, defaultRoleName);
				List<UserRoleDTO> userRoleDto = userRoleService.selectDefault(searchContextDTO);
				RoleMemberDTO roleMemberDTO = new RoleMemberDTO();
				roleMemberDTO.setUser_id(et.getBaseuserid());
				if(!userRoleDto.isEmpty()) {
					roleMemberDTO.setRole_id(userRoleDto.get(0).getUserRoleId());
				}else{
					throw new BusinessException("默认角色在系统里不存在！");
				}
				roleMemberService.create(roleMemberDTO);
			}
		}
	}

	@Override
	protected void onPutIn(BaseUserDTO dto) throws Throwable {
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseUserService.FIELD_BASEUSERNAME, dto.get("username"));
		searchContextDTO.eq(IBaseUserService.FIELD_ENABLED_FLAG, "0");
		List<BaseUserDTO> userList = this.selectDefault(searchContextDTO);
		if (userRandomCM.getValue(dto.get("username").toString()) == null) {
			throw new BusinessException("激活时效已过期，请联系管理员！");
		}
		if (!userList.isEmpty() && dto.get("initstr").equals(userRandomCM.getValue(dto.get("username").toString()))) {
			BaseUserDTO userDTO = userList.get(0);
			userDTO.setMima(dto.get("mima").toString());
			activateUser(userDTO);
			userRandomCM.remove(dto.getBaseUserName());
		} else {
			throw new BusinessException("用户已激活！");
		}
	}

	private void activateUser(BaseUserDTO baseUserDto) throws Throwable {
		baseUserDto.setEnabledFlag(1);
		this.save(baseUserDto);

		IOrgUserService orgUserService = this.getSystemRuntime().getOrgUserService();
		OrgUserDTO orgUser = new OrgUserDTO();
		orgUser.setOrgUserId(baseUserDto.getBaseuserid());
		orgUser.setValidFlag(1);
		orgUserService.save(orgUser);

		ILoginAccountService loginAccountService = this.getSystemRuntime().getLoginAccountService();
		LoginAccountDTO loginAccount = new LoginAccountDTO();
		loginAccount.setLoginAccountId(baseUserDto.getBaseuserid());
		loginAccount.setIsEnable(1);
		loginAccountService.save(loginAccount);
	}

	protected void onDeactivate(BaseUserDTO dto) throws Throwable {
		deactivateUser(dto);
	}

	private void deactivateUser(BaseUserDTO baseUserDto) throws Throwable {
		baseUserDto.setEnabledFlag(0);
		this.update(baseUserDto);
	}

	protected void onSyncUser(BaseUserDTO dto) throws Throwable {
		handlesyncUser(dto);
	}

	private void handlesyncUser(BaseUserDTO baseUserDto) throws Throwable {
		IOrgUserService orgUserService = SpringContextHolder.getBean(IOrgUserService.class);
		OrgUserDTO orgUser = new OrgUserDTO();
		orgUser.setOrgUserName(baseUserDto.getBaseUserName());
		orgUser.setOrgUserId(baseUserDto.getBaseuserid());

		orgUser.setOrgId(baseUserDto.getOrg_id());
		orgUser.setOrgName(baseUserDto.getOrgName());

		orgUser.setOrgSecUserTypeId(baseUserDto.getSecuser());
		orgUser.setOrgSecUserTypeName(baseUserDto.getOrgSecUser1());

		orgUser.setOrgSectorId(baseUserDto.getDept_id());
		orgUser.setOrgSectorName(baseUserDto.getDeptName());
		orgUser.setUserData(baseUserDto.getCname());
		orgUser.setUserData2(baseUserDto.getEname());
		orgUser.setUserCode(baseUserDto.getUserCode());
		orgUser.setValidFlag(baseUserDto.getEnabledFlag());
		orgUser.setMemo(baseUserDto.getRemark());

		// This is for sync companyid from base user
		orgUser.setReserver(baseUserDto.getBaseCompanyId4Data());
		// Below for TP
		orgUser.setReserver2(baseUserDto.getReserver2());
		orgUser.setReserver3(baseUserDto.getReserver3());
		orgUser.setReserver4(baseUserDto.getReserver4());
		orgUser.setReserver5(baseUserDto.getReserver());
		orgUser.setReserver6(baseUserDto.getReserver6());
		orgUser.setReserver7(baseUserDto.getReserver7());
		orgUser.setReserver8(baseUserDto.getReserver8());
		orgUser.setReserver9(baseUserDto.getReserver9());
		orgUser.setReserver10(baseUserDto.getReserver10());
		orgUser.setReserver11(baseUserDto.getReserver11());
		orgUser.setReserver12(baseUserDto.getReserver12());
		orgUser.setReserver13(baseUserDto.getReserver13());
		orgUser.setReserver14(baseUserDto.getReserver14());
//		orgUser.setReserver15(baseUserDto.getReserver15());
//		orgUser.setReserver16(baseUserDto.getReserver16());
//		orgUser.setReserver17(baseUserDto.getReserver17());
//		orgUser.setReserver18(baseUserDto.getReserver18());
		orgUser.setReserver19(baseUserDto.getReserver19());

		orgUser.setReserver21(baseUserDto.getBirthday());
		orgUser.setReserver24(baseUserDto.getMobile());
		orgUser.setReserver25(baseUserDto.getEmail());
		orgUser.setReserver26(baseUserDto.getRealName());
		orgUser.setReserver27(baseUserDto.getAddress());

		orgUserService.save(orgUser);

		IMsgAccountService msgAccountService = this.getSystemRuntime().getMsgAccountService();
		MsgAccountDTO msgAccount = new MsgAccountDTO();
		msgAccount.setMsgAccountId(baseUserDto.getBaseuserid());
		msgAccount.setMailAddress(baseUserDto.getEmail());
		msgAccount.setReserver(baseUserDto.getReserver());
		msgAccountService.save(msgAccount);

		// enable user login ability
		ILoginAccountService loginAccountService = this.getSystemRuntime().getLoginAccountService();
		LoginAccountDTO loginAccount = new LoginAccountDTO();
		// Now one user can only have one default account
		loginAccount.setLoginAccountId(baseUserDto.getBaseuserid());
		loginAccount.setUserId(baseUserDto.getBaseuserid());
		// if (StringHelper.isNullOrEmpty(baseUser.getEmail())) {
		loginAccount.setLoginAccountName(baseUserDto.getBaseUserName().toLowerCase());
		// } else {
		// loginAccount.setLoginAccountName(baseUser.getEmail().substring(0,
		// baseUser.getEmail().indexOf("@")));
		// }

		loginAccount.setUserName(baseUserDto.getBaseUserName());
		loginAccount.setLanguage(baseUserDto.getLanguage());
		loginAccount.setPwd(baseUserDto.getMima());

		loginAccount.setIsEnable(baseUserDto.getEnabledFlag());
		loginAccountService.save(loginAccount);

		IBaseUserDeptOrgService baseUserDeptOrgService = this.getSystemRuntime().getBaseUserDeptOrgService();
		// 在baseuser中定义的只能关联一条记录
		if (baseUserDto.getOrg_id() != null) {
			BaseUserDeptOrgDTO baseUserDeptOrg = getBaseUserDeptOrgDTO(baseUserDto);
			// 更新默认组织
			updateBaseUserDeptDefault(baseUserDeptOrg);
			baseUserDeptOrgService.save(baseUserDeptOrg);
		}
	}

	@NotNull
	private static BaseUserDeptOrgDTO getBaseUserDeptOrgDTO(BaseUserDTO baseUserDto) {
		BaseUserDeptOrgDTO baseUserDeptOrg = new BaseUserDeptOrgDTO();
		baseUserDeptOrg.setDefaultFlag(1); // 新建的时候默认为1
		baseUserDeptOrg.setIsMain(1);
		baseUserDeptOrg.setBaseorgid(baseUserDto.getOrg_id());
		baseUserDeptOrg.setOrgName(baseUserDto.getOrgName());
		baseUserDeptOrg.setDept_id(baseUserDto.getDept_id());
		baseUserDeptOrg.setDeptName(baseUserDto.getDeptName());
		baseUserDeptOrg.setUser_id(baseUserDto.getBaseuserid());
		baseUserDeptOrg.setUserName(baseUserDto.getBaseUserName());
		baseUserDeptOrg.setBase_user_dept_orgid(baseUserDto.getBaseuserid());
		return baseUserDeptOrg;
	}

	protected void updateBaseUserDeptDefault(BaseUserDeptOrgDTO dto) throws Throwable {
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseUserDeptOrgService.FIELD_USER_ID, dto.getUser_id());
		searchContextDTO.eq(IBaseUserDeptOrgService.FIELD_BASEORGID, dto.getBaseorgid());
		BaseUserDeptOrgDTO deptOrgDTO = baseUserDeptOrgService.selectOne(searchContextDTO, true);
		if (ObjectUtils.isNotEmpty(deptOrgDTO)) {
			mapperEx.updateOrgToOrdinary(0, null, UuidGenerator.getUUID(), dto.getUser_id());
			mapperEx.updateOrgToDefault(1, 1, deptOrgDTO.getUser_id(), dto.getUser_id(), deptOrgDTO.getBaseorgid());
			dto.setBase_user_dept_orgid(dto.getUser_id());
		} else {
			mapperEx.updateOrgToOrdinary(0, null, UuidGenerator.getUUID(), dto.getUser_id());
			baseUserDeptOrgService.create(dto);
		}
	}

	@Override
	protected BaseUserDTO onUpdateUserInfo(BaseUserDTO dto) throws Throwable {
		String Mima1 = dto.getMima();

		String Mima;
		encryptPWD(dto);
		Mima = dto.getMima();

		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseUserService.FIELD_BASEUSERID, UserContext.getCurrent().getUserid());
		searchContextDTO.eq(IBaseUserService.FIELD_ENABLE, 1);
		List<BaseUserDTO> lBaseUser = this.selectDefault(searchContextDTO);
		if (lBaseUser.size() != 1) {
			throw new RuntimeException("");
		}
		BaseUserDTO baseUser = lBaseUser.get(0);

		String oldMima = baseUser.getMima();
		// baseUser.setMima(KeyValueHelper.genUniqueId(baseUser.getBaseUserName(),
		// Mima));
		if (oldMima != null && !oldMima.equals(Mima) && !"".equals(Mima)) {
			baseUser.setReserver19(new Timestamp(System.currentTimeMillis()));
        //	this.getWebContext().getRequest().getSession().setAttribute("skipFlag", "1");
		}
		baseUser.setMima(Mima1);
		baseUser.setBirthday(dto.getBirthday());
		baseUser.setCname(dto.getCname());
		baseUser.setEname(dto.getEname());
		baseUser.setMobile(dto.getMobile());
		this.update(baseUser);
		return baseUser;
	}

	@Override
	protected void onAfterRemove(String baseUserid) throws Throwable {
		OrgUserDTO orgUser = new OrgUserDTO();
		orgUser.setOrgUserId(baseUserid);
		orgUser.setValidFlag(0);
		orgUserService.save(orgUser);
		LoginAccountDTO loginAccount = new LoginAccountDTO();
		loginAccount.setLoginAccountId(baseUserid);
		loginAccount.setIsEnable(0);
		loginAccountService.save(loginAccount);
	}

	/*** 执行onGetDraftCurUserId操作
 * @param key 字符串参数
 * @return 返回BaseUserDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public BaseUserDTO onGetDraftCurUserId(String key) throws Throwable {
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseUserService.FIELD_BASEUSERID, UserContext.getCurrent().getUserid());
		BaseUserDTO userDTO = this.selectOne(searchContextDTO, true);
		if (ObjectUtils.isEmpty(userDTO)) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "加载草稿发生错误,数据不存在");
		}
		return userDTO;
	}

	/*** 执行encryptPWD操作
 * @param baseUser 用户对象
 */
	public void encryptPWD(BaseUserDTO baseUser) {
		if (ObjectUtils.isEmpty(baseUser.getMima())) {
			throw new BusinessException("用户密码为空！");
		} else {
			baseUser.setMima(SecurityUtil.hexPasswordSHA256MD5(
					KeyValueUtils.genUniqueId(baseUser.getBaseUserName().toLowerCase(), baseUser.getMima())));
		}
	}

	/*** 执行getUserRes操作
 * @param userId 唯一标识符字符串
 * @return 返回List<UserRoleResDTO>类型的列表
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public List<UserRoleResDTO> getUserRes(String userId) throws Throwable {
		locker.readLock().lock();
		List<UserRoleResDTO> userRes;
		try {
			userRes = userResourceCM.getValue(userId);
			if (userRes != null) {
				return userRes;
			}
		} finally {
			locker.readLock().unlock();
		}

		locker.writeLock().lock();
		try {
			IUserRoleResService urresService = SpringContextHolder.getBean(IUserRoleResService.class);
			String sql = "select distinct t3.resourceid from t_srfuserroledetail t1, t_srfuserroleres t2, t_srfunires t3 where t1.userobjectid = ? and t1.userroleid = t2.USERROLEID and t2.UNIRESID = t3.UNIRESID";
			List<Object> param = new ArrayList<>();
			param.add(userId);
			userRes = urresService.executeSelectSQL(sql, param);
			userResourceCM.save(userId, (ArrayList<UserRoleResDTO>) userRes);
			return userRes;
		} finally {
			locker.writeLock().unlock();
		}
	}

	/*
	 * 判断用户密码是否过期
	 */
	public Boolean checkPwdExpire(UserInfo userInfo) {
		try {
			String property = CoreContextUtil.getContextProperty("base.revise.password.time");
			if (ObjectUtils.isEmpty(property)) {
				return true;
			}
			int defaultExpireDays = Integer.parseInt(property.isEmpty() ? "30" : property);
			String username = userInfo.getUsername();
			if ("ibzadmin".equals(username)) {
				return true;
			}
			String userId = userInfo.getUserId();
			BaseUserServiceImplEx baseUserService = SpringContextHolder.getBean(BaseUserServiceImplEx.class);
			SearchContextDTO baseUserSelectCond = new SearchContextDTO();
			baseUserSelectCond.eq(IBaseUserService.FIELD_BASEUSERID, userId);
			List<BaseUserDTO> select = baseUserService.selectDefault(baseUserSelectCond);
			if (select.isEmpty()) {
				return true;
			} else {
				BaseUserDTO baseUser = select.get(0);
				Timestamp reserver19 = baseUser.getReserver19();
				Date date2 = new Date();
				if (reserver19 == null) {
					Timestamp createDate = baseUser.getCreateDate();
					if (createDate == null) {
						return false;
					}
					Date createdate = new Date(createDate.getTime());
					long datePoor = getDatePoor(date2, createdate);
					return datePoor < defaultExpireDays;
				}
				Date date = new Date(reserver19.getTime());
				long datePoor = getDatePoor(date2, date);
				return datePoor < defaultExpireDays;
			}
		} catch (Throwable e) {
			throw new DataEntityRuntimeException(null, e.getMessage());
		}
	}

	/*
	 * 计算2个日期的天数差
	 */
	private long getDatePoor(Date endDate, Date nowDate) {
		long nd = 1000L * 24 * 60 * 60;
		long diff = endDate.getTime() - nowDate.getTime();
		return diff / nd;
	}

	/*** 执行checkAllUsersPwdExpireAndNotify操作
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Scheduled(cron = "0 0 9 * * ?") // 每天上午9点执行
	public void checkAllUsersPwdExpireAndNotify() throws Throwable {
		logger.debug("begin check all passwords expiration task......");
	    // 获取所有启用状态的用户
	    SearchContextDTO searchContextDTO = new SearchContextDTO();
	    searchContextDTO.eq(IBaseUserService.FIELD_ENABLED_FLAG, 1);
		searchContextDTO.nn(IBaseUserService.FIELD_RESERVER19);
	    List<BaseUserDTO> allUsers = this.selectDefault(searchContextDTO);

	    // 获取密码过期天数配置
	    String property = CoreContextUtil.getContextProperty("base.revise.password.time");
	    int defaultExpireDays = Integer.parseInt(property.isEmpty() ? "90" : property);

	    Date currentDate = new Date();

	    for (BaseUserDTO user : allUsers) {
	        try {
	            // 跳过管理员账户
	            if ("ibzadmin".equals(user.getBaseUserName())) {
	                continue;
	            }

	            // 计算剩余天数
	            long remainingDays = getRemainingDays(user, currentDate, defaultExpireDays);

	            // 如果剩余1天则发送通知
	            if (remainingDays == 1 && !ObjectUtils.isEmpty(user.getEmail())) {
					String subject = "密码即将过期提醒";
					String content = "尊敬的" + user.getCname() + ":\n\n" +
							"您的密码将在" + remainingDays + "天后过期，请及时修改密码。\n\n" +
							"此邮件为系统自动发送，请勿回复。";
	                sendPasswordNotification(user, subject, content);
	            }
	        } catch (Exception e) {
	            logger.error("检查用户密码过期失败: " + user.getBaseUserName(), e);
	        }
	    }
	}

	private long getRemainingDays(BaseUserDTO user, Date currentDate, int defaultExpireDays) {
	    Timestamp lastChangeDate = user.getReserver19();
	    if (lastChangeDate == null) {
	        lastChangeDate = user.getCreateDate();
	    }

	    if (lastChangeDate == null) {
	        return defaultExpireDays;
	    }

	    Date changeDate = new Date(lastChangeDate.getTime());
	    long elapsedDays = getDatePoor(currentDate, changeDate);
	    return defaultExpireDays - elapsedDays;
	}

	private void sendPasswordNotification(BaseUserDTO user, String mailSubject, String mailContent) {
	    MailEvent mailEvent = new MailEvent(
				mailSubject,
				mailContent,
	            user.getEmail().split(";")
	    );
	    MsbManager.notifyMsbAppEvent(mailEvent);
		logger.debug(mailSubject+":return email uuid" + mailEvent.getEmailUuid());
	}

	@Override
	protected void onSendVerificationcode(BaseUserDTO dto) throws Throwable {
		super.onSendVerificationcode(dto);
	}

	@Override
	protected BaseUserDTO onTenantCodeByUsername(BaseUserDTO dto) {
		logger.debug("onTenantCodeByUsername:" + dto.get("username"));
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(IBaseUserService.FIELD_BASEUSERNAME, dto.get("username"));
        return this.selectOne(searchContextDTO, true);
	}

	@Override
	protected void onValidateCode(BaseUserDTO dto) throws Throwable {
		super.onValidateCode(dto);
	}
}