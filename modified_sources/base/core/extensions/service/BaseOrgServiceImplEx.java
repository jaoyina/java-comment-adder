package com.deloitte.tms.base.core.extensions.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import javax.annotation.Priority;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.h2.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseOrgServiceImpl;
import com.deloitte.tms.base.core.common.dto.OrgDTO;
import com.deloitte.tms.base.core.common.dto.OrgSecUserDTO;
import com.deloitte.tms.base.core.common.dto.OrgUserDTO;
import com.deloitte.tms.base.core.common.service.IOrgSecUserService;
import com.deloitte.tms.base.core.common.service.IOrgService;
import com.deloitte.tms.base.core.common.service.IOrgUserService;
import com.deloitte.tms.base.core.extensions.custom.IBaseOrgNotificationService;
import com.deloitte.tms.base.core.extensions.custom.enums.BaseNotificationTypeEnum;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.util.EntityUtils;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.event.CacheClearEvent;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.messagebus.service.MsbManager;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.base.BaseOrgService;
import com.deloitte.tms.core.util.security.SecurityUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tms.core.vo.OrgVo;
import com.deloitte.tsuite.core.security.DttSystemAccessManager;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.IPSModelObjectRuntime;
import net.ibizsys.model.dataentity.priv.IPSDEUserRole;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.util.Conditions;
import net.ibizsys.runtime.util.ISearchCond;
import net.ibizsys.runtime.util.ISearchFieldCond;

@Priority(100)
@Service
@Slf4j
public class BaseOrgServiceImplEx extends BaseOrgServiceImpl {

    protected static Map<String, List<BaseOrgDTO>> parentIdMap = new HashMap<>();

    protected static Map<String, BaseOrgDTO> orgIdMap = new HashMap<>();

    private final ThreadLocal<BaseOrgDTO> removedOrg = new ThreadLocal<>();

    protected static final String SECRET = CoreContextUtil.getContextProperty("secretkey");

    /**
     * 只需要实例级别锁
     */
    Lock lockForUpdatingOrgLevel = new ReentrantLock();

    @Autowired
    BaseOrgService coreBaseOrgService;

    @Autowired
    IOrgService orgService;

    @Autowired
    BaseTaxPayerServiceImplEx baseTaxPayerServiceImplEx;

    @Autowired
    IOrgUserService orgUserService;

    @Autowired
    IOrgSecUserService orgSecUserService;

    @Autowired
    BaseTaxPayerServiceImplEx payerServiceImplEx;

    List<BaseOrgDTO> orgDTOList = new ArrayList<>();

    IBaseOrgNotificationService notificationService;

    private IBaseOrgNotificationService getNotificationService() {
        if (notificationService==null) {
            notificationService = ServiceFactory.getService(IBaseOrgNotificationService.class);
        }
        return notificationService;
    }

    /**
     * 保存税企直连密钥
     *
     * @param et
     */
    protected void encryptCytPass(BaseOrgDTO et) {
        if (StringUtil.isNotEmpty(et.getAccessKeySecret())) {
            try {
                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(BaseOrgServiceImplEx.FIELD_BASEORGID, et.getBaseorgid());
                BaseOrgDTO baseorg = this.selectOne(searchContextDTO, true);
                // 新建或存在变更则重新加密
                if (ObjectUtils.isEmpty(baseorg) || !et.getAccessKeySecret().equals(baseorg.getAccessKeySecret())) {
                    et.setAccessKeySecret(SecurityUtil.encryptAES256(et.getAccessKeySecret(), SECRET));
                }
            } catch (Exception e) {
                throw new TmsRuntimeException(e);
            }
        } else {
            et.setAccessKeySecret(null);
        }
    }

