package org.dromara.followup.engine;

import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.dto.FormItem;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

final class EngineFixtures {

    private EngineFixtures() {
    }

    static List<FormItem> form(String name) {
        try (InputStream in = EngineFixtures.class.getResourceAsStream("/" + name)) {
            JsonMapper mapper = JsonMapper.builder().build();
            return mapper.readValue(new String(in.readAllBytes(), StandardCharsets.UTF_8),
                mapper.getTypeFactory().constructCollectionType(List.class, FormItem.class));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 关闭大模型的纯规则抽取器 */
    static AnswerExtractor ruleExtractor() {
        FollowupProperties props = new FollowupProperties();
        return new AnswerExtractor(new LlmClient(props), props);
    }
}
