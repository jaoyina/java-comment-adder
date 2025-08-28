package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.common.dto.UserRoleDataActionDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDataDTO;
import com.deloitte.tms.base.core.common.service.IUserRoleDataActionService;
import com.deloitte.tms.base.core.common.service.IUserRoleDataService;
import com.deloitte.tms.base.core.demodel.dto.DataEntityDTO;
import com.deloitte.tms.base.core.demodel.service.IDataEntityService;
import com.deloitte.tms.base.core.demodel.service.impl.DataEntityServiceImpl;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.util.KeyValueUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Priority(100)
@Service
public class DataEntityServiceImplEx extends DataEntityServiceImpl {

    protected static String[] readOnlyActions = {"READ"};
    protected static String[] readWriteActions = {"READ", "CREATE", "UPDATE", "DELETE", "WFSTART"};

    protected static int URD_ALL = 0;
    protected static int URD_ORG = 1;
    protected static int URD_SECTOR = 2;
    protected static int URD_USER = 3;

    protected static int UDR_DR_CUR = 1;
    protected static int UDR_DR_SUP = 2;
    protected static int UDR_DR_SUB = 4;

    protected static int UDR_ACTION_READONLY = 1;
    protected static int UDR_ACTION_READWRITE = 2;

    @Autowired
    IUserRoleDataService userRoleDataService;

    @Autowired
    IUserRoleDataActionService userRoleDataActionService;

    List<UserRoleDataDTO> userRoleDataDTOList;

    List<UserRoleDataActionDTO> userRoleDataActionDTOList;

    @Override
    protected void onInitAll(DataEntityDTO dataEntity) throws Throwable {

        dataEntity = get(dataEntity.getDEId());

        addUserRoleData(dataEntity, "ALL_R", "[%1$s]全部数据[只读]", URD_ALL, 0, UDR_ACTION_READONLY, false);

        addUserRoleData(dataEntity, "ALL_RW", "[%1$s]全部数据[读写]", URD_ALL, 0, UDR_ACTION_READWRITE, false);

        addUserRoleData(dataEntity, "CURORG_R", "[%1$s]当前机构[只读]", URD_ORG, UDR_DR_CUR, UDR_ACTION_READONLY, false);

        addUserRoleData(dataEntity, "CURORG_RW", "[%1$s]当前机构[读写]", URD_ORG, UDR_DR_CUR, UDR_ACTION_READWRITE, false);

        addUserRoleData(dataEntity, "SUBORG_R", "[%1$s]下级机构[只读]", URD_ORG, UDR_DR_SUB, UDR_ACTION_READONLY, false);

        addUserRoleData(dataEntity, "SUBORG_RW", "[%1$s]下级机构[读写]", URD_ORG, UDR_DR_SUB, UDR_ACTION_READWRITE, false);

        addUserRoleData(dataEntity, "CURSEC_R", "[%1$s]当前部门[只读]", URD_SECTOR, UDR_DR_CUR, UDR_ACTION_READONLY, false);

        addUserRoleData(dataEntity, "CURSEC_RW", "[%1$s]当前部门[读写]", URD_SECTOR, UDR_DR_CUR, UDR_ACTION_READWRITE, false);

        addUserRoleData(dataEntity, "SUBSEC_R", "[%1$s]下级部门[只读]", URD_SECTOR, UDR_DR_SUB, UDR_ACTION_READONLY, false);

        addUserRoleData(dataEntity, "SUBSEC_RW", "[%1$s]下级部门[读写]", URD_SECTOR, UDR_DR_SUB, UDR_ACTION_READWRITE, false);

        addUserRoleData(dataEntity, "CURUSER_RW", "[%1$s]当前用户[读写]", URD_USER, UDR_DR_CUR, UDR_ACTION_READWRITE, false);
    }

    protected void onInitAll(DataEntityDTO dataEntity, boolean isBatch) throws Throwable {

        dataEntity = get(dataEntity.getDEId());

        addUserRoleData(dataEntity, "ALL_R", "[%1$s]全部数据[只读]", URD_ALL, 0, UDR_ACTION_READONLY, isBatch);

        addUserRoleData(dataEntity, "ALL_RW", "[%1$s]全部数据[读写]", URD_ALL, 0, UDR_ACTION_READWRITE, isBatch);

        addUserRoleData(dataEntity, "CURORG_R", "[%1$s]当前机构[只读]", URD_ORG, UDR_DR_CUR, UDR_ACTION_READONLY, isBatch);

        addUserRoleData(dataEntity, "CURORG_RW", "[%1$s]当前机构[读写]", URD_ORG, UDR_DR_CUR, UDR_ACTION_READWRITE, isBatch);

        addUserRoleData(dataEntity, "SUBORG_R", "[%1$s]下级机构[只读]", URD_ORG, UDR_DR_SUB, UDR_ACTION_READONLY, isBatch);

        addUserRoleData(dataEntity, "SUBORG_RW", "[%1$s]下级机构[读写]", URD_ORG, UDR_DR_SUB, UDR_ACTION_READWRITE, isBatch);

        addUserRoleData(dataEntity, "CURSEC_R", "[%1$s]当前部门[只读]", URD_SECTOR, UDR_DR_CUR, UDR_ACTION_READONLY, isBatch);

        addUserRoleData(dataEntity, "CURSEC_RW", "[%1$s]当前部门[读写]", URD_SECTOR, UDR_DR_CUR, UDR_ACTION_READWRITE, isBatch);

        addUserRoleData(dataEntity, "SUBSEC_R", "[%1$s]下级部门[只读]", URD_SECTOR, UDR_DR_SUB, UDR_ACTION_READONLY, isBatch);

        addUserRoleData(dataEntity, "SUBSEC_RW", "[%1$s]下级部门[读写]", URD_SECTOR, UDR_DR_SUB, UDR_ACTION_READWRITE, isBatch);

        addUserRoleData(dataEntity, "CURUSER_RW", "[%1$s]当前用户[读写]", URD_USER, UDR_DR_CUR, UDR_ACTION_READWRITE, isBatch);
    }