    @Override
    /**
     * 1.
     * 顶级组织节点没有父节点（parentID为空）,同时组织类型为“公司”,生成的ORG_ID同时写入ORG_ID_DATA和COMPANY_ID_DATA
     * 2. 组织（不包括顶级组织）在创建过程中, 生成的ORG_ID同时写入ORG_ID_DATA,
     * 其COMPANY_ID_DATA字段写入上级组织的COMPANY_ID_DATA
     * （页面选择传进来，不要采用用户所属COMPANY_ID写入，避免超级系统管理员创建时出现问题）, ORGSECTOR_ID_DATA为空,
     * ORGSECTOR_ID_DATA为空
     */
    protected void onBeforeCreate(BaseOrgDTO et) {
        try {
            if (StaticDict.OrgType.TOPORG.getValue().equalsIgnoreCase(et.getOrgType())) {
                String prefixcompany = "TMS_COMPID_";
                String code = et.getOrgCode();
                et.setBaseorgid(prefixcompany + code);
                et.setBaseCompanyId4Data(et.getBaseorgid());
                et.setBaseCompanyCode4Data(et.getOrgCode());
            } else {
                et.setBaseorgid(UuidGenerator.getShortTimestampUuid(15));
            }
            et.setOrgId4Data(et.getBaseorgid());
            encryptCytPass(et);
            super.onBeforeCreate(et);
        } catch (Throwable e) {
            log.error("新增失败：" + e.getMessage());
            throw new RuntimeException("新增失败");
        }
    }

    @Override
    protected void onBeforeUpdate(BaseOrgDTO et) {
        try {
            encryptCytPass(et);
            super.onBeforeUpdate(et);
        } catch (Throwable e) {
            log.error("修改失败：" + e.getMessage());
            throw new RuntimeException("修改失败");
        }
    }

    @Override
    protected void onBeforeRemove(String key) throws Throwable {
        removedOrg.set(this.get(key));
        super.onBeforeRemove(key);
    }

    @Override
    protected void onAfterRemove(String orgId) throws Throwable {
        OrgDTO org = new OrgDTO();
        org.setOrgId(orgId);
        org.setValidFlag(0);
        orgService.save(org);
        if (removedOrg.get()!=null) {
            BaseOrgDTO dto = removedOrg.get();
            getNotificationService().sendMsg(Arrays.asList(dto), BaseNotificationTypeEnum.REMOVE);
            removedOrg.remove();
        }
        MsbManager.asyncNotifyMsbAppEvent(new CacheClearEvent(BaseOrgService.CORE_BASEORG_CACHE_NAME));
    }

    @Override
    protected void onAfterUpdate(BaseOrgDTO et) throws Throwable {
        //如果组织名称有变化，需要去刷下orgUser和orgSecuser二个表里的的组织名称。
        if(!et.getBaseorgname().equals(coreBaseOrgService.getBaseOrgByOrgCodeNoType(et.getOrgCode()).getBaseorgname())) {
            SearchContextDTO cond = new SearchContextDTO();
            cond.eq(IOrgUserService.FIELD_ORGID, et.getBaseorgid());
            List<OrgUserDTO> orgUserList = orgUserService.selectDefault(cond);
        for (OrgUserDTO ou : orgUserList) {
                ou.setOrgName(et.getBaseorgname());
            }
        cond = new SearchContextDTO();
        cond.eq(IOrgSecUserService.FIELD_ORGID, et.getBaseorgid());
        List<OrgSecUserDTO> orgSecUserList = orgSecUserService.selectDefault(cond);
        for (OrgSecUserDTO osu : orgSecUserList) {
                osu.setOrgName(et.getBaseorgname());
            }
            orgUserService.rawUpdate(orgUserList, false);
            orgSecUserService.rawUpdate(orgSecUserList, false);
        }
        // 触发更新org_id_data至纳税人信息表, attribute2是上次关联的纳税主体id
        log.debug("attribute2 =====================" + et.getAttribute2());
        if (!StringUtils.isNullOrEmpty(et.getAttribute2())) {
            baseTaxPayerServiceImplEx.refreshOrgIdData(et.getAttribute2());
            if (!StringUtils.isNullOrEmpty(et.getTax_payer_id()) && !et.getTax_payer_id().equals(et.getAttribute2())) {
                baseTaxPayerServiceImplEx.refreshOrgIdData(et.getTax_payer_id());
            }
        } else {
            if (!StringUtils.isNullOrEmpty(et.getTax_payer_id())) {
                baseTaxPayerServiceImplEx.refreshOrgIdData(et.getTax_payer_id());
            }
        }
        MsbManager.asyncNotifyMsbAppEvent(new CacheClearEvent(BaseOrgService.CORE_BASEORG_CACHE_NAME));
        sendNotification(et, BaseNotificationTypeEnum.UPDATE);
        super.onAfterUpdate(et);
    }

