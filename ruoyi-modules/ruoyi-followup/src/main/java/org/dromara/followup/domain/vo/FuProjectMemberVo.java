package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuProjectMember;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 项目人员视图对象 fu_project_member
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuProjectMember.class)
public class FuProjectMemberVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 姓名
     */
    @ExcelProperty(value = "姓名")
    private String memberName;

    /**
     * 人员类型(1企业人员 2医生)
     */
    @ExcelProperty(value = "人员类型")
    private String memberType;

    /**
     * 项目角色
     */
    @ExcelProperty(value = "项目角色")
    private String projectRole;

    /**
     * 参与状态(0参与 1退出)
     */
    @ExcelProperty(value = "参与状态")
    private String joinStatus;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
