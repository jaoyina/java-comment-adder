package com.deloitte.tms.base.core.extensions.portal.dto;

import java.io.Serializable;

public class PortalImageDto implements Serializable {
    private String loginbackgrd;
    private String loginlogo;
    private String loginsysname;
    private String companyLogo;
    private String portalBasePic;

    /*** 获取PortalBasePic的值
 * @return 返回字符串结果
 */
    public String getPortalBasePic() {
        return portalBasePic;
    }

    /*** 设置PortalBasePic的值
 * @param portalBasePic 字符串参数
 */
    public void setPortalBasePic(String portalBasePic) {
        this.portalBasePic = portalBasePic;
    }

    /*** 获取Loginbackgrd的值
 * @return 返回字符串结果
 */
    public String getLoginbackgrd() {
        return loginbackgrd;
    }

    /*** 设置Loginbackgrd的值
 * @param loginbackgrd 字符串参数
 */
    public void setLoginbackgrd(String loginbackgrd) {
        this.loginbackgrd = loginbackgrd;
    }

    /*** 获取Loginlogo的值
 * @return 返回字符串结果
 */
    public String getLoginlogo() {
        return loginlogo;
    }

    /*** 设置Loginlogo的值
 * @param loginlogo 字符串参数
 */
    public void setLoginlogo(String loginlogo) {
        this.loginlogo = loginlogo;
    }

    /*** 获取Loginsysname的值
 * @return 返回字符串结果
 */
    public String getLoginsysname() {
        return loginsysname;
    }

    /*** 设置Loginsysname的值
 * @param loginsysname 名称
 */
    public void setLoginsysname(String loginsysname) {
        this.loginsysname = loginsysname;
    }

    /*** 获取CompanyLogo的值
 * @return 返回字符串结果
 */
    public String getCompanyLogo() {
        return companyLogo;
    }

    /*** 设置CompanyLogo的值
 * @param companyLogo 字符串参数
 */
    public void setCompanyLogo(String companyLogo) {
        this.companyLogo = companyLogo;
    }
}