    @Override
    protected void onAfterCreate(BaseOrgDTO et) throws Throwable {
        // 创建顶级组织时候无纳税主体id
        if (et.getTax_payer_id() != null) {
            baseTaxPayerServiceImplEx.refreshOrgIdData(et.getTax_payer_id());
        }
        MsbManager.asyncNotifyMsbAppEvent(new CacheClearEvent(BaseOrgService.CORE_BASEORG_CACHE_NAME));
        sendNotification(et, BaseNotificationTypeEnum.CREATE);
        super.onAfterCreate(et);
    }


    private void sendNotification(BaseOrgDTO dto, BaseNotificationTypeEnum type) {
        if (dto != null) {
            getNotificationService().sendMsg(Arrays.asList(dto), type);
        }
    }

    /*** 执行getLevel操作
 * @param number 整数参数
 * @return 返回字符串结果
 */
    public String getLevel(Integer number) {
        StringBuilder code = new StringBuilder(String.valueOf(number));
        while (code.length() < 3) {
            code.insert(0, "0");
        }
        return code.toString();
    }

    /*** 执行onSyncOrg操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onSyncOrg(BaseOrgDTO dto) throws Throwable {
        OrgDTO org = setSyncValuesForOrg(dto);
        orgService.save(org);
    }

    private OrgDTO setSyncValuesForOrg(BaseOrgDTO baseOrg) {
        OrgDTO org = new OrgDTO();
        org.setOrgId(baseOrg.getBaseorgid());
        org.setOrgCode(baseOrg.getOrgCode());
        org.setOrgName(baseOrg.getBaseorgname());
        org.setPOrgId(baseOrg.getParentId());
        org.setPOrgName(baseOrg.getParentName());
        org.setUserData(baseOrg.getTax_payer_id());
        org.setReserver2(
                baseOrg.getBaseCompanyId4Data() == null ? baseOrg.getBaseorgid() : baseOrg.getBaseCompanyId4Data());
        if (baseOrg.getLevelCode() != null) {
            org.setLevelCode(baseOrg.getLevelCode());
        }
        if (baseOrg.getShortName() != null) {
            org.setShortName(baseOrg.getShortName());
        }
        // attribute1是作为行业属性标识同步到org的reserver字段
        org.setReserver(baseOrg.getAttribute1());
        org.setReserver3("1");
        org.setReserver4(baseOrg.getHeadOrg());
        org.setReserver5(baseOrg.getBranchHeadName());
        org.setReserver6(baseOrg.getBranchHeadOrgId());
        org.setReserver19(baseOrg.getCancelDate());
        org.setReserver20(baseOrg.getSetupDate());
        return org;
    }

    /*** 执行onUpdateOrgLevel操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @Override
    public void onUpdateOrgLevel(BaseOrgDTO dto) throws Throwable {
        if (lockForUpdatingOrgLevel.tryLock()) {
            try {
                log.info("lockForUpdatingOrgLevel is locked");
                onUpdateOrgLevelInternal(dto);
            } finally {
                lockForUpdatingOrgLevel.unlock();
                log.info("lockForUpdatingOrgLevel has been unlocked");
            }
        } else {
            log.info("cannot get lock for updating org level, skipped");
            throw new TmsRuntimeException("其他刷新组织层级请求正在运行，请稍后再试");
        }
    }

    protected void onUpdateOrgLevelInternal(BaseOrgDTO dto) throws Throwable {
        log.info("刷新组织层级开始---------------");
        parentIdMap.clear();
        orgIdMap.clear();
        orgDTOList = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        String sql = "select * from t_baseorg order by createdate, baseorgid";
        List<BaseOrgDTO> lBaseOrg = this.executeSelectSQL(sql, new ArrayList<>());
        for (BaseOrgDTO iEntity : lBaseOrg) {
            String orgId = (String) iEntity.get(BaseOrgServiceImplEx.FIELD_BASEORGID);
            String parentId = (String) iEntity.get(BaseOrgServiceImplEx.FIELD_PARENT_ID);
            List<BaseOrgDTO> list = parentIdMap.computeIfAbsent(parentId, k -> new ArrayList<>());
            list.add(iEntity);
            orgIdMap.put(orgId, iEntity);
        }
        updateLevelCode(null);
        log.info("需要修改的组织数量：-----------------" + orgDTOList.size());
        if (!orgDTOList.isEmpty()) {
            this.rawUpdate(orgDTOList, false);
            //现在不需要手动同步T_SRFORG表了
            //updateSyncOrgList(orgDTOList);
        }
        long endTime = System.currentTimeMillis();
        log.info("Update Levelcode has been finished in " + (endTime - startTime) + " ms");
        //如果没有level code变动，说明没任何更新，应该不需要再去刷纳税主体。
        if (!orgDTOList.isEmpty()) {
            // 刷新纳税主体的org_id_data
            payerServiceImplEx.onInitialize(new BaseTaxPayerDTO());
        }
        log.info("刷新组织层级结束---------------用时：" + (System.currentTimeMillis() - startTime) + " ms");
    }

    /*** 更新相关数据
 * @param baseOrgDTOList 列表数据
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void updateSyncOrgList(List<BaseOrgDTO> baseOrgDTOList) throws Throwable {
        List<String> orgId = new ArrayList<>();
        Map<String, BaseOrgDTO> orgIdMap = new HashMap<>();
        for (BaseOrgDTO baseOrgDTO : baseOrgDTOList) {
            orgId.add(baseOrgDTO.getBaseorgid());
            orgIdMap.put(baseOrgDTO.getBaseorgid(), baseOrgDTO);
        }
        //以1000为中心，拆分数据
        List<List<String>> orgIdList = EntityUtils.listExcute(orgId);
        List<OrgDTO> updateOrgList = new ArrayList<>();
        for (List<String> baseOrgIdList : orgIdList) {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.in(orgService.FIELD_ORGID, String.join(",", baseOrgIdList));
            List<OrgDTO>  orgDTOList = orgService.selectDefault(searchContextDTO);
            for (OrgDTO orgDTO : orgDTOList) {
                BaseOrgDTO baseOrgDTO = orgIdMap.get(orgDTO.getOrgId());
                if (ObjectUtils.isNotEmpty(baseOrgDTO)) {
                    orgDTO.setLevelCode(baseOrgDTO.getLevelCode());
                    updateOrgList.add(orgDTO);
                }
            }
        }
        orgService.rawUpdate(updateOrgList, false);
    }

    /*** 更新相关数据
 * @param parentId 唯一标识符字符串
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void updateLevelCode(String parentId) throws Throwable {
        List<BaseOrgDTO> lBaseOrg = parentIdMap.get(parentId);
        BaseOrgDTO parentOrg = orgIdMap.get(parentId);

        if (lBaseOrg != null && !lBaseOrg.isEmpty()) {
            for (int i = 0; i < lBaseOrg.size(); i++) {
                BaseOrgDTO et = lBaseOrg.get(i);
                String levelCode = "";
                // String attribute1 = "";
                // 为这几个组织生成levelCode
                if (parentOrg != null) {
                    levelCode = (String) parentOrg.get(BaseOrgServiceImplEx.FIELD_LEVELCODE);
                }
                levelCode = levelCode + getLevel(i + 1);
                if (!levelCode.equals(et.get(BaseOrgServiceImplEx.FIELD_LEVELCODE))) {
                    et.set(BaseOrgServiceImplEx.FIELD_LEVELCODE, levelCode);
                    orgDTOList.add(et);
                }
                updateLevelCode((String) et.get(BaseOrgServiceImplEx.FIELD_BASEORGID));
            }
        }
    }

    /*** 获取TreeList的值
 * @return 返回BaseOrgDTO类型的对象
 */
    public BaseOrgDTO getTreeList() {
        BaseOrgDTO ajaxActionResult = new BaseOrgDTO();
        JSONArray ja = new JSONArray();
        try {
            // 页面初始默认为根节点
            JSONObject jon = new JSONObject();
            jon.put("id", "root");
            jon.put("pId", "");
            jon.put("name", "根节点");
            jon.put("open", false);
            jon.put("srfnodetype", "root");
            jon.put("isParent", true);
            ja.add(jon);
            // ja= getSimpleJSON(strDBType);
        } catch (Throwable e) {
            log.error(ExceptionHandleHelper.stackTrace(e));
        }
        ajaxActionResult.set("total", ja.size());
        ajaxActionResult.set("znotes", ja);
        return ajaxActionResult;
    }
    /*** 执行getAsyncTreeList操作
 * @param pid 唯一标识符字符串
 * @return 返回BaseOrgDTO类型的对象
 */
    public BaseOrgDTO getAsyncTreeList(String pid) {
        BaseOrgDTO ajaxActionResult = new BaseOrgDTO();
        JSONArray ja = new JSONArray();
        try {
            ja = getAsyncSimpleJSON(pid);
        } catch (Throwable e) {
            log.error(ExceptionHandleHelper.stackTrace(e));
        }
        ajaxActionResult.set("total", ja.size());
        ajaxActionResult.set("znotes", ja);
        return ajaxActionResult;
    }

