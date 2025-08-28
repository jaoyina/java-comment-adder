package com.deloitte.tms.base.core.service.dto;


public class FileObjDTO {
    private String FileId;
    /*** 获取FileId的值
 * @return 返回字符串结果
 */
    public String getFileId() {
        return FileId;
    }
    /*** 设置FileId的值
 * @param fileId 唯一标识符字符串
 */
    public void setFileId(String fileId) {
        FileId = fileId;
    }
    /*** 获取FileName的值
 * @return 返回字符串结果
 */
    public String getFileName() {
        return FileName;
    }
    /*** 设置FileName的值
 * @param fileName 名称
 */
    public void setFileName(String fileName) {
        FileName = fileName;
    }
    private String FileName;
}
