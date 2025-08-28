package com.deloitte.tms.base.core.extensions.rule.core;

import com.baomidou.mybatisplus.annotation.TableField;

import javax.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class BaseExternalMDEntity extends BaseEntity {
    
    @TableField(value="ORGSECTOR_CODE_DATA")
    @ModelProperty(comment = "数据所属组织部门编码(数据权限)")
    public String orgSectorCode4Data;
    
    @TableField(value="ORGSECTOR_ID_DATA")
    @ModelProperty(comment = "数据所属部门ID(数据权限)")
    public String orgSectorID4Data;
    
    @TableField(value="ORG_CODE_DATA")
    @ModelProperty(comment = "组织编号")
    public String orgCodeData;
    
    @TableField(value="ORG_ID_DATA")
    @ModelProperty(comment = "组织机构标识")
    public String orgIdData;

	/*** 获取OrgSectorCode4Data的值
 * @return 返回字符串结果
 */
	public String getOrgSectorCode4Data() {
		return orgSectorCode4Data;
	}

	/*** 设置OrgSectorCode4Data的值
 * @param orgSectorCode4Data 数据内容
 */
	public void setOrgSectorCode4Data(String orgSectorCode4Data) {
		this.orgSectorCode4Data = orgSectorCode4Data;
	}

	/*** 获取OrgSectorID4Data的值
 * @return 返回字符串结果
 */
	public String getOrgSectorID4Data() {
		return orgSectorID4Data;
	}

	/*** 设置OrgSectorID4Data的值
 * @param orgSectorID4Data 唯一标识符字符串
 */
	public void setOrgSectorID4Data(String orgSectorID4Data) {
		this.orgSectorID4Data = orgSectorID4Data;
	}

	/*** 获取OrgCodeData的值
 * @return 返回字符串结果
 */
	public String getOrgCodeData() {
		return orgCodeData;
	}

	/*** 设置OrgCodeData的值
 * @param orgCodeData 数据内容
 */
	public void setOrgCodeData(String orgCodeData) {
		this.orgCodeData = orgCodeData;
	}

	/*** 获取OrgIdData的值
 * @return 返回字符串结果
 */
	public String getOrgIdData() {
		return orgIdData;
	}

	/*** 设置OrgIdData的值
 * @param orgIdData 唯一标识符字符串
 */
	public void setOrgIdData(String orgIdData) {
		this.orgIdData = orgIdData;
	}

}
