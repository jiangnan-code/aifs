package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.vo.FuFormVo;

import java.util.Collection;
import java.util.List;

/**
 * CRF表单Service接口
 *
 * @author followup
 */
public interface IFuFormService {

    /**
     * 查询CRF表单
     *
     * @param id 主键
     * @return CRF表单
     */
    FuFormVo queryById(Long id);

    /**
     * 分页查询CRF表单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return CRF表单分页列表
     */
    PageResult<FuFormVo> queryPageList(FuFormBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的CRF表单列表
     *
     * @param bo 查询条件
     * @return CRF表单列表
     */
    List<FuFormVo> queryList(FuFormBo bo);

    /**
     * 新增CRF表单
     *
     * @param bo CRF表单
     * @return 是否新增成功
     */
    Boolean insertByBo(FuFormBo bo);

    /**
     * 修改CRF表单
     *
     * @param bo CRF表单
     * @return 是否修改成功
     */
    Boolean updateByBo(FuFormBo bo);

    /**
     * 校验并批量删除CRF表单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 发布表单（支持批量）：校验存在变量，发布后锁定变量结构，开始接收数据（即"自动建库"）
     *
     * @param ids 表单ID集合
     * @return 发布数量
     */
    int publish(Collection<Long> ids);

    /**
     * 已发布表单生成新版本（回到草稿状态、版本号+1），历史填写记录保留原版本号
     *
     * @param id 表单ID
     */
    void newVersion(Long id);

    /**
     * 从平台表单库批量添加 CRF 到项目表单库，并将变量明细转抄过去；已添加过的表单跳过
     *
     * @param bo projectId + 平台表单ID集合
     * @return 实际添加数量
     */
    int copyToProject(BatchSelectBo bo);

    /**
     * 项目表单库批量添加候选（平台库已发布表单，已添加过的 selected=true）
     */
    List<CandidateVo> libraryCandidates(Long projectId, String keyword);
}
