package com.deloitte.tms.base.core.base.dataimport.worker;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dataimport.param.BaseOrgImportParam;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.orm.FrmBgTask;
import com.deloitte.tms.core.repository.mybatis.bgtask.FrmBgTaskDao;
import com.deloitte.tms.core.result.BgTaskResult;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportResultVo;
import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.R8SystemGateway;
import net.ibizsys.central.r8.service.IR8DEServiceAPIRuntime;
import net.ibizsys.central.r8.service.IR8SysServiceAPIRuntime;
import net.ibizsys.central.r8.util.SpringContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * TraTaxReportExportWorker
 *
 * @author songyubo 2023/4/21 15:37
 */
public class BaseOrgImportWorker extends BaseBgTaskWorker<BaseOrgImportParam>   {

    @Autowired
    IR8SystemGateway r8SystemGateway;

    private IR8SysServiceAPIRuntime sysServiceAPIRuntime;

    private IR8DEServiceAPIRuntime deServiceAPIRuntime;

    protected IR8SysServiceAPIRuntime getSysServiceAPIRuntime() {
        r8SystemGateway = SpringContextHolder.getApplicationContext().getBean(R8SystemGateway.class);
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
    /*** 执行doCall操作
 * @return 返回BgTaskResult<?>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public BgTaskResult<?> doCall() throws Throwable {
        //获取用户导入参数及文件
        BaseOrgImportParam taskParam = getTaskParam();
        String importtag = taskParam.getImporttag();
        JSONArray fileArray = taskParam.getFileArray();
        Map<String, Object> params = taskParam.getParams();
        JSONObject jsonObject = fileArray.getJSONObject(0);
        File excelFile = ServiceFactory.getService(CoreFileService.class).downloadFile(jsonObject.getString("fileid"));
        MultipartFile multipartFile = convert(excelFile);
        try {
            //执行导入逻辑，获取导入结果
            Object obj = this.getSysServiceAPIRuntime().invokeDEImportData("BASE_INTERFACE", null, null, "BASEUSER", importtag, multipartFile, params);
            FrmBgTaskDao frmBgTaskDao = CoreContextUtil.getSpringBean(FrmBgTaskDao.class);
            FrmBgTask bgTask = frmBgTaskDao.getByUuid(getBgTaskId());
            //获取导入的结果错误反馈文件，记录到bg_task里面
            JSONObject errorfile = ((ImportResultVo) obj).getErrorfile();
            bgTask.setFileInfoJson(errorfile.toJSONString());
            frmBgTaskDao.update(bgTask);
            //获取导入的错误信息，记录到结果
            Object errorinfo = ((ImportResultVo) obj).getErrorinfo();
            HashMap<String,Object> errorinfoMap = (HashMap<String, Object>) errorinfo;
            Object infoList = errorinfoMap.get("infoList");
            boolean isError = (boolean) errorinfoMap.get("error");
            if (isError){
                return BgTaskResult.error(getBgTaskId(),JSONObject.toJSONString(infoList), "失败！");
            }else {
                return BgTaskResult.success(getBgTaskId(), JSONObject.toJSONString(infoList) ,"成功！");
            }
        } catch (Throwable e) {
            logger.error(e.getMessage(), e);
            return BgTaskResult.error(getBgTaskId(),e.getMessage(), "失败！");
        }
    }

    /*** 转换数据格式或类型
 * @param file 文件对象
 * @return 返回MultipartFile类型的对象
 * @throws IOException 当发生IO相关错误时抛出
 */
    public static MultipartFile convert(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile("file",
                file.getName(), "text/plain", input);
        return multipartFile;
    }

}
