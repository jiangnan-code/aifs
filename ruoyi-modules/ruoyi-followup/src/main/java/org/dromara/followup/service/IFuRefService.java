package org.dromara.followup.service;

import java.util.Collection;
import java.util.Map;

/**
 * 引用名称批量解析（前端列表外键列展示）
 *
 * @author followup
 */
public interface IFuRefService {

    /**
     * 批量解析名称
     *
     * @param type 引用类型（project、projectGroup、company、form、patient、article、alertRule、doctor、planFollowup、dictDrug、dictExercise、dictDiet）
     * @param ids  ID 集合（doctor 为医生的系统用户ID）
     * @return ID -> 名称（无权限或不存在的不返回）
     */
    Map<String, String> names(String type, Collection<Long> ids);
}
