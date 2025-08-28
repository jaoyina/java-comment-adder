/**
  * Copyright 2025 bejson.com 
  */
package com.deloitte.tms.base.core.extensions.sanhua.entity;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.extensions.rule.utils.DateUtils;
import com.deloitte.tms.core.util.string.StringUtil;
public class MdmTaxPayerReq {

    private String mdmCode;
    private String mdmName;
    private String companyAbbreviation;
    private String country;
    private String registrationAuthority;
    private String registeredCapital;
    private String registeredAddress;
    private String dateOfEstablishment;
    private String periodOfBusiness;
    private String scopeOfBusiness;
    private String legalRepresentative;
    private List<String> theUnitToWhichItBelongs;
    private String other;
    private String location;
    private String ENABLE_STATUS;
    /*** 设置MdmCode的值
 * @param mdmCode 代码
 */
    public void setMdmCode(String mdmCode) {
         this.mdmCode = mdmCode;
     }
     /*** 获取MdmCode的值
 * @return 返回字符串结果
 */
     public String getMdmCode() {
         return mdmCode;
     }

    /*** 设置MdmName的值
 * @param mdmName 名称
 */
    public void setMdmName(String mdmName) {
         this.mdmName = mdmName;
     }
     /*** 获取MdmName的值
 * @return 返回字符串结果
 */
     public String getMdmName() {
         return mdmName;
     }

    /*** 设置CompanyAbbreviation的值
 * @param companyAbbreviation 字符串参数
 */
    public void setCompanyAbbreviation(String companyAbbreviation) {
         this.companyAbbreviation = companyAbbreviation;
     }
     /*** 获取CompanyAbbreviation的值
 * @return 返回字符串结果
 */
     public String getCompanyAbbreviation() {
         return companyAbbreviation;
     }

    /*** 设置Country的值
 * @param country 数量
 */
    public void setCountry(String country) {
         this.country = country;
     }
     /*** 获取Country的值
 * @return 返回字符串结果
 */
     public String getCountry() {
         return country;
     }

    /*** 设置RegistrationAuthority的值
 * @param registrationAuthority 字符串参数
 */
    public void setRegistrationAuthority(String registrationAuthority) {
         this.registrationAuthority = registrationAuthority;
     }
     /*** 获取RegistrationAuthority的值
 * @return 返回字符串结果
 */
     public String getRegistrationAuthority() {
         return registrationAuthority;
     }

    /*** 设置RegisteredCapital的值
 * @param registeredCapital 字符串参数
 */
    public void setRegisteredCapital(String registeredCapital) {
         this.registeredCapital = registeredCapital;
     }
     /*** 获取RegisteredCapital的值
 * @return 返回字符串结果
 */
     public String getRegisteredCapital() {
         return registeredCapital;
     }

    /*** 设置RegisteredAddress的值
 * @param registeredAddress 字符串参数
 */
    public void setRegisteredAddress(String registeredAddress) {
         this.registeredAddress = registeredAddress;
     }
     /*** 获取RegisteredAddress的值
 * @return 返回字符串结果
 */
     public String getRegisteredAddress() {
         return registeredAddress;
     }

    /*** 设置DateOfEstablishment的值
 * @param dateOfEstablishment 日期时间
 */
    public void setDateOfEstablishment(String dateOfEstablishment) {
         this.dateOfEstablishment = dateOfEstablishment;
     }
     /*** 获取DateOfEstablishment的值
 * @return 返回字符串结果
 */
     public String getDateOfEstablishment() {
         return dateOfEstablishment;
     }

    /*** 设置PeriodOfBusiness的值
 * @param periodOfBusiness 字符串参数
 */
    public void setPeriodOfBusiness(String periodOfBusiness) {
         this.periodOfBusiness = periodOfBusiness;
     }
     /*** 获取PeriodOfBusiness的值
 * @return 返回字符串结果
 */
     public String getPeriodOfBusiness() {
         return periodOfBusiness;
     }

