package com.deloitte.tms.base.core.extensions.rule.core;


import com.baomidou.mybatisplus.annotation.TableField;

import java.util.Date;

/**
 * 公共字段基础类
 * 
 * @author bo.wang
 * @create 2016年3月15日 下午2:02:51 
 * @version 2.0.0
 * 
 *  name         date         desc.
 *  stone.shi   2016-03-18   biz_org_id --> biz_org_code  
 *                           remove company_id
 */
public abstract class BaseEntity implements IModelBase, java.io.Serializable{

	@TableField("CREATEMAN")
	public String CreateMan;
	
	@TableField("CREATEDATE")
	public Date CreateDate;
	
	@TableField("UPDATEMAN")
	public String UpdateMan;
	
	@TableField("UPDATEDATE")
	public Date UpdateDate;

	@TableField(exist = false)
	public String flag;

	@TableField(exist = false)
	public boolean islog=false;


	/*** 获取CreateMan的值
 * @return 返回字符串结果
 */
	public String getCreateMan() {
		return CreateMan;
	}

	/*** 设置CreateMan的值
 * @param createMan 字符串参数
 */
	public void setCreateMan(String createMan) {
		CreateMan = createMan;
	}

	/*** 获取CreateDate的值
 * @return 返回Date类型的对象
 */
	public Date getCreateDate() {
		return CreateDate;
	}

	/*** 设置CreateDate的值
 * @param createDate 日期时间
 */
	public void setCreateDate(Date createDate) {
		CreateDate = createDate;
	}

	/*** 获取UpdateMan的值
 * @return 返回字符串结果
 */
	public String getUpdateMan() {
		return UpdateMan;
	}

	/*** 设置UpdateMan的值
 * @param updateMan 日期时间
 */
	public void setUpdateMan(String updateMan) {
		UpdateMan = updateMan;
	}

	/*** 获取UpdateDate的值
 * @return 返回Date类型的对象
 */
	public Date getUpdateDate() {
		return UpdateDate;
	}

	/*** 设置UpdateDate的值
 * @param updateDate 日期时间
 */
	public void setUpdateDate(Date updateDate) {
		UpdateDate = updateDate;
	}

	/*** 获取Flag的值
 * @return 返回字符串结果
 */
	public String getFlag() {
		return flag;
	}

	/*** 设置Flag的值
 * @param flag 标志位
 */
	public void setFlag(String flag) {
		this.flag = flag;
	}

	/*** 判断log是否为真
 * @return 返回布尔值结果
 */
	public boolean islog() {
		return islog;
	}

	/*** 设置Islog的值
 * @param islog 布尔值参数
 */
	public void setIslog(boolean islog) {
		this.islog = islog;
	}
}