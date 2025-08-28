package com.deloitte.tms.base.core.base.dataimport;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dataimport.param.BaseOrgImportParam;
import com.deloitte.tms.base.core.base.dataimport.worker.BaseOrgImportWorker;
import com.deloitte.tms.base.core.common.service.IFileService;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.enums.BgTaskTypeEnums;
import com.deloitte.tms.core.enums.CommonFlagEnums;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.result.FileInfo;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.bgtask.IFrmBgTaskService;
import com.deloitte.tms.core.service.bgtask.vo.BgTaskCreateVo;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.file.FileUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportResultVo;
import com.deloitte.tsuite.core.service.handler.IFileDecryptHandler;
import net.ibizsys.central.dataentity.service.DEServiceAPIRuntimeException;
import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.service.IR8DEServiceAPIRuntime;
import net.ibizsys.central.r8.service.IR8SysServiceAPIRuntime;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.util.EntityError;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class BaseUserResourceEX  {

    private static final Log log = LogFactory.getLog(BaseUserResourceEX.class);
    @Autowired
    IFileService fileService;

    @Autowired
    private CoreFileService coreFileService;
    @Autowired
    IR8SystemGateway r8SystemGateway;

    private IR8SysServiceAPIRuntime sysServiceAPIRuntime;

    private IR8DEServiceAPIRuntime deServiceAPIRuntime;

    protected IR8SysServiceAPIRuntime getSysServiceAPIRuntime() {
        if (this.sysServiceAPIRuntime == null) {
            this.sysServiceAPIRuntime = (IR8SysServiceAPIRuntime) r8SystemGateway.getSystemRuntime("base")
                    .getSysServiceAPIRuntime("BASE_INTERFACE", false);
        }
        return this.sysServiceAPIRuntime;
    }

    protected IR8DEServiceAPIRuntime getDEServiceAPIRuntime() {
        if (deServiceAPIRuntime == null) {
            deServiceAPIRuntime = (IR8DEServiceAPIRuntime) this.getSysServiceAPIRuntime().getDEServiceAPIRuntime("BASEUSER", false);
        }
        return deServiceAPIRuntime;
    }
    /*** 执行importData操作
 * @param importtag 标签
 * @param params 参数
 * @param multipartFile 文件对象
 * @return 返回ResponseEntity类型的对象
 */
    @RequestMapping(name="BaseUser_importData_BgTask", method = RequestMethod.POST, value = "/baseusers/importdata_bgtask")
    public ResponseEntity importData(
            @RequestParam(name = "srfimporttag", required = false) String importtag,
            @RequestParam Map<String, Object> params,
            @RequestParam(name = "file", required = true) MultipartFile multipartFile
    ) {
        try {
            MultipartFile[] multipartFiles = {multipartFile};
            JSONArray fileArray = onUpload(multipartFiles);

            BgTaskCreateVo<BaseOrgImportParam> createVo = new BgTaskCreateVo<>();
            BaseOrgImportParam param = new BaseOrgImportParam();
			param.setParams(params);
			param.setFileArray(fileArray);
			param.setImporttag(importtag);

            BaseOrgImportWorker worker = new BaseOrgImportWorker();
            worker.setTaskParam(param);
            createVo.setBgTaskWorker(worker);
            createVo.setTimeoutMinutes(60 * 24);
            createVo.setAutoRedoFlag(CommonFlagEnums.N.getCode());
            createVo.setTaskFunctionName("BASE-基础信息设置-用户管理-导入用户信息");
            createVo.setTaskTitle("BASE-基础信息设置-用户管理-导入用户信息");
            createVo.setBgTaskTypeEnums(BgTaskTypeEnums.EXCEL_IMPORT);
            IFrmBgTaskService frmBgTaskService = ServiceFactory.getService(IFrmBgTaskService.class);
            String bgTaskId = frmBgTaskService.createBgTask(createVo);
            ImportResultVo obj = new ImportResultVo();
            Map<Integer, EntityError> entityErrorMap = new HashMap<>();
            EntityError entityError = new EntityError();
            entityError.setErrorInfo("已转入后台处理，请通过消息中心查看处理进度！");
            entityErrorMap.put(1, entityError);
            obj.setErrorinfo(entityErrorMap);

            return ResponseEntity.status(HttpStatus.OK).body(obj);
        } catch (Throwable e) {
            log.error(e.getMessage(), e);
            throw new DEServiceAPIRuntimeException(this.getDEServiceAPIRuntime(), String.format("导入数据发生异常:%s", e.getMessage()), e);
        }
    }

    protected JSONArray onUpload(MultipartFile[] multipartFiles) {
        if (multipartFiles.length == 0) {
            throw new SystemRuntimeException(null, "未设置上传文件。");
        }
        try {
            JSONArray array = new JSONArray();
            String rootDir = CoreConfigHelper.getUploadFilePath();
            if (!rootDir.endsWith(File.separator)) {
                rootDir = rootDir + File.separator;
            }
            FileUtil.correctDir(rootDir);
            rootDir = rootDir + DateUtil.getTodayDate() + File.separator + ServiceContext.getUserId() + File.separator;

            File rootDirFile = new File(rootDir);
            if (!FileUtil.existsDir(rootDir)) {
                rootDirFile.mkdirs();
            }
            for (MultipartFile multipartFile : multipartFiles) {
                // 获取文件名
                String fileName = multipartFile.getOriginalFilename();

                String fileFullPath = rootDir + fileName;
                FileUtil.correctDir(fileFullPath);

                File file = new File(fileFullPath);

                String fileSuffix = "";
                if (fileName != null && fileName.indexOf(".") >= 0 && fileName.length() >= 4) {
                    fileSuffix = fileName.substring(fileName.lastIndexOf(".") + 1);
                }
                List<String> encryptFileTypeList = StringUtil.toListBySplit(CoreContextUtil.getCommonContextProperty(
                        "upload.encrypt.fileType", "xls,xlsx", "文件加密类型名单"));
                boolean useMockMultipartFile = CoreContextUtil.getCommonBooleanContextProperty(
                        "upload.encrypt.use.mockMultipartFile", false, "全程使用解密后自构造MultipartFile");
                IFileDecryptHandler fileDecryptHandler = CoreContextUtil.getSpringBean(IFileDecryptHandler.class);
                if (fileDecryptHandler != null && encryptFileTypeList.contains(fileSuffix) && !useMockMultipartFile) {
//					inputStream = fileDecryptHandler.decryptFile(inputStream);
                    multipartFile = fileDecryptHandler.decryptFile(multipartFile);
                    if (multipartFile == null) {
                        throw new BusinessException("上传文件流解密结果异常，请检查解密方法");
                    }
                }

                InputStream inputStream = multipartFile.getInputStream();

                FileCopyUtils.copy(inputStream, Files.newOutputStream(file.toPath()));

                if (!FileUtil.existsFile(fileFullPath)) {
                    throw new SystemRuntimeException(null, "文件创建失败:" + fileFullPath);
                }

                // 文件落库
                FileInfo fileInfo = coreFileService.uploadFile(file);
                if (fileInfo != null && fileInfo.getId() != null) {
                    JSONObject item = new JSONObject();
                    item.put("id", fileInfo.getId());
                    item.put("fileid", fileInfo.getId());
                    item.put("name", fileName);
                    item.put("filename", fileName);
                    item.put("size", multipartFile.getSize());
                    array.add(item);
                } else {
                    throw new SystemRuntimeException(null, "文件上传失败:" + fileName);
                }
            }
            return array;
        } catch (Throwable e) {
            log.error(e);
            throw new SystemRuntimeException(null, "文件上传失败:" + e.getMessage());
        }
    }

}
