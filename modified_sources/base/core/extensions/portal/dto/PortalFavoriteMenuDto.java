package com.deloitte.tms.base.core.extensions.portal.dto;

import java.io.Serializable;

public class PortalFavoriteMenuDto implements Serializable {
  private String baseMenuFavoriteId;
  private String menuId;
  private Long pos;
  private String groupMenuId;
  private String apptag;
  private String myCaptionLocale;
  private String myCaption;
  private String myCaptionEn;
  private String captionLocale;
  private String caption;
  private String caption2;
  private String caption3;
  private String color;
  private String iconClass;
  private String src;
  private String path;
  private String funcTag;
  private String tag;
  private String unauthFlag;
  private String externalLink;
  private String portalSign;

  /*** 获取MenuId的值
 * @return 返回字符串结果
 */
  public String getMenuId() {
    return menuId;
  }

  /*** 设置MenuId的值
 * @param menuId 唯一标识符字符串
 */
  public void setMenuId(String menuId) {
    this.menuId = menuId;
  }

  /*** 获取Pos的值
 * @return 返回长整数结果
 */
  public Long getPos() {
    return pos;
  }

  /*** 设置Pos的值
 * @param pos 长整数参数
 */
  public void setPos(Long pos) {
    this.pos = pos;
  }

  /*** 获取GroupMenuId的值
 * @return 返回字符串结果
 */
  public String getGroupMenuId() {
    return groupMenuId;
  }

  /*** 设置GroupMenuId的值
 * @param groupMenuId 唯一标识符字符串
 */
  public void setGroupMenuId(String groupMenuId) {
    this.groupMenuId = groupMenuId;
  }

  /*** 获取Apptag的值
 * @return 返回字符串结果
 */
  public String getApptag() {
    return apptag;
  }

  /*** 设置Apptag的值
 * @param apptag 标签
 */
  public void setApptag(String apptag) {
    this.apptag = apptag;
  }

  /*** 获取Caption的值
 * @return 返回字符串结果
 */
  public String getCaption() {
    return caption;
  }

  /*** 设置Caption的值
 * @param caption 字符串参数
 */
  public void setCaption(String caption) {
    this.caption = caption;
  }

  /*** 获取Caption2的值
 * @return 返回字符串结果
 */
  public String getCaption2() {
    return caption2;
  }

  /*** 设置Caption2的值
 * @param caption2 字符串参数
 */
  public void setCaption2(String caption2) {
    this.caption2 = caption2;
  }

  /*** 获取Caption3的值
 * @return 返回字符串结果
 */
  public String getCaption3() {
    return caption3;
  }

  /*** 设置Caption3的值
 * @param caption3 字符串参数
 */
  public void setCaption3(String caption3) {
    this.caption3 = caption3;
  }

  /*** 获取Color的值
 * @return 返回字符串结果
 */
  public String getColor() {
    return color;
  }

  /*** 设置Color的值
 * @param color 字符串参数
 */
  public void setColor(String color) {
    this.color = color;
  }

  /*** 获取IconClass的值
 * @return 返回字符串结果
 */
  public String getIconClass() {
    return iconClass;
  }

  /*** 设置IconClass的值
 * @param iconClass 字符串参数
 */
  public void setIconClass(String iconClass) {
    this.iconClass = iconClass;
  }

  /*** 获取Src的值
 * @return 返回字符串结果
 */
  public String getSrc() {
    return src;
  }

  /*** 设置Src的值
 * @param src 字符串参数
 */
  public void setSrc(String src) {
    this.src = src;
  }

  /*** 获取Path的值
 * @return 返回字符串结果
 */
  public String getPath() {
    return path;
  }

  /*** 设置Path的值
 * @param path 路径信息
 */
  public void setPath(String path) {
    this.path = path;
  }

  /*** 获取FuncTag的值
 * @return 返回字符串结果
 */
  public String getFuncTag() {
    return funcTag;
  }

  /*** 设置FuncTag的值
 * @param funcTag 标签
 */
  public void setFuncTag(String funcTag) {
    this.funcTag = funcTag;
  }

  /*** 获取Tag的值
 * @return 返回字符串结果
 */
  public String getTag() {
    return tag;
  }

  /*** 设置Tag的值
 * @param tag 标签
 */
  public void setTag(String tag) {
    this.tag = tag;
  }

  /*** 获取MyCaption的值
 * @return 返回字符串结果
 */
  public String getMyCaption() {
    return myCaption;
  }

  /*** 设置MyCaption的值
 * @param myCaption 字符串参数
 */
  public void setMyCaption(String myCaption) {
    this.myCaption = myCaption;
  }

  /*** 获取MyCaptionEn的值
 * @return 返回字符串结果
 */
  public String getMyCaptionEn() {
    return myCaptionEn;
  }

  /*** 设置MyCaptionEn的值
 * @param myCaptionEn 字符串参数
 */
  public void setMyCaptionEn(String myCaptionEn) {
    this.myCaptionEn = myCaptionEn;
  }

  /*** 获取MyCaptionLocale的值
 * @return 返回字符串结果
 */
  public String getMyCaptionLocale() {
    return myCaptionLocale;
  }

  /*** 设置MyCaptionLocale的值
 * @param myCaptionLocale 字符串参数
 */
  public void setMyCaptionLocale(String myCaptionLocale) {
    this.myCaptionLocale = myCaptionLocale;
  }

  /*** 获取CaptionLocale的值
 * @return 返回字符串结果
 */
  public String getCaptionLocale() {
    return captionLocale;
  }

  /*** 设置CaptionLocale的值
 * @param captionLocale 字符串参数
 */
  public void setCaptionLocale(String captionLocale) {
    this.captionLocale = captionLocale;
  }

  /*** 获取UnauthFlag的值
 * @return 返回字符串结果
 */
  public String getUnauthFlag() {
    return unauthFlag;
  }

  /*** 设置UnauthFlag的值
 * @param unauthFlag 标志位
 */
  public void setUnauthFlag(String unauthFlag) {
    this.unauthFlag = unauthFlag;
  }

  /*** 获取ExternalLink的值
 * @return 返回字符串结果
 */
  public String getExternalLink() {
    return externalLink;
  }

  /*** 设置ExternalLink的值
 * @param externalLink 字符串参数
 */
  public void setExternalLink(String externalLink) {
    this.externalLink = externalLink;
  }

  /*** 获取BaseMenuFavoriteId的值
 * @return 返回字符串结果
 */
  public String getBaseMenuFavoriteId() {
    return baseMenuFavoriteId;
  }

  /*** 设置BaseMenuFavoriteId的值
 * @param baseMenuFavoriteId 唯一标识符字符串
 */
  public void setBaseMenuFavoriteId(String baseMenuFavoriteId) {
    this.baseMenuFavoriteId = baseMenuFavoriteId;
  }

  /*** 获取PortalSign的值
 * @return 返回字符串结果
 */
  public String getPortalSign() {
    return portalSign;
  }

  /*** 设置PortalSign的值
 * @param portalSign 字符串参数
 */
  public void setPortalSign(String portalSign) {
    this.portalSign = portalSign;
  }
}
