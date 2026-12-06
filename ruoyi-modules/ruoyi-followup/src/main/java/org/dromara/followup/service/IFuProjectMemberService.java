package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuProjectMemberBo;
import org.dromara.followup.domain.vo.FuProjectMemberVo;

import java.util.Collection;
import java.util.List;

/**
 * 项目人员Service接口
 *
 * @author followup
 */
public interface IFuProjectMemberService {

    /**
     * 查询项目人员
     *
     * @param id 主键
     * @return 项目人员
     */
    FuProjectMemberVo queryById(Long id);

    /**
     * 分页查询项目人员列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 项目人员分页列表
     */
    PageResult<FuProjectMemberVo> queryPageList(FuProjectMemberBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的项目人员列表
     *
     * @param bo 查询条件
     * @return 项目人员列表
     */
    List<FuProjectMemberVo> queryList(FuProjectMemberBo bo);

    /**
     * 新增项目人员
     *
     * @param bo 项目人员
     * @return 是否新增成功
     */
    Boolean insertByBo(FuProjectMemberBo bo);

    /**
     * 修改项目人员
     *
     * @param bo 项目人员
     * @return 是否修改成功
     */
    Boolean updateByBo(FuProjectMemberBo bo);

    /**
     * 校验并批量删除项目人员信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 批量添加项目人员：企业人员从项目所属合作企业的单位人员中选择，医生从医生账号中选择，已选择过的自动跳过
     *
     * @param bo 批量选择请求（type：1企业人员 2医生）
     * @return 实际新增数量
     */
    int batchAdd(BatchSelectBo bo);

    /**
     * 查询批量添加候选人员（已选择过的标记 selected=true）
     *
     * @param projectId 项目ID
     * @param type      1企业人员 2医生
     * @param keyword   姓名关键字
     * @return 候选列表
     */
    List<CandidateVo> candidates(Long projectId, String type, String keyword);
}
