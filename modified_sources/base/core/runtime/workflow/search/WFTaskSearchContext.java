package com.deloitte.tms.base.core.runtime.workflow.search;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.util.SearchContextDTO;

import java.util.Map;

/**
 * ServiceApi数据实体[WFTask] 查询条件对象
 */
public class WFTaskSearchContext extends SearchContextDTO {

    private String n_taskid_eq;//[任务标识]

    private String n_taskname_like;//[状态]

    private String n_definitionid_eq;//[DefinitionId]

    private String n_definitionkey_eq;//[DefinitionKey]

    private String n_definitionkey_leftlike;//[DefinitionKey]

    private String n_definitionkey_like;//[DefinitionKey]

    private String n_definitionname_like;//[流程]

    private String n_taskdefinitionkey_eq;//[TaskDefinitionKey]

    private String n_taskdefinitionkey_in;//[TaskDefinitionKey]

    private String n_taskdefinitionkey_like;//[TaskDefinitionKey]

    private String n_description_like;//[待办事项]

    private String srfwf;

    private Map<String, Object> sessioncontext = AuthenticationUser.getAuthenticationUser() != null ? AuthenticationUser.getAuthenticationUser().getSessionParams() : null;

    /*** 获取SelectCond的值
 * @return 返回QueryWrapper类型的对象
 */
    public QueryWrapper getSelectCond() {
        return selectCond;
    }

    /*** 设置SelectCond的值
 * @param selectCond 参数
 */
    public void setSelectCond(QueryWrapper selectCond) {
        this.selectCond = selectCond;
    }

    @JsonIgnore
    @JSONField(serialize = false)
    private QueryWrapper selectCond = new QueryWrapper();

    /*** 获取Sessioncontext的值
 * @return 返回Map<String,Object>类型的映射
 */
    public Map<String, Object> getSessioncontext() {
        return sessioncontext;
    }

    /*** 设置Sessioncontext的值
 * @param sessioncontext 上下文信息
 */
    public void setSessioncontext(Map<String, Object> sessioncontext) {
        this.sessioncontext = sessioncontext;
    }

    /*** 获取N_taskid_eq的值
 * @return 返回字符串结果
 */
    public String getN_taskid_eq() {
        return n_taskid_eq;
    }

    /*** 设置N_taskid_eq的值
 * @param n_taskid_eq 唯一标识符字符串
 */
    public void setN_taskid_eq(String n_taskid_eq) {
        this.n_taskid_eq = n_taskid_eq;
    }

    /*** 获取N_taskname_like的值
 * @return 返回字符串结果
 */
    public String getN_taskname_like() {
        return n_taskname_like;
    }

    /*** 设置N_taskname_like的值
 * @param n_taskname_like 名称
 */
    public void setN_taskname_like(String n_taskname_like) {
        this.n_taskname_like = n_taskname_like;
    }

    /*** 获取N_definitionid_eq的值
 * @return 返回字符串结果
 */
    public String getN_definitionid_eq() {
        return n_definitionid_eq;
    }

    /*** 设置N_definitionid_eq的值
 * @param n_definitionid_eq 唯一标识符字符串
 */
    public void setN_definitionid_eq(String n_definitionid_eq) {
        this.n_definitionid_eq = n_definitionid_eq;
    }

    /*** 获取N_definitionkey_eq的值
 * @return 返回字符串结果
 */
    public String getN_definitionkey_eq() {
        return n_definitionkey_eq;
    }

    /*** 设置N_definitionkey_eq的值
 * @param n_definitionkey_eq 字符串参数
 */
    public void setN_definitionkey_eq(String n_definitionkey_eq) {
        this.n_definitionkey_eq = n_definitionkey_eq;
    }

    /*** 获取N_definitionkey_leftlike的值
 * @return 返回字符串结果
 */
    public String getN_definitionkey_leftlike() {
        return n_definitionkey_leftlike;
    }

    /*** 设置N_definitionkey_leftlike的值
 * @param n_definitionkey_leftlike 字符串参数
 */
    public void setN_definitionkey_leftlike(String n_definitionkey_leftlike) {
        this.n_definitionkey_leftlike = n_definitionkey_leftlike;
    }

    /*** 获取N_definitionkey_like的值
 * @return 返回字符串结果
 */
    public String getN_definitionkey_like() {
        return n_definitionkey_like;
    }

    /*** 设置N_definitionkey_like的值
 * @param n_definitionkey_like 字符串参数
 */
    public void setN_definitionkey_like(String n_definitionkey_like) {
        this.n_definitionkey_like = n_definitionkey_like;
    }

    /*** 获取N_definitionname_like的值
 * @return 返回字符串结果
 */
    public String getN_definitionname_like() {
        return n_definitionname_like;
    }

    /*** 设置N_definitionname_like的值
 * @param n_definitionname_like 名称
 */
    public void setN_definitionname_like(String n_definitionname_like) {
        this.n_definitionname_like = n_definitionname_like;
    }

    /*** 获取N_taskdefinitionkey_eq的值
 * @return 返回字符串结果
 */
    public String getN_taskdefinitionkey_eq() {
        return n_taskdefinitionkey_eq;
    }

    /*** 设置N_taskdefinitionkey_eq的值
 * @param n_taskdefinitionkey_eq 任务
 */
    public void setN_taskdefinitionkey_eq(String n_taskdefinitionkey_eq) {
        this.n_taskdefinitionkey_eq = n_taskdefinitionkey_eq;
    }

    /*** 获取N_taskdefinitionkey_in的值
 * @return 返回字符串结果
 */
    public String getN_taskdefinitionkey_in() {
        return n_taskdefinitionkey_in;
    }

    /*** 设置N_taskdefinitionkey_in的值
 * @param n_taskdefinitionkey_in 任务
 */
    public void setN_taskdefinitionkey_in(String n_taskdefinitionkey_in) {
        this.n_taskdefinitionkey_in = n_taskdefinitionkey_in;
    }

    /*** 获取N_taskdefinitionkey_like的值
 * @return 返回字符串结果
 */
    public String getN_taskdefinitionkey_like() {
        return n_taskdefinitionkey_like;
    }

    /*** 设置N_taskdefinitionkey_like的值
 * @param n_taskdefinitionkey_like 任务
 */
    public void setN_taskdefinitionkey_like(String n_taskdefinitionkey_like) {
        this.n_taskdefinitionkey_like = n_taskdefinitionkey_like;
    }

    /*** 获取N_description_like的值
 * @return 返回字符串结果
 */
    public String getN_description_like() {
        return n_description_like;
    }

    /*** 设置N_description_like的值
 * @param n_description_like 描述信息
 */
    public void setN_description_like(String n_description_like) {
        this.n_description_like = n_description_like;
    }

    /*** 获取Srfwf的值
 * @return 返回字符串结果
 */
    public String getSrfwf() {
        return srfwf;
    }

    /*** 设置Srfwf的值
 * @param srfwf 字符串参数
 */
    public void setSrfwf(String srfwf) {
        this.srfwf = srfwf;
    }
}


