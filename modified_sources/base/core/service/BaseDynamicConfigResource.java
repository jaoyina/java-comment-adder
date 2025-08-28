package com.deloitte.tms.base.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.DynaConfigDTO;
import com.deloitte.tms.base.core.base.service.IDynaConfigService;
import net.ibizsys.central.r8.security.AuthenticationUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 动态配置
 */
@RestController
public class BaseDynamicConfigResource {

    @Autowired
    IDynaConfigService iDynaConfigService;

    /*** 保存或存储数据
 * @param configType 配置信息
 * @param targetType 类型
 * @param config 配置信息
 * @return 返回ResponseEntity<Boolean>类型的对象
 */
    @RequestMapping(method = RequestMethod.PUT, value = "/configs/{configType}/{targetType}")
    public ResponseEntity<Boolean> saveConfig(@PathVariable("configType") String configType, @PathVariable("targetType") String targetType, @RequestBody JSONObject config) {
        try {
            DynaConfigDTO dynaConfigDTO = new DynaConfigDTO();
            dynaConfigDTO.setDynaConfigName(AuthenticationUser.getAuthenticationUser().getUsername());
            dynaConfigDTO.setUserId(AuthenticationUser.getAuthenticationUser().getUserid());
//            dynaConfigDTO.setAppId("");
            dynaConfigDTO.setModelId(String.format("%s||%s", configType, targetType));
            dynaConfigDTO.setModel(config.toString());
            String strConfigId = DigestUtils.md5DigestAsHex(String.format("%s||%s", dynaConfigDTO.getUserId(), dynaConfigDTO.getModelId()).getBytes());
            dynaConfigDTO.setDynaConfigId(strConfigId);
            iDynaConfigService.save(dynaConfigDTO);
        } catch (Throwable throwable) {
            return ResponseEntity.badRequest().body(false);
        }
        return ResponseEntity.ok(true);
    }

    /*** 执行getConfig操作
 * @param configType 配置信息
 * @param targetType 类型
 * @return 返回ResponseEntity<JSONObject>类型的对象
 */
    @RequestMapping(method = RequestMethod.GET, value = "/configs/{configType}/{targetType}")
    public ResponseEntity<JSONObject> getConfig(@PathVariable("configType") String configType, @PathVariable("targetType") String targetType) {
        try {
            AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
            String strConfigId = DigestUtils.md5DigestAsHex(String.format("%s||%s", curUser.getUserid(), String.format("%s||%s", configType, targetType)).getBytes());
            DynaConfigDTO dynaConfigDTO = new DynaConfigDTO();
            dynaConfigDTO.setDynaConfigId(strConfigId);
            iDynaConfigService.get(dynaConfigDTO, true);
            return ResponseEntity.ok(JSON.parseObject(dynaConfigDTO.getModel()));
        } catch (Throwable throwable) {
            return ResponseEntity.notFound().build();
        }
    }

}
