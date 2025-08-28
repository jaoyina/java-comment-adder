package com.deloitte.tms.base.core.service.dto;

public class UpdateIsDoneModel {
	private String id;
	private String key;

	private String action;

	/*** 获取Id的值
 * @return 返回字符串结果
 */
	public String getId() {
		return id;
	}

	/*** 设置Id的值
 * @param id 唯一标识符字符串
 */
	public void setId(String id) {
		this.id = id;
	}

	/*** 获取Key的值
 * @return 返回字符串结果
 */
	public String getKey() {
		return key;
	}

	/*** 设置Key的值
 * @param key 字符串参数
 */
	public void setKey(String key) {
		this.key = key;
	}

	/*** 获取Action的值
 * @return 返回字符串结果
 */
	public String getAction() {
		return action;
	}

	/*** 设置Action的值
 * @param action 字符串参数
 */
	public void setAction(String action) {
		this.action = action;
	}
}