    // 异步 获取子节点简单JSON数据
    public JSONArray getAsyncSimpleJSON(String pid) throws Throwable {
        JSONArray returnja = new JSONArray();
        List<BaseOrgDTO> childrenList = new ArrayList<>();
        // 查询获取子节点
        if ("root".equals(pid)) {
            SearchContextDTO cond = new SearchContextDTO();
            cond.nvl(BaseOrgServiceImplEx.FIELD_PARENT_ID);// 父级id
            childrenList = this.selectDefault(cond);
        } else {
            SearchContextDTO cond = new SearchContextDTO();
            cond.eq(BaseOrgServiceImplEx.FIELD_PARENT_ID, pid);// 父级id
            childrenList = this.selectDefault(cond);
        }
        for (int i = 0; i < childrenList.size(); i++) {
            JSONObject jo = new JSONObject();
            String parentId = DataObject.getStringValue(childrenList.get(i).get("PARENT_ID"), null);
            String id = DataObject.getStringValue(childrenList.get(i).get("BASEORGID"), "");
            String pId = DataObject.getStringValue(childrenList.get(i).get("PARENT_ID"), "root");
            String name = DataObject.getStringValue(childrenList.get(i).get("BASEORGNAME"), "");
            if (StringUtils.isNullOrEmpty(parentId)) {
                jo.put("srfnodetype", "orgRoot");
            } else {
                jo.put("srfnodetype", "orgChild");
            }
            jo.put("id", id);
            jo.put("pId", pId);
            jo.put("name", name);
            jo.put("open", false);
            jo.put("isParent", true);
            returnja.add(jo);
        }
        return returnja;
    }

