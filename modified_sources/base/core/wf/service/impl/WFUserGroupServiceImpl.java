package com.deloitte.tms.base.core.wf.service.impl;

import com.deloitte.tms.base.core.wf.dto.WFUserGroupDTO;
import com.deloitte.tms.base.core.wf.mapper.WFUserGroupMapper;
import net.ibizsys.central.dataentity.service.DEServiceBase;
import net.ibizsys.central.dataentity.service.IDEService;
import com.deloitte.tsuite.core.DttDEServiceBase;
import com.deloitte.tsuite.core.IDttDEServiceBase;
import net.ibizsys.central.r8.IR8SystemGateway;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import net.ibizsys.model.dataentity.action.IPSDEAction;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.dataentity.ds.IPSDEDataSet;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.dataentity.IDataEntityRuntimeContext;
import net.ibizsys.runtime.dataentity.action.IDEActionPluginRuntime;
import net.ibizsys.runtime.dataentity.ds.IDEDataSetPluginRuntime;
import net.ibizsys.runtime.util.ActionSessionManager;
import net.ibizsys.runtime.util.Errors;
import net.ibizsys.runtime.util.IAction;
import net.ibizsys.runtime.util.ITransactionalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class WFUserGroupServiceImpl extends DttDEServiceBase<WFUserGroupDTO, SearchContextDTO> implements com.deloitte.tms.base.core.wf.service.IWFUserGroupService {


    @Autowired(required = false)
    IR8SystemGateway systemGateway;

    ISystemRuntime iSystemRuntime;

    /*** 获取SystemRuntime的值
 * @return 返回ISystemRuntime类型的对象
 */
    @Override
    public ISystemRuntime getSystemRuntime() {
        if (this.iSystemRuntime == null)
            this.iSystemRuntime = systemGateway.getSystemRuntime(ISystemRuntime.class, false);
        return this.iSystemRuntime;
    }

    @PostConstruct
    private void postConstruct() throws Exception {
        if (systemGateway != null && !systemGateway.isMultiSystemMode()) {
            try {
                IDEService iDEService = systemGateway.getDEService("com.deloitte.tms.base.core.runtime.ISystemRuntime", this.getDataEntityId());
                if(iDEService.getClass() == WFUserGroupServiceImpl.class)
                    systemGateway.registerDEService("com.deloitte.tms.base.core.runtime.ISystemRuntime", this.getDataEntityId(), this);
            }catch (Exception e){
                systemGateway.registerDEService("com.deloitte.tms.base.core.runtime.ISystemRuntime", this.getDataEntityId(), this);
            }
        }
    }

    @Autowired
    WFUserGroupMapper wFUserGroupMapper;

    /*** 获取Mapper的值
 * @return 返回WFUserGroupMapper类型的对象
 */
    @Override
    public WFUserGroupMapper getMapper() {
        return wFUserGroupMapper;
    }

    @Override
    protected void onPrepare() {
        super.onPrepare();
        try {
            this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_CREATE, new IDEActionPluginRuntime() {
                @Override
                public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
                    WFUserGroupDTO dto = (WFUserGroupDTO) args[0];
                    onBeforeCreate(dto);
                    iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
                    onAfterCreate(dto);
                    return null;
                }
            });
            this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_UPDATE, new IDEActionPluginRuntime() {
                @Override
                public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
                    WFUserGroupDTO dto = (WFUserGroupDTO) args[0];
                    onBeforeUpdate(dto);
                    iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
                    onAfterUpdate(dto);
                    return null;
                }
            });
            this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_REMOVE, new IDEActionPluginRuntime() {
                @Override
                public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
                    String dto = (String) args[0];
                    onBeforeRemove(dto);
                    iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
                    onAfterRemove(dto);
                    return null;
                }
            });
            this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_GET, new IDEActionPluginRuntime() {
                @Override
                public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
                    String dto = (String) args[0];
                    onBeforeGet(dto);
                    WFUserGroupDTO result = (WFUserGroupDTO) iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
                    return onAfterGet(result, dto);
                }
            });
            this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_GETDRAFT, new IDEActionPluginRuntime() {
                @Override
                public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
                    WFUserGroupDTO dto = (WFUserGroupDTO) args[0];
                    onBeforeGetDraft(dto);
                    WFUserGroupDTO result = (WFUserGroupDTO) iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
                    return onAfterGetDraft(result, dto);
                }
            });

            //结果集
            this.getDataEntityRuntime().registerDEDataSetPluginRuntime(DATASET_DEFAULT, new IDEDataSetPluginRuntime() {
                @Override
                public Object fetch(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEDataSet iPSDEDataSet, Object[] args, Object actionData) throws Throwable {
                    return iDataEntityRuntimeContext.fetchDataSetReal(iPSDEDataSet, args, actionData);
                }
            });
        } catch (Throwable e) {
            throw new RuntimeException(String.format("准备实体服务发生异常，%s", e.getMessage()), e);
        }
    }

    protected void onBeforeCreate(WFUserGroupDTO dto) throws Throwable {
        
     }

    protected void onAfterCreate(WFUserGroupDTO dto) throws Throwable {
    }

    protected void onBeforeUpdate(WFUserGroupDTO dto) throws Throwable {
        
     }

    protected void onAfterUpdate(WFUserGroupDTO dto) throws Throwable {
    }

    protected void onBeforeRemove(String key) throws Throwable {
        
     }

    protected void onAfterRemove(String key) throws Throwable {
    }

    protected void onBeforeGet(String key) throws Throwable {
        
     }

    protected WFUserGroupDTO onAfterGet(WFUserGroupDTO result, String key) throws Throwable {
        return result;
    }

    protected void onBeforeGetDraft(WFUserGroupDTO dto) throws Throwable {
        
     }

    protected WFUserGroupDTO onAfterGetDraft(WFUserGroupDTO result, WFUserGroupDTO dto) throws Throwable {
        return dto;
    }

}

