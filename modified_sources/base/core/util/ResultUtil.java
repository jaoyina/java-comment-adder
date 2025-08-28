package com.deloitte.tms.base.core.util;

import net.ibizsys.central.util.EntityDTO;

public class ResultUtil {

    /**
     * 统一返回字段名常量code
     */
    public final static String RESULT_FIELD_CODE = "code";
    /**
     * 统一返回字段名常量data
     */
    public final static String RESULT_FIELD_DATA = "data";
    /**
     * 统一返回字段名常量message
     */
    public final static String RESULT_FIELD_MESSAGE = "message";
    /**
     * 统一返回字段名常量success
     */
    public final static String RESULT_FIELD_SUCCESS = "success";

    /**
     * 状态码200-成功
     */
    public final static int result_code_value_200 = 200;

    /**
     * 状态码500-失败
     */
    public final static int result_code_value_500 = 500;


    /*** 执行Success操作
 * @param tClass 参数
 * @param data 数据内容
 * @param message 消息
 * @return 返回T类型的对象
 */
    public static <T> T Success(T tClass, Object data, String message) {
        EntityDTO entityDTO = (EntityDTO) tClass;
        entityDTO.set(RESULT_FIELD_CODE, result_code_value_200);
        entityDTO.set(RESULT_FIELD_DATA, data);
        entityDTO.set(RESULT_FIELD_MESSAGE, message);
        entityDTO.set(RESULT_FIELD_SUCCESS, true);
        return tClass;
    }

    /*** 执行Fail操作
 * @param tClass 参数
 * @param data 数据内容
 * @param message 消息
 * @return 返回T类型的对象
 */
    public static <T> T Fail(T tClass, Object data, String message) {
        EntityDTO entityDTO = (EntityDTO) tClass;
        entityDTO.set(RESULT_FIELD_CODE, result_code_value_500);
        entityDTO.set(RESULT_FIELD_DATA, data);
        entityDTO.set(RESULT_FIELD_MESSAGE, message);
        entityDTO.set(RESULT_FIELD_SUCCESS, false);
        return tClass;
    }
}
