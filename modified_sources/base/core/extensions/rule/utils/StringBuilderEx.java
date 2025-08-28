package com.deloitte.tms.base.core.extensions.rule.utils;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Created by breeze on 2022/5/7.
 */
public class StringBuilderEx {
    protected Writer writer = null;

    public StringBuilderEx() {
        this.reset();
    }

    public StringBuilderEx(Writer writer) {
        if(this.writer != null) {
            this.writer = null;
        }
        this.writer = writer;
    }

    /*** 重置相关状态或数据
 */
    public void reset() {
        if(this.writer != null) {
            this.writer = null;
        }
        this.writer = new StringWriter();
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 */
    public void append(String strFormat) {
        try {
            this.writer.write(strFormat);
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行appendEx操作
 * @param strFormat 字符串参数
 */
    public void appendEx(String strFormat) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{""}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 */
    public void append(String strFormat, Object obj1) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 */
    public void append(String strFormat, Object obj1, Object obj2) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 * @param obj7 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6, obj7}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 * @param obj7 参数
 * @param obj8 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7, Object obj8) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6, obj7, obj8}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 * @param obj7 参数
 * @param obj8 参数
 * @param obj9 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7, Object obj8, Object obj9) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6, obj7, obj8, obj9}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 * @param obj7 参数
 * @param obj8 参数
 * @param obj9 参数
 * @param obj10 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7, Object obj8, Object obj9, Object obj10) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6, obj7, obj8, obj9, obj10}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 * @param obj7 参数
 * @param obj8 参数
 * @param obj9 参数
 * @param obj10 参数
 * @param obj11 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7, Object obj8, Object obj9, Object obj10, Object obj11) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6, obj7, obj8, obj9, obj10, obj11}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param obj1 参数
 * @param obj2 参数
 * @param obj3 参数
 * @param obj4 参数
 * @param obj5 参数
 * @param obj6 参数
 * @param obj7 参数
 * @param obj8 参数
 * @param obj9 参数
 * @param obj10 参数
 * @param obj11 参数
 * @param obj12 参数
 */
    public void append(String strFormat, Object obj1, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7, Object obj8, Object obj9, Object obj10, Object obj11, Object obj12) {
        try {
            this.writer.write(String.format(strFormat, new Object[]{obj1, obj2, obj3, obj4, obj5, obj6, obj7, obj8, obj9, obj10, obj11, obj12}));
            this.writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行append操作
 * @param strFormat 字符串参数
 * @param arrList 列表数据
 */
    public void append(String strFormat, Object[] arrList) {
        try {
            int nArrCount = arrList.length;
            switch(nArrCount) {
                case 0:
                    this.writer.write(strFormat);
                    break;
                case 1:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0]}));
                    break;
                case 2:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1]}));
                    break;
                case 3:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2]}));
                    break;
                case 4:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3]}));
                    break;
                case 5:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3], arrList[4]}));
                    break;
                case 6:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3], arrList[4], arrList[5]}));
                    break;
                case 7:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3], arrList[4], arrList[5], arrList[6]}));
                    break;
                case 8:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3], arrList[4], arrList[5], arrList[6], arrList[7]}));
                    break;
                case 9:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3], arrList[4], arrList[5], arrList[6], arrList[7], arrList[8]}));
                    break;
                case 10:
                    this.writer.write(String.format(strFormat, new Object[]{arrList[0], arrList[1], arrList[2], arrList[3], arrList[4], arrList[5], arrList[6], arrList[7], arrList[8], arrList[9]}));
                    break;
                default:
                    this.writer.write(strFormat);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*** 执行toString操作
 * @return 返回字符串结果
 */
    public String toString() {
        return this.writer.toString();
    }

    /*** 获取Writer的值
 * @return 返回Writer类型的对象
 */
    public Writer getWriter() {
        return this.writer;
    }
}