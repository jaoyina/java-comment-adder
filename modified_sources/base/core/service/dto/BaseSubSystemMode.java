package com.deloitte.tms.base.core.service.dto;

public class BaseSubSystemMode implements java.io.Serializable{
	private String sub_sys_code;
	private String description;
	private String base_sub_systemname;
	private String fullUrl;

	/*** 获取Sub_sys_code的值
 * @return 返回字符串结果
 */
	public String getSub_sys_code() {
		return sub_sys_code;
	}

	/*** 设置Sub_sys_code的值
 * @param sub_sys_code 代码
 */
	public void setSub_sys_code(String sub_sys_code) {
		this.sub_sys_code = sub_sys_code;
	}

	/*** 获取Description的值
 * @return 返回字符串结果
 */
	public String getDescription() {
		return description;
	}

	/*** 设置Description的值
 * @param description 描述信息
 */
	public void setDescription(String description) {
		this.description = description;
	}

	/*** 获取Base_sub_systemname的值
 * @return 返回字符串结果
 */
	public String getBase_sub_systemname() {
		return base_sub_systemname;
	}

	/*** 设置Base_sub_systemname的值
 * @param base_sub_systemname 名称
 */
	public void setBase_sub_systemname(String base_sub_systemname) {
		this.base_sub_systemname = base_sub_systemname;
	}

	/*** 获取FullUrl的值
 * @return 返回字符串结果
 */
	public String getFullUrl() {
		return fullUrl;
	}

	/*** 设置FullUrl的值
 * @param fullUrl URL地址
 */
	public void setFullUrl(String fullUrl) {
		this.fullUrl = fullUrl;
	}

}
