// 由 script/tools/followup_ui_meta.py 生成，请勿手改
export default {
 "project": {
  "title": "随访项目",
  "fields": [
   {
    "prop": "projectCode",
    "label": "项目代码",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "projectName",
    "label": "项目名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "companyId",
    "label": "所属单位",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "company",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "projectType",
    "label": "项目类型",
    "query": "eq",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "diseaseCode",
    "label": "病种编码",
    "query": "eq",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "isPublic",
    "label": "是否公开",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "否"
     },
     {
      "value": "1",
      "label": "是"
     }
    ],
    "column": true
   },
   {
    "prop": "allowFormAdjust",
    "label": "允许单患者随访表调整",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "否"
     },
     {
      "value": "1",
      "label": "是"
     }
    ],
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "初始化"
     },
     {
      "value": "1",
      "label": "已发布"
     },
     {
      "value": "2",
      "label": "已关闭"
     }
    ],
    "column": true
   },
   {
    "prop": "intro",
    "label": "项目介绍",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "projectMember": {
  "title": "项目人员",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "userId",
    "label": "用户ID",
    "query": "eq",
    "required": true,
    "type": "number",
    "column": true
   },
   {
    "prop": "memberName",
    "label": "姓名",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "memberType",
    "label": "人员类型",
    "query": "eq",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "企业人员"
     },
     {
      "value": "2",
      "label": "医生"
     }
    ],
    "column": true
   },
   {
    "prop": "projectRole",
    "label": "项目角色",
    "query": "eq",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "joinStatus",
    "label": "参与状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "参与"
     },
     {
      "value": "1",
      "label": "退出"
     }
    ],
    "column": true
   }
  ]
 },
 "projectGroup": {
  "title": "项目组别",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupName",
    "label": "组别名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "diseaseStage",
    "label": "适用病程/严重度",
    "query": "eq",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "autoAssignRule",
    "label": "自动分组规则",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "SpEL"
   },
   {
    "prop": "orderNum",
    "label": "显示顺序",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "company": {
  "title": "合作企业",
  "fields": [
   {
    "prop": "name",
    "label": "企业名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "intro",
    "label": "简介",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "website",
    "label": "官方网站",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "contactName",
    "label": "联系人姓名",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "contactEmail",
    "label": "联系电子邮件",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "contactPhone",
    "label": "联系电话号码",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "正常"
     },
     {
      "value": "1",
      "label": "停用"
     }
    ],
    "column": true
   }
  ]
 },
 "companyUser": {
  "title": "企业单位人员",
  "fields": [
   {
    "prop": "companyId",
    "label": "企业",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "company",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "userId",
    "label": "系统用户ID",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "name",
    "label": "姓名",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "phone",
    "label": "手机号",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "post",
    "label": "职务",
    "required": false,
    "type": "text",
    "column": true
   }
  ]
 },
 "form": {
  "title": "CRF表单",
  "fields": [
   {
    "prop": "formName",
    "label": "表单名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "formCode",
    "label": "表单编码",
    "query": "eq",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "tags",
    "label": "标签",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "发布状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "草稿"
     },
     {
      "value": "1",
      "label": "已发布"
     }
    ],
    "column": true
   },
   {
    "prop": "version",
    "label": "版本号",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "projectId",
    "label": "所属项目",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "sourceFormId",
    "label": "来源表单ID",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "uiConfig",
    "label": "界面设置",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "JSON"
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "formVariable": {
  "title": "表单变量",
  "fields": [
   {
    "prop": "formId",
    "label": "表单",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "form",
    "refLabel": "formName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "varCode",
    "label": "变量编码",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "varName",
    "label": "变量名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "varType",
    "label": "变量类型",
    "query": "eq",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "text",
      "label": "text"
     },
     {
      "value": "number",
      "label": "number"
     },
     {
      "value": "radio",
      "label": "radio"
     },
     {
      "value": "checkbox",
      "label": "checkbox"
     },
     {
      "value": "date",
      "label": "date"
     },
     {
      "value": "datetime",
      "label": "datetime"
     },
     {
      "value": "textarea",
      "label": "textarea"
     },
     {
      "value": "file",
      "label": "file"
     }
    ],
    "column": true
   },
   {
    "prop": "unit",
    "label": "单位",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "options",
    "label": "选项",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "JSON数组"
   },
   {
    "prop": "required",
    "label": "是否必填",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "否"
     },
     {
      "value": "1",
      "label": "是"
     }
    ],
    "column": true
   },
   {
    "prop": "minValue",
    "label": "最小值",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "maxValue",
    "label": "最大值",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "regex",
    "label": "校验正则",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "showIf",
    "label": "显示条件",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "SpEL"
   },
   {
    "prop": "formula",
    "label": "计算公式",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "SpEL"
   },
   {
    "prop": "groupName",
    "label": "分组",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "orderNum",
    "label": "排序",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "remark",
    "label": "说明",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "formRecord": {
  "title": "表单填写记录",
  "fields": [
   {
    "prop": "formId",
    "label": "表单",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "form",
    "refLabel": "formName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "formVersion",
    "label": "表单版本",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "taskId",
    "label": "随访任务ID",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "fillBy",
    "label": "填写人类型",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "医生"
     },
     {
      "value": "2",
      "label": "患者"
     }
    ],
    "column": true
   },
   {
    "prop": "fillerId",
    "label": "填写人用户ID",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "暂存"
     },
     {
      "value": "1",
      "label": "已提交"
     }
    ],
    "column": true
   },
   {
    "prop": "submitTime",
    "label": "提交时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "data",
    "label": "表单数据",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "JSON"
   },
   {
    "prop": "valid",
    "label": "是否有效",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "否"
     },
     {
      "value": "1",
      "label": "是"
     }
    ],
    "column": true
   },
   {
    "prop": "source",
    "label": "来源",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "随访"
     },
     {
      "value": "1",
      "label": "导入"
     }
    ],
    "column": true
   }
  ]
 },
 "dictDrug": {
  "title": "用药字典",
  "fields": [
   {
    "prop": "drugName",
    "label": "药物名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "spec",
    "label": "规格",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "dosage",
    "label": "剂量",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "frequency",
    "label": "频次",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "usageMethod",
    "label": "用法",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "正常"
     },
     {
      "value": "1",
      "label": "停用"
     }
    ],
    "column": true
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "dictExercise": {
  "title": "运动字典",
  "fields": [
   {
    "prop": "exerciseName",
    "label": "运动项目",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "intensity",
    "label": "强度",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "duration",
    "label": "时长",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "frequency",
    "label": "频次",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "正常"
     },
     {
      "value": "1",
      "label": "停用"
     }
    ],
    "column": true
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "dictDiet": {
  "title": "饮食字典",
  "fields": [
   {
    "prop": "dietDesc",
    "label": "饮食说明",
    "query": "like",
    "required": true,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "mealType",
    "label": "餐次",
    "query": "eq",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "calories",
    "label": "热量",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "正常"
     },
     {
      "value": "1",
      "label": "停用"
     }
    ],
    "column": true
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "article": {
  "title": "文章",
  "fields": [
   {
    "prop": "title",
    "label": "标题",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "cover",
    "label": "封面",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "content",
    "label": "内容",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "tags",
    "label": "标签",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "diseaseTags",
    "label": "病种标签",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "articleType",
    "label": "文章类型",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "平台"
     },
     {
      "value": "1",
      "label": "医生"
     }
    ],
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "草稿"
     },
     {
      "value": "1",
      "label": "待审核"
     },
     {
      "value": "2",
      "label": "正式"
     },
     {
      "value": "3",
      "label": "驳回"
     }
    ],
    "column": true
   },
   {
    "prop": "authorId",
    "label": "作者",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "auditBy",
    "label": "审核人",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "auditTime",
    "label": "审核时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "auditRemark",
    "label": "审核意见",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "publishTime",
    "label": "发布时间",
    "required": false,
    "type": "datetime",
    "column": true
   }
  ]
 },
 "planFollowup": {
  "title": "随访方案",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "项目组别",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "planName",
    "label": "随访名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "followupType",
    "label": "随访类型",
    "query": "eq",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "单次"
     },
     {
      "value": "2",
      "label": "周期"
     }
    ],
    "column": true
   },
   {
    "prop": "followupMode",
    "label": "随访方式",
    "query": "eq",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "医生填写"
     },
     {
      "value": "2",
      "label": "患者填写"
     }
    ],
    "column": true
   },
   {
    "prop": "startOffsetDays",
    "label": "首次随访距方案开始天数",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "periodDays",
    "label": "周期间隔天数",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "times",
    "label": "随访次数",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "preCondition",
    "label": "前置条件",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "SpEL"
   },
   {
    "prop": "effectCondition",
    "label": "生效条件",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "SpEL"
   },
   {
    "prop": "remindBeforeDays",
    "label": "提前提醒天数",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "status",
    "label": "生效状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "生效"
     },
     {
      "value": "1",
      "label": "失效"
     }
    ],
    "column": true
   }
  ]
 },
 "planEducation": {
  "title": "宣教方案",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "项目组别",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "articleId",
    "label": "文章",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "article",
    "refLabel": "title",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "title",
    "label": "宣教标题",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "tags",
    "label": "标签",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "pushOffsetDays",
    "label": "推送时间",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "status",
    "label": "生效状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "生效"
     },
     {
      "value": "1",
      "label": "失效"
     }
    ],
    "column": true
   }
  ]
 },
 "planDrug": {
  "title": "用药方案",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "项目组别",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "dictId",
    "label": "用药字典",
    "required": false,
    "type": "ref",
    "ref": "dictDrug",
    "refLabel": "drugName",
    "refValue": "id",
    "fill": true,
    "column": true
   },
   {
    "prop": "drugName",
    "label": "药物名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "dosage",
    "label": "剂量",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "frequency",
    "label": "频次",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "usageMethod",
    "label": "用法",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "remindTime",
    "label": "提醒时间(HH",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "durationDays",
    "label": "持续天数",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "status",
    "label": "生效状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "生效"
     },
     {
      "value": "1",
      "label": "失效"
     }
    ],
    "column": true
   }
  ]
 },
 "planExercise": {
  "title": "运动方案",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "项目组别",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "dictId",
    "label": "运动字典",
    "required": false,
    "type": "ref",
    "ref": "dictExercise",
    "refLabel": "exerciseName",
    "refValue": "id",
    "fill": true,
    "column": true
   },
   {
    "prop": "exerciseName",
    "label": "运动项目",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "intensity",
    "label": "强度",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "duration",
    "label": "时长",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "frequency",
    "label": "频次",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "remindTime",
    "label": "提醒时间(HH",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "生效状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "生效"
     },
     {
      "value": "1",
      "label": "失效"
     }
    ],
    "column": true
   }
  ]
 },
 "planDiet": {
  "title": "饮食方案",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "项目组别",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "dictId",
    "label": "饮食字典",
    "required": false,
    "type": "ref",
    "ref": "dictDiet",
    "refLabel": "dietDesc",
    "refValue": "id",
    "fill": true,
    "column": true
   },
   {
    "prop": "dietDesc",
    "label": "饮食说明",
    "query": "like",
    "required": true,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "mealType",
    "label": "餐次",
    "query": "eq",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "remindTime",
    "label": "提醒时间(HH",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "status",
    "label": "生效状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "生效"
     },
     {
      "value": "1",
      "label": "失效"
     }
    ],
    "column": true
   }
  ]
 },
 "doctor": {
  "title": "医生",
  "fields": [
   {
    "prop": "userId",
    "label": "系统用户ID",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "name",
    "label": "姓名",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "phone",
    "label": "手机号",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "hospital",
    "label": "医院",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "dept",
    "label": "科室",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "title",
    "label": "职称",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "position",
    "label": "职务",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "center",
    "label": "中心",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "avatar",
    "label": "头像",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "intro",
    "label": "简介",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "正常"
     },
     {
      "value": "1",
      "label": "停用"
     }
    ],
    "column": true
   }
  ]
 },
 "patient": {
  "title": "患者",
  "fields": [
   {
    "prop": "userId",
    "label": "患者账号ID",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "name",
    "label": "姓名",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "gender",
    "label": "性别",
    "query": "eq",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "男"
     },
     {
      "value": "1",
      "label": "女"
     },
     {
      "value": "2",
      "label": "未知"
     }
    ],
    "column": true
   },
   {
    "prop": "birthDate",
    "label": "出生日期",
    "required": true,
    "type": "date",
    "column": true
   },
   {
    "prop": "phone",
    "label": "手机号",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "idCard",
    "label": "身份证号",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "diseaseInfo",
    "label": "疾病信息",
    "query": "like",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "height",
    "label": "身高",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "weight",
    "label": "体重",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "bmi",
    "label": "BMI",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "address",
    "label": "住址",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "source",
    "label": "来源",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "医生新增"
     },
     {
      "value": "2",
      "label": "患者注册"
     },
     {
      "value": "3",
      "label": "导入"
     }
    ],
    "column": true
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "patientArchive": {
  "title": "健康档案",
  "fields": [
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "diagnosis",
    "label": "疾病诊断",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "diseaseCourse",
    "label": "病程",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "complication",
    "label": "并发症",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "allergy",
    "label": "过敏史",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "medicalHistory",
    "label": "既往史",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "familyHistory",
    "label": "家族史",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "smoking",
    "label": "吸烟",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "否"
     },
     {
      "value": "1",
      "label": "是"
     }
    ],
    "column": true
   },
   {
    "prop": "drinking",
    "label": "饮酒",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "否"
     },
     {
      "value": "1",
      "label": "是"
     }
    ],
    "column": true
   },
   {
    "prop": "extData",
    "label": "扩展数据",
    "required": false,
    "type": "textarea",
    "column": false,
    "hint": "JSON"
   }
  ]
 },
 "patientDoctor": {
  "title": "患者医生绑定",
  "fields": [
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "doctorId",
    "label": "医生",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "doctor",
    "refLabel": "name",
    "refValue": "userId",
    "column": true
   },
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "组别",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "bindStatus",
    "label": "绑定状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "已绑定"
     },
     {
      "value": "1",
      "label": "已解绑"
     }
    ],
    "column": true
   },
   {
    "prop": "bindTime",
    "label": "绑定时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "source",
    "label": "来源",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "医生新增"
     },
     {
      "value": "2",
      "label": "扫码"
     }
    ],
    "column": true
   }
  ]
 },
 "visitRecord": {
  "title": "就诊记录",
  "fields": [
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": true,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "visitDate",
    "label": "就诊日期",
    "required": true,
    "type": "date",
    "column": true
   },
   {
    "prop": "hospital",
    "label": "医院",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "dept",
    "label": "科室",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "doctorName",
    "label": "医生",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "diagnosis",
    "label": "诊断",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "nextVisitDate",
    "label": "下次复诊日期",
    "required": false,
    "type": "date",
    "column": true
   },
   {
    "prop": "remark",
    "label": "备注",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "patientPlan": {
  "title": "患者健康方案",
  "fields": [
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "项目组别",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "doctorId",
    "label": "负责医生",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "doctor",
    "refLabel": "name",
    "refValue": "userId",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "进行中"
     },
     {
      "value": "1",
      "label": "已切换"
     },
     {
      "value": "2",
      "label": "已取消"
     }
    ],
    "column": true
   },
   {
    "prop": "startDate",
    "label": "开始日期",
    "required": false,
    "type": "date",
    "column": true
   },
   {
    "prop": "endDate",
    "label": "终止日期",
    "required": false,
    "type": "date",
    "column": true
   },
   {
    "prop": "prevPlanId",
    "label": "上一个方案ID",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "cancelReason",
    "label": "取消/切换原因",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 },
 "followupTask": {
  "title": "随访任务",
  "fields": [
   {
    "prop": "patientPlanId",
    "label": "患者健康方案ID",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "planFollowupId",
    "label": "随访方案",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "planFollowup",
    "refLabel": "planName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "doctorId",
    "label": "负责医生",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "doctor",
    "refLabel": "name",
    "refValue": "userId",
    "column": true
   },
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "groupId",
    "label": "组别",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "projectGroup",
    "refLabel": "groupName",
    "refValue": "id",
    "dependsOn": "projectId",
    "column": true
   },
   {
    "prop": "taskName",
    "label": "任务名称",
    "query": "like",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "fillMode",
    "label": "填写方式",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "医生"
     },
     {
      "value": "2",
      "label": "患者"
     }
    ],
    "column": true
   },
   {
    "prop": "seqNo",
    "label": "第几次",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "planTime",
    "label": "计划执行时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "actualTime",
    "label": "实际执行时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "待执行"
     },
     {
      "value": "1",
      "label": "已执行"
     },
     {
      "value": "2",
      "label": "已取消"
     }
    ],
    "column": true
   }
  ]
 },
 "remind": {
  "title": "提醒",
  "fields": [
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "userId",
    "label": "接收用户ID",
    "query": "eq",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "remindType",
    "label": "提醒类型",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "followup",
      "label": "followup"
     },
     {
      "value": "visit",
      "label": "visit"
     },
     {
      "value": "drug",
      "label": "drug"
     },
     {
      "value": "exercise",
      "label": "exercise"
     },
     {
      "value": "diet",
      "label": "diet"
     },
     {
      "value": "education",
      "label": "education"
     },
     {
      "value": "alert",
      "label": "alert"
     }
    ],
    "column": true
   },
   {
    "prop": "bizId",
    "label": "业务ID",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "remindTime",
    "label": "提醒时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "title",
    "label": "标题",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "content",
    "label": "内容",
    "required": false,
    "type": "textarea",
    "column": false
   },
   {
    "prop": "sendStatus",
    "label": "发送状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "待发送"
     },
     {
      "value": "1",
      "label": "已发送"
     },
     {
      "value": "2",
      "label": "失败"
     }
    ],
    "column": true
   },
   {
    "prop": "sendTime",
    "label": "发送时间",
    "required": false,
    "type": "datetime",
    "column": true
   }
  ]
 },
 "alertRule": {
  "title": "预警规则",
  "fields": [
   {
    "prop": "projectId",
    "label": "项目",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "project",
    "refLabel": "projectName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "formId",
    "label": "表单",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "form",
    "refLabel": "formName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "ruleName",
    "label": "规则名称",
    "query": "like",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "varCode",
    "label": "变量编码",
    "query": "eq",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "operator",
    "label": "比较符",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "gt",
      "label": "gt"
     },
     {
      "value": "ge",
      "label": "ge"
     },
     {
      "value": "lt",
      "label": "lt"
     },
     {
      "value": "le",
      "label": "le"
     },
     {
      "value": "eq",
      "label": "eq"
     },
     {
      "value": "ne",
      "label": "ne"
     }
    ],
    "column": true
   },
   {
    "prop": "threshold",
    "label": "阈值",
    "required": true,
    "type": "text",
    "column": true
   },
   {
    "prop": "level",
    "label": "级别",
    "query": "eq",
    "required": true,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "提示"
     },
     {
      "value": "2",
      "label": "警告"
     },
     {
      "value": "3",
      "label": "危急"
     }
    ],
    "column": true
   },
   {
    "prop": "status",
    "label": "状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "启用"
     },
     {
      "value": "1",
      "label": "停用"
     }
    ],
    "column": true
   }
  ]
 },
 "alertRecord": {
  "title": "预警记录",
  "fields": [
   {
    "prop": "patientId",
    "label": "患者",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "patient",
    "refLabel": "name",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "doctorId",
    "label": "医生",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "doctor",
    "refLabel": "name",
    "refValue": "userId",
    "column": true
   },
   {
    "prop": "ruleId",
    "label": "规则",
    "query": "eq",
    "required": false,
    "type": "ref",
    "ref": "alertRule",
    "refLabel": "ruleName",
    "refValue": "id",
    "column": true
   },
   {
    "prop": "recordId",
    "label": "表单记录ID",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "ruleName",
    "label": "规则名称",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "varCode",
    "label": "变量编码",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "value",
    "label": "触发值",
    "required": false,
    "type": "text",
    "column": true
   },
   {
    "prop": "level",
    "label": "级别",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "1",
      "label": "提示"
     },
     {
      "value": "2",
      "label": "警告"
     },
     {
      "value": "3",
      "label": "危急"
     }
    ],
    "column": true
   },
   {
    "prop": "handleStatus",
    "label": "处理状态",
    "query": "eq",
    "required": false,
    "type": "select",
    "options": [
     {
      "value": "0",
      "label": "待处理"
     },
     {
      "value": "1",
      "label": "已处理"
     },
     {
      "value": "2",
      "label": "忽略"
     }
    ],
    "column": true
   },
   {
    "prop": "handlerId",
    "label": "处理人",
    "required": false,
    "type": "number",
    "column": true
   },
   {
    "prop": "handleTime",
    "label": "处理时间",
    "required": false,
    "type": "datetime",
    "column": true
   },
   {
    "prop": "handleNote",
    "label": "处理意见",
    "required": false,
    "type": "textarea",
    "column": false
   }
  ]
 }
}
