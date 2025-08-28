package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.deloitte.tms.base.core.base.dto.BaseRetWFConigDTO;
import com.deloitte.tms.base.core.base.service.IBaseRetWFConigService;
import com.deloitte.tms.base.core.base.service.impl.BaseRetWFConigServiceImpl;

import net.ibizsys.central.r8.locale.MessageUtils;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;

import java.util.ArrayList;
import java.util.List;

@Priority(100)
@Service
public class BaseRetWFConigServiceImplEx extends BaseRetWFConigServiceImpl {

    /*** 执行fetchConfig操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseRetWFConigDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseRetWFConigDTO> fetchConfig(ISearchContextDTO dto) throws Throwable {
        //临时
        /*if(true)
            return super.fetchConfig(dto);*/

        String baseTaxPayerId = null;
        String orgId = null;
        String wfCode = null;
        String wfCodeType = null;
        if (dto.any() != null) {
            if (dto.contains("basetaxpayerid"))
                baseTaxPayerId = dto.get("basetaxpayerid").toString();
            if (dto.contains("orgid"))
                orgId = dto.get("orgid").toString();
            if (dto.contains("wfcode"))
                wfCode = dto.get("wfcode").toString();
            if (dto.contains("wfcodetype"))
                wfCodeType = dto.get("wfcodetype").toString();
        }
        SearchContextDTO sc = null;
        List<BaseRetWFConigDTO> list;

        // 1、根据类型+纳税主体+组织获得
        sc = new SearchContextDTO();
        sc.eq(IBaseRetWFConigService.FIELD_BASE_TAX_PAYERID, baseTaxPayerId);
        sc.eq(IBaseRetWFConigService.FIELD_WF_CODE, wfCode);
        sc.eq(IBaseRetWFConigService.FIELD_ALL_TAX_PAYER, "0");
        sc.eq(IBaseRetWFConigService.FIELD_ALL_WF_CODE, "0");
//        sc.eq(ORG_ID, orgId);
        if (!StringUtils.isBlank(wfCodeType)) {
            sc.eq(IBaseRetWFConigService.FIELD_WF_CODE_TYPE, wfCodeType);
        }

        list = this.selectDefault(sc);

        if (list.size() > 1) {
            throw new RuntimeException(
                    MessageUtils.get("ERROR.STD.WORKFLOW.STRATEGY.IWORKFLOWCONFIGINFO.DUPLICATE00",
                            new String[] { baseTaxPayerId, wfCode }, "纳税主体{0},工作流编码{1}的工作流配置重复")
            );
        }

        if (list.size() == 1) {
            return new PageImpl<BaseRetWFConigDTO>(list, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), list.size());
        }

        // 2、根据申报类型+纳税主体获取
        sc = new SearchContextDTO();
        sc.eq(IBaseRetWFConigService.FIELD_BASE_TAX_PAYERID, baseTaxPayerId);
        sc.eq(IBaseRetWFConigService.FIELD_WF_CODE, wfCode);
        sc.eq(IBaseRetWFConigService.FIELD_ALL_TAX_PAYER, "0");
        sc.eq(IBaseRetWFConigService.FIELD_ALL_WF_CODE, "0");
//        sc.nvl(ORG_ID);
        if (!StringUtils.isBlank(wfCodeType)) {
            sc.eq(IBaseRetWFConigService.FIELD_WF_CODE_TYPE, wfCodeType);
        }

        list = this.selectDefault(sc);

        if (list.size() > 1) {
            throw new RuntimeException("纳税主体{0},工作流编码{1}的工作流配置重复");
        }

        if (list.size() == 1) {
            return new PageImpl<BaseRetWFConigDTO>(list, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), list.size());
        }


        // 3、根据全部纳税主体单个项目
        sc = new SearchContextDTO();
        sc.eq(IBaseRetWFConigService.FIELD_WF_CODE, wfCode);
        sc.eq(IBaseRetWFConigService.FIELD_ALL_TAX_PAYER, "1");
        sc.eq(IBaseRetWFConigService.FIELD_ALL_WF_CODE, "0");
        if (!StringUtils.isBlank(wfCodeType)) {
            sc.eq(IBaseRetWFConigService.FIELD_WF_CODE_TYPE, wfCodeType);
        }

        list = this.selectDefault(sc);

        if (list.size() > 1) {
            throw new RuntimeException("所有纳税主体,工作流编码{0}的工作流配置重复");
        }

        if (list.size() == 1) {
            return new PageImpl<BaseRetWFConigDTO>(list, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), list.size());
        }

        // 4、根据单个纳税主体+组织全部项目
        sc = new SearchContextDTO();
        sc.eq(IBaseRetWFConigService.FIELD_BASE_TAX_PAYERID, baseTaxPayerId);
        sc.eq(IBaseRetWFConigService.FIELD_ALL_TAX_PAYER, "0");
        sc.eq(IBaseRetWFConigService.FIELD_ALL_WF_CODE, "1");
