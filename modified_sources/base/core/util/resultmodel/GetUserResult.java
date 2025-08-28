package com.deloitte.tms.base.core.util.resultmodel;

public class GetUserResult{
	private String id;	
	private String attributes;	
	private String error;	
	private String status;	
	private String code;	
	private String message;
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
	/*** 获取Attributes的值
 * @return 返回字符串结果
 */
	public String getAttributes() {
		return attributes;
	}
	/*** 设置Attributes的值
 * @param attributes 字符串参数
 */
	public void setAttributes(String attributes) {
		this.attributes = attributes;
	}
	/*** 获取Error的值
 * @return 返回字符串结果
 */
	public String getError() {
		return error;
	}
	/*** 设置Error的值
 * @param error 错误信息
 */
	public void setError(String error) {
		this.error = error;
	}
	/*** 获取Status的值
 * @return 返回字符串结果
 */
	public String getStatus() {
		return status;
	}
	/*** 设置Status的值
 * @param status 状态
 */
	public void setStatus(String status) {
		this.status = status;
	}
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
	
}

