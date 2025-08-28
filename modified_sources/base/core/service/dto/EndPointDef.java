package com.deloitte.tms.base.core.service.dto;

import java.util.List;

public abstract class EndPointDef {
	
	private String eptType;

	/*** 获取EptType的值
 * @return 返回字符串结果
 */
	public String getEptType() {
		return eptType;
	}

	protected void setEptType(String eptType) {
		this.eptType = eptType;
	}
	
	/*** 判断FtpType是否为真
 * @return 返回布尔值结果
 */
	public boolean isFtpType(){
		return EndPointType.FTP.getEptType().equals(eptType);
	}
	
	/*** 判断ShareFolderType是否为真
 * @return 返回布尔值结果
 */
	public boolean isShareFolderType(){
		return EndPointType.SHARE_FOLDER.getEptType().equals(eptType);
	}
	
	/*** 判断SubSysSrvType是否为真
 * @return 返回布尔值结果
 */
	public boolean isSubSysSrvType(){
		return EndPointType.SUB_SYS_SRV.getEptType().equals(eptType);
	}
	
	/**
	 * 返回该Endpoint的Camel地址表达式
	 * @return
	 * @throws Exception
	 */
	public abstract List<String> getEndPointExp() throws Exception;
	
	/**
	 * 返回该Endpoint对应子路由的入口Key
	 * @return
	 */
	public abstract String getEndPointSubRouteKey();
	
	/**
	 * 返回该Endpoint对应子路由的入口Key（不包含Camel的入口指令操作符）
	 * @return
	 */
	public abstract String getEndPointSubRouteKeyOnly();
	
	/**
	 * 返回真正的文件存放目录地址
	 * @return
	 */
	public abstract List<String> getRealFolderPath() throws Exception;
	
	/**
	 * 比较
	 * @param another
	 * @return
	 */
	public abstract boolean isSameAs(EndPointDef another);
}
