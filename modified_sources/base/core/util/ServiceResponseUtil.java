package com.deloitte.tms.base.core.util;

import com.deloitte.tms.core.result.ServiceResponse;

import net.ibizsys.central.util.EntityDTO;

/**
 * 
 * @author shiro
 *
 */
public abstract class ServiceResponseUtil {
	public static final String SUCCESS_KEY = "srSuccess";
	public static final String VALUE_KEY = "srValue";
	public static final String MSG_KEY = "srMsg";
	
	/*** 执行setResponse操作
 * @param t 参数
 * @param sr 参数
 * @return 返回T类型的对象
 */
	public static <T extends EntityDTO> T setResponse(T t,ServiceResponse<?> sr) {
		t.set(SUCCESS_KEY, sr.isSuccess());
		t.set(VALUE_KEY, sr.getResult());
		t.set(MSG_KEY, sr.getMessageInfo());
		return t;
	}
	
	/*** 执行setResponse操作
 * @param t 参数
 * @param v 参数
 * @param success 布尔值参数
 * @param msg 字符串参数
 * @return 返回T类型的对象
 */
	public static <T extends EntityDTO> T setResponse(T t, Object v,boolean success,String msg) {
		t.set(SUCCESS_KEY, success);
		t.set(VALUE_KEY, v);
		t.set(MSG_KEY, msg);
		return t;
	}
	
	/*** 执行setResponseSuccess操作
 * @param t 参数
 * @param value 参数
 * @param msg 字符串参数
 * @return 返回T类型的对象
 */
	public static <T extends EntityDTO> T setResponseSuccess(T t,Object value,String msg) {
		t.set(SUCCESS_KEY, true);
		t.set(VALUE_KEY, value);
		t.set(MSG_KEY, msg);
		return t;
	}
	
	/*** 执行setResponseSuccess操作
 * @param t 参数
 * @param value 参数
 * @return 返回T类型的对象
 */
	public static <T extends EntityDTO> T setResponseSuccess(T t,Object value) {
		return setResponseSuccess(t, value, null);
	}
	
	/*** 执行setResponseError操作
 * @param t 参数
 * @param msg 字符串参数
 * @return 返回T类型的对象
 */
	public static <T extends EntityDTO> T setResponseError(T t,String msg) {
		t.set(SUCCESS_KEY, false);
		t.set(MSG_KEY, msg);
		return t;
	}
}
