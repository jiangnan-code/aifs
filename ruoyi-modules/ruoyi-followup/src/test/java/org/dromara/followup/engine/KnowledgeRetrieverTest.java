package org.dromara.followup.engine;

import org.dromara.followup.domain.FuEducation;
import org.dromara.followup.mapper.FuEducationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 知识检索回归：患者口语问法能否命中正确知识。
 */
class KnowledgeRetrieverTest {

    private static FuEducation doc(long id, String title, String type, String surgery, String content) {
        FuEducation e = new FuEducation();
        e.setId(id);
        e.setTitle(title);
        e.setContentType(type);
        e.setSurgeryTypes(surgery);
        e.setContent(content);
        e.setStatus("0");
        e.setCreateTime(LocalDateTime.now());
        return e;
    }

    private KnowledgeRetriever retriever() {
        FuEducationMapper mapper = mock(FuEducationMapper.class);
        when(mapper.selectList(any())).thenReturn(List.of(
            doc(1, "止痛药会成瘾吗？", "ARTICLE", null, "<p>在医生指导下短期用于手术后镇痛，发生成瘾的情况非常少见。</p>"),
            doc(2, "镇痛泵按多了会不会过量？", "QA", null, "<p>镇痛泵设置了单次剂量和锁定时间，多次按压不会额外给药。</p>"),
            doc(3, "咳嗽、翻身时怎样保护伤口、减轻疼痛", "ARTICLE", null, "<p>咳嗽时双手或枕头按压伤口。翻身时先屈膝，身体整体转向一侧。</p>"),
            doc(4, "用了止痛药恶心、便秘怎么办？", "ARTICLE", null, "<p>恶心：少量多餐。便秘：多喝水、多吃蔬菜，尽早下床活动。</p>"),
            doc(5, "关节置换术后：功能锻炼与疼痛管理", "ARTICLE", "骨科", "<p>锻炼前约 30 分钟用止痛药，锻炼后冷敷。踝泵运动、直腿抬高。</p>"),
            doc(6, "改善睡眠的方法", "ARTICLE", null, "<p>失眠会让人对疼痛更敏感，睡前深呼吸、减少看手机。</p>")));
        return new KnowledgeRetriever(mapper);
    }

    @ParameterizedTest
    @CsvSource({
        "止痛药吃了会不会上瘾啊, 1",
        "止痛泵多按几下会出事吗, 2",
        "翻身的时候刀口很疼怎么办, 3",
        "吃了止疼药一直想吐, 4",
        "晚上疼得睡不着, 6"
    })
    void hits(String q, long expected) {
        var hits = retriever().search(q, null, 1, 3);
        assertFalse(hits.isEmpty(), q);
        assertEquals(expected, hits.get(0).chunk().educationId(), q);
    }

    @Test
    void surgerySpecificBoost() {
        var hits = retriever().search("锻炼前要不要吃止痛药", "骨科", 2, 3);
        assertEquals(5L, hits.get(0).chunk().educationId());
        assertTrue(KnowledgeRetriever.normalize("刀口疼").contains("伤口痛"));
    }
}
