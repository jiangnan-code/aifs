package org.dromara.followup.support;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.common.mybatis.core.query.LambdaQueryBuilder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 按状态分组计数（一次 GROUP BY 代替逐状态 count）
 *
 * @author followup
 */
public final class StatusCounts {

    private StatusCounts() {
    }

    /**
     * 统计各状态数量，结果包含 all 与 statuses 中每个状态（无数据为 0）
     *
     * @param mapper   Mapper
     * @param builder  已带过滤条件的查询构造器
     * @param status   状态列（数据库列名需为 status）
     * @param statuses 需要输出的状态
     */
    public static <T> Map<String, Long> count(BaseMapperPlus<T, ?> mapper, LambdaQueryBuilder<T> builder,
                                              SFunction<T, ?> status, List<String> statuses) {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("all", 0L);
        statuses.forEach(s -> result.put(s, 0L));
        List<Map<String, Object>> rows = mapper.selectMaps(builder.select(status).selectCount(status, "cnt").groupBy(status).build());
        for (Map<String, Object> row : rows) {
            Object key = row.get("status");
            long cnt = row.get("cnt") instanceof Number n ? n.longValue() : 0L;
            result.merge(String.valueOf(key), cnt, Long::sum);
            result.merge("all", cnt, Long::sum);
        }
        return result;
    }
}
