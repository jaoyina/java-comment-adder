package com.deloitte.tms.base.core.extensions.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.deloitte.tms.base.core.base.dto.BasecollectionperiodRuleDTO;
import com.deloitte.tms.base.core.base.dto.MsgIntNotificationDTO;
import com.deloitte.tms.base.core.base.service.IBasecollectionperiodRuleService;
import com.deloitte.tms.base.core.base.service.IMsgIntNotificationService;
import com.deloitte.tms.base.core.base.service.impl.MsgIntNotificationServiceImpl;
import com.deloitte.tms.base.core.common.dto.MsgSendQueueDTO;
import com.deloitte.tms.base.core.common.service.IMsgSendQueueService;
import com.deloitte.tms.base.core.msgqueue.util.MsgQueueMessages;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.msg.bean.TaxCalendarFinishBean;
import com.deloitte.tms.base.msg.event.TaxCalendarFinishEvent;
import com.deloitte.tms.base.srv.msgqueue.MsgQueueUtils;
import com.deloitte.tms.core.event.IEventListener;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.messagebus.service.MsbManager;
import com.deloitte.tms.core.result.ServiceResponse;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.database.mybatis.util.MybatisSqlUtil;
import net.ibizsys.central.dataentity.service.IDEMethodDTORuntime;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.dataentity.ds.IPSDEDataSet;
import net.ibizsys.model.dataentity.service.IPSDEMethodDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.msg.MsgTypes;
import net.ibizsys.runtime.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.List;

@Priority(100)
@Service
@Slf4j
public class MsgIntNotificationServiceImplEx extends MsgIntNotificationServiceImpl implements IEventListener<TaxCalendarFinishEvent> {

    // 代办
    private final static String MSG_TYPE_TODO = "0";
    // 已办
    private final static String MSG_TYPE_DONE = "1";
    // 待阅
    private final static String MSG_TYPE_NOT_READ = "2";
    // 已阅
    private final static String MSG_TYPE_READ = "3";

    @Autowired
    IMsgSendQueueService msgSendQueueService;

    @Autowired
    IBasecollectionperiodRuleService basecollectionperiodRuleService;

    public MsgIntNotificationServiceImplEx() {
        super();
        MsbManager.addEventListener(TaxCalendarFinishEvent.class, this);
    }

