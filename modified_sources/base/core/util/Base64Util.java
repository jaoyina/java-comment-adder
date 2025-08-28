package com.deloitte.tms.base.core.util;

import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import org.apache.commons.codec.binary.Base64;

import java.io.UnsupportedEncodingException;

public class Base64Util {
	private static final ILogger logger= LoggerFactory.getLogger(Base64Util.class);
	private static final String ENCODING = "UTF-8";

	/*** 执行encode操作
 * @param input 字符串参数
 * @return 返回字符串结果
 */
	public static String encode(String input) {
		try {
			input = new String (Base64.encodeBase64(input.getBytes(ENCODING)),ENCODING);
		} catch (UnsupportedEncodingException e) {
			logger.error(e.getMessage(),e);
			input = "";
		}
		return input;
	}
	/*** 执行encode操作
 * @param input 参数
 * @return 返回字符串结果
 */
	public static String encode(byte[] input) {
		String ouput="";
		try {
			ouput = new String (Base64.encodeBase64(input),ENCODING);
		} catch (UnsupportedEncodingException e) {
			logger.error(e.getMessage(),e);
			ouput = "";
		}
		return ouput;
	}

	/*** 执行decode操作
 * @param input 字符串参数
 * @return 返回字符串结果
 */
	public static String decode(String input) {
		String ouput = "";
		try {
			byte[] decodeBase64 = Base64.decodeBase64(input.getBytes(ENCODING));
			ouput = new String(decodeBase64, ENCODING);
		} catch (UnsupportedEncodingException e) {
			logger.error(e.getMessage(),e);
		}
		return ouput;
	}
}