    /*** 执行fetchDefault操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseOrgDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseOrgDTO> fetchDefault(ISearchContextDTO dto) throws Throwable {
        List<ISearchCond> searchCondList = dto.getSearchCondsIf();
        for (ISearchCond searchCond : searchCondList) {
            String defName = "";
            String condValue = "";
            if (searchCond instanceof ISearchFieldCond) {
                ISearchFieldCond fieldCond = (ISearchFieldCond) searchCond;
                defName = fieldCond.getFieldName();
                condValue = ObjectUtils.isNotEmpty(fieldCond.getValue()) ? fieldCond.getValue().toString() : "";
                condValue = DataObject.getStringValue(dto.get(condValue), "");
            }
            if ("PARENT_ID".equalsIgnoreCase(defName)) {
                String levelCode = getLevelCodeById(condValue);
                if (StringUtil.isEmpty(levelCode)) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "该组织层级为空,请先刷新组织层级");
                }
                dto.getSearchCondsIf().remove(searchCond);
                SearchContextDTO.addSearchFieldCond(dto, "LEVELCODE", Conditions.LEFTLIKE, levelCode);
                break;
            }
        }
        return super.fetchDefault(dto);
    }

    private String getLevelCodeById(String parentId) throws Throwable {
        BaseOrgDTO baseOrg = new BaseOrgDTO();
        if (StringUtils.isNullOrEmpty(parentId)) {
            return "";
        }
        baseOrg.setBaseorgid(parentId);
        this.get(baseOrg, true);
        return baseOrg.getLevelCode();
    }
    /*** 执行fetchSelectCurOrg操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseOrgDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseOrgDTO> fetchSelectCurOrg(ISearchContextDTO dto) throws Throwable {
        // 组织隔离
        AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
        if (authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null
                && authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()).equals(1)) {
            IR8SystemGatewayUAAUtils systemGatewayUAAUtils = SpringContextHolder.getBean(IR8SystemGatewayUAAUtils.class);
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            Set<OrgVo> isolationOrgSet = new HashSet<>();
            //查询组织跟随实体对应的数据能力
            if (requestAttributes.getRequest().getHeader("srfisolationentity") != null) {
                //获取实体对应数据能力
                String strIsolationEntity = requestAttributes.getRequest().getHeader("srfisolationentity");
                ArrayNode arrayNode = systemGatewayUAAUtils.getDEUserRoleInfos(strIsolationEntity);
                if (arrayNode != null) {
                    for (int i = 0; i < arrayNode.size(); i++) {
                        ObjectNode objectNode = (ObjectNode) arrayNode.get(i);
                        IPSDEUserRole iPSDEUserRole = this.getDataEntityRuntime().getSystemRuntime().getPSSystemService()
                                .createAndInitPSModelObject(
                                        (IPSModelObjectRuntime) this.getDataEntityRuntime().getPSDataEntity(),
                                        IPSDEUserRole.class, objectNode);
                        //包含读写时 才包含机构数据
                        if (iPSDEUserRole.getPSDEUserRoleOPPrivs() != null) {
                            if (iPSDEUserRole.getPSDEUserRoleOPPrivs().stream().anyMatch(
                                    ipsdeUserRoleOPPriv -> ipsdeUserRoleOPPriv.getDataAccessAction().equals("UPDATE"))) {
                                if (iPSDEUserRole.getObjectNode().has("_ISOLATIONORGID")) {
                                    List<String> opprivIsolationOrg = Arrays.asList(iPSDEUserRole.getObjectNode().get("_ISOLATIONORGID").asText("").split(","));
                                    List<OrgVo> opprivIsolationOrgVo = new ArrayList<>();
                                    for (String isolationOrg : opprivIsolationOrg) {
                                        OrgVo orgVo = coreBaseOrgService.getOrgVoByOrgId(isolationOrg);
                                        opprivIsolationOrgVo.add(orgVo);
                                    }

                                    //全部数据
                                    if (iPSDEUserRole.getObjectNode().has(DttSystemAccessManager.ISALLDATA) && iPSDEUserRole.getObjectNode().get(DttSystemAccessManager.ISALLDATA).asInt(0) == 1) {
                                        isolationOrgSet.addAll(opprivIsolationOrgVo);
                                        for (OrgVo orgVo : opprivIsolationOrgVo) {
                                            isolationOrgSet.addAll(OrgVo.getAllChildOrgSet(orgVo));
                                        }
                                        break;
                                    }
                                    //当前组织
                                    if (iPSDEUserRole.getObjectNode().has(DttSystemAccessManager.ORGDR) && iPSDEUserRole.getObjectNode().get(DttSystemAccessManager.ORGDR).asInt(0) == 1) {
                                        isolationOrgSet.addAll(opprivIsolationOrgVo);
                                    }
                                    //下级组织
                                    if (iPSDEUserRole.getObjectNode().has(DttSystemAccessManager.ORGDR) && iPSDEUserRole.getObjectNode().get(DttSystemAccessManager.ORGDR).asInt(0) == 4) {
                                        for (OrgVo orgVo : opprivIsolationOrgVo) {
                                            isolationOrgSet.addAll(OrgVo.getAllChildOrgSet(orgVo));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(isolationOrgSet)) {
                SearchContextDTO searchContextDTO = (SearchContextDTO) dto;
                List<String> isolationOrgIds = isolationOrgSet.stream()
                        .filter(orgVo -> orgVo.isValidFlag() && !orgVo.isVirtualFlag())
                        .map(OrgVo::getOrgId)
                        .collect(Collectors.toList());
                searchContextDTO.in(this.getDataEntityRuntime().getKeyPSDEField().getName(),String.join(",",isolationOrgIds));
            }
        }
        return super.fetchSelectCurOrg(dto);
    }
}