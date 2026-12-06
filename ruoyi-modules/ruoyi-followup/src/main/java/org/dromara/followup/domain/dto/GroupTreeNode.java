package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 项目组别树节点：项目组别 -> 随访/宣教/用药/运动/饮食方案
 *
 * @author followup
 */
@Data
public class GroupTreeNode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 节点键（group-{id} / {type}-{groupId}） */
    private String key;
    /** 显示名称 */
    private String label;
    /** 节点类型：group/followup/education/drug/exercise/diet */
    private String type;
    /** 组别ID */
    private Long groupId;
    /** 方案数量 */
    private Long count;
    /** 子节点 */
    private List<GroupTreeNode> children = new ArrayList<>();
}
