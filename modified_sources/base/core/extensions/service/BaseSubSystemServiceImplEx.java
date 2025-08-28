package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseSubSystemDTO;
import com.deloitte.tms.base.core.base.dto.BaseSubSystemNodeDTO;
import com.deloitte.tms.base.core.base.dto.MsgIntNotificationDTO;
import com.deloitte.tms.base.core.base.service.IBaseSubSystemNodeService;
import com.deloitte.tms.base.core.base.service.IMsgIntNotificationService;
import com.deloitte.tms.base.core.base.service.INewsService;
import com.deloitte.tms.base.core.base.service.impl.BaseSubSystemServiceImpl;
import com.deloitte.tms.base.core.common.dto.UserRoleResDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.base.srv.util.HttpClientUtil;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.session.ServiceContext;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.IUserContext;
import net.ibizsys.runtime.security.UserContext;
import net.ibizsys.runtime.util.IEntity;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Priority;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Priority(100)
@Service
@Slf4j
public class BaseSubSystemServiceImplEx extends BaseSubSystemServiceImpl {

	private static final String version = "v 1.20.12";

	@Autowired
	HttpServletRequest request;

	@Autowired
	IBaseUserService baseUserService;

	@Autowired
	BaseUserServiceImplEx baseUserServiceImplEx;

	@Autowired
	IBaseSubSystemNodeService baseSubSystemNodeService;

	@Autowired
	INewsService newsService;

	@Autowired
	IMsgIntNotificationService msgIntNotificationService;

	private static final RestTemplate restTempLate = HttpClientUtil.getRestTemplate();

	@Override
	protected void onBeforeCreate(BaseSubSystemDTO et) throws Throwable {
		validation(et.getSysUrl());
		super.onBeforeCreate(et);
	}

	@Override
	protected void onBeforeUpdate(BaseSubSystemDTO et) throws Throwable {
		validation(et.getSysUrl());
		super.onBeforeUpdate(et);
	}

