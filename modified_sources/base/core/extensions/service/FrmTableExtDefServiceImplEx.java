package com.deloitte.tms.base.core.extensions.service;

import java.sql.Timestamp;
import java.util.Date;

import javax.annotation.Priority;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.dev.dto.FrmTableExtDefDTO;
import com.deloitte.tms.base.core.dev.service.impl.FrmTableExtDefServiceImpl;
import com.deloitte.tms.core.service.tblextend.TableExtendService;
import com.deloitte.tms.core.session.ServiceContext;

import net.ibizsys.runtime.security.UserContext;

/**
 * @description: 扩展列配置 自定义代码
 * @author: rzw
 * @create: 2022-04-22 09:38
 **/

@Priority(100)
@Service
public class FrmTableExtDefServiceImplEx extends FrmTableExtDefServiceImpl {
	@Autowired
	private TableExtendService coreTableExtendService;
	
	/*** 执行create操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public void create(FrmTableExtDefDTO dto) throws Throwable {
		Timestamp timestamp = new Timestamp(new Date().getTime());
		if (UserContext.getCurrent().isSystemadmin()) {
			dto.setTenantId("*");
		} else {
			dto.setTenantId(ServiceContext.getTenantId());
		}
		dto.setRecCrtDt(timestamp);
		dto.setTimestampVersion(timestamp);
		dto.setRecVersion(1L);
		super.create(dto);
	}

	/*** 执行onBeforeUpdate操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public void onBeforeUpdate(FrmTableExtDefDTO dto) throws Throwable {
		Timestamp timestamp = new Timestamp(new Date().getTime());
		if (UserContext.getCurrent().isSystemadmin()) {
			dto.setTenantId("*");
		} else {
			dto.setTenantId(ServiceContext.getTenantId());
		}
		dto.setTimestampVersion(timestamp);
		dto.setRecVersion(dto.getRecVersion() + 1);
		super.onBeforeUpdate(dto);
	}

	protected void onBeforeCreate(FrmTableExtDefDTO dto) throws Throwable {

	}

	protected void onAfterCreate(FrmTableExtDefDTO dto) throws Throwable {
		coreTableExtendService.clearCache();
	}


	protected void onAfterUpdate(FrmTableExtDefDTO dto) throws Throwable {
		coreTableExtendService.clearCache();
	}

	protected void onBeforeRemove(String key) throws Throwable {

	}

	protected void onAfterRemove(String key) throws Throwable {
		coreTableExtendService.clearCache();
	}

	protected void onBeforeGet(String key) throws Throwable {

	}
}
