package org.dromara.followup.support;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.followup.domain.FuProjectGroup;
import org.dromara.followup.mapper.FuProjectGroupMapper;
import org.dromara.followup.service.IFuProjectService;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 方案写入校验：项目可写、组别属于项目
 *
 * @author followup
 */
@Component
@RequiredArgsConstructor
public class PlanGuard {

    private final IFuProjectService projectService;
    private final FuProjectGroupMapper groupMapper;

    /**
     * 校验方案归属
     *
     * @param projectId 项目ID
     * @param groupId   组别ID
     */
    public void check(Long projectId, Long groupId) {
        if (groupId == null) {
            projectService.checkWritable(projectId);
            return;
        }
        FuProjectGroup group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new ServiceException("项目组别不存在");
        }
        if (projectId != null && !Objects.equals(group.getProjectId(), projectId)) {
            throw new ServiceException("项目组别不属于该项目");
        }
        projectService.checkWritable(group.getProjectId());
    }
}