    protected void addUserRoleData(DataEntityDTO dataEntity, String strURDId, String strURDName, int nURD, int nURDDR, int nURDAction, boolean isBatch) throws Exception {
        try {
            if(isBatch) {
                if (userRoleDataDTOList == null) {
                    userRoleDataDTOList = new ArrayList<>();
                }
                if (userRoleDataActionDTOList == null) {
                    userRoleDataActionDTOList = new ArrayList<>();
                }
            }
            UserRoleDataDTO userRoleData = new UserRoleDataDTO();
            userRoleData.setDEId(dataEntity.getDEId());
            userRoleData.setUserRoleDataId(KeyValueUtils.genUniqueId(dataEntity.getDEId(), strURDId));
            if (userRoleDataService.checkKey(userRoleData) == 0) {
                userRoleData.setUserRoleDataName(String.format(strURDName, dataEntity.getDELogicName()));
                if (nURD == URD_ALL) {
                    userRoleData.setIsAllData(Integer.valueOf(1));
                } else if (nURD == URD_ORG) {
                    userRoleData.setOrgDR(Integer.valueOf(nURDDR));
                    userRoleData.setIsAllData(Integer.valueOf(0));
                } else if (nURD == URD_SECTOR) {
                    userRoleData.setSecDR(Integer.valueOf(nURDDR));
                    userRoleData.setIsAllData(Integer.valueOf(0));
                } else if (nURD == URD_USER) {
                    userRoleData.setUserDR(Integer.valueOf(nURDDR));
                    userRoleData.setIsAllData(Integer.valueOf(0));
                } else {
                    return;
                }

                userRoleData.setUDVersion(Integer.valueOf(1));
                userRoleData.setDEName(dataEntity.getDEName());
                if(isBatch) {
                    userRoleDataDTOList.add(userRoleData);
                }else{
                    userRoleDataService.create(userRoleData);
                }

                String[] actions = null;
                if (nURDAction == UDR_ACTION_READONLY)
                    actions = readOnlyActions;
                else if (nURDAction == UDR_ACTION_READWRITE)
                    actions = readWriteActions;
                else {
                    return;
                }
                for (String strAction : actions) {
                    UserRoleDataActionDTO userRoleDataAction = new UserRoleDataActionDTO();
                    userRoleDataAction.setIsAllow(Integer.valueOf(1));
                    userRoleDataAction.setUserRoleDataId(userRoleData.getUserRoleDataId());
                    userRoleDataAction.setUserRoleDataName(userRoleData.getUserRoleDataName());
                    userRoleDataAction.setUserRoleDataActionName(strAction);
                    if(isBatch) {
                        userRoleDataActionDTOList.add(userRoleDataAction);
                    }else{
                        userRoleDataActionService.create(userRoleDataAction);
                    }
                }
            }
        } catch (Throwable throwable) {
            throw new SystemRuntimeException(this.getSystemRuntime(), String.format("初始化实体异常：", throwable.getMessage()));
        }
    }

    /*** 执行onSelectEntityRoleDatas操作
 * @param dto 数据传输对象
 * @return 返回DataEntityDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public DataEntityDTO onSelectEntityRoleDatas(DataEntityDTO dto) throws Throwable {
        String deNamesStr = dto.getDEName();
        if (StringUtil.isEmptyByTrim(deNamesStr)) {
            throw new BusinessException("实体名称【DEName】不能为空");
        }

        DataEntityDTO rtnDto = new DataEntityDTO();

        SearchContextDTO sc = new SearchContextDTO();
        sc.in(IDataEntityService.FIELD_DENAME, deNamesStr);
        List<DataEntityDTO> dataEntities = this.selectDefault(sc);

        if (CollectionUtil.isEmpty(dataEntities)) {
            return rtnDto;
        }

        IUserRoleDataService userRoleDataService = this.getSystemRuntime().getUserRoleDataService();
        sc = new SearchContextDTO();
        sc.in(IUserRoleDataService.FIELD_DEID,
                dataEntities.stream().map(DataEntityDTO::getDEId).collect(Collectors.joining(",")));
        List<UserRoleDataDTO> allList = userRoleDataService.selectDefault(sc);

        List<UserRoleDataDTO> list = new ArrayList<>();
        // 排除掉无用的权限类型
        for (UserRoleDataDTO userRoleDataDTO : allList) {
            if (!userRoleDataDTO.getUserRoleDataName().contains("]下级部门[")
                    && !userRoleDataDTO.getUserRoleDataName().contains("]当前部门[")
                    && !userRoleDataDTO.getUserRoleDataName().contains("]当前用户[")) {
                list.add(userRoleDataDTO);
            }
        }
        rtnDto.set("list", list);
        return rtnDto;
    }

    @Override
    protected DataEntityDTO onInitAlls(List<DataEntityDTO> dtos) throws Throwable {
        log.info("批量初始化实体权限数据");
        DataEntityDTO rtnDto = new DataEntityDTO();
        userRoleDataDTOList = new ArrayList<>();
        userRoleDataActionDTOList= new ArrayList<>();
        for(DataEntityDTO dto : dtos){
            this.onInitAll(dto, true);
        }
        userRoleDataService.rawCreate(userRoleDataDTOList, true);
        userRoleDataActionService.rawCreate(userRoleDataActionDTOList, true);
        rtnDto.set("result", "初始化已完成！");
        log.info("批量初始化实体权限数据已完成");
        return rtnDto;
    }
}