package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseSetBooksDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseSetBooksServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;

@Priority(100)
@Service
public class BaseSetBooksServiceImplEx extends BaseSetBooksServiceImpl {

    /*** 执行onSyncData操作
 * @param dto 数据传输对象
 */
    @Override
    public void onSyncData(BaseSetBooksDTO dto){
        JSONObject obj = new JSONObject();
        setSyncValue(obj,dto);
    }

    /*** 执行setSyncValue操作
 * @param obj 参数
 * @param baseSetBooks 集合数据
 */
    public void setSyncValue(JSONObject obj,BaseSetBooksDTO baseSetBooks)
    {
        obj.put("base_set_booksid", baseSetBooks.getBase_set_booksid());
        obj.put("base_set_booksname", baseSetBooks.getBaseSetBooksName());
        obj.put("set_book_code", baseSetBooks.getSetBookCode());
        obj.put("description", baseSetBooks.getDescription());
        obj.put("org_id_data", baseSetBooks.getOrgId4Data());
        obj.put("org_code_data", baseSetBooks.getOrgCode4Data());
        obj.put("orgsector_id_data", baseSetBooks.getOrgSectorID4Data());
        obj.put("orgsector_code_data",baseSetBooks.getOrgSectorCode4Data());
    }
}
