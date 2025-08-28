package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseAccDetailsDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseAccDetailsServiceImpl;
import com.deloitte.tms.base.core.extensions.custom.IBaseAccDetailNotificationService;
import com.deloitte.tms.base.core.extensions.custom.enums.BaseNotificationTypeEnum;
import com.deloitte.tms.core.service.ServiceFactory;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.Arrays;
import java.util.List;


@Priority(100)
@Service
@Slf4j
public class BaseAccDetailsServiceImplEx extends BaseAccDetailsServiceImpl {
    IBaseAccDetailNotificationService notificationService;
    private final ThreadLocal<BaseAccDetailsDTO> removedOrg = new ThreadLocal<>();

    private IBaseAccDetailNotificationService getNotificationService() {
        if (notificationService==null) {
            notificationService = ServiceFactory.getService(IBaseAccDetailNotificationService.class);
        }
        return notificationService;
    }

    /*** 更新相关数据
 * @param et 参数
 */
    @Override
    public void update(BaseAccDetailsDTO et){

        try {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.like(this.FIELD_LEVEL_PATH, et.getAccCode());
            List<BaseAccDetailsDTO> list = this.selectDefault(searchContextDTO);
            if (!list.isEmpty()) {
                et.setIsParent(1);
            } else {
                et.setIsParent(0);
            }
            super.update(et);

        }catch (Throwable e) {
            log.error("修改失败：" + e.getMessage());
            throw new RuntimeException("修改失败");
        }
    }

    @Override
    protected void onAfterCreate(BaseAccDetailsDTO dto) throws Throwable {
        getNotificationService().sendMsg(Arrays.asList(dto), BaseNotificationTypeEnum.CREATE);
        super.onAfterCreate(dto);
    }

    @Override
    protected void onAfterUpdate(BaseAccDetailsDTO dto) throws Throwable {
        getNotificationService().sendMsg(Arrays.asList(dto), BaseNotificationTypeEnum.UPDATE);
        super.onAfterUpdate(dto);
    }

    @Override
    protected void onBeforeRemove(String key) throws Throwable {
        removedOrg.set(this.get(key));
        super.onBeforeRemove(key);
    }



    @Override
    protected void onAfterRemove(String key) throws Throwable {
        if (removedOrg.get()!=null) {
            BaseAccDetailsDTO dto = removedOrg.get();
            getNotificationService().sendMsg(Arrays.asList(dto), BaseNotificationTypeEnum.REMOVE);
            removedOrg.remove();
        }
        super.onAfterRemove(key);
    }
}
