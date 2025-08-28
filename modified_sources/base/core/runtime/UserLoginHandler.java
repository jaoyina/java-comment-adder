package com.deloitte.tms.base.core.runtime;

import org.springframework.stereotype.Component;

import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.context.handler.IUserLoginHandler;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.session.UserInfo;
import com.deloitte.tms.core.util.security.SecurityUtil;

import net.ibizsys.runtime.util.KeyValueUtils;

@Component("UserLoginHandler")
public class UserLoginHandler implements IUserLoginHandler {
    /*** 执行verifyUserPwd操作
 * @param userinfo 信息
 * @param inputmima 字符串参数
 * @param existmima 字符串参数
 * @return 返回布尔值结果
 */
    public boolean verifyUserPwd(UserInfo userinfo, String inputmima, String existmima){
        String jiamimethod = CoreContextUtil.getContextProperty("login.encryption.method");
        if("AES128".equals(jiamimethod)) {
        	boolean isNationalSecretAlgorithmEnabled=ServiceContext.isNationalSecretAlgorithmEnabled();;
			ServiceContext.setNationalSecretAlgorithmEnabled(false);
            String decryptmima = SecurityUtil.decryptAES128(inputmima);
            String encryptmima = SecurityUtil.hexPasswordSHA256MD5(
                    KeyValueUtils.genUniqueId(userinfo.getUsername().toLowerCase(), decryptmima));
            ServiceContext.setNationalSecretAlgorithmEnabled(isNationalSecretAlgorithmEnabled);
            return existmima.equals(encryptmima);
        } else if("SM4".equals(jiamimethod)) {
            String decryptmima = SecurityUtil.decrypt128SM4(inputmima);
            String encryptmima = SecurityUtil.hexPasswordSHA256MD5(
                    KeyValueUtils.genUniqueId(userinfo.getUsername().toLowerCase(), decryptmima));
            return existmima.equals(encryptmima);
        } else{
            String strPassword2 = SecurityUtil.hexPasswordSHA256MD5(inputmima);
            return strPassword2.equals(existmima);
        }
    }
}