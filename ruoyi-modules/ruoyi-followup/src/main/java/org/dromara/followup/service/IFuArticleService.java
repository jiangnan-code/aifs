package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuArticleBo;
import org.dromara.followup.domain.vo.FuArticleVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 文章Service接口
 *
 * @author followup
 */
public interface IFuArticleService {

    /**
     * 查询文章
     *
     * @param id 主键
     * @return 文章
     */
    FuArticleVo queryById(Long id);

    /**
     * 分页查询文章列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 文章分页列表
     */
    PageResult<FuArticleVo> queryPageList(FuArticleBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的文章列表
     *
     * @param bo 查询条件
     * @return 文章列表
     */
    List<FuArticleVo> queryList(FuArticleBo bo);

    /**
     * 新增文章
     *
     * @param bo 文章
     * @return 是否新增成功
     */
    Boolean insertByBo(FuArticleBo bo);

    /**
     * 修改文章
     *
     * @param bo 文章
     * @return 是否修改成功
     */
    Boolean updateByBo(FuArticleBo bo);

    /**
     * 校验并批量删除文章信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 提交审核：草稿/驳回 -> 待审核
     */
    void submit(Long id);

    /**
     * 审核：待审核 -> 正式/驳回（不能审核自己的文章）
     */
    void audit(Long id, boolean pass, String remark);

    /**
     * 按状态统计数量（草稿/待审核/正式/驳回）
     */
    Map<String, Long> statusCount();

    /**
     * 正式文章列表（患者端），按病种标签匹配，标签为空显示全部
     */
    List<FuArticleVo> formalArticles(String diseaseTags, String keyword, int limit);

    /**
     * 正式文章详情（患者端）
     */
    FuArticleVo formalDetail(Long id);
}
