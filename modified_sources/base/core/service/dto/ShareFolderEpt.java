package com.deloitte.tms.base.core.service.dto;


import com.deloitte.tms.base.core.util.CamelComponent;
import com.deloitte.tms.base.core.util.CamelConstant;
import com.deloitte.tms.base.core.util.CamelUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class ShareFolderEpt extends EndPointDef {

	public ShareFolderEpt() {
		super();
		setEptType(EndPointType.SHARE_FOLDER.getEptType());
	}

	private String folderPath;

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

	/*** 获取EndPointExp的值
 * @return 返回List<String>类型的列表
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public List<String> getEndPointExp() throws Exception {
		List<String> exps = new ArrayList<String>();
		//因为实际运行的时候是依靠LTS控制扫描的间隔时间，所以这里的delay间隔时间只要比LTS设置的间隔时间长就行了。（这里设置的是365天）
		exps.add(CamelComponent.FILE.getValue() + CamelUtils.replacePathBackslashWithSlash(folderPath) + "?noop=true&delay=31536000000&sortBy=file:onlyname");
//		exps.add(CamelComponent.FILE.getValue() + CamelUtils.replacePathBackslashWithSlash(folderPath) + "?noop=false&move=.done&delay=31536000000");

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
		return EndPointType.SHARE_FOLDER.getEptType() 
				+ CamelConstant.END_POINT_KEY_SPLITER.getValue()
				+ CamelUtils.replacePathCharWithUnderline(folderPath)
				+ CamelConstant.END_POINT_KEY_SPLITER.getValue()
				+ "KEY";
	}

	/*** 获取RealFolderPath的值
 * @return 返回List<String>类型的列表
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public List<String> getRealFolderPath() throws Exception {
		List<String> rps = new ArrayList<String>();
		rps.add(folderPath);

		return rps;
	}

	/*** 执行isSameAs操作
 * @param another 参数
 * @return 返回布尔值结果
 */
	@Override
	public boolean isSameAs(EndPointDef another) {

		if(!another.isShareFolderType()){
			return false;
		}
		
		ShareFolderEpt anotherEpt = (ShareFolderEpt)another;
		
		if(StringUtils.compare(folderPath, anotherEpt.getFolderPath(), false) != 0){
			return false;
		}
		
		return true;
	}
	
}
