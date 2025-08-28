package com.deloitte.tms.base.core.runner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.constants.DorisDBConstants;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.doris.api.request.DorisStatementExecutionActionRequest;
import com.deloitte.tms.core.doris.api.response.DorisStatementExecutionActionResponse;
import com.deloitte.tms.core.doris.api.service.IDorisHttpApiService;
import com.deloitte.tms.core.doris.service.IDorisDbService;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.service.base.ITenantService;
import com.deloitte.tms.core.util.database.ddl.TableColumns;
import com.deloitte.tms.core.util.file.JsonUtil;
import com.deloitte.tms.core.util.file.YamlUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.thread.LockUtil;

import cn.hutool.core.collection.CollectionUtil;

@Component
public class DorisInitRunner implements ApplicationRunner {

	private static final ILogger log = LoggerFactory.getLogger(DorisInitRunner.class);
	
	/*** 执行run操作
 * @param args 参数
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public void run(ApplicationArguments args) throws Exception {
		IDorisDbService dorisService = CoreContextUtil.getSpringBean(IDorisDbService.class);
		if(dorisService == null) {
			log.info("doris未启用，无需初始化");
			return;
		}
		
		if(CoreConfigHelper.isTenantFilterEnabled()) {
			ServiceHelper.runAsSystemSessionAsync(() -> {
				int duraionSecons = CoreConfigHelper.getDorisSyncDataTaskRunDuraionSeconds() + 120;
				try {
					TimeUnit.SECONDS.sleep(duraionSecons);
				} catch (InterruptedException e) {
				}
				
				String lockKey = this.getClass().getName() + ".init";
				try {
					if (LockUtil.lockGlobal(lockKey, 60 * 3)) {
						syncTenantTableAndView();
						log.info("doris初始完毕");
					}else {
						log.info("没有获取到doris创建租户表视图锁");
					}
				} finally {
					LockUtil.unlockGlobal(lockKey);
				}
				
			});
		}
	}
	
	private static void syncTenantTableAndView() {
		IDorisHttpApiService dorisService = ServiceFactory.getService(IDorisHttpApiService.class);
		DorisStatementExecutionActionRequest request = new DorisStatementExecutionActionRequest("SELECT TABLE_SCHEMA,TABLE_NAME,TABLE_TYPE FROM information_schema.tables WHERE TABLE_SCHEMA <> 'information_schema'");
		ServiceResponse<DorisStatementExecutionActionResponse> tableRes = dorisService.statementExecutionAction(request);
		if(!tableRes.isSuccess()) {
			log.info("doris信息获取失败，msg: " + tableRes.getMessageInfo());
			return;
		}
		
		List<Map<String, Object>> tableList = tableRes.getResult().getDataMap();
		Map<String, String> tenantMap = ServiceFactory.getService(ITenantService.class).getTenantMap();
		
		Map<String, Set<String>> tableMap = new HashMap<>(tenantMap.size());
		tableList.forEach(table -> {
			String schema = MapUtils.getString(table, "TABLE_SCHEMA");
			String name = MapUtils.getString(table, "TABLE_NAME");
			
			Set<String> temp = tableMap.get(schema);
			if(temp == null) {
				temp = new HashSet<>();
				tableMap.put(schema, temp);
			}
			temp.add(name);
		});
		
		tenantMap.forEach((id,code) -> {
			String databaseName = DorisDBConstants.DATABASE_NAME_PREFIX + code.toLowerCase();
			if(!tableMap.containsKey(databaseName)) {
				String sql = "CREATE DATABASE IF NOT EXISTS " + databaseName;
				dorisService.statementExecutionAction(new DorisStatementExecutionActionRequest(sql));
			}
		});
		
		 List<TableColumns> list = getDorisTableAndView();
		 
		 if(CollectionUtils.isNotEmpty(list)) {
			 for(TableColumns bean : list) {
				 if(bean.isView()) {
					 syncTenantView(bean.getName(),tenantMap,tableMap);
				 }else {
					 syncTenantTable(bean.getName(),tenantMap,tableMap);
				 }
			 }
		 }
	}
	
	private static void syncTenantTable(String name,Map<String, String> tenantMap,Map<String, Set<String>> tableMap) {
		name = name.toUpperCase();
		log.info(String.format("doris开始创建表params[name: %s]", name));
		IDorisHttpApiService dorisService = ServiceFactory.getService(IDorisHttpApiService.class);
		String defDb = CoreConfigHelper.getDorisDefaultDatabase();
		for(Entry<String, String> entry : tenantMap.entrySet()) {
			String databaseName = DorisDBConstants.DATABASE_NAME_PREFIX + entry.getValue().toLowerCase();
			if(!CollectionUtil.contains(tableMap.get(databaseName), databaseName)) {
				String sql = String.format("CREATE VIEW IF NOT EXISTS %s AS SELECT * FROM %s.%s WHERE BASE_COMPANY_ID_DATA IN ('%s','*')", name,defDb,name,entry.getKey());
				DorisStatementExecutionActionRequest request = new DorisStatementExecutionActionRequest(databaseName, sql);
				dorisService.statementExecutionAction(request);
			}
		}
	}
	
	private static void syncTenantView(String name,Map<String, String> tenantMap,Map<String, Set<String>> tableMap) {
		name = name.toUpperCase();
		log.info(String.format("doris开始创建视图params[name: %s]", name));
		IDorisHttpApiService dorisService = ServiceFactory.getService(IDorisHttpApiService.class);
		String defDb = CoreConfigHelper.getDorisDefaultDatabase();
		for(Entry<String, String> entry : tenantMap.entrySet()) {
			String databaseName = DorisDBConstants.DATABASE_NAME_PREFIX + entry.getValue().toLowerCase();
			if(!CollectionUtil.contains(tableMap.get(databaseName), databaseName)) {
				String sql = String.format("CREATE VIEW IF NOT EXISTS %s AS SELECT * FROM %s.%s ", name,defDb,name);
				DorisStatementExecutionActionRequest request = new DorisStatementExecutionActionRequest(databaseName, sql);
				dorisService.statementExecutionAction(request);
			}
		}
	}
	
	private static List<TableColumns> getDorisTableAndView() {
		List<TableColumns> tableColumnListConfig = getDorisSyncIncludeTablesConfig();
		List<Map<String, Object>> syncTableConfigYmlList = YamlUtil.getInstance()
				.getPropertyList(DorisDBConstants.DORIS_SYNC_TABLENAME_PREFIX, ",", ";");

		if (CollectionUtil.isNotEmpty(syncTableConfigYmlList)) {
			String syncTableConfigJson = JsonUtil.yml2json(syncTableConfigYmlList.toString());
			List<TableColumns> tableColumnListYml = JsonUtil.json2beanList(syncTableConfigJson, TableColumns.class);
			if (CollectionUtil.isNotEmpty(tableColumnListYml)) {
				Map<String, TableColumns> tableMap = new HashMap<>();
				tableColumnListConfig.forEach(t -> {
					tableMap.put(t.getName().toUpperCase(), t);
				});
				tableColumnListYml.forEach(t -> {
					if (!tableMap.containsKey(t.getName().toUpperCase())) {
						tableColumnListConfig.add(t);
					}
				});
			}
		}
		return tableColumnListConfig;
	}
	
	private static List<TableColumns> getDorisSyncIncludeTablesConfig() {
		List<TableColumns> tableNameList = new ArrayList<>();
		int emptyConfigCount = 0;
		int maxEmpty = 10;
		for (int i = 0; i < Integer.MAX_VALUE; i++) {
			String tableName = CoreContextUtil.getCommonContextProperty(
					String.format(DorisDBConstants.DORIS_SYNC_TABLENAME_PREFIX + "[%d].tableName", i));
			if (StringUtil.isNotEmpty(tableName)) {
				emptyConfigCount = 0;
				String columns = CoreContextUtil.getCommonContextProperty(
						String.format(DorisDBConstants.DORIS_SYNC_TABLENAME_PREFIX + "[%d].columns", i));
				TableColumns tableColumns = new TableColumns(tableName, columns);
				tableNameList.add(tableColumns);
			} else {
				emptyConfigCount++;
				if (emptyConfigCount > maxEmpty) {
					break;
				}
			}
		}
		return tableNameList;
	}
}
