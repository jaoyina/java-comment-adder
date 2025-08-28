package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.common.dto.UniResDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDatasDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleResDTO;
import com.deloitte.tms.base.core.common.service.IUniResService;
import com.deloitte.tms.base.core.common.service.IUserRoleDatasService;
import com.deloitte.tms.base.core.common.service.IUserRoleResService;
import com.deloitte.tms.base.core.common.service.impl.UserRoleResServiceImpl;
import com.deloitte.tms.core.enums.WhereExpressionTypeEnums;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.repository.mybatis.WhereExpression;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Priority(100)
@Service
public class UserRoleResServiceImplEx extends UserRoleResServiceImpl { 
     protected final ILogger logger =  LoggerFactory.getLogger(getClass());

     /*** 执行onSaveUserRoleReses操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
     public void onSaveUserRoleReses(UserRoleResDTO dto) throws Throwable {
          if (StringUtil.isEmptyByTrim(dto.getUserRoleId())) {
               throw new BusinessException("角色ID【userroleid】不能为空");
          }

          String resourceIdsStr = StringUtil.removesMessyCode(dto.getResourceId());
          Set<String> uniResIdSet;
          if (StringUtil.isNotEmptyByTrim(resourceIdsStr)) {
               List<UniResDTO> uniReses = new ArrayList<>();
               List<String> resourceIds = StringUtil.toListBySplit(resourceIdsStr);

               List<List<String>> resourceIdGroups = CollectionUtil.splitList(resourceIds, 1000);
               IUniResService uniResService = this.getSystemRuntime().getUniResService();
               SearchContextDTO sc;
               for (List<String> subResourceIds : resourceIdGroups) {
                    sc = new SearchContextDTO();
                    sc.in(IUniResService.FIELD_RESOURCEID, String.join(",", subResourceIds));
                    uniReses.addAll(uniResService.selectDefault(sc));
               }
               uniResIdSet = uniReses.stream().map(UniResDTO::getUniResId).collect(Collectors.toSet());
               Set<String> uniResSet = uniReses.stream().map(UniResDTO::getResourceId).collect(Collectors.toSet());
               Set<String> errResIds = resourceIds.stream().filter(resourceId->!uniResSet.contains(resourceId)).collect(Collectors.toSet());
               if (errResIds.size() > 0) {
                    log.error("存在错误的资源ID：" + errResIds);
                    throw new BusinessException("存在错误的资源ID：" + errResIds);
               }
          } else {
               uniResIdSet = new HashSet<>();
          }

          // 查询该角色下所有既存的UniResId
          SearchContextDTO sc = new SearchContextDTO();
          sc.eq(IUserRoleResService.FIELD_USERROLEID, dto.getUserRoleId());
          List<UserRoleResDTO> existedUserRoleResDtos = this.selectDEFAULT(sc);
          Set<String> existedUniResIdSet = existedUserRoleResDtos.stream().map(UserRoleResDTO::getUniResId).collect(Collectors.toSet());
          // 需要删除的UniResId
          Set<String> needDelUniResIdSet = existedUniResIdSet.stream().filter(
                  existedUniResId -> !uniResIdSet.contains(existedUniResId)).collect(Collectors.toSet());
          // 需要新增的UniResId
          Set<String> needAddUniResIdSet = uniResIdSet.stream().filter(
                  uniResId -> !existedUniResIdSet.contains(uniResId)).collect(Collectors.toSet());

          // 删除UniResId
          if (CollectionUtil.isNotEmpty(needDelUniResIdSet)) {
               log.debug("准备删除UniResId：" + needDelUniResIdSet.size());
               List<List<String>> needDelUniResIdGroups = CollectionUtil.splitList(new ArrayList<>(needDelUniResIdSet), 1000);
               for (List<String> needDelUniResIdGroup : needDelUniResIdGroups) {
                    this.rawRemoveWhere(
                            new WhereExpression(IUserRoleResService.FIELD_USERROLEID,
                                    WhereExpressionTypeEnums.EQ, dto.getUserRoleId()),
                            new WhereExpression(IUserRoleResService.FIELD_UNIRESID,
                                    WhereExpressionTypeEnums.IN, needDelUniResIdGroup));
               }
               log.debug("删除UniResId完成");
          }

          // 新增UniResId
          if (CollectionUtil.isNotEmpty(needAddUniResIdSet)) {
               log.debug("准备新增UniResId：" + needAddUniResIdSet.size());
               List<UserRoleResDTO> userRoleResDTOlist = new ArrayList<>();
               UserRoleResDTO saveDto;
               for (String uniResId : needAddUniResIdSet) {
                    saveDto = (UserRoleResDTO) this.getDataEntityRuntime().createEntity();
                    saveDto.setUserRoleResId(UuidGenerator.getUUID());
                    saveDto.setUserRoleId(dto.getUserRoleId());
                    saveDto.setUniResId(uniResId);
                    userRoleResDTOlist.add(saveDto);
               }
               this.rawCreateDirectly(userRoleResDTOlist);
               log.debug("新增UniResId完成");
          }


          IUserRoleDatasService userRoleDatasService = this.getSystemRuntime().getUserRoleDatasService();
          String userRoleDataIdsStr = DataObject.getStringValue(dto.get("userroledataid"), null);
          Set<String> roleDataIdSet;
          if (StringUtil.isNotEmptyByTrim(userRoleDataIdsStr)) {
               roleDataIdSet = new HashSet<>(StringUtil.toListBySplit(userRoleDataIdsStr));
          } else {
               roleDataIdSet = new HashSet<>();
          }

          // 查询该角色下所有既存的RoleDataId
          sc = new SearchContextDTO();
          sc.eq(IUserRoleDatasService.FIELD_USERROLEID, dto.getUserRoleId());
          List<UserRoleDatasDTO> existedUserDatasDtos = userRoleDatasService.selectDefault(sc);
          Set<String> existedUserRoleDataIdSet = existedUserDatasDtos.stream().map(UserRoleDatasDTO::getUserRoleDataId).collect(Collectors.toSet());
          // 需要删除的RoleDataId
          Set<String> needDelUserRoleDataIdSet = existedUserRoleDataIdSet.stream().filter(
                  existedUniResId -> !roleDataIdSet.contains(existedUniResId)).collect(Collectors.toSet());
          // 需要新增的RoleDataId
          Set<String> needAddUserRoleDataIdSet = roleDataIdSet.stream().filter(
                  uniResId -> !existedUserRoleDataIdSet.contains(uniResId)).collect(Collectors.toSet());

          // 删除RoleDataId
          if (CollectionUtil.isNotEmpty(needDelUserRoleDataIdSet)) {
               log.debug("准备删除RoleDataId：" + needDelUniResIdSet.size());
               List<List<String>> needDelUserRoleDataIdGroups = CollectionUtil.splitList(new ArrayList<>(needDelUserRoleDataIdSet), 1000);
               for (List<String> needDelUserRoleDataIdGroup : needDelUserRoleDataIdGroups) {
                    userRoleDatasService.rawRemoveWhere(
                            new WhereExpression(IUserRoleDatasService.FIELD_USERROLEID,
                                    WhereExpressionTypeEnums.EQ, dto.getUserRoleId()),
                            new WhereExpression(IUserRoleDatasService.FIELD_USERROLEDATAID,
                                    WhereExpressionTypeEnums.IN, needDelUserRoleDataIdGroup));
               }
               log.debug("删除RoleDataId完成");
          }

          // 新增RoleDataId
          if (CollectionUtil.isNotEmpty(needAddUserRoleDataIdSet)) {
               log.debug("准备新增RoleDataId：" + needAddUserRoleDataIdSet.size());
               List<UserRoleDatasDTO> userRoleDatasDTOlist = new ArrayList<>();
               UserRoleDatasDTO userRoleDatasDTO;
               for (String needAddUserRoleDataId : needAddUserRoleDataIdSet) {
                    userRoleDatasDTO = (UserRoleDatasDTO) userRoleDatasService.getDataEntityRuntime().createEntity();
                    userRoleDatasDTO.setUserRoleDatasId(UuidGenerator.getUUID());
                    userRoleDatasDTO.setUserRoleId(dto.getUserRoleId());
                    userRoleDatasDTO.setUserRoleDataId(needAddUserRoleDataId);
                    userRoleDatasDTOlist.add(userRoleDatasDTO);
               }
               userRoleDatasService.rawCreateDirectly(userRoleDatasDTOlist);
               log.debug("新增RoleDataId完成");
          }
     }
}
