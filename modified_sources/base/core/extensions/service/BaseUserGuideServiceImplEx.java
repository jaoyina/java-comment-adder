package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseUserGuideDTO;
import com.deloitte.tms.base.core.base.service.IBaseUserGuideService;
import com.deloitte.tms.base.core.base.service.impl.BaseUserGuideServiceImpl;
import com.deloitte.tms.base.core.common.dto.FileDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDetailDTO;
import com.deloitte.tms.base.core.common.service.IFileService;
import com.deloitte.tms.base.core.common.service.IUserRoleDetailService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.service.FileResource;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Priority(100)
@Service
@Slf4j
public class BaseUserGuideServiceImplEx extends BaseUserGuideServiceImpl {

    @Autowired
    IFileService fileService;

    @Autowired
    HttpServletRequest request;

    @Autowired
    FileResource fileResource;

    @Autowired
    IUserRoleDetailService userRoleDetailService;

    @Autowired
    IBaseUserGuideService baseUserGuideService;

    @Value("${ibiz.filePath:/app/file/}")
    private String fileRoot;

    @Override
    protected void onPublish(BaseUserGuideDTO baseUserGuide) throws Throwable {
        if (ObjectUtils.isNotEmpty(baseUserGuide.get("srfparentkey"))) {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(this.FIELD_BASE_USER_GUIDEID, baseUserGuide.get("srfparentkey"));
            baseUserGuide = this.selectOne(searchContextDTO, true);
        }
        String attachmentStr = baseUserGuide.getFileContent();

        if (StringUtils.isNotBlank(attachmentStr)) {

            JSONArray attachments = JSONObject.parseArray(attachmentStr);
            for (int i = 0; i < attachments.size(); i++) {
                JSONObject attachment = attachments.getJSONObject(i);
                String id = (String) attachment.get("id");
                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(fileService.FIELD_FILE_ID, id);
                FileDTO f = fileService.selectOne(searchContextDTO, true);
                String fileName = f.getFileName();

                if (fileName.endsWith(".doc") || fileName.endsWith(".docx") || fileName.endsWith(".DOC")
                        || fileName.endsWith(".DOCX")) {

                    //WordToHtml.createHtmlFile(f, request, baseUserGuide);

                } else if (fileName.endsWith(".pdf") || fileName.endsWith(".PDF")) {
                    //WordToHtml.putFileToEs(f, "pdf", baseUserGuide, request.getSession());

                } else if (fileName.endsWith(".mp4")) {
                    //WordToHtml.putFileToEs(f, "mp4", baseUserGuide, request.getSession());
                    // throw new Exception("不支持此附件类型，仅支持pdf,doc,docx");
                }
                baseUserGuide.setIsPublished("1");
                this.update(baseUserGuide);
            }

            // this.update(tomTaxCase);
        } else {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "没找到对应附件");
        }
    }

    @Override
    protected void onBeforeCreate(BaseUserGuideDTO dto) throws Throwable {
        check(dto);
        super.onBeforeCreate(dto);

    }

    @Override
    protected void onBeforeUpdate(BaseUserGuideDTO dto) throws Throwable {
        check(dto);
        super.onBeforeUpdate(dto);
    }

    /*** 执行check操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void check(BaseUserGuideDTO dto) throws Throwable {
        String attachmentStr = dto.getFileContent();

        if (org.apache.commons.lang3.StringUtils.isNotBlank(attachmentStr)) {

            JSONArray attachments = JSONObject.parseArray(attachmentStr);
            if (attachments.size() > 1) {
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "文档内容包含多个文件");
            }
            for (int i = 0; i < attachments.size(); i++) {
                JSONObject attachment = attachments.getJSONObject(i);
                String id = (String) attachment.get("id");

                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(fileService.FIELD_FILE_ID, id);
                FileDTO f = fileService.selectOne(searchContextDTO, true);

                String fileName = f.getFileName();
                String fileType = dto.getFileType();
                if (StaticDict.FileType.DOC.getValue().equals(fileType)) {

                    if (fileName.endsWith(".doc") || fileName.endsWith(".docx") || fileName.endsWith(".DOC")
                            || fileName.endsWith(".DOCX") || fileName.endsWith(".pdf") || fileName.endsWith(".PDF")) {

                    } else {
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "上传的文档内容不是" + fileType + "文件");
                    }

                } else if (StaticDict.FileType.VIDEO.getValue().equals(fileType)) {
                    if (fileName.endsWith(".AVI") || fileName.endsWith(".MOV") || fileName.endsWith(".ASF")
                            || fileName.endsWith(".NAVI") || fileName.endsWith(".mp4") || fileName.endsWith(".rmvb")) {
                    } else {
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "上传的文档内容不是" + fileType + "文件");
                    }

                }
            }
        }
    }

        @Override
        protected BaseUserGuideDTO onPreview
        (BaseUserGuideDTO dto) throws Throwable {

//        String strAction = ObjectUtils.isNotEmpty(dto.get("strAction"))?dto.get("strAction").toString():"";
//        if (StringUtils.compare(strAction, "PREVIEW", true) == 0) {
            String strJSBeforeCode = "";
            String pk = ObjectUtils.isNotEmpty(dto.get("srfparentkey")) ? dto.get("srfparentkey").toString() : "";
            if (StringUtils.isNotBlank(pk)) {

                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(this.FIELD_BASE_USER_GUIDEID, pk);

                BaseUserGuideDTO baseUserGuide = this.selectOne(searchContextDTO, true);
                String attachmentStr = baseUserGuide.getFileContent();
                String fileID = "";
                String name = "";
                if (StringUtils.isNotBlank(attachmentStr)) {

                    JSONArray attachments = JSONObject.parseArray(attachmentStr);
                    for (int i = 0; i < attachments.size(); i++) {

                        JSONObject attachment = attachments.getJSONObject(i);
                        String id = (String) attachment.get("id");
                        fileID = id;

                        searchContextDTO = new SearchContextDTO();
                        searchContextDTO.eq(fileService.FIELD_FILE_ID, id);


                        FileDTO f = fileService.selectOne(searchContextDTO, true);
                        String fileName = f.getFileName();
                        name = fileName.substring(0, fileName.indexOf("."));
                        if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {

                            strJSBeforeCode += fileName.substring(fileName.lastIndexOf(".") + 1);
                            //WordToHtml.createHtmlFile(f, request, baseUserGuide);

                        }
                        if (fileName.endsWith(".pdf")) {
                            //WordToHtml.putFileToEs(f, "pdf", baseUserGuide, request.getSession());
                            strJSBeforeCode += "pdf";

                        }
                        if (fileName.endsWith(".PDF")) {
                            //WordToHtml.putFileToEs(f, "pdf", baseUserGuide, request.getSession());
                            strJSBeforeCode += "PDF";

                        }
                        if (fileName.endsWith(".mp4")) {
                            //WordToHtml.putFileToEs(f, "mp4", baseUserGuide, request.getSession());
                            //String localPath = f.getLocalPath();
                            //String strFileLocalPath = fileRoot;
                            //String filePath = strFileLocalPath + localPath;
                            //String filePath = strFileLocalPath+"/"+f.getFileId()+"/" + f.getFileName();
                            //filePath = WordToHtml.switchPathToLinux(filePath);
                            strJSBeforeCode += "mp4";
//                            fileID = baseUserGuide.getLawurl();

                        }

                    }

                }
                dto.set("fileName", name);
                dto.set("fileId", fileID);
                dto.set("retCode", 0);
                dto.set("strJSBeforeCode", strJSBeforeCode);

            }
            return dto;
      }

    protected BaseUserGuideDTO onInfoList(BaseUserGuideDTO dto) throws Throwable {
            String userid = UserContext.getCurrent().getUserid();
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(userRoleDetailService.FIELD_USEROBJECTID, userid);
            List<UserRoleDetailDTO> userRoleDetails = userRoleDetailService.selectDefault(searchContextDTO);
            ArrayList<String> roleids = new ArrayList<>();
            for (UserRoleDetailDTO detail : userRoleDetails) {
                String userRoleId = detail.getUserRoleId();
                roleids.add(userRoleId);
            }
            String selectSQL = "SELECT * FROM T_BASE_USER_GUIDE WHERE IS_PUBLISHED=1";
            String title = dto.getFiletTitle();

            if (StringUtils.isNotEmpty(title)) {
                selectSQL += " and FILE_TITLE like  '%" + title + "%'";

            }

            String type = dto.getFileType();

            if (StringUtils.isNotEmpty(type)) {
                selectSQL += " and FILE_TYPE = '" + type + "'";

            }
            List<BaseUserGuideDTO> select = baseUserGuideService.executeSelectSQL(selectSQL, new ArrayList<>());
            HashMap<String, List<BaseUserGuideDTO>> hashMap = new HashMap<>();
            for (BaseUserGuideDTO IEntity : select) {
                BaseUserGuideDTO guide = new BaseUserGuideDTO();
                IEntity.copyTo(guide);
                String fileTargetRole = guide.getFileTargetRole();
                JSONArray parseArray = JSONObject.parseArray(fileTargetRole);
                boolean flag = true;
                for (int i = 0; i < parseArray.size(); i++) {
                    JSONObject jsonObject = parseArray.getJSONObject(i);
                    String srfkey = jsonObject.getString("srfkey");
                    if (roleids.contains(srfkey)) {
                        flag = false;
                        continue;
                    }
                }
                if (flag) {
                    continue;
                }

                String bizModule = guide.getBizModule();
                List<BaseUserGuideDTO> arrayList = hashMap.get(bizModule);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                }
                arrayList.add(guide);
                hashMap.put(bizModule, arrayList);
            }
            dto.set("content", hashMap);
            return dto;
        }
}
