package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseFvDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseFvServiceImpl;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.IEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.List;

@Priority(100)
@Service
@Slf4j
public class BaseFvServiceImplEx extends BaseFvServiceImpl {


    /*** 执行create操作
 * @param et 参数
 * @throws Exception 当发生相关错误时抛出
 */
    @Override
    public void create(BaseFvDTO et) throws Exception {
        try {
            if (et.getEnabledFlag() == 1) {
                et.setStatus(StaticDict.Status.ITEM_2.getValue());
            } else {
                et.setStatus(StaticDict.Status.ITEM_3.getValue());
            }
            this.save(et);
        } catch (Throwable e) {
            log.error("新增失败：" + e.getMessage());
            throw new RuntimeException("新增失败");
        }
    }

    /*** 更新相关数据
 * @param et 参数
 * @throws Exception 当发生相关错误时抛出
 */
    @Override
    public void update(BaseFvDTO et) throws Exception {

        try {
            this.setValues(et);
        } catch (Throwable e) {
            log.error("修改失败：" + e.getMessage());
            throw new RuntimeException("修改失败");
        }
    }

    private void setValues(BaseFvDTO et) throws Throwable {

        List<BaseFvDTO> list = this.executeSelectSQL(
                "select t.base_fvid as basefvId, t.parent_base_fvid as pbasefvId from t_base_fv t where t.level_path like '"
                        + et.getFlexValueCode() + "%'",
                new ArrayList<>());
        if (list.size() > 0) {
            et.setIsParent(1);

        } else if (list.size() == 0) {
            et.setIsParent(0);
        }

        if (et.getEnabledFlag() == 1) {
            et.setStatus(StaticDict.Status.ITEM_2.getValue());
        } else {
            et.setStatus(StaticDict.Status.ITEM_3.getValue());
        }
        this.save(et);

        for (IEntity basefv : list) {
            BaseFvDTO bfv = new BaseFvDTO();
            bfv.setBaseFvId((String) basefv.get("basefvId"));
            bfv.setEnabledFlag(et.getEnabledFlag());
            if (et.getEnabledFlag() == 1) {
                bfv.setStatus(StaticDict.Status.ITEM_2.getValue());
            } else {
                bfv.setStatus(StaticDict.Status.ITEM_3.getValue());
            }
            this.save(bfv);
        }
    }

    @Override
    protected void onBeforeCreate(BaseFvDTO dto) throws Throwable {
        dto.setLevels(dto.getLevelPath() == null ? "1" : (dto.getLevelPath().split(",").length + 1) + "");
        super.onBeforeCreate(dto);
    }

    @Override
    protected void onBeforeUpdate(BaseFvDTO dto) throws Throwable {
        dto.setLevels(dto.getLevelPath() == null ? "1" : (dto.getLevelPath().split(",").length + 1) + "");
        super.onBeforeUpdate(dto);
    }

}
