package com.deloitte.tms.base.core.util;

import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Created by breeze on 2022/2/23.
 */
public class DateHelper {

    /*** 执行parse操作
 * @param strTimeString 时间戳
 * @return 返回Date类型的对象
 * @throws ParseException 当发生Parse相关错误时抛出
 * @throws Exception 当发生相关错误时抛出
 */
    public static Date parse(String strTimeString) throws ParseException, Exception {
        return parse(strTimeString, (TimeZone)null);
    }

    /*** 执行parse操作
 * @param strTimeString 时间戳
 * @param timeZone 时间戳
 * @return 返回Date类型的对象
 * @throws ParseException 当发生Parse相关错误时抛出
 * @throws Exception 当发生相关错误时抛出
 */
    public static Date parse(String strTimeString, TimeZone timeZone) throws ParseException, Exception {
        strTimeString = strTimeString.trim();
        if(StringUtils.isEmpty(strTimeString)) {
            throw new Exception("unknown date(time) string");
        } else {
            String[] strPart;
            if(strTimeString.indexOf("Z") != -1) {
                strPart = strTimeString.split("[Z]");
                if(strPart.length >= 1) {
                    strTimeString = strPart[0];
                }

                if(strPart.length >= 2 && timeZone == null && !StringUtils.isEmpty(strPart[1])) {
                    timeZone = TimeZone.getTimeZone(strPart[1]);
                }
            }

            strPart = null;
            if(strTimeString.indexOf("T") != -1) {
                strPart = strTimeString.split("[T]");
            } else {
                strPart = strTimeString.split(" ");
            }

            if(strPart.length == 2) {
                String strDate = "";
                String strTime = "";
                if(strPart[0].indexOf(":") != -1) {
                    strTime = strPart[0];
                    strDate = strPart[1];
                } else {
                    strTime = strPart[1];
                    strDate = strPart[0];
                }

                strDate = strDate.trim();
                strTime = strTime.trim();
                strDate = getFormatDateString(strDate);
                strTime = getFormatTimeString(strTime);
                DateFormat dtFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                if(timeZone != null) {
                    dtFormat.setTimeZone(timeZone);
                }

                return dtFormat.parse(strDate + " " + strTime);
            } else {
                SimpleDateFormat dtFormat;
                if(strTimeString.indexOf(":") != -1) {
                    strTimeString = getFormatTimeString(strTimeString);
                    dtFormat = new SimpleDateFormat("HH:mm:ss");
                    if(timeZone != null) {
                        dtFormat.setTimeZone(timeZone);
                    }

                    return dtFormat.parse(strTimeString);
                } else {
                    strTimeString = getFormatDateString(strTimeString);
                    dtFormat = new SimpleDateFormat("yyyy-MM-dd");
                    if(timeZone != null) {
                        dtFormat.setTimeZone(timeZone);
                    }

                    return dtFormat.parse(strTimeString);
                }
            }
        }
    }

    private static String getFormatTimeString(String strOrigin) {
        int nDotPos = strOrigin.indexOf(".");
        if(nDotPos != -1) {
            strOrigin = strOrigin.substring(0, nDotPos);
        }

        Object[] Time = new Object[]{Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(0)};
        String[] timepart = strOrigin.split(":");
        int nTimePartLength = timepart.length;
        if(nTimePartLength > 3) {
            nTimePartLength = 3;
        }

        for(int i = 0; i < nTimePartLength; ++i) {
            Time[i] = Integer.valueOf(Integer.parseInt(timepart[i]));
        }

        return String.format("%1$02d:%2$02d:%3$02d", Time);
    }

    private static String getFormatDateString(String strOrigin) throws Exception {
        return getFormatDateString(strOrigin, true);
    }

    private static String getFormatDateString(String strOrigin, boolean bAdv) throws Exception {
        Object[] Date = new Object[]{Integer.valueOf(1970), Integer.valueOf(1), Integer.valueOf(1)};
        String[] datePart;
        if(strOrigin.indexOf("-") != -1) {
            datePart = strOrigin.split("-");
            if(datePart.length >= 1) {
                Date[0] = Integer.valueOf(Integer.parseInt(datePart[0]));
            }

            if(datePart.length >= 2) {
                Date[1] = Integer.valueOf(Integer.parseInt(datePart[1]));
            }

            if(datePart.length >= 3) {
                Date[2] = Integer.valueOf(Integer.parseInt(datePart[2]));
            }
        } else {
            if(strOrigin.indexOf("/") == -1) {
                if(bAdv) {
                    strOrigin = strOrigin.replace(".", "-");
                    strOrigin = strOrigin.replace("日", "");
                    strOrigin = strOrigin.replace("天", "");
                    strOrigin = strOrigin.replace("年", "-");
                    strOrigin = strOrigin.replace("月", "-");
                    return getFormatDateString(strOrigin, false);
                }

                throw new Exception(String.format("无法识别的时间字符串,%1$s", strOrigin));
            }

            datePart = strOrigin.split("/");
            if(datePart.length >= 1) {
                Date[1] = Integer.valueOf(Integer.parseInt(datePart[0]));
            }

            if(datePart.length >= 2) {
                Date[2] = Integer.valueOf(Integer.parseInt(datePart[1]));
            }

            if(datePart.length >= 3) {
                Date[0] = Integer.valueOf(Integer.parseInt(datePart[2]));
            }
        }

        return String.format("%1$04d-%2$02d-%3$02d", Date);
    }
}
