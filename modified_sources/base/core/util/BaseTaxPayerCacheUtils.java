package com.deloitte.tms.base.core.util;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.core.orm.TBaseTaxPayer;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.base.BaseTaxPayerService;
import com.deloitte.tms.core.util.bean.BeanUtil;

import java.util.Map;


public class BaseTaxPayerCacheUtils {

	private static BaseTaxPayerService getBaseTaxPayerService() {
		return ServiceFactory.getService(BaseTaxPayerService.class);
	}

	private static BaseTaxPayerDTO convertBaseTaxPayer(TBaseTaxPayer baseTaxPayer) throws Throwable {
		if (baseTaxPayer != null) {
			return BeanUtil.copyBeans(baseTaxPayer, new BaseTaxPayerDTO());
		} else {
			return null;
		}
	}

	/*** 执行getBaseTaxPayerById操作
 * @param id 唯一标识符字符串
 * @return 返回BaseTaxPayerDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public static BaseTaxPayerDTO getBaseTaxPayerById(String id) throws Throwable {
		return convertBaseTaxPayer(getBaseTaxPayerService().getBaseTaxPayerById(id));
	}

	/*** 执行getBaseTaxPayerByTaxPayCode操作
 * @param taxPayCode 代码
 * @return 返回BaseTaxPayerDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public static BaseTaxPayerDTO getBaseTaxPayerByTaxPayCode(String taxPayCode) throws Throwable {
		return convertBaseTaxPayer(getBaseTaxPayerService().getBaseTaxPayerByTaxPayCode(taxPayCode));
	}

	/*** 执行getBaseTaxPayerByTaxPayName操作
 * @param taxPayerName 名称
 * @return 返回BaseTaxPayerDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public static BaseTaxPayerDTO getBaseTaxPayerByTaxPayName(String taxPayerName) throws Throwable {
		return convertBaseTaxPayer(getBaseTaxPayerService().getBaseTaxPayerByTaxPayName(taxPayerName));
	}

	/*** 执行clearMap操作
 */
	public static void clearMap() {
	}

	/*** 获取OrgTaxPayerMap的值
 * @return 返回Map<String,String>类型的映射
 */
	public static Map<String, String> getOrgTaxPayerMap() {
		return getBaseTaxPayerService().getTaxPayerOrgMap();
	}

	/*** 执行getTaxPayerById操作
 * @param taxPayerId 唯一标识符字符串
 * @return 返回TBaseTaxPayer类型的对象
 */
	public static TBaseTaxPayer getTaxPayerById(String taxPayerId) {
		return getBaseTaxPayerService().getBaseTaxPayerById(taxPayerId);
	}
	
	/*** 执行getTaxPayerByCode操作
 * @param taxPayerCode 代码
 * @return 返回TBaseTaxPayer类型的对象
 */
	public static TBaseTaxPayer getTaxPayerByCode(String taxPayerCode) {
		return getBaseTaxPayerService().getBaseTaxPayerByTaxPayCode(taxPayerCode);
	}

}
