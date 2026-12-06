package org.dromara.followup.constant;

/**
 * 随访业务常量（状态码与 SQL 脚本中的字典数据保持一致）
 *
 * @author followup
 */
public interface FollowupConstants {

    /** 通用：是 */
    String YES = "1";
    /** 通用：否 */
    String NO = "0";
    /** 通用：生效/正常/启用 */
    String ENABLE = "0";
    /** 通用：失效/停用 */
    String DISABLE = "1";

    /** 项目状态：初始化 */
    String PROJECT_INIT = "0";
    /** 项目状态：已发布 */
    String PROJECT_PUBLISHED = "1";
    /** 项目状态：已关闭 */
    String PROJECT_CLOSED = "2";

    /** 项目人员类型：企业人员 */
    String MEMBER_COMPANY = "1";
    /** 项目人员类型：医生 */
    String MEMBER_DOCTOR = "2";

    /** 表单状态：草稿 */
    String FORM_DRAFT = "0";
    /** 表单状态：已发布 */
    String FORM_PUBLISHED = "1";

    /** 填写人：医生 */
    String FILL_DOCTOR = "1";
    /** 填写人：患者 */
    String FILL_PATIENT = "2";

    /** 表单记录：暂存 */
    String RECORD_DRAFT = "0";
    /** 表单记录：已提交 */
    String RECORD_SUBMITTED = "1";

    /** 任务表单：未填 */
    String TASK_FORM_EMPTY = "0";
    /** 任务表单：暂存 */
    String TASK_FORM_DRAFT = "1";
    /** 任务表单：已提交 */
    String TASK_FORM_SUBMITTED = "2";

    /** 随访类型：单次 */
    String FOLLOWUP_SINGLE = "1";
    /** 随访类型：周期 */
    String FOLLOWUP_PERIODIC = "2";

    /** 健康方案实例：进行中 */
    String PLAN_ACTIVE = "0";
    /** 健康方案实例：已切换 */
    String PLAN_SWITCHED = "1";
    /** 健康方案实例：已取消 */
    String PLAN_CANCELED = "2";

    /** 随访任务：待执行 */
    String TASK_PENDING = "0";
    /** 随访任务：已执行 */
    String TASK_DONE = "1";
    /** 随访任务：已取消 */
    String TASK_CANCELED = "2";

    /** 任务显示状态：已完成 */
    String DISPLAY_DONE = "done";
    /** 任务显示状态：未完成 */
    String DISPLAY_TODO = "todo";
    /** 任务显示状态：已延期 */
    String DISPLAY_OVERDUE = "overdue";

    /** 文章：草稿 */
    String ARTICLE_DRAFT = "0";
    /** 文章：待审核 */
    String ARTICLE_AUDITING = "1";
    /** 文章：正式 */
    String ARTICLE_FORMAL = "2";
    /** 文章：驳回 */
    String ARTICLE_REJECTED = "3";

    /** 绑定：已绑定 */
    String BIND_ON = "0";
    /** 绑定：已解绑 */
    String BIND_OFF = "1";

    /** 患者来源：医生新增 */
    String SOURCE_DOCTOR = "1";
    /** 患者来源：患者注册/扫码 */
    String SOURCE_PATIENT = "2";
    /** 患者来源：导入 */
    String SOURCE_IMPORT = "3";

    /** 提醒发送：待发送 */
    String SEND_WAIT = "0";
    /** 提醒发送：已发送 */
    String SEND_DONE = "1";
    /** 提醒发送：失败 */
    String SEND_FAIL = "2";

    /** 提醒类型 */
    String REMIND_FOLLOWUP = "followup";
    String REMIND_VISIT = "visit";
    String REMIND_DRUG = "drug";
    String REMIND_EXERCISE = "exercise";
    String REMIND_DIET = "diet";
    String REMIND_EDUCATION = "education";
    String REMIND_ALERT = "alert";

    /** 预警处理：待处理 */
    String ALERT_WAIT = "0";

    /** 微信账号类型 */
    String ACCOUNT_DOCTOR = "doctor";
    String ACCOUNT_PATIENT = "patient";

    /** 滚动生成周期任务的时间窗口（天） */
    int ROLLING_DAYS = 90;
    /** 不限次数周期随访的安全上限 */
    int MAX_TIMES = 1000;
}
