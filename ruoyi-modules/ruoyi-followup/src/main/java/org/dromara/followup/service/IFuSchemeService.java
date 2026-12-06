package org.dromara.followup.service;

import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.domain.dto.GroupTreeNode;
import org.dromara.followup.domain.dto.HealthSchemeVo;
import org.dromara.followup.domain.vo.FuFormVo;

import java.util.List;

/**
 * 项目组别健康方案组合服务（组别树、方案汇总、收集表单、字典批量添加）
 *
 * @author followup
 */
public interface IFuSchemeService {

    /**
     * 按访视树返回项目组别及其下五类方案
     */
    List<GroupTreeNode> groupTree(Long projectId);

    /**
     * 项目下所有组别的健康方案（只读）
     *
     * @param projectId 项目ID
     * @param groupId   组别ID（可空，空为全部组别）
     * @param onlyEnabled 是否只返回生效的方案
     */
    List<HealthSchemeVo> healthSchemes(Long projectId, Long groupId, boolean onlyEnabled);

    /**
     * 查询随访方案收集表单
     */
    List<FuFormVo> followupForms(Long planId);

    /**
     * 设置随访方案收集表单（从本项目表单库选择，全量覆盖）
     */
    void saveFollowupForms(Long planId, List<Long> formIds);

    /**
     * 随访方案收集表单候选（本项目已发布表单）
     */
    List<CandidateVo> followupFormCandidates(Long planId);

    /**
     * 从平台字典批量添加方案项
     *
     * @param dictType drug/exercise/diet
     * @param bo       projectId + groupId + 字典ID集合
     * @return 添加数量
     */
    int batchFromDict(String dictType, BatchSelectBo bo);
}
