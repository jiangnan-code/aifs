package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuEducation;
import org.dromara.followup.domain.FuEducationRecord;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.bo.FuEducationBo;
import org.dromara.followup.domain.vo.FuEducationRecordVo;
import org.dromara.followup.domain.vo.FuEducationVo;
import org.dromara.followup.engine.MessageSender;
import org.dromara.followup.mapper.FuEducationMapper;
import org.dromara.followup.mapper.FuEducationRecordMapper;
import org.dromara.followup.service.IFuEducationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 健康宣教服务实现
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FuEducationServiceImpl implements IFuEducationService {

    private static final java.util.Set<String> CONTENT_TYPES = java.util.Set.of("ARTICLE", "VIDEO", "STORY", "QA");

    private final FuEducationMapper educationMapper;
    private final FuEducationRecordMapper recordMapper;
    private final MessageSender messageSender;
    private final FollowupProperties properties;
    private final org.dromara.followup.engine.KnowledgeRetriever retriever;

    @Override
    public FuEducationVo queryById(Long id) {
        return educationMapper.selectVoById(id);
    }

    @Override
    public PageResult<FuEducationVo> queryPageList(FuEducationBo bo, PageQuery pageQuery) {
        Page<FuEducationVo> page = educationMapper.selectVoPage(pageQuery.build(), wrapper(bo));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<FuEducationVo> queryList(FuEducationBo bo) {
        return educationMapper.selectVoList(wrapper(bo).select(FuEducation::getId, FuEducation::getTitle,
            FuEducation::getCategory, FuEducation::getDiagCodes, FuEducation::getStatus, FuEducation::getPmtDimension));
    }

    private LambdaQueryWrapper<FuEducation> wrapper(FuEducationBo bo) {
        LambdaQueryWrapper<FuEducation> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getTitle()), FuEducation::getTitle, bo.getTitle());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), FuEducation::getCategory, bo.getCategory());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), FuEducation::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getPmtDimension()), FuEducation::getPmtDimension, bo.getPmtDimension());
        // Spring 会把 Content-Type 请求头绑定到同名字段，这里只接受合法取值
        lqw.eq(bo.getContentType() != null && CONTENT_TYPES.contains(bo.getContentType()), FuEducation::getContentType, bo.getContentType());
        lqw.orderByDesc(FuEducation::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(FuEducationBo bo) {
        FuEducation e = MapstructUtils.convert(bo, FuEducation.class);
        e.setStatus(StringUtils.defaultIfBlank(e.getStatus(), "0"));
        boolean ok = educationMapper.insert(e) > 0;
        bo.setId(e.getId());
        retriever.invalidate();
        return ok;
    }

    @Override
    public Boolean updateByBo(FuEducationBo bo) {
        boolean ok = educationMapper.updateById(MapstructUtils.convert(bo, FuEducation.class)) > 0;
        retriever.invalidate();
        return ok;
    }

    @Override
    public Boolean deleteByIds(Collection<Long> ids) {
        boolean ok = educationMapper.deleteByIds(ids) > 0;
        retriever.invalidate();
        return ok;
    }

    @Override
    public int push(FuPatient patient, Long taskId, Collection<Long> educationIds, String source, String reason) {
        if (patient == null || educationIds == null || educationIds.isEmpty()) {
            return 0;
        }
        int n = 0;
        for (Long eid : educationIds.stream().distinct().toList()) {
            FuEducation e = educationMapper.selectById(eid);
            if (e == null || !"0".equals(e.getStatus())) {
                continue;
            }
            boolean sent = taskId != null && recordMapper.exists(Wrappers.<FuEducationRecord>lambdaQuery()
                .eq(FuEducationRecord::getTaskId, taskId).eq(FuEducationRecord::getEducationId, eid));
            if (sent) {
                continue;
            }
            FuEducationRecord r = new FuEducationRecord();
            r.setEducationId(eid);
            r.setTitle(e.getTitle());
            r.setPatientId(patient.getId());
            r.setPatientName(patient.getPatientName());
            r.setTaskId(taskId);
            r.setSource(source);
            r.setReason(reason);
            r.setAccessToken(UUID.randomUUID().toString().replace("-", ""));
            r.setSendTime(LocalDateTime.now());
            r.setReadCount(0);
            recordMapper.insert(r);
            try {
                messageSender.sendText(patient, "【" + properties.getHospitalName() + "】" + patient.getPatientName()
                    + "您好，为您推送健康知识《" + e.getTitle() + "》：" + properties.getPublicEduUrl() + r.getAccessToken());
            } catch (Exception ex) {
                log.warn("宣教短信发送失败 patient={} edu={}: {}", patient.getId(), eid, ex.getMessage());
            }
            n++;
        }
        return n;
    }

    @Override
    public PageResult<FuEducationRecordVo> recordPage(Long patientId, Long educationId, PageQuery pageQuery) {
        Page<FuEducationRecordVo> page = recordMapper.selectVoPage(pageQuery.build(), Wrappers.<FuEducationRecord>lambdaQuery()
            .eq(patientId != null, FuEducationRecord::getPatientId, patientId)
            .eq(educationId != null, FuEducationRecord::getEducationId, educationId)
            .orderByDesc(FuEducationRecord::getSendTime));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<Map<String, Object>> readStats() {
        List<FuEducationRecord> all = recordMapper.selectList(Wrappers.<FuEducationRecord>lambdaQuery()
            .select(FuEducationRecord::getId, FuEducationRecord::getEducationId, FuEducationRecord::getTitle, FuEducationRecord::getReadTime));
        List<Map<String, Object>> out = new ArrayList<>();
        all.stream().collect(Collectors.groupingBy(FuEducationRecord::getEducationId, LinkedHashMap::new, Collectors.toList()))
            .forEach((id, list) -> {
                long read = list.stream().filter(r -> r.getReadTime() != null).count();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("educationId", id);
                m.put("title", list.get(0).getTitle());
                m.put("sent", list.size());
                m.put("read", read);
                m.put("readRate", Math.round(read * 1000.0 / list.size()) / 10.0);
                out.add(m);
            });
        return out;
    }

    @Override
    public Map<String, Object> read(String token) {
        FuEducationRecord r = StringUtils.length(token) < 16 ? null
            : recordMapper.selectOne(Wrappers.<FuEducationRecord>lambdaQuery().eq(FuEducationRecord::getAccessToken, token), false);
        if (r == null) {
            throw new ServiceException("链接无效");
        }
        FuEducation e = educationMapper.selectById(r.getEducationId());
        if (e == null) {
            throw new ServiceException("内容已下线");
        }
        if (r.getReadTime() == null) {
            r.setReadTime(LocalDateTime.now());
        }
        r.setReadCount((r.getReadCount() == null ? 0 : r.getReadCount()) + 1);
        recordMapper.updateById(r);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("hospital", properties.getHospitalName());
        m.put("title", e.getTitle());
        m.put("category", e.getCategory());
        m.put("content", e.getContent());
        return m;
    }
}
