package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuArticle;
import org.dromara.followup.domain.bo.FuArticleBo;
import org.dromara.followup.domain.vo.FuArticleVo;
import org.dromara.followup.mapper.FuArticleMapper;
import org.dromara.followup.service.IFuArticleService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;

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
    private final FollowupContext context;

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
            .eqIfPresent(FuArticle::getAuthorId, context.doctorScope() != null ? context.doctorScope() : bo.getAuthorId())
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
        add.setStatus(FollowupConstants.ARTICLE_DRAFT);
        add.setAuthorId(LoginHelper.getUserId());
        add.setArticleType(context.currentDoctor() != null ? FollowupConstants.YES : FollowupConstants.NO);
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
        FuArticle db = loadOwn(bo.getId());
        if (FollowupConstants.ARTICLE_AUDITING.equals(db.getStatus())) {
            throw new ServiceException("文章审核中，不能修改");
        }
        FuArticle update = MapstructUtils.convert(bo, FuArticle.class);
        // 正式文章修改后需重新审核
        update.setStatus(FollowupConstants.ARTICLE_FORMAL.equals(db.getStatus()) ? FollowupConstants.ARTICLE_DRAFT : null);
        update.setAuthorId(null);
        update.setAuditBy(null);
        update.setAuditTime(null);
        update.setPublishTime(null);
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
        if (isValid) {
            ids.forEach(this::loadOwn);
        }
        return articleMapper.deleteByIds(ids) > 0;
    }

    /**
     * 加载文章，医生只能操作自己撰写的文章
     */
    private FuArticle loadOwn(Long id) {
        FuArticle article = articleMapper.selectById(id);
        if (article == null) {
            throw new ServiceException("文章不存在");
        }
        Long doctor = context.doctorScope();
        if (doctor != null && !doctor.equals(article.getAuthorId())) {
            throw new ServiceException("只能操作自己撰写的文章");
        }
        return article;
    }

    @Override
    public void submit(Long id) {
        FuArticle article = loadOwn(id);
        if (!FollowupConstants.ARTICLE_DRAFT.equals(article.getStatus()) && !FollowupConstants.ARTICLE_REJECTED.equals(article.getStatus())) {
            throw new ServiceException("只有草稿或驳回的文章可以提交审核");
        }
        FuArticle update = new FuArticle();
        update.setId(id);
        update.setStatus(FollowupConstants.ARTICLE_AUDITING);
        articleMapper.updateById(update);
    }

    @Override
    public void audit(Long id, boolean pass, String remark) {
        FuArticle article = articleMapper.selectById(id);
        if (article == null || !FollowupConstants.ARTICLE_AUDITING.equals(article.getStatus())) {
            throw new ServiceException("只有待审核的文章可以审核");
        }
        if (LoginHelper.getUserId().equals(article.getAuthorId()) && !LoginHelper.isSuperAdmin()) {
            throw new ServiceException("不能审核自己撰写的文章");
        }
        FuArticle update = new FuArticle();
        update.setId(id);
        update.setStatus(pass ? FollowupConstants.ARTICLE_FORMAL : FollowupConstants.ARTICLE_REJECTED);
        update.setAuditBy(LoginHelper.getUserId());
        update.setAuditTime(LocalDateTime.now());
        update.setAuditRemark(remark);
        if (pass) {
            update.setPublishTime(LocalDateTime.now());
        }
        articleMapper.updateById(update);
    }

    @Override
    public Map<String, Long> statusCount() {
        Map<String, Long> result = new LinkedHashMap<>();
        Long doctor = context.doctorScope();
        for (String s : List.of(FollowupConstants.ARTICLE_DRAFT, FollowupConstants.ARTICLE_AUDITING, FollowupConstants.ARTICLE_FORMAL, FollowupConstants.ARTICLE_REJECTED)) {
            result.put(s, articleMapper.selectCount(QueryBuilder.lambda(FuArticle.class)
                .eq(FuArticle::getStatus, s).eqIfPresent(FuArticle::getAuthorId, doctor).build()));
        }
        return result;
    }

    @Override
    public List<FuArticleVo> formalArticles(String diseaseTags, String keyword, int limit) {
        List<String> tags = StringUtils.isBlank(diseaseTags) ? List.of() : List.of(diseaseTags.split("[,，]"));
        return articleMapper.selectVoList(QueryBuilder.lambda(FuArticle.class)
            .select(FuArticle::getId, FuArticle::getTitle, FuArticle::getCover, FuArticle::getTags, FuArticle::getDiseaseTags,
                FuArticle::getPublishTime, FuArticle::getCreateTime)
            .eq(FuArticle::getStatus, FollowupConstants.ARTICLE_FORMAL)
            .and(!tags.isEmpty(), w -> {
                for (String tag : tags) {
                    w.or().like(FuArticle::getDiseaseTags, tag.trim());
                }
            })
            .likeIfText(FuArticle::getTitle, keyword)
            .orderByDesc(FuArticle::getPublishTime)
            .last("limit " + Math.max(1, Math.min(limit, 100)))
            .build());
    }

    @Override
    public FuArticleVo formalDetail(Long id) {
        FuArticleVo vo = articleMapper.selectVoById(id);
        if (vo == null || !FollowupConstants.ARTICLE_FORMAL.equals(vo.getStatus())) {
            throw new ServiceException("文章不存在或未发布");
        }
        return vo;
    }
}
