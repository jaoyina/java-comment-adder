package com.deloitte.tms.base.core.service.dto;

import java.util.ArrayList;

public class BaseSubSystemResponse implements java.io.Serializable {
	private String code;
	private String message;

	/*** 获取Code的值
 * @return 返回字符串结果
 */
	public String getCode() {
		return code;
	}

	/*** 设置Code的值
 * @param code 代码
 */
	public void setCode(String code) {
		this.code = code;
	}

	/*** 获取Message的值
 * @return 返回字符串结果
 */
	public String getMessage() {
		return message;
	}

	/*** 设置Message的值
 * @param message 消息
 */
	public void setMessage(String message) {
		this.message = message;
	}

	private ArrayList<BaseSubSystemMode> baseSubSystemList;

	/*** 获取BaseSubSystemList的值
 * @return 返回ArrayList<BaseSubSystemMode>类型的列表
 */
	public ArrayList<BaseSubSystemMode> getBaseSubSystemList() {
		return baseSubSystemList;
	}

	/*** 设置BaseSubSystemList的值
 * @param baseSubSystemList 列表数据
 */
	public void setBaseSubSystemList(ArrayList<BaseSubSystemMode> baseSubSystemList) {
		this.baseSubSystemList = baseSubSystemList;
	}

}
