package com.deloitte.tms.base.core.base.dataimport.param;


import com.alibaba.fastjson.JSONArray;

import java.io.Serializable;
import java.util.Map;

/**
 * TraTaxReportExportParam
 *
 * @author songyubo 2023/4/21 15:37
 */
public class BaseOrgImportParam implements Serializable {
    private Map<String, Object> params;

    /*** 获取FileArray的值
 * @return 返回JSONArray类型的对象
 */
    public JSONArray getFileArray() {
        return fileArray;
    }

    /*** 设置FileArray的值
 * @param fileArray 数组数据
 */
    public void setFileArray(JSONArray fileArray) {
        this.fileArray = fileArray;
    }

    private JSONArray fileArray;
    private String importtag;


    /*** 获取Params的值
 * @return 返回Map<String,Object>类型的映射
 */
    public Map<String, Object> getParams() {
        return params;
    }

    /*** 设置Params的值
 * @param params 参数
 */
    public void setParams(Map<String, Object> params) {
        this.params = params;
    }



    /*** 获取Importtag的值
 * @return 返回字符串结果
 */
    public String getImporttag() {
        return importtag;
    }

    /*** 设置Importtag的值
 * @param importtag 标签
 */
    public void setImporttag(String importtag) {
        this.importtag = importtag;
    }
}
