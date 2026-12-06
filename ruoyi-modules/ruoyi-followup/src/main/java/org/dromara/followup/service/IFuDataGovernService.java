package org.dromara.followup.service;

import java.io.InputStream;
import java.util.Map;

/**
 * 数据治理：历史临床研究数据导入、科研数据导出、患者随访摘要
 *
 * @author followup
 */
public interface IFuDataGovernService {

    /**
     * 导入历史数据到表单（Excel 首行为表头：姓名、手机号、[身份证号]、[性别]、[出生日期]、[填写日期]，其余列为变量编码或变量名称）
     *
     * @param formId    已发布的表单ID
     * @param projectId 项目ID（可空）
     * @param in        Excel 输入流
     * @return 导入结果：success 成功行数、newPatient 新建患者数、errors 失败明细
     */
    Map<String, Object> importRecords(Long formId, Long projectId, InputStream in);

    /**
     * 科研数据宽表：按表单导出全部已提交记录（每个变量一列）
     *
     * @param formId    表单ID
     * @param projectId 项目ID（可空）
     * @return 表头 + 数据行
     */
    Map<String, Object> exportWide(Long formId, Long projectId);

    /**
     * 患者随访摘要：数值变量的首次值、最近值与变化趋势
     *
     * @param patientId 患者ID
     * @return 摘要
     */
    Map<String, Object> patientSummary(Long patientId);
}
