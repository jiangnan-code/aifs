package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuDictDiet;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 饮食字典视图对象 fu_dict_diet
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuDictDiet.class)
public class FuDictDietVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 饮食说明
     */
    @ExcelProperty(value = "饮食说明")
    private String dietDesc;

    /**
     * 餐次
     */
    @ExcelProperty(value = "餐次")
    private String mealType;

    /**
     * 热量
     */
    @ExcelProperty(value = "热量")
    private String calories;

    /**
     * 状态(0正常 1停用)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
