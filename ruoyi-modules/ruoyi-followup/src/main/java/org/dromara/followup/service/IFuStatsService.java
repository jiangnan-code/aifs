package org.dromara.followup.service;

import java.util.Map;

/**
 * 数据看板统计
 *
 * @author followup
 */
public interface IFuStatsService {

    /**
     * 医生工作台：患者数量、本月新增、待分配、待执行随访、患者填写数、待处理预警
     *
     * @param doctorUserId 医生用户ID（null 为全平台）
     */
    Map<String, Long> doctorDashboard(Long doctorUserId);

    /**
     * 平台概览：项目、医生、患者、随访完成情况、预警
     */
    Map<String, Object> platformOverview();
}
