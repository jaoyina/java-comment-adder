package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseSplitratioLDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseSplitratioLServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.DataTypes;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Priority(100)
@Service
@Slf4j
public class BaseSplitratioLServiceImplEx extends BaseSplitratioLServiceImpl {

    /*** 执行onBeforeUpdate操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onBeforeUpdate(BaseSplitratioLDTO dto) throws Throwable {

        if( !"".equals(Objects.toString(dto.get("BASE_SPLITRATIO_LID"))) && Objects.toString(dto.get("BASE_SPLITRATIO_LID"))!=null){
            super.onBeforeUpdate(dto);
        }
        String hid=dto.getBaseSplitratioHId();
        String flag=calculateTaxSplit(hid);
//        AjaxActionResult a =  this.getWebContext().getCurAjaxActionResult();
//        a.setExtAttr("flag",flag);

        //“0”从新加权计算
        if("0".equals(flag)){
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(this.FIELD_BASE_SPLITRATIO_HID, hid);
            List<BaseSplitratioLDTO> list=this.selectDefault(searchContextDTO);
            BigDecimal num = BigDecimal.ZERO;
            if(!list.isEmpty()){
                for(BaseSplitratioLDTO bs: list){
                    num = num.add(bs.getThroughput());
                }
                for(BaseSplitratioLDTO bs2:list){
                    if (num.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal splt = bs2.getThroughput().divide(num, 4, BigDecimal.ROUND_HALF_UP);
                        bs2.setTaxSplitRatio(splt);
                        super.onBeforeUpdate(bs2);
                    }
                }
            }
        }
    }

    /*** 计算或运算相关数据
 * @param hid 唯一标识符字符串
 * @return 返回字符串结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public String calculateTaxSplit(String hid) throws Throwable{
        List<Object> list = new ArrayList<>();
        list.add(hid);
        list.add(hid);
        String strSql = "";
        strSql += "select ";
        strSql += " round(t2.THROUGHPUT/t2.sum1,4) as TAX_SPLIT_RATIO,";
        strSql += " THROUGHPUT,GL_SPLIT_RATIO,BASE_SPLITRATIO_LID";
        strSql += "  from    ";
        strSql += "    (SELECT ";
        strSql += "               (select sum(THROUGHPUT) sum1";
        strSql += "                  from T_BASE_SPLITRATIO_L";
        strSql += "                  WHERE (BASE_SPLITRATIO_HID =? )) sum1,       ";
        strSql += "                       t1.GL_SPLIT_RATIO,";
        strSql += "                       t1.THROUGHPUT,";
        strSql += "                       t1.BASE_SPLITRATIO_LID";
        strSql += "                  FROM T_BASE_SPLITRATIO_L t1 ";
        strSql += "                 WHERE ( t1.BASE_SPLITRATIO_HID = ? )) t2";
        List<BaseSplitratioLDTO> arrayList= this.executeSelectSQL(strSql, list);

        double rateTotal=0.0;
        if(!arrayList.isEmpty()){
            for(BaseSplitratioLDTO et:arrayList){
                BaseSplitratioLDTO baseSplitratioL=new BaseSplitratioLDTO();
                et.copyTo(baseSplitratioL);
                BigDecimal taxSplitRatio=baseSplitratioL.getTaxSplitRatio();
                rateTotal += null == taxSplitRatio ? 0.0 : taxSplitRatio.doubleValue();

            }
        }
        //分摊比例无法整除的情况下 就不自动计算保存
        if(rateTotal==1&&!arrayList.isEmpty()){
            for(BaseSplitratioLDTO et:arrayList){
                BaseSplitratioLDTO baseSplitratioL=new BaseSplitratioLDTO();
                et.copyTo(baseSplitratioL);
                String baseId=baseSplitratioL.getBaseSplitratioLId();
                BigDecimal taxSplitRatio=baseSplitratioL.getTaxSplitRatio();
                List<Object> objectList = new ArrayList<>();
                objectList.add(DataTypes.DECIMAL,taxSplitRatio);
                objectList.add(baseId);
                //	this.getService().executeRaw(updateSql, sp1);
            }
        }

        String totalSql="select tax_split_ratio,throughput from t_base_splitratio_l where base_splitratio_hid=?";
        List<Object> objectList = new ArrayList<>();
        objectList.add(hid);
        List<BaseSplitratioLDTO> arrayList1= this.executeSelectSQL(totalSql, objectList);
        Double sumTotal=0.0;
        int numberTotal=0;
        int size=arrayList1.size();

        if(!arrayList1.isEmpty()){
            for(BaseSplitratioLDTO et:arrayList1){
                BaseSplitratioLDTO baseSplitratioL=new BaseSplitratioLDTO();
                et.copyTo(baseSplitratioL);

                Double total= DataObject.getDoubleValue(baseSplitratioL.getTaxSplitRatio(),0.0);
                total=Double.parseDouble(String.format("%.4f", total));
                //if(total!=0.0){
                numberTotal++;
                //}
                sumTotal+=total;
            }
        }
        //如果数据库中的税务分摊税率都有值，并且和为100，就不进行提示
        if((size==numberTotal)&&sumTotal==1){
            return "1";
        }
        return "0";
    }

}
