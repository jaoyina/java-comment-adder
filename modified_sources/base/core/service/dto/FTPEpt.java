package com.deloitte.tms.base.core.service.dto;


import com.deloitte.tms.base.core.util.CamelComponent;
import com.deloitte.tms.base.core.util.CamelConstant;
import com.deloitte.tms.base.core.util.CamelUtils;
import io.netty.util.internal.StringUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class FTPEpt extends EndPointDef {

	public FTPEpt() {
		super();
		setEptType(EndPointType.FTP.getEptType());
	}

	private String ftpId;
	private String ftpName;
	private String ftpProtocol;
	private String ftpIp;
	private String ftpPort;
	private String ftpUser;
	private String ftpPsw;
	private String folderPath;

	/*** 获取FtpId的值
 * @return 返回字符串结果
 */
	public String getFtpId() {
		return ftpId;
	}
	/*** 设置FtpId的值
 * @param ftpId 唯一标识符字符串
 */
	public void setFtpId(String ftpId) {
		this.ftpId = ftpId;
	}
	/*** 获取FtpName的值
 * @return 返回字符串结果
 */
	public String getFtpName() {
		return ftpName;
	}
	/*** 设置FtpName的值
 * @param ftpName 名称
 */
	public void setFtpName(String ftpName) {
		this.ftpName = ftpName;
	}
	/*** 获取FtpProtocol的值
 * @return 返回字符串结果
 */
	public String getFtpProtocol() {
		return ftpProtocol;
	}
	/*** 设置FtpProtocol的值
 * @param ftpProtocol 字符串参数
 */
	public void setFtpProtocol(String ftpProtocol) {
		this.ftpProtocol = ftpProtocol;
	}
	/*** 获取FtpUser的值
 * @return 返回字符串结果
 */
	public String getFtpUser() {
		return ftpUser;
	}
	/*** 设置FtpUser的值
 * @param ftpUser 用户对象
 */
	public void setFtpUser(String ftpUser) {
		this.ftpUser = ftpUser;
	}
	/*** 获取FtpPsw的值
 * @return 返回字符串结果
 */
	public String getFtpPsw() {
		return ftpPsw;
	}
	/*** 设置FtpPsw的值
 * @param ftpPsw 字符串参数
 */
	public void setFtpPsw(String ftpPsw) {
		this.ftpPsw = ftpPsw;
	}
	/*** 获取FolderPath的值
 * @return 返回字符串结果
 */
	public String getFolderPath() {
		return folderPath;
	}
	/*** 设置FolderPath的值
 * @param folderPath 路径信息
 */
	public void setFolderPath(String folderPath) {
		this.folderPath = folderPath;
	}
	/*** 获取FtpIp的值
 * @return 返回字符串结果
 */
	public String getFtpIp() {
		return ftpIp;
	}
	/*** 设置FtpIp的值
 * @param ftpIp 字符串参数
 */
	public void setFtpIp(String ftpIp) {
		this.ftpIp = ftpIp;
	}
	/*** 获取FtpPort的值
 * @return 返回字符串结果
 */
	public String getFtpPort() {
		return ftpPort;
	}
	/*** 设置FtpPort的值
 * @param ftpPort 字符串参数
 */
	public void setFtpPort(String ftpPort) {
		this.ftpPort = ftpPort;
	}

	/*** 获取EndPointExp的值
 * @return 返回List<String>类型的列表
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public List<String> getEndPointExp() throws Exception {
		StringBuilder expression = new StringBuilder();

		//协议
		expression.append(ftpProtocol.toLowerCase());
		expression.append(CamelConstant.COLON.getValue());
		expression.append(CamelConstant.DOUBLE_SLASH.getValue());

		//认证
		if(!StringUtil.isNullOrEmpty(ftpUser)){
			expression.append(ftpUser).append(CamelConstant.AT.getValue());
		}

		//地址
		expression.append(ftpIp);
		expression.append(CamelConstant.COLON.getValue());
		expression.append(ftpPort);

		//目录
//		expression.append(CamelConstant.SLASH.getValue());
		expression.append(CamelUtils.replacePathBackslashWithSlash(folderPath));

		//参数
		expression.append(CamelConstant.QUESTION.getValue());
		expression.append("noop=true");

		//因为实际运行的时候是依靠LTS控制扫描的间隔时间，所以这里的delay间隔时间只要比LTS设置的间隔时间长就行了。（这里设置的是365天）
		expression.append(CamelConstant.LOGIC_AND.getValue());
		expression.append("delay=31536000000");

		expression.append(CamelConstant.LOGIC_AND.getValue());
		expression.append("binary=true");

		expression.append(CamelConstant.LOGIC_AND.getValue());
		expression.append("ftpClient.controlEncoding=utf-8");

		expression.append(CamelConstant.LOGIC_AND.getValue());
		expression.append("sortBy=file:onlyname");

		if(!org.h2.util.StringUtils.isNullOrEmpty(ftpPsw)){
			expression.append(CamelConstant.LOGIC_AND.getValue());
			expression.append("password");
			expression.append(CamelConstant.EQUAL.getValue());
			expression.append(ftpPsw);
		}

		List<String> exps = new ArrayList<String>();
		exps.add(expression.toString());

		return exps;
	}

	/*** 获取EndPointSubRouteKey的值
 * @return 返回字符串结果
 */
	@Override
	public String getEndPointSubRouteKey() {
		return CamelComponent.DIRECT.getValue() + getEndPointSubRouteKeyOnly();
	}

	/*** 获取EndPointSubRouteKeyOnly的值
 * @return 返回字符串结果
 */
	@Override
	public String getEndPointSubRouteKeyOnly() {
		return EndPointType.FTP.getEptType()
				+ CamelConstant.END_POINT_KEY_SPLITER.getValue()
				+ ftpId
				+ CamelConstant.END_POINT_KEY_SPLITER.getValue()
				+ CamelUtils.replacePathCharWithUnderline(folderPath);
	}

	/*** 获取RealFolderPath的值
 * @return 返回List<String>类型的列表
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public List<String> getRealFolderPath() throws Exception {
		StringBuilder rp = new StringBuilder();

		//协议
		rp.append(ftpProtocol.toLowerCase());
		rp.append(CamelConstant.COLON.getValue());
		rp.append(CamelConstant.DOUBLE_SLASH.getValue());

		//地址
		rp.append(ftpIp);
		rp.append(CamelConstant.COLON.getValue());
		rp.append(ftpPort);

		//目录
//		rp.append(CamelConstant.SLASH.getValue());
		rp.append(CamelUtils.replacePathBackslashWithSlash(folderPath));

		List<String> rps = new ArrayList<String>();
		rps.add(rp.toString());

		return rps;
	}

	/*** 执行isSameAs操作
 * @param another 参数
 * @return 返回布尔值结果
 */
	@Override
	public boolean isSameAs(EndPointDef another) {

		if(!another.isFtpType()){
			return false;
		}

		FTPEpt anotherEpt = (FTPEpt)another;

		if(StringUtils.compare(ftpId, anotherEpt.getFtpId(), false) != 0){
			return false;
		}

		if(StringUtils.compare(ftpProtocol, anotherEpt.getFtpProtocol(), false) != 0){
			return false;
		}

		if(StringUtils.compare(ftpIp, anotherEpt.getFtpIp(), false) != 0){
			return false;
		}

		if(StringUtils.compare(ftpPort, anotherEpt.getFtpPort(), false) != 0){
			return false;
		}

		if(StringUtils.compare(ftpUser, anotherEpt.getFtpUser(), false) != 0){
			return false;
		}

		if(StringUtils.compare(ftpPsw, anotherEpt.getFtpPsw(), false) != 0){
			return false;
		}

		if(StringUtils.compare(folderPath, anotherEpt.getFolderPath(), false) != 0){
			return false;
		}

		return true;
	}


}
