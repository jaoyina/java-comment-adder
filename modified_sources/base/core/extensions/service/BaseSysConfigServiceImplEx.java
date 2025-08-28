package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONArray;
import com.deloitte.tms.base.core.base.dto.BaseSysConfigDTO;
import com.deloitte.tms.base.core.base.service.IBaseSysConfigService;
import com.deloitte.tms.base.core.base.service.impl.BaseSysConfigServiceImpl;
import com.deloitte.tms.base.core.common.dto.FileDTO;
import com.deloitte.tms.base.core.common.service.IFileService;
import com.deloitte.tms.base.core.extensions.portal.service.PortalServiceImpl;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import org.h2.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Priority;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Priority(100)
@Service
@Slf4j
public class BaseSysConfigServiceImplEx extends BaseSysConfigServiceImpl {

    @Value("${ibiz.filePath:/app/file/}")
    private String fileRoot;

    private String ConfigPath = "config";

    @Autowired
    IFileService fileservice;
    @Autowired
    IBaseUserService iBaseUserService;

    private String title;
    private String logo;
    private String welcome;
    private String frontpage;
    private String backgrd;
    private String style;
    private String direction;
    private String module;

    @Override
    protected void onAfterUpdate(BaseSysConfigDTO et) throws Throwable {
        super.onAfterUpdate(et);
        setValues(et);
    }

    @Override
    protected void onAfterCreate(BaseSysConfigDTO et) throws Throwable {
        super.onAfterCreate(et);
        setValues(et);
    }

    /*
     * 执行操作[Reset]
     */
    @Override
    protected void onReset(BaseSysConfigDTO baseSysConfig) throws Throwable {
        baseSysConfig.setSysName(null);
        baseSysConfig.setCompanyLogo(null);
        baseSysConfig.setWelcomePic(null);
        baseSysConfig.setFrontpagePic(null);
        baseSysConfig.setBrowserIcon(null);
        baseSysConfig.setLoginBackgrd(null);
        baseSysConfig.setSysStyle(null);
        baseSysConfig.setMenu_direction(null);
        baseSysConfig.setHomeModule(null);
        baseSysConfig.setLoginLogo(null);
        baseSysConfig.setLoginSysname(null);
        baseSysConfig.setFrontpageLogo(null);
        this.save(baseSysConfig);
    }


