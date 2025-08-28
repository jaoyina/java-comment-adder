package com.deloitte.tms.base.core.extensions.rule.utils;

import com.deloitte.tms.core.exception.BusinessException;
import org.apache.commons.beanutils.PropertyUtils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.text.DecimalFormat;
import java.util.*;

@SuppressWarnings("unchecked")
public class ReflectUtils {
	private static final com.deloitte.tms.core.log.ILogger log = com.deloitte.tms.core.log.LoggerFactory.getLogger(ReflectUtils.class);

    /*** 执行parse操作
 * @param value 参数
 * @param type 类型
 * @return 返回Object类型的对象
 */
    public static Object parse(Object value, Class<?> type) {
        if (type == null) {//映射的对象比传入的对象字段少会导致type为空
            return null;
        }
        String className = type.getName();
        if ("float".equals(className)) {
            if (value == null) {
                return 0;
            } else {
                return Float.parseFloat(value.toString());
            }
        }
        if ("int".equals(className)) {
            if (value == null) {
                return 0;
            } else {
                return Integer.parseInt(value.toString());
            }
        }
        if ("double".equals(className)) {
            if (value == null) {
                return 0;
            } else {
                return Double.parseDouble(value.toString());
            }
        }
        if (value == null) {
            return null;
        }
        if ("java.lang.Boolean".equals(className)) {
            try {
                return parseBoolean(value);
            } catch (Exception e) {
                throw new BusinessException(value + ":转换为boolean失败");
            }
        }
        if ("boolean".equals(className)) {
            try {
                return parseBoolean(value);
            } catch (Exception e) {
                throw new BusinessException(value + ":转换为boolean失败");
            }
        }
        if ("java.lang.Integer".equals(className) || "int".equals(className)) {
            try {
                return Double.valueOf(value.toString()).intValue();
            } catch (Exception e) {
                throw new BusinessException(value + ":数字转换失败");
            }
        }
        if ("java.lang.Long".equals(className)) {
            String valueString = value.toString();
            if (valueString.endsWith(".0")) {
                int length = valueString.length();
                valueString = valueString.substring(0, length - 2);
            }
            try {
                return Long.parseLong(valueString);
            } catch (Exception e) {
                throw new BusinessException(value + ":转换为数字失败");
            }
        }
        if ("java.lang.String".equals(className)) {
            DecimalFormat df = new DecimalFormat("#");
            String valueString = null;
            if (value instanceof Integer) {
                valueString = df.format(value);
            }
            if (value instanceof Double) {
                df = new DecimalFormat("#.##");
                valueString = df.format(value);
            }
            if (value instanceof Long) {
                valueString = df.format(value);
            }
            if (valueString == null) {
                valueString = value.toString();
            }
            return valueString;
        }
        if ("java.lang.Double".equals(className)) {
            try {
                return Double.parseDouble(value.toString());
            } catch (Exception e) {
                throw new BusinessException(value + ":转换为数字失败");
            }
        }
        if ("java.util.Date".equals(className)) {
            if (value instanceof Date) {
                return value;
            } else if (value instanceof String) {
                return DateUtils.convertText2Date(value.toString());

            }
        }
        return null;
    }

    /*** 执行parse操作
 * @param object 参数
 * @param value 参数
 * @param property 字符串参数
 * @return 返回Object类型的对象
 */
    public static Object parse(Object object, Object value, String property) {
        try {
            Class<?> type = PropertyUtils.getPropertyType(object, property);
            return parse(value, type);
        } catch (NumberFormatException e) {
            throw new BusinessException("列" + property + ":导入属性配置有误");
        } catch (IllegalAccessException e) {
            throw new BusinessException("列" + property + ":导入属性配置有误");
        } catch (InvocationTargetException e) {
            throw new BusinessException("列" + property + ":导入属性配置有误");
        } catch (NoSuchMethodException e) {
            throw new BusinessException("列" + property + ":导入属性配置有误");
        } catch (NullPointerException e) {
            throw new BusinessException("列" + property + ":导入属性配置有误");
        }
    }

    /*** 执行parseBoolean操作
 * @param value 参数
 * @return 返回布尔值结果
 */
    public static Boolean parseBoolean(Object value) {
        String valueString = value.toString();
        if ("1".equals(valueString)) {
            return true;
        }
        if ("1.0".equals(valueString)) {
            return true;
        }
        if ("0".equals(valueString)) {
            return false;
        }
        if ("0.0".equals(valueString)) {
            return false;
        }
        if ("Y".equalsIgnoreCase(valueString)) {
            return true;
        }
        if ("Yes".equalsIgnoreCase(valueString)) {
            return true;
        }
        if ("是".equals(valueString)) {
            return true;
        }
        if ("true".equalsIgnoreCase(valueString)) {
            return true;
        }
        if ("N".equalsIgnoreCase(valueString)) {
            return false;
        }
        if ("NO".equals(valueString)) {
            return false;
        }
        if ("否".equals(valueString)) {
            return false;
        }
        if ("false".equalsIgnoreCase(valueString)) {
            return false;
        }
        if ("".equals(valueString)) {
            return false;
        }
        return Boolean.parseBoolean(value.toString());
    }

    /**
     * 获取所有的filed,父类在后
     *
     * @param c
     * @return
     */
    public static Collection<Field> getAllFileds(Class<?> c) {
        return getAllFileds(c, false);
    }

    /**
     * 获取所有的filed
     *
     * @param c
     * @param supertop 父类字段在前
     * @return
     */
    public static Collection<Field> getAllFileds(Class<?> c, boolean supertop) {
        List<Field> results = new ArrayList<Field>();
        if (supertop) {
            if (c.getSuperclass() != null) {
                results.addAll(getAllFileds(c.getSuperclass()));
            }
        }
        for (Field field : c.getDeclaredFields()) {
            results.add(field);
        }
        if (!supertop) {
            if (c.getSuperclass() != null) {
                results.addAll(getAllFileds(c.getSuperclass()));
            }
        }
        return results;
    }
}