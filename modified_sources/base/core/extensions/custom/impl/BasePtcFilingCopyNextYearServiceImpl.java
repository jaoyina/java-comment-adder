package com.deloitte.tms.base.core.extensions.custom.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.common.dto.BasePtcFilingDTO;
import com.deloitte.tms.base.core.common.service.IBasePtcFilingService;
import com.deloitte.tms.base.core.extensions.custom.IBasePtcFilingCopyNextYearService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.util.string.IdGenerator;

import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.security.UserContext;

@Service("BasePtcFilingCopyNextYearServiceImpl")
public class BasePtcFilingCopyNextYearServiceImpl extends AbstractCoreServiceImpl
		implements IBasePtcFilingCopyNextYearService {
	
	@Autowired
	IBasePtcFilingService basePtcFilingService;
	
	/**
	 * 处理财年
	 * @param year
	 * @return
	 */
	protected void processFiscalYear(BasePtcFilingDTO dto) {
		String year = dto.getFiscalPeriod();
		Timestamp start = dto.getStartDate();
		Timestamp end = dto.getEndDate();
		
		log.debug("旧财年"+year+"，起始日期"+start+"，结束日期"+end);

		// 开始日期
		Calendar newStart = Calendar.getInstance();
		newStart.setTime(start);
		newStart.add(Calendar.YEAR, 1);
		
		// 结束日期
		Calendar newEnd = Calendar.getInstance();
		newEnd.setTime(end);
		newEnd.add(Calendar.YEAR, 1);

		// 财年
		String newYear = "";
		if (year.indexOf('-')>=0) {
			// YYYY-XX形式
			String subYear = year.substring(year.indexOf('-')+1);
			newYear = String.valueOf(Integer.parseInt(year.substring(0, year.indexOf('-')))+1)+'-'+subYear;
		} else if (year.indexOf('/')>=0) {
			// YYYY/XX形式
			String subYear = String.format("%02d", (Integer.parseInt(year.substring(year.indexOf('/')+1))+1)%100);
			newYear = String.valueOf(Integer.parseInt(year.substring(0, year.indexOf('/')))+1)+'/'+subYear;
		} else {
			// YYYY
			newYear = String.valueOf(Integer.parseInt(year)+1);
		}
		
		dto.setFiscalPeriod(newYear);
		dto.setStartDate(new Timestamp(newStart.getTime().getTime()));
		dto.setEndDate(new Timestamp(newEnd.getTime().getTime()));
		
		log.debug("新财年"+dto.getFiscalPeriod()+"，起始日期"+dto.getStartDate()+"，结束日期"+dto.getEndDate());
	}

	/**
	 * 复制数据
	 * @param old
	 * @return
	 * @throws Throwable 
	 */
	protected BasePtcFilingDTO copyNewFiling(BasePtcFilingDTO old) throws Throwable {
		BasePtcFilingDTO newData = (BasePtcFilingDTO) basePtcFilingService.getDataEntityRuntime().createEntity();
		
		// 清除其他数据
		newData.copyFrom(old);
		newData.setBasePtcFilingId(IdGenerator.getUUID());
		newData.setCreateDate(null);
		newData.setUpdateDate(null);
		newData.setCreateMan(null);
		newData.setUpdateMan(null);
		
		newData.setWfstatus(StaticDict.WfStatus.ITEM_10.getValue());
		newData.setFsFile(null);
		newData.setFileList(null);
		newData.setRolloverStatus(null);
		
		return newData;
	}
	
	/*** 执行copyToNextYear操作
 * @param dtos 数据传输对象
 * @return 返回字符串结果
 */
	@Override
	public String copyToNextYear(List<BasePtcFilingDTO> dtos) {
		try {
			List<BasePtcFilingDTO> saveList = new ArrayList<>();
			
			// 分条处理
			for (BasePtcFilingDTO filing: dtos) {
				try {
					// 复制数据
					BasePtcFilingDTO tmp = copyNewFiling(filing);
					// 处理财年
					processFiscalYear(tmp);
					// 判断是否存在
					if (!checkExist(tmp)) {
						saveList.add(tmp);
					} else {
						log.debug(String.format("数据已存在，跳过，%s组织，%s财年", filing.getOrgCode4Data(), filing.getFiscalPeriod()));
					}
				} catch (Throwable e) {
					log.error(e);
					// 跳过
					log.debug(String.format("数据复制出错，跳过，%s组织，%s财年", filing.getOrgCode4Data(), filing.getFiscalPeriod()));
				}
			}
			
			// 批量创建
			if (!saveList.isEmpty()) {
				basePtcFilingService.rawCreate(saveList);
			}
			return UserContext.getCurrent().getLocalization("OTHER.BASEPTCFILINGCOPYSUCCESS",new Object[] {saveList.size()}, "成功创建{0}条数据");
		} catch(Throwable e) {
			throw new TmsRuntimeException(e);
		}
	}

	/**
	 * 判断是否存在已有数据
	 * @param tmp
	 * @return
	 * @throws Throwable
	 */
	protected boolean checkExist(BasePtcFilingDTO tmp) throws Throwable {
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(IBasePtcFilingService.FIELD_ORG_CODE_DATA, tmp.getOrgCode4Data());
		sc.eq(IBasePtcFilingService.FIELD_FISCAL_PERIOD, tmp.getFiscalPeriod());
		return basePtcFilingService.selectOne(sc, true)!=null;
	}

}