    /*** 设置Values的值
 * @param et 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void setValues(BaseSysConfigDTO et) throws Throwable {
        setTitle(et.getSysName());
        setLogo(getFilePath(et.getCompanyLogo()));
        setWelcome(getFilePath(et.getWelcomePic()));
        setFrontpage(getFilePath(et.getFrontpagePic()));
        setBackgrd(getFilePath(et.getLoginBackgrd()));
        setStyle(et.getSysStyle());
        setDirection(et.getMenu_direction());
        setModule(et.getHomeModule());
        copyLogoFile(et.getCompanyLogo());
        copyWelcomeFile(et.getWelcomePic());
        copyFrontpageFile(et.getFrontpagePic());
        copyBackgrdFile(et.getLoginBackgrd());
        copyIco(et.getBrowserIcon());
        copyLoginLogo(et.getLoginLogo());
        copyLoginSysname(et.getLoginSysname());
        copyFrontpageLogo(et.getFrontpageLogo());
//        BaseWebContext webContext = (BaseWebContext)WebContextBase.getCurrent();
//        webContext.getBaseSysConfigCacheMap().saveForever("BaseSysConfigCache", JSONObject.toJSONString(et));
    }

    @Override
    protected BaseSysConfigDTO onGetData(String key) throws Throwable {
        try {
            String userid = UserContext.getCurrent().getUserid();
            String username = UserContext.getCurrent().getUsername();
            String baseCompanyIdData = "*";
            BaseSysConfigDTO baseSysConfigDTO = null;
            if(!"ibzadmin".equals(username)){
                SearchContextDTO scuser = new SearchContextDTO();
                scuser.eq(IBaseUserService.FIELD_BASEUSERID,userid);
                BaseUserDTO baseUser = iBaseUserService.selectOne(scuser,true);
                if(baseUser != null && !ObjectUtils.isEmpty(baseUser.getBaseCompanyId4Data())){
                    baseSysConfigDTO = this.getSysConfigData(baseUser.getBaseCompanyId4Data());
                }
                if(baseSysConfigDTO != null){
                    return baseSysConfigDTO;
                }
            }
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseSysConfigService.FIELD_BASE_COMPANY_ID_DATA,baseCompanyIdData);
            List<BaseSysConfigDTO> sysConfigDTOList = this.selectDefault(sc);
            if (ObjectUtils.isEmpty(sysConfigDTOList)) {
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "没有默认数据");
            }
            return sysConfigDTOList.stream()
                    .filter(o->o.getBaseSysConfigName() == null || !o.getBaseSysConfigName().startsWith(PortalServiceImpl.OPEN_MY_MENU_CONFIG_NAME_PREFIX))
                    .sorted(Comparator.comparing(BaseSysConfigDTO::getUpdateDate).reversed()).collect(Collectors.toList()).get(0);
        } catch (Throwable e) {
            log.error(e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    /*** 执行getSysConfigData操作
 * @param baseCompanyIdData 唯一标识符字符串
 * @return 返回BaseSysConfigDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public BaseSysConfigDTO getSysConfigData(String baseCompanyIdData) throws Throwable {
        try {
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseSysConfigService.FIELD_BASE_COMPANY_ID_DATA,baseCompanyIdData);
            List<BaseSysConfigDTO> sysConfigDTOList = this.selectDefault(sc);
            if (ObjectUtils.isEmpty(sysConfigDTOList)) {
                return null;
            }
            return sysConfigDTOList.stream()
                    .filter(o->o.getBaseSysConfigName() == null || !o.getBaseSysConfigName().startsWith(PortalServiceImpl.OPEN_MY_MENU_CONFIG_NAME_PREFIX))
                    .sorted(Comparator.comparing(BaseSysConfigDTO::getUpdateDate).reversed()).collect(Collectors.toList()).get(0);
        } catch (Throwable e) {
            log.error(e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    /*** 执行copyFrontpageLogo操作
 * @param frontpageLogo 分页参数
 */
    public void copyFrontpageLogo(String frontpageLogo){
        log.info("frontpageLogo============" + frontpageLogo);
        if(StringUtils.isNullOrEmpty(frontpageLogo)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "frontpageLogo.png");
        }else {
            copyFile(getFilePath(frontpageLogo),fileRoot + ConfigPath + File.separator + "frontpageLogo.png");
        }
    }

    /*** 执行copyLoginSysname操作
 * @param loginSysname 名称
 */
    public void copyLoginSysname(String loginSysname){
        log.info("loginSysname============" + loginSysname);
        if(StringUtils.isNullOrEmpty(loginSysname)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "loginSysname.png");
        }else {
            copyFile(getFilePath(loginSysname),fileRoot + ConfigPath + File.separator + "loginSysname.png");
        }
    }

    /*** 执行copyLoginLogo操作
 * @param loginLogo 字符串参数
 */
    public void copyLoginLogo(String loginLogo){
        log.info("loginLogo============" + loginLogo);
        if(StringUtils.isNullOrEmpty(loginLogo)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "loginLogo.png");
        }else {
            copyFile(getFilePath(loginLogo),fileRoot + ConfigPath + File.separator + "loginLogo.png");
        }
    }

    /*** 执行copyIco操作
 * @param ico 字符串参数
 */
    public void copyIco(String ico){
        log.info("ico============" + ico);
        if(StringUtils.isNullOrEmpty(ico)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "favicon.ico");
        }else {
            copyFile(getFilePath(ico),fileRoot + ConfigPath + File.separator + "favicon.ico");
        }
    }

    /*** 执行copyBackgrdFile操作
 * @param backgrd 字符串参数
 */
    public void copyBackgrdFile(String backgrd){
        log.info("backgrd============" + backgrd);
        if(StringUtils.isNullOrEmpty(backgrd)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "backgrd.png");
        }else {
            copyFile(getFilePath(backgrd),fileRoot + ConfigPath + File.separator + "backgrd.png");
        }
    }

    /*** 执行copyFrontpageFile操作
 * @param frontpage 分页参数
 */
    public void copyFrontpageFile(String frontpage){
        log.info("frontpage============" + frontpage);
        if(StringUtils.isNullOrEmpty(frontpage)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "frontpage.png");
        }else {
            copyFile(getFilePath(frontpage),fileRoot + ConfigPath + File.separator + "frontpage.png");
        }
    }

    /*** 执行copyWelcomeFile操作
 * @param welcome 字符串参数
 */
    public void copyWelcomeFile(String welcome){
        log.info("welcome============" + welcome);
        if(StringUtils.isNullOrEmpty(welcome)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "welcome.png");
        }else {
            copyFile(getFilePath(welcome),fileRoot + ConfigPath + File.separator + "welcome.png");
        }
    }

    /*** 执行copyLogoFile操作
 * @param logo 字符串参数
 */
    public void copyLogoFile(String logo){
        log.info("logo============" + logo);
        if(StringUtils.isNullOrEmpty(logo)) {
            deleteFile(fileRoot + ConfigPath + File.separator + "logo.png");
        }else {
            copyFile(getFilePath(logo),fileRoot + ConfigPath + File.separator + "logo.png");
        }
    }

    /*** 删除相关资源
 * @param path 路径信息
 */
    public void deleteFile(String path) {
        File file = new File(path);
        if (file.exists() && file.isFile()) {
            if(!file.delete()){
                log.error("File delete error!");
            }
        }
    }

    /*** 执行copyFile操作
 * @param pathname 名称
 * @param pathnamew 名称
 */
    public void copyFile(String pathname, String pathnamew){
        File alwaystxt = new File(pathname);
        log.info("pathname============"+pathname);
        File file = new File(pathnamew);
        log.info("pathnamew============"+pathnamew);
        if (alwaystxt.exists()) {
            File file2 = new File(fileRoot + ConfigPath);
            if(!file2.exists()) {
                file2.mkdirs();
            }
            if (!file.exists()) {
                try {
                    if(!file.createNewFile()) {
                        log.error("File create error!");
                    }
                } catch (IOException e) {
                    log.error(e.getMessage());
                }
//				file = new File(pathnamew);
            }
            try (
                    FileOutputStream fout = new FileOutputStream(file);
                    FileInputStream fin = new FileInputStream(alwaystxt);
            ) {
                int length = 0;
                byte[] buffer = new byte[10 * 1024];
                while (length >= 0) {
                    length = fin.read(buffer);
                    fout.write(buffer);
                }
            } catch (IOException e) {
                log.error("拷贝文件失败" + e.getMessage());
                log.error(e.getMessage());
            }
        }
    }


    //获取文件路径
    public String getFilePath(String pic) {
        String path = "";
        try{
            if(!StringUtils.isNullOrEmpty(pic)) {
                JSONArray jsonarray = JSONArray.parseArray(pic);
                if(jsonarray!=null && jsonarray.size() > 0){
                    String fileId = jsonarray.getJSONObject(0).getString("id");
                    String mainPath = fileRoot;

                    SearchContextDTO searchContextDTO = new SearchContextDTO();
                    searchContextDTO.eq(fileservice.FIELD_FILE_ID, fileId);
                    FileDTO  file= fileservice.selectOne(searchContextDTO, true);
                    path = mainPath + file.getLocalPath();
                }
            }
        }catch(Throwable e){
            log.error("获取文件路径失败");
            log.error(e.getMessage());
        }
        return path;
    }

    /*** 获取Title的值
 * @return 返回字符串结果
 */
    public String getTitle() {
        return title;
    }

    /*** 设置Title的值
 * @param title 字符串参数
 */
    public void setTitle(String title) {
        this.title = title;
    }

    /*** 获取Logo的值
 * @return 返回字符串结果
 */
    public String getLogo() {
        return logo;
    }

    /*** 设置Logo的值
 * @param logo 字符串参数
 */
    public void setLogo(String logo) {
        this.logo = logo;
    }

    /*** 获取Welcome的值
 * @return 返回字符串结果
 */
    public String getWelcome() {
        return welcome;
    }

    /*** 设置Welcome的值
 * @param welcome 字符串参数
 */
    public void setWelcome(String welcome) {
        this.welcome = welcome;
    }

    /*** 获取Frontpage的值
 * @return 返回字符串结果
 */
    public String getFrontpage() {
        return frontpage;
    }

    /*** 设置Frontpage的值
 * @param frontpage 分页参数
 */
    public void setFrontpage(String frontpage) {
        this.frontpage = frontpage;
    }

    /*** 获取Backgrd的值
 * @return 返回字符串结果
 */
    public String getBackgrd() {
        return backgrd;
    }

    /*** 设置Backgrd的值
 * @param backgrd 字符串参数
 */
    public void setBackgrd(String backgrd) {
        this.backgrd = backgrd;
    }

    /*** 获取Style的值
 * @return 返回字符串结果
 */
    public String getStyle() {
        return style;
    }

    /*** 设置Style的值
 * @param style 字符串参数
 */
    public void setStyle(String style) {
        this.style = style;
    }

    /*** 获取Direction的值
 * @return 返回字符串结果
 */
    public String getDirection() {
        return direction;
    }

    /*** 设置Direction的值
 * @param direction 字符串参数
 */
    public void setDirection(String direction) {
        this.direction = direction;
    }

    /*** 获取Module的值
 * @return 返回字符串结果
 */
    public String getModule() {
        return module;
    }

    /*** 设置Module的值
 * @param module 字符串参数
 */
    public void setModule(String module) {
        this.module = module;
    }


}
