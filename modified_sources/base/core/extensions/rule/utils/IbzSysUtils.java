package com.deloitte.tms.base.core.extensions.rule.utils;

import com.deloitte.tms.core.session.ServiceContext;
import net.ibizsys.runtime.security.UserContext;

import java.util.Locale;

/**
 * Created by breeze on 2022/7/5.
 */
public class IbzSysUtils {

    /**
     * @param locale     if(locale=null)(locale= USRWebContext.getLocale());
     * @param msgCode
     * @param defaultMsg
     * @return
     */
    public static String getLocaleMsg(Locale locale, String msgCode, String defaultMsg, Object... obj) {
        StringBuilder msg = new StringBuilder();
        if (msgCode == null) {
            msg.append(String.format(defaultMsg, obj));
        } else {
//            if (locale != null) {
//                String strValue = ((USRWebContext) USRWebContext.getCurrent()).getWebApplicationContext()
//                        .getMessage(msgCode, obj, String.format(defaultMsg, obj), locale);
//                if (!StringUtils.isEmpty(strValue))
//                    msg.append(strValue);
//            } else {
            msg.append(UserContext.getCurrent().getLocalization(msgCode, obj, String.format(defaultMsg, obj)));
//            }
        }
        return msg.toString();
    }

    /*** 判断English是否为真
 * @return 返回布尔值结果
 */
    public static boolean isEnglish() {
        return Locale.ENGLISH.getLanguage().equals(ServiceContext.getLocale().getLanguage());
    }

    /*** 判断TraditionalChinese是否为真
 * @return 返回布尔值结果
 */
    public static boolean isTraditionalChinese() {
        return Locale.TRADITIONAL_CHINESE.equals(ServiceContext.getLocale());
    }
}
