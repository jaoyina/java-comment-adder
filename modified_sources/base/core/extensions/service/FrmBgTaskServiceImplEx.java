package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BgTaskExtensionDTO;
import com.deloitte.tms.base.core.base.service.IBgTaskExtensionService;
import com.deloitte.tms.base.core.dev.dto.FrmBgTaskDTO;
import com.deloitte.tms.base.core.dev.service.impl.FrmBgTaskServiceImpl;
import com.deloitte.tms.core.service.bgtask.IFrmBgTaskService;
import net.ibizsys.central.util.SearchContextDTO;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.Map;
import java.util.Optional;

@Priority(100)
@Service
public class FrmBgTaskServiceImplEx extends FrmBgTaskServiceImpl {

    private IFrmBgTaskService frmBgTaskService;

    private IBgTaskExtensionService extensionService;

    @Override
    protected void onCancel(FrmBgTaskDTO dto) throws Throwable {
        frmBgTaskService.interruptTask(dto.getFrmBgTaskUuid());
    }

    @Override
    protected void onDisableTask(FrmBgTaskDTO dto) throws Throwable {
        Map<String, Object> any = dto.any();
        String taskIds = MapUtils.getString(any, "taskIds");
        String[] split = taskIds.split(",");
        for (String taskId : split) {
            frmBgTaskService.disableTask(taskId);
        }
    }

    /*** 执行getTaskInfo操作
 * @param key 字符串参数
 * @return 返回FrmBgTaskDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public FrmBgTaskDTO getTaskInfo(String key) throws Throwable {
        try {
            FrmBgTaskDTO frmBgTaskDTO = get(key);
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(IBgTaskExtensionService.FIELD_BG_TASK_ID, key);
            BgTaskExtensionDTO bgTaskExtensionDTO = extensionService.selectOne(searchContextDTO, true);
            Optional.ofNullable(bgTaskExtensionDTO)
                    .map(BgTaskExtensionDTO::getRemark)
                    .ifPresent(r -> frmBgTaskDTO.set("remark2", r));
            return frmBgTaskDTO;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /*** 设置FrmBgTaskService的值
 * @param frmBgTaskService 服务对象
 */
    @Autowired
    public void setFrmBgTaskService(IFrmBgTaskService frmBgTaskService) {
        this.frmBgTaskService = frmBgTaskService;
    }

    /*** 设置ExtensionService的值
 * @param extensionService 服务对象
 */
    @Autowired
    public void setExtensionService(IBgTaskExtensionService extensionService) {
        this.extensionService = extensionService;
    }
}