    /*** 设置ScopeOfBusiness的值
 * @param scopeOfBusiness 字符串参数
 */
    public void setScopeOfBusiness(String scopeOfBusiness) {
         this.scopeOfBusiness = scopeOfBusiness;
     }
     /*** 获取ScopeOfBusiness的值
 * @return 返回字符串结果
 */
     public String getScopeOfBusiness() {
         return scopeOfBusiness;
     }

    /*** 设置LegalRepresentative的值
 * @param legalRepresentative 字符串参数
 */
    public void setLegalRepresentative(String legalRepresentative) {
         this.legalRepresentative = legalRepresentative;
     }
     /*** 获取LegalRepresentative的值
 * @return 返回字符串结果
 */
     public String getLegalRepresentative() {
         return legalRepresentative;
     }

    /*** 设置TheUnitToWhichItBelongs的值
 * @param theUnitToWhichItBelongs 参数
 */
    public void setTheUnitToWhichItBelongs(List<String> theUnitToWhichItBelongs) {
         this.theUnitToWhichItBelongs = theUnitToWhichItBelongs;
     }
     /*** 获取TheUnitToWhichItBelongs的值
 * @return 返回List<String>类型的列表
 */
     public List<String> getTheUnitToWhichItBelongs() {
         return theUnitToWhichItBelongs;
     }

    /*** 设置Other的值
 * @param other 字符串参数
 */
    public void setOther(String other) {
         this.other = other;
     }
     /*** 获取Other的值
 * @return 返回字符串结果
 */
     public String getOther() {
         return other;
     }

    /*** 设置Location的值
 * @param location 字符串参数
 */
    public void setLocation(String location) {
         this.location = location;
     }
     /*** 获取Location的值
 * @return 返回字符串结果
 */
     public String getLocation() {
         return location;
     }
    /*** 设置ENABLE_STATUS的值
 * @param ENABLE_STATUS 字符串参数
 */
    public void setENABLE_STATUS(String ENABLE_STATUS) {
         this.ENABLE_STATUS = ENABLE_STATUS;
     }
     /*** 获取ENABLE_STATUS的值
 * @return 返回字符串结果
 */
     public String getENABLE_STATUS() {
         return ENABLE_STATUS;
     }
  /*** 执行coverToBaseTaxPayer操作
 * @param req 参数
 * @return 返回BaseTaxPayerDTO类型的对象
 */
  public static  BaseTaxPayerDTO coverToBaseTaxPayer(MdmTaxPayerReq req) {
	  BaseTaxPayerDTO baseTaxPayer = new BaseTaxPayerDTO();
	  baseTaxPayer.setTaxPayerCode(req.getMdmCode());
	  baseTaxPayer.setBase_tax_payername(req.getMdmName());
	  baseTaxPayer.setStartDate(StringUtil.isEmpty(req.getDateOfEstablishment())?null:new  Timestamp(com.deloitte.tms.core.util.date.DateUtils.parseDate(req.getDateOfEstablishment()).getTime()));
	  baseTaxPayer.setEndDate(StringUtil.isEmpty(req.getPeriodOfBusiness())?null:new  Timestamp(com.deloitte.tms.core.util.date.DateUtils.parseDate(req.getPeriodOfBusiness()).getTime()));
	  baseTaxPayer.setBizRegAuthority(req.getRegistrationAuthority());
	  baseTaxPayer.setRegistrationCapital(StringToBig(req.getRegisteredCapital()));
	  baseTaxPayer.setBusinessScopeId(req.getScopeOfBusiness());
	  baseTaxPayer.setRegisteredCountry(req.getCountry());
	  baseTaxPayer.setRegistrationContactAddr(req.getRegisteredAddress());
	  return baseTaxPayer;
	  
  }
  static BigDecimal  StringToBig(String value){
	 if(StringUtil.isEmpty(value)) {
		 return null;
	 }
	return BigDecimal.valueOf(Double.parseDouble(value));
 }
}