	private void validation(String str) throws Throwable {
		if ("/".equals(str.substring(str.length() - 1))) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "子系统URL最后一位不能是 /");
		}
	}

	/*** 执行fetchCurUserAccess操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseSubSystemDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Page<BaseSubSystemDTO> fetchCurUserAccess(ISearchContextDTO dto) throws Throwable {
		String strAction = ObjectUtils.isNotEmpty(dto.get("srfaction")) ? dto.get("srfaction").toString() : "";
		if ("fetch".equals(strAction)) {
			dto.setPageable(PageRequest.of(0, 999999));
			Page<BaseSubSystemDTO> subSystemDTOList = super.fetchCurUserAccess(dto);
			// 取当前登录人的信息
			IUserContext userContext = UserContext.getCurrent();
			if (userContext == null) {
				log.warn("找不到当前登录人信息IUserContext");
				return new PageImpl<>(new ArrayList<>());
			}
			String usrId = userContext.getUserid();
			String userName = userContext.getUsername();
			if (ServiceContext.isSuperUser() || CommonConstants.IBZADMIN_USER_ID.equalsIgnoreCase(userName)) {
				boolean baseSettled = false;

				// 超级管理员固定给平台和所有子系统链接
				for (BaseSubSystemDTO subSys : subSystemDTOList.getContent()) {
					if ("BASE".equalsIgnoreCase(subSys.getSub_sys_code())) {
						baseSettled = true;
					}
					if ("ELK".equalsIgnoreCase(subSys.getSub_sys_code())) {
						// 平台首页链接
						subSys.setFullUrl(
								subSys.getFullUrl() + "/kibana#/dashboard/98592510-a570-11e9-847f-fd53da46aee3");
					}
				}
				// 如果平台子系统的地址没有被初始设定，给一个设定入口
				if (!baseSettled) {
					subSystemDTOList = addPlSubSystem(subSystemDTOList, dto);
				}
				return new PageImpl<>(subSystemDTOList.getContent().stream().sorted(
						Comparator.comparing(BaseSubSystemDTO::getSortOrder, Comparator.nullsLast(String::compareTo)))
						.collect(Collectors.toList()));
			} else {
				List<BaseSubSystemDTO> baseSubSystemDTOList = new ArrayList<>();
				List<UserRoleResDTO> entities = baseUserServiceImplEx
						.getUserRes(usrId);
				for (BaseSubSystemDTO subSys : subSystemDTOList.getContent()) {
					for (IEntity resid : entities) {
						// 加上_为了有些统一资源里会误包含其他子系统代码问题
						if (String.valueOf(resid.get("RESOURCEID")).contains(subSys.getSub_sys_code() + "_")) {
							baseSubSystemDTOList.add(subSys);
							break;
						}
					}
				}
				return new PageImpl<>(baseSubSystemDTOList);
			}
		} else if ("fetchTodoList".equals(strAction)) {
			// 取当前登录人的信息
			String usrId = UserContext.getCurrent().getUserid();
			String subSystemName = dto.get("sname").toString();
			String pageNumber = dto.get("pnb").toString();
			String pageSize = dto.get("psz").toString();

			// 取出对应子系统信息
			SearchContextDTO searchContextDTO = new SearchContextDTO();
			searchContextDTO.eq(this.FIELD_BASE_SUB_SYSTEMNAME, subSystemName);
			List<BaseSubSystemDTO> subSystems = this.selectDefault(searchContextDTO);
			if (subSystems.isEmpty()) {
				return new PageImpl<>(new ArrayList<>());
			}

			JSONObject result = null;
			HashMap<String, String> coreDataMap = new HashMap<>();
			coreDataMap.put("actor", usrId);

			Integer startRcdNo = ((Integer.parseInt(pageNumber) - 1) * Integer.parseInt(pageSize)); // 从0开始
			coreDataMap.put("start", startRcdNo.toString());
			coreDataMap.put("limit", pageSize);

			SearchContextDTO scd = new SearchContextDTO();
			scd.eq(baseSubSystemNodeService.FIELD_ENABLE, "1");
			scd.eq(baseSubSystemNodeService.FIELD_STATUS, "1");

			List<BaseSubSystemNodeDTO> nodeList;
			BaseSubSystemNodeDTO node;
			String fullUrl;

			try {

				// 查询子系统节点
				scd.eq(baseSubSystemNodeService.FIELD_BASE_SUB_SYSTEM_ID, subSystems.get(0).getBaseSubSystemId());
				nodeList = baseSubSystemNodeService.selectDefault(scd);

				// 对子系统的其中一个节点进行权限检查，检查只要有一次完成就行，其他的节点跳过
				if (nodeList != null && !nodeList.isEmpty()) {
					boolean anyOneHasFetched = false;
					for (int i = 0; i < nodeList.size(); i++) {
						node = nodeList.get(i);

						// 只要从一个节点获取数据就行，其他的节点跳过
						if (anyOneHasFetched) {
							break;
						}

						// 节点url
						fullUrl = node.getProtocal() + "://" + node.getIpAddress() + ":" + node.getPort() + "/"
								+ node.getContext();

						// 节点编码

						try {
							// TODO: 2021/12/10 待feign集合进框架后再修改
//                            result = SyncEntityByInterface.subsystemAPI(fullUrl + "/workflow/todoList.rest", coreDataMap);
							result = JSONObject.parseObject(HttpClientUtil.httpPost(fullUrl + "/workflow/todoList.rest",
									JSONArray.toJSONString(coreDataMap)));
						} catch (Exception e) {
							log.error(e.getMessage());
							if (i == nodeList.size() - 1) {
								// 该子系统的节点全部获取数据失败，将异常抛出
								throw e;
							}
						}

						// 对该节点的数据获取完成
						anyOneHasFetched = true;
					}
				} else {
					// 没有定义子系统节点，返回空的待办列表
					log.warn("###平台首页加载子系统待办列表### 子系统" + subSystems.get(0).getContext() + "未设置子系统节点。");
//                    mdAjaxActionResult.setExtAttr("list", new ArrayList<>());
//                    mdAjaxActionResult.setExtAttr("totalsize", 0);
//                    return mdAjaxActionResult;
					return new PageImpl<>(new ArrayList<>());
				}

			} catch (Exception e) {
				// 连接失败

//                mdAjaxActionResult.setExtAttr("list", new ArrayList<>());
//                mdAjaxActionResult.setExtAttr("totalsize", 0);
//                return mdAjaxActionResult;
				return new PageImpl<>(new ArrayList<>());
			}

			List<BaseSubSystemDTO> todoList = new ArrayList<>();
            JSONArray resultRows = (JSONArray) Objects.requireNonNull(result).get("items");
			JSONObject singleRow;

			String entityId;
			String busiId;

			for (int i = 0; i < resultRows.size(); i++) {
				singleRow = (JSONObject) resultRows.get(i);
				BaseSubSystemDTO single = new BaseSubSystemDTO();

				// 标题
				single.set("title", singleRow.get("wfinstancename").toString());
				// 环节
				single.set("step", singleRow.get("wfstepname").toString());
				// 单号
				if (!singleRow.containsKey("userdatainfo") || singleRow.get("userdatainfo") == null
						|| StringUtils.isEmpty(singleRow.get("userdatainfo").toString())) {
					single.set("data", "");
				} else {
					single.set("data", singleRow.get("userdatainfo").toString());
				}
				// 待办跳转url
				entityId = singleRow.get("userdata4").toString();
				busiId = singleRow.get("userdata").toString();
				single.set("url", subSystems.get(0).getFullUrl() + "/" + subSystems.get(0).getRootPath()
						+ "/ibizutil/wfredirectview.jsp?srfdeid=" + entityId + "&srfkey=" + busiId);
				todoList.add(single);
			}
			return new PageImpl<>(todoList);
//            mdAjaxActionResult.setExtAttr("list", todoList);
//            mdAjaxActionResult.setExtAttr("totalsize", totalSize);
//
//            //返回待办列表
//            return mdAjaxActionResult;
		} else if ("fetchVersion".equals(strAction)) {
			if (StringUtils.isEmpty(version)) {

				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "系统版本信息未设置");
//                version = WebContextBase.getCurrent().getLocalization("COMMON.BASE.MESSAGE.VERSIONUNSETTLED", "系统版本信息未设置");
			}
//            mdAjaxActionResult.setExtAttr("version", version);
			List<BaseSubSystemDTO> baseSubSystemDTOList = new ArrayList<>();
			BaseSubSystemDTO baseSubSystemDTO = new BaseSubSystemDTO();
			baseSubSystemDTO.set("version", version);
			return new PageImpl<>(baseSubSystemDTOList);
		}
		return new PageImpl<>(new ArrayList<>());
	}

	private Page<BaseSubSystemDTO> addPlSubSystem(Page<BaseSubSystemDTO> subSystemList, ISearchContextDTO dto)
			throws Exception {
		List<BaseSubSystemDTO> systemDTOList = new ArrayList<>();
		if (!subSystemList.getContent().isEmpty()) {
			BaseSubSystemDTO subSys = new BaseSubSystemDTO();
			subSys.setBase_sub_systemname("BASE");
			subSys.setDescription(UserContext.getCurrent().getLocalization("PAGE.BASE.FRONTPAGE.PLATFORM", "基础平台"));
			String contextIp = request.getScheme() + "://" + request.getServerName();
			String contextUrl = contextIp + ":" + request.getServerPort() + request.getContextPath();
			subSys.setFullUrl(contextUrl + "/#/index/baseusers/views/gridview");
			subSys.setSysUrl(contextIp);
			subSys.setPort(String.valueOf(request.getServerPort()));
			subSys.setContext(request.getContextPath().replace("/", ""));
			subSys.setIsFetchTodoList(1);
			subSys.setSortOrder("999"); // 显示在最后
			systemDTOList.addAll(subSystemList.getContent());
			systemDTOList.add(subSys);
//                subSystemList.getContent().add(subSys);
		}
		return new PageImpl<>(systemDTOList);
	}

	/*** 执行fetchFirstPage操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseSubSystemDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Page<BaseSubSystemDTO> fetchFirstPage(ISearchContextDTO dto) throws Throwable {

		if ("tomlawnews".equals(dto.get("srfaction"))) {
			try {
				JSONObject jsonObject = new JSONObject();
				String attribute = dto.get("type").toString();
				Page<BaseSubSystemDTO> baseSubSystemDTOPage = super.fetchFirstPage(dto);
				if ("0".equals(attribute)) {
					for (BaseSubSystemDTO system : baseSubSystemDTOPage.getContent()) {
						if ("TOM".equals(system.getSub_sys_code())) {
							String fullUrl = system.getFullUrl();
							String url = fullUrl + "/tom/getTomLawNewsData.do";
							ResponseEntity<String> exchange = restTempLate.getForEntity(url, String.class);

							String body = exchange.getBody();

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

							jsonObject.put("url", fullUrl + "/tom/jsp/policy/tomtaxcaselawsearchgridview.jsp");
							jsonObject.put("fullUrl", fullUrl);
							break;
						}
					}
				} else {
					for (BaseSubSystemDTO system : baseSubSystemDTOPage.getContent()) {
						if ("TOM".equals(system.getSub_sys_code())) {
							String fullUrl = system.getFullUrl();
							String url = fullUrl + "/tom/getTomLawNewsData10.do";
							ResponseEntity<String> exchange = restTempLate.getForEntity(url, String.class);
							String body = exchange.getBody();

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
							jsonObject.put("list", body);
							jsonObject.put("url", fullUrl + "/tom/jsp/policy/tomtaxcasesearchgridview.jsp");

							break;
						}
					}
				}
				List<BaseSubSystemDTO> systemDTOList = new ArrayList<>();
				BaseSubSystemDTO baseSubSystemDTO = new BaseSubSystemDTO();
				baseSubSystemDTO.set("content", jsonObject.toJSONString());
				systemDTOList.add(baseSubSystemDTO);
				return new PageImpl<>(systemDTOList);
			} catch (Exception e) {
				JSONObject jsonObject = new JSONObject();

				jsonObject.put("list", "null");

				jsonObject.put("url", "");
				jsonObject.put("fullUrl", "");

				List<BaseSubSystemDTO> systemDTOList = new ArrayList<>();
				BaseSubSystemDTO baseSubSystemDTO = new BaseSubSystemDTO();
				baseSubSystemDTO.set("content", jsonObject.toJSONString());
				systemDTOList.add(baseSubSystemDTO);
				return new PageImpl<>(systemDTOList);
			}
		}
		if ("message".equals(dto.get("srfaction"))) {

//            String userId = (String) this.getWebContext().getSession().getAttribute(IWebContext.USERID);
			String userId = UserContext.getCurrent().getUserid();
			StringBuilder strSql = new StringBuilder();
			String type = dto.get("type").toString();
			String dbType = msgIntNotificationService.getDataEntityRuntime().getSysDBSchemeRuntime().getDBType();
			String number = dto.get("number") != null ? dto.get("number").toString() : "6";

			if ("SQLSERVER".equalsIgnoreCase(dbType)) {
				// sqlserver 日期格式成字符串函数convert 取前6条top
				strSql.append("SELECT  * FROM (select top(" + number
						+ ") CONTENT, convert(nvarchar(10),CREATEDATE,120) as CREATEDATE ,MSGINTNOTIFICATIONID from T_MSGINTNOTIFICATION where ");
			}

			else if ("MYSQL5".equals(dbType)) {
				// mysql 日期格式成字符串函数date_formatr
				strSql.append(
						"SELECT CONTENT,CREATEDATE,MSGINTNOTIFICATIONID FROM(select CONTENT, date_format(CREATEDATE,'%Y-%m-%d')   as CREATEDATE ,MSGINTNOTIFICATIONID from T_MSGINTNOTIFICATION where ");
			} else {
				// orale postgresql 日期格式成字符串函数to_char
				strSql.append(
						"SELECT CONTENT,to_char(CREATEDATE,'yyyy-MM-dd') as CREATEDATE,MSGINTNOTIFICATIONID FROM(select CONTENT, CREATEDATE ,MSGINTNOTIFICATIONID from T_MSGINTNOTIFICATION where ");
			}

			strSql.append("DSTUSERS =? ");

			// 代办
			if ("0".equals(type)) {
				strSql.append(" and INFO_TYPE ='10'  AND (ISDONE is null or ISDONE=0)");
			}
			// 已办
			if ("1".equals(type)) {
				strSql.append(" and INFO_TYPE ='10' AND ISDONE =1");
			}

			// 待阅
			if ("2".equals(type)) {
				strSql.append(" and INFO_TYPE ='20' AND (ISREAD is null or ISREAD=0)");
			}

			// 已阅
			if ("3".equals(type)) {
				strSql.append(" and INFO_TYPE ='20' AND ISREAD =1");
			}
			strSql.append(" ORDER BY CREATEDATE DESC)  page ");
			if ("MYSQL5".equalsIgnoreCase(dbType) || "POSTGRESQL".equalsIgnoreCase(dbType)
					|| "HANA".equalsIgnoreCase(dbType)) {

				strSql.append("limit  " + number);
			} else if ("SQLSERVER".equalsIgnoreCase(dbType)) {

			} else {
				// oracle hana 取前6条
				strSql.append("WHERE rownum< " + number);
			}
			List<Object> objectList = new ArrayList<>();
			objectList.add(userId);
			List<MsgIntNotificationDTO> selectRaw = msgIntNotificationService.executeSelectSQL(strSql.toString(),
					objectList);

			JSONArray jsonArray = new JSONArray();
			for (IEntity ie : selectRaw) {
				JSONObject jo = new JSONObject();
				String content = (String) ie.get("CONTENT");
				if (StringUtils.isEmpty(content)) {
					continue;
				}
				String id = (String) ie.get("MSGINTNOTIFICATIONID");
				String onclick = "onclick=updateIsDone('" + id + "')";
				String replace = content.replace("target=\"_blank\"", "target=\"_blank\"   " + onclick);
				String replaceFirst = replace.replaceFirst("&", "&MSGID=" + id + "&");

				jo.put("content", replaceFirst);
				jo.put("create", ie.get("CREATEDATE") != null ? ie.get("CREATEDATE") : "null");
				jsonArray.add(jo);

			}
			List<BaseSubSystemDTO> systemDTOList = new ArrayList<>();
			BaseSubSystemDTO baseSubSystemDTO = new BaseSubSystemDTO();
			baseSubSystemDTO.set("content", jsonArray.toJSONString());
			systemDTOList.add(baseSubSystemDTO);
			return new PageImpl<>(systemDTOList);
		}
		return new PageImpl<>(new ArrayList<>());
	}

}