    @Override
    protected void onAfterMsgQueueCreate(MsgIntNotificationDTO dto) throws Throwable {

        // super.onAfterMsgQueueCreate(msgIntNotification);

        MsgSendQueueDTO et = new MsgSendQueueDTO();
        dto.copyTo(et);
        String msgSendQueueId = et.getMsgSendQueueId();

        SearchContextDTO selectCond = new SearchContextDTO();
        selectCond.eq(IMsgIntNotificationService.FIELD_MSGSENDQUEUEID, msgSendQueueId);
        List<MsgIntNotificationDTO> select = this.selectDefault(selectCond);
        if (!select.isEmpty()) {
            return;
        }
        // Base本身不提供创建MsgSendQueue的界面，触发此方法的场景是，
        // 1)子系统同步MsgSendQueue数据到Base
        // 2)Base本身有什么业务逻辑需要写入MsgSendQueue表，比如日历

        if (MsgTypes.INTERNAL == et.getMsgType()) {
            // 如果是系统内部消息，则转储到MsgIntNotification表
            // 目标账户列表
            String strDstUsers = et.getDstUsers();
            // 将目标消息根据账户数逐条转储到MsgIntNotification表
            if (StringUtils.isNotBlank(strDstUsers)) {
                try {
                    String[] addrs = strDstUsers.split(";");
                    for (String addr : addrs) {
                        if (StringUtils.isNotBlank(addr)) {
                            MsgIntNotificationDTO intNtf = new MsgIntNotificationDTO();
                            intNtf.setAttribute1(et.getUserData());
                            intNtf.setAttribute2(et.getUserData2());
                            intNtf.setAttribute3(et.getUserData4());
                            // 来源消息队列ID
                            intNtf.setMsgSendQueueId(msgSendQueueId);
                            // 消息标题
                            intNtf.setInfoType(et.getUserData3());
                            intNtf.setSubject(et.getSubject());
                            // 消息内容
                            String content = et.getContent();
                            intNtf.setContent(content);
                            // 发送者标识
                            intNtf.setSendTag(et.getSendTag());
                            // 重要程度
                            intNtf.setImportanceFlag(et.getImportanceFlag());
                            // 内容类型
                            intNtf.setContentType(et.getContentType());
                            // 附件
                            // <a
                            // href='/tom/tom/jsp/tomcase/tomcaselisthoperationeditview.jsp?srfkey=B00DFE52-7537-450D-9536-9AB988082067&phase=30'
                            // target="_blank">请添加对0712test1执行阶段新增记录的回复。</a>
                            if (content != null && content.contains("srfkey=")) {
                                String srfKey = content.split("srfkey=")[1].split("&")[0];
                                intNtf.setFileAT(srfKey);
                            }
                            intNtf.setFileAT2(et.getFileAT2());
                            intNtf.setFileAT3(et.getFileAT3());
                            intNtf.setFileAT4(et.getFileAT4());
                            // 目标用户
                            intNtf.setDstUsers(addr);
                            // 目标地址（内部消息用不到）
                            intNtf.setDstAddresses(null);
                            // 未读
                            intNtf.setIsRead(Integer.valueOf(StaticDict.YesNo.ITEM_0.getValue()));
                            //20200904 代办
                            intNtf.setIsdone(Integer.valueOf(StaticDict.YesNo.ITEM_0.getValue()));

                            this.create(intNtf);
                        }
                    }
                } catch (Exception ex) {
                    String error =String.format(MsgQueueMessages.E_COPY_TO_INT_NTF_FAILED.getText(),
                            ex.getMessage(), msgSendQueueId);

                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(), error);
                } finally {
                    List<String> msgSendQueueIdList = new ArrayList<>();
                    msgSendQueueIdList.add(et.getMsgSendQueueId());
                    msgSendQueueService.remove(msgSendQueueIdList);
                }

            } else {
                // 有消息数据，但是目标账户为空
                    String error = String.format(MsgQueueMessages.W_COPY_TO_INT_NTF_NO_ACCOUNT.getText(),
                        msgSendQueueId);
                log.warn(error);
            }
        }
    }

    /*** 执行msgClose操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void msgClose(MsgIntNotificationDTO dto) throws Throwable {
    	this.get(dto, true);
    	dto.setIsRead(1);
    	MsgQueueUtils.readMsg(dto.getMsgSendQueueId());
    	this.update(dto);
    }

    /*** 执行fetchDefault操作
 * @param dto 数据传输对象
 * @return 返回Page<MsgIntNotificationDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<MsgIntNotificationDTO> fetchDefault(ISearchContextDTO dto) throws Throwable {
        if (!dto.contains("msgtype")) {
            return super.fetchDefault(dto);
        }

        IPSDEDataSet iPSDEDataSet = this.getDataEntityRuntime().getPSDataEntity().getPSDEDataSet("Default", false);
        fillDefaultSort(dto, iPSDEDataSet);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page page = MybatisSqlUtil.composePage(dto);
        String strDBType = this.getDataEntityRuntime().getSysDBSchemeRuntime().getDBType();
        QueryWrapper<Object> query = new QueryWrapper<>();
        MybatisSqlUtil.composeDataSet(null, this.getDataEntityRuntime(), iPSDEDataSet, strDBType, dto, query);

        // 查看更多 附加条件
        query.eq(IMsgIntNotificationService.FIELD_DSTUSERS, UserContext.getCurrent().getUserid());
        String msgType = dto.get("msgtype").toString();
        switch (msgType) {
            case MSG_TYPE_TODO:
                // 待办
                query.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "10");
                query.and(qw -> qw.isNull(IMsgIntNotificationService.FIELD_ISDONE).or().eq(IMsgIntNotificationService.FIELD_ISDONE,0));
                break;
            case MSG_TYPE_DONE:
                // 已办
                query.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "10");
                query.eq(IMsgIntNotificationService.FIELD_ISDONE, 1);
                break;
            case MSG_TYPE_NOT_READ:
                // 待阅
                query.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "20");
                query.and(qw -> qw.isNull(IMsgIntNotificationService.FIELD_ISREAD).or().eq(IMsgIntNotificationService.FIELD_ISREAD,0));
                break;
            case MSG_TYPE_READ:
                // 已阅
                query.eq(IMsgIntNotificationService.FIELD_INFO_TYPE, "20");
                query.eq(IMsgIntNotificationService.FIELD_ISREAD, 1);
                break;
            default:
                throw new BusinessException("消息类型错误：" + msgType);
        }

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<MsgIntNotificationDTO> results = getMapper().fetchDefault(page, dto, query, genSearchConteData(dto));
        IPSDEMethodDTO iPSDEMethodDTO = iPSDEDataSet.getPSDEDataSetReturnMust().getPSDEMethodDTOMust();
        IDEMethodDTORuntime iDEMethodDTORuntime = this.getDataEntityRuntime().getDEMethodDTORuntime(iPSDEMethodDTO, false);
        for(MsgIntNotificationDTO item : results.getRecords()) {
            item.setDEMethodDTORuntime(iDEMethodDTORuntime);
        }
        return new PageImpl<>(results.getRecords(), dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), results.getTotal());
    }

    /*** 执行fired操作
 * @param arg0 参数
 * @return 返回ServiceResponse类型的对象
 */
    @Override
    public ServiceResponse fired(TaxCalendarFinishEvent arg0) {
        TaxCalendarFinishBean bean = (TaxCalendarFinishBean)arg0.revertEventBean();
        log.debug(arg0.getEventData());
        log.debug("{},{},{}", bean.getPeriod(), bean.getTaxname(), bean.getTaxpayer());
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        try {
            searchContextDTO.eq(IMsgIntNotificationService.FIELD_ATTRIBUTE1, bean.getTaxpayer());
            searchContextDTO.eq(IMsgIntNotificationService.FIELD_ATTRIBUTE2, bean.getPeriod());
            searchContextDTO.eq(IMsgIntNotificationService.FIELD_ATTRIBUTE3, bean.getTaxname());
            ArrayList<MsgIntNotificationDTO> select = (ArrayList<MsgIntNotificationDTO>) this.selectDefault(searchContextDTO);
            for(MsgIntNotificationDTO tion:select) {
                tion.setIsdone(1);
                this.save(tion);
            }
            searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(IBasecollectionperiodRuleService.FIELD_BASE_TAX_PAYERNAME, bean.getTaxpayer());
            searchContextDTO.eq(IBasecollectionperiodRuleService.FIELD_PERIOD_NAME, bean.getPeriod());
            searchContextDTO.eq(IBasecollectionperiodRuleService.FIELD_TAX_TYPE, bean.getTaxname());
            ArrayList<BasecollectionperiodRuleDTO> details = (ArrayList<BasecollectionperiodRuleDTO>) basecollectionperiodRuleService.selectDefault(searchContextDTO);
            for(BasecollectionperiodRuleDTO detail :details) {
                detail.setIsComplete(1);
                basecollectionperiodRuleService.save(detail);
            }
        } catch (Exception e) {
            log.error(String.valueOf(e));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
        return new ServiceResponse();
    }
}