//        sc.eq(ORG_ID, orgId);
        list = this.selectDefault(sc);

        if (list.size() > 1) {
            throw new RuntimeException("纳税主体{0},所有工作流编码的工作流配置重复");
        }

        if (list.size() == 1) {
            BaseRetWFConigDTO entity = list.get(0);
            setWFCode(entity, wfCode);
            return new PageImpl<BaseRetWFConigDTO>(list, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), list.size());
        }

        // 5、根据单个纳税主体全部项目
        sc = new SearchContextDTO();
        sc.eq(IBaseRetWFConigService.FIELD_BASE_TAX_PAYERID, baseTaxPayerId);
        sc.eq(IBaseRetWFConigService.FIELD_ALL_TAX_PAYER, "0");
        sc.eq(IBaseRetWFConigService.FIELD_ALL_WF_CODE, "1");
//        sc.nvl(ORG_ID);
        list = this.selectDefault(sc);

        if (list.size() > 1) {
            throw new RuntimeException("纳税主体{0},所有工作流编码的工作流配置重复");
        }

        if (list.size() == 1) {
            BaseRetWFConigDTO entity = list.get(0);
            setWFCode(entity, wfCode);
            return new PageImpl<BaseRetWFConigDTO>(list, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), list.size());
        }

        // 6、根据全部纳税主体全部项目
        sc = new SearchContextDTO();
        sc.eq(IBaseRetWFConigService.FIELD_ALL_TAX_PAYER, "1");
        sc.eq(IBaseRetWFConigService.FIELD_ALL_WF_CODE, "1");
        list = this.selectDefault(sc);

        if (list.size() > 1) {
            throw new RuntimeException("所有纳税主体和工作流编码的工作流配置重复");
        }

        if (list.size() == 1) {
            BaseRetWFConigDTO entity = list.get(0);
            setWFCode(entity, wfCode);
            return new PageImpl<BaseRetWFConigDTO>(list, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), list.size());
        }

        throw new RuntimeException("找不到工作流配置");
    }

    /*** 执行setWFCode操作
 * @param entity 实体对象
 * @param wfCode 代码
 * @throws Exception 当发生相关错误时抛出
 */
    public void setWFCode(BaseRetWFConigDTO entity, String wfCode) throws Exception {
        if (entity == null) {
            throw new RuntimeException("{0}策略中{1}方法参数:{2} 为空");
        }
        entity.setWfCode(wfCode);
    }

    @Override
	protected void onBeforeCreate(BaseRetWFConigDTO dto) throws Throwable {
    	generateApproverId(dto);
		super.onBeforeCreate(dto);
	}

	@Override
	protected void onBeforeUpdate(BaseRetWFConigDTO dto) throws Throwable {
		generateApproverId(dto);
		super.onBeforeUpdate(dto);
	}

	protected void generateApproverId(BaseRetWFConigDTO et) {

        String first = convertApprover(et.getFirstApprover());
        String second = convertApprover(et.getSecondApprover());
        String third = convertApprover(et.getThirdApprover());
        String fourth = convertApprover(et.getFourthApprover());
        String fifth = convertApprover(et.getFifthApprover());

        if(StringUtils.isNotEmpty(et.getWfType())) {
            switch(et.getWfType()) {
                case "10":
                    et.setSecondApprover(null);
                    et.setThirdApprover(null);
                    et.setFourthApprover(null);
                    et.setFifthApprover(null);
                    break;
                case "20":
                    et.setThirdApprover(null);
                    et.setFourthApprover(null);
                    et.setFifthApprover(null);
                    break;
                case "30":
                    et.setFourthApprover(null);
                    et.setFifthApprover(null);
                    break;
                case "40":
                    et.setFifthApprover(null);
                    break;
                case "00":
                    et.setFirstApprover(null);
                    et.setSecondApprover(null);
                    et.setThirdApprover(null);
                    et.setFourthApprover(null);
                    et.setFifthApprover(null);
                    break;
            }
        }



        et.setFirstApproverID(first);
        et.setSecondApproverID(second);
        et.setThirdApproverID(third);
        et.setFourthApproverID(fourth);
        et.setFifthApproverID(fifth);
	}

	protected String convertApprover(String json) {
		try {
			List<String> ids = new ArrayList<>();
			JSONArray array = JSON.parseArray(json);
			for (int i=0;i<array.size();i++) {
				ids.add(array.getJSONObject(i).getString("srfkey"));
			}
			return String.join(";", ids);
		} catch (Exception e) {
			return null;
		}
	}
}
