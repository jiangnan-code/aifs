package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuArticle;
import org.dromara.followup.domain.bo.FuArticleBo;
import org.dromara.followup.domain.vo.FuArticleVo;
import org.dromara.followup.mapper.FuArticleMapper;
import org.dromara.followup.service.IFuArticleService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 文章Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuArticleServiceImpl implements IFuArticleService {

    private final FuArticleMapper articleMapper;

    /**
     * 查询文章
     *
     * @param id 主键
     * @return 文章
     */
    @Override
    public FuArticleVo queryById(Long id) {
        return articleMapper.selectVoById(id);
    }

    /**
     * 分页查询文章列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 文章分页列表
     */
    @Override
    public PageResult<FuArticleVo> queryPageList(FuArticleBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuArticle> lqw = buildQueryWrapper(bo);
        Page<FuArticleVo> result = articleMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的文章列表
     *
     * @param bo 查询条件
     * @return 文章列表
     */
    @Override
    public List<FuArticleVo> queryList(FuArticleBo bo) {
        return articleMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuArticle> buildQueryWrapper(FuArticleBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuArticle.class)
            .likeIfText(FuArticle::getTitle, bo.getTitle())
            .likeIfText(FuArticle::getTags, bo.getTags())
            .likeIfText(FuArticle::getDiseaseTags, bo.getDiseaseTags())
            .eqIfText(FuArticle::getArticleType, bo.getArticleType())
            .eqIfText(FuArticle::getStatus, bo.getStatus())
            .eqIfPresent(FuArticle::getAuthorId, bo.getAuthorId())
            .betweenParams(FuArticle::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuArticle::getCreateTime)
            .build();
    }

    /**
     * 新增文章
     *
     * @param bo 文章
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuArticleBo bo) {
        FuArticle add = MapstructUtils.convert(bo, FuArticle.class);
        validEntityBeforeSave(add);
        boolean flag = articleMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改文章
     *
     * @param bo 文章
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuArticleBo bo) {
        FuArticle update = MapstructUtils.convert(bo, FuArticle.class);
        validEntityBeforeSave(update);
        return articleMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuArticle entity) {
    }

    /**
     * 校验并批量删除文章信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return articleMapper.deleteByIds(ids) > 0;
    }
}
