package com.deloitte.tms.base.core.service.dto;

import java.math.BigDecimal;
import java.util.List;

public class ReportInfoDTO {

	private String rptDate;
	private String rptCode;
	/*** 获取RptCode的值
 * @return 返回字符串结果
 */
	public String getRptCode() {
		return rptCode;
	}

	/*** 设置RptCode的值
 * @param rptCode 代码
 */
	public void setRptCode(String rptCode) {
		this.rptCode = rptCode;
	}

	private String templateId;
	private String templateName;
	private List<FileObjDTO> files;
	private String rptId;
	private String templateCode;
	private String description;
	private BigDecimal version;
	private String templateType;
	private String taxType;
	private String filingType;
	private String rptType;
	private String taxPayerId;
	private String funcType;
	private String orgId;

	/*** 获取OrgId的值
 * @return 返回字符串结果
 */
	public String getOrgId() {
		return orgId;
	}

	/*** 设置OrgId的值
 * @param orgId 唯一标识符字符串
 */
	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}

	/*** 获取FuncType的值
 * @return 返回字符串结果
 */
	public String getFuncType() {
		return funcType;
	}

	/*** 设置FuncType的值
 * @param funcType 类型
 */
	public void setFuncType(String funcType) {
		this.funcType = funcType;
	}

	/*** 获取TemplateId的值
 * @return 返回字符串结果
 */
	public String getTemplateId() {
		return templateId;
	}

	/*** 设置TemplateId的值
 * @param templateId 唯一标识符字符串
 */
	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	/*** 获取TemplateName的值
 * @return 返回字符串结果
 */
	public String getTemplateName() {
		return templateName;
	}

	/*** 设置TemplateName的值
 * @param templateName 名称
 */
	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	/*** 获取RptId的值
 * @return 返回字符串结果
 */
	public String getRptId() {
		return rptId;
	}

	/*** 设置RptId的值
 * @param rptId 唯一标识符字符串
 */
	public void setRptId(String rptId) {
		this.rptId = rptId;
	}

	/*** 获取Files的值
 * @return 返回List<FileObjDTO>类型的列表
 */
	public List<FileObjDTO> getFiles() {
		return files;
	}

	/*** 设置Files的值
 * @param files 文件对象
 */
	public void setFiles(List<FileObjDTO> files) {
		this.files = files;
	}

	/*** 获取TemplateCode的值
 * @return 返回字符串结果
 */
	public String getTemplateCode() {
		return templateCode;
	}

	/*** 设置TemplateCode的值
 * @param templateCode 代码
 */
	public void setTemplateCode(String templateCode) {
		this.templateCode = templateCode;
	}

	/*** 获取Description的值
 * @return 返回字符串结果
 */
	public String getDescription() {
		return description;
	}

	/*** 设置Description的值
 * @param description 描述信息
 */
	public void setDescription(String description) {
		this.description = description;
	}

	/*** 获取Version的值
 * @return 返回BigDecimal类型的对象
 */
	public BigDecimal getVersion() {
		return version;
	}

	/*** 设置Version的值
 * @param version 参数
 */
	public void setVersion(BigDecimal version) {
		this.version = version;
	}

	/*** 获取TemplateType的值
 * @return 返回字符串结果
 */
	public String getTemplateType() {
		return templateType;
	}

	/*** 设置TemplateType的值
 * @param templateType 类型
 */
	public void setTemplateType(String templateType) {
		this.templateType = templateType;
	}

	/*** 获取RptDate的值
 * @return 返回字符串结果
 */
	public String getRptDate() {
		return rptDate;
	}

	/*** 设置RptDate的值
 * @param rptDate 日期时间
 */
	public void setRptDate(String rptDate) {
		this.rptDate = rptDate;
	}

	/*** 获取TaxType的值
 * @return 返回字符串结果
 */
	public String getTaxType() {
		return taxType;
	}

	/*** 设置TaxType的值
 * @param taxType 类型
 */
	public void setTaxType(String taxType) {
		this.taxType = taxType;
	}

	/*** 获取FilingType的值
 * @return 返回字符串结果
 */
	public String getFilingType() {
		return filingType;
	}

	/*** 设置FilingType的值
 * @param filingType 类型
 */
	public void setFilingType(String filingType) {
		this.filingType = filingType;
	}

	/*** 获取RptType的值
 * @return 返回字符串结果
 */
	public String getRptType() {
		return rptType;
	}

	/*** 设置RptType的值
 * @param rptType 类型
 */
	public void setRptType(String rptType) {
		this.rptType = rptType;
	}

	/*** 获取TaxPayerId的值
 * @return 返回字符串结果
 */
	public String getTaxPayerId() {
		return taxPayerId;
	}

	/*** 设置TaxPayerId的值
 * @param taxPayerId 唯一标识符字符串
 */
	public void setTaxPayerId(String taxPayerId) {
		this.taxPayerId = taxPayerId;
	}
}