const { chromium } = require('playwright');
const SHOTS = require('path').join(process.env.SHOT_DIR || require('os').tmpdir(), 'flow-');
const S = String(Date.now()).slice(-5);
(async () => {
  const browser = await chromium.launch();
  const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 }, acceptDownloads: true });
  const page = await ctx.newPage();
  page.setDefaultTimeout(6000);
  const problems = [];
  let step = 'login';
  page.on('console', (m) => { if (m.type() === 'error' || /Vue warn/.test(m.text())) problems.push(`[${step}] ${m.type()}: ${m.text().slice(0, 240)}`); });
  page.on('pageerror', (e) => problems.push(`[${step}] pageerror: ${e.message}`));
  page.on('response', async (r) => {
    if (!r.url().includes('/dev-api/')) return;
    try { const j = await r.json(); if (j.code && j.code !== 200) problems.push(`[${step}] API ${r.request().method()} ${r.url().split('/dev-api')[1].slice(0, 90)} -> ${j.code} ${j.msg}`); } catch (e) {}
  });
  const dlg = () => page.locator('.el-dialog:visible').last();
  const item = (scope, label) => scope.locator(`.el-form-item:has(.el-form-item__label:text-is("${label}"))`).first();
  async function fill(label, v, scope) { const it = item(scope || dlg(), label); await it.locator('input:visible, textarea:visible').first().fill(String(v)); }
  async function choose(label, opt, scope) {
    const it = item(scope || dlg(), label);
    await it.locator('.el-select').first().click();
    await page.waitForTimeout(500);
    await page.locator(`.el-select-dropdown:visible .el-select-dropdown__item:has-text("${opt}")`).first().click();
    await page.waitForTimeout(200);
  }
  async function ok(scope) { await (scope || dlg()).locator('.el-dialog__footer button.el-button--primary').click(); await page.waitForTimeout(900); }
  // 菜单名按全文匹配，避免“医生”点到“患者医生绑定”
  const menuItem = (name) => page.locator('.el-menu-item').filter({ hasText: new RegExp(`^\\s*${name}\\s*$`) }).first();
  async function nav(name) { step = name; await menuItem(name).click(); await page.waitForTimeout(1000); }
  const row = (text) => page.locator(`.el-table__row:visible:has-text("${text}")`).first();
  async function rowBtn(text, btn) { await row(text).locator(`button:has-text("${btn}")`).first().click(); await page.waitForTimeout(700); }
  async function confirmBox(input) {
    const box = page.locator('.el-message-box:visible');
    if (input !== undefined) await box.locator('input').fill(input);
    await box.locator('button.el-button--primary').click(); await page.waitForTimeout(900);
  }
  async function shot(n) { await page.screenshot({ path: SHOTS + n + '.png' }); }
  async function check(name, fn) {
    step = name;
    try { await fn(); console.log('OK  ', name); } catch (e) { console.log('FAIL', name, e.message.split('\n')[0]); await shot('fail-' + name.replace(/\//g, '_'));
      await page.goto('' + (process.env.UI_URL || 'http://localhost:5173') + '/#/followup/dashboard'); await page.reload(); await page.waitForTimeout(1500); }
  }

  await page.goto('' + (process.env.UI_URL || 'http://localhost:5173') + '/#/login');
  await page.fill('input[placeholder="密码"]', 'admin123');
  await page.click('button:has-text("登 录")');
  await page.waitForURL(/dashboard/);

  await check('合作企业新增', async () => {
    await nav('合作企业'); await page.click('.toolbar button:has-text("新增")');
    await fill('企业名称', '企业' + S); await fill('联系人姓名', '张三'); await ok();
    await row('企业' + S).waitFor({ timeout: 3000 });
  });
  await check('随访项目新增+发布', async () => {
    await nav('随访项目'); await page.click('.toolbar button:has-text("新增")');
    await fill('项目代码', 'P' + S); await fill('项目名称', '项目' + S); await choose('所属单位', '企业' + S);
    await fill('项目类型', '1'); await fill('项目介绍', '介绍'); await ok();
    await rowBtn('项目' + S, '发布'); await confirmBox();
    await row('项目' + S).locator('text=已发布').waitFor({ timeout: 3000 });
  });
  await check('项目组别（抽屉）', async () => {
    await rowBtn('项目' + S, '人员与组别');
    const dr = page.locator('.el-drawer:visible');
    await dr.locator('.toolbar button:has-text("新增")').first().click(); await page.waitForTimeout(400);
    await fill('组别名称', '轻度组' + S); await fill('自动分组规则', 'true'); await ok();
    await dr.locator(`.el-table__row:has-text("轻度组${S}")`).waitFor({ timeout: 3000 });
    await shot('group');
  });
  await check('医生新增', async () => {
    await page.keyboard.press('Escape'); await page.waitForTimeout(500);
    await nav('医生'); await page.click('.toolbar button:has-text("新增")');
    await fill('姓名', '王医生' + S); await fill('手机号', '139' + S + '123'); await fill('医院', '市一院'); await ok();
    await row('王医生' + S).waitFor({ timeout: 3000 });
  });
  await check('项目人员批量添加医生', async () => {
    await nav('随访项目'); await rowBtn('项目' + S, '人员与组别');
    const dr = page.locator('.el-drawer:visible');
    await dr.locator('.el-tabs__item:has-text("项目人员")').click(); await page.waitForTimeout(800);
    await dr.locator('button:has-text("批量添加医生")').click(); await page.waitForTimeout(1000);
    const d = dlg();
    const r = d.locator(`.el-table__row:has-text("王医生${S}")`);
    await r.locator('.el-checkbox').click(); await ok(d);
    await dr.locator(`.el-table__row:has-text("王医生${S}")`).waitFor({ timeout: 3000 });
    await page.keyboard.press('Escape'); await page.waitForTimeout(500);
  });
  await check('CRF表单+变量+发布', async () => {
    await nav('CRF表单'); await page.click('.toolbar button:has-text("新增")');
    await fill('表单名称', '血糖表' + S); await fill('表单编码', 'BG' + S); await ok();
    await rowBtn('血糖表' + S, '变量');
    const dr = page.locator('.el-drawer:visible');
    for (const [code, name, type] of [['glu', '空腹血糖', 'number'], ['sym', '症状', 'radio']]) {
      await dr.locator('.toolbar button:has-text("新增")').click(); await page.waitForTimeout(400);
      await fill('变量编码', code); await fill('变量名称', name); await choose('变量类型', type);
      if (type === 'number') { await fill('最小值', 0); await fill('最大值', 30); await fill('单位', 'mmol/L'); }
      else await fill('选项', '["无","口渴","乏力"]');
      await ok();
    }
    await dr.locator('.el-table__row:has-text("空腹血糖")').waitFor({ timeout: 3000 });
    await shot('vars');
    await page.keyboard.press('Escape'); await page.waitForTimeout(500);
    await row('血糖表' + S).locator('.el-checkbox').click();
    await page.click('.toolbar button:has-text("发布")'); await page.waitForTimeout(900);
    await row('血糖表' + S).locator('text=已发布').waitFor({ timeout: 3000 });
  });
  await check('用药字典新增', async () => {
    await nav('用药字典'); await page.click('.toolbar button:has-text("新增")');
    await fill('药物名称', '二甲双胍' + S); await fill('剂量', '0.5g'); await fill('频次', 'tid'); await ok();
  });
  await check('健康方案配置', async () => {
    await nav('健康方案配置');
    await page.locator('.page .el-card').first().locator('.el-select').click(); await page.waitForTimeout(600);
    await page.locator(`.el-select-dropdown:visible .el-select-dropdown__item:has-text("项目${S}")`).click(); await page.waitForTimeout(800);
    await page.click(`.el-tree-node__content:has-text("轻度组${S}")`); await page.waitForTimeout(800);
    await page.click('.el-tab-pane:visible .toolbar button:has-text("新增")'); await page.waitForTimeout(400);
    await fill('随访名称', '月度随访' + S); await choose('随访类型', '周期'); await choose('随访方式', '医生填写');
    await fill('首次随访距方案开始天数', 0); await fill('周期间隔天数', 30); await fill('随访次数', 3); await ok();
    await page.click('.el-tab-pane:visible button:has-text("从表单库引入表单")'); await page.waitForTimeout(800);
    const d0 = dlg(); await d0.locator(`.el-table__row:has-text("血糖表${S}")`).locator('.el-checkbox').click(); await ok(d0);
    await rowBtn('月度随访' + S, '关联表单');
    const d = dlg(); await d.locator(`.el-table__row:has-text("血糖表${S}")`).locator('.el-checkbox').click(); await ok(d);
    await page.click('.el-tabs__item:has-text("用药方案")'); await page.waitForTimeout(800);
    await page.click('.el-tab-pane:visible button:has-text("从字典批量添加")'); await page.waitForTimeout(800);
    const d2 = dlg(); await d2.locator(`.el-table__row:has-text("二甲双胍${S}")`).locator('.el-checkbox').click(); await ok(d2);
    await page.locator(`.el-tab-pane:visible .el-table__row:has-text("二甲双胍${S}")`).waitFor({ timeout: 3000 });
    await shot('scheme');
  });
  await check('预警规则新增', async () => {
    await nav('预警规则'); await page.click('.toolbar button:has-text("新增")');
    await fill('规则名称', '高血糖' + S); await fill('变量编码', 'glu'); await choose('比较符', 'gt'); await fill('阈值', '7');
    await choose('级别', '警告'); await ok();
  });
  await check('患者新增+档案', async () => {
    await nav('患者'); await page.click('.toolbar button:has-text("新增")');
    await fill('姓名', '李患者' + S); await choose('性别', '男'); await item(dlg(), '出生日期').locator('input').fill('1960-05-01');
    await page.keyboard.press('Enter'); await fill('手机号', '138' + S + '567'); await ok();
    await rowBtn('李患者' + S, '详情');
    const dr = page.locator('.el-drawer:visible');
    await fill('疾病诊断', '2型糖尿病', dr); await dr.locator('button:has-text("保存档案")').click(); await page.waitForTimeout(800);
  });
  await check('分配方案', async () => {
    const dr = page.locator('.el-drawer:visible');
    await dr.locator('.el-tabs__item:has-text("健康方案")').click(); await page.waitForTimeout(800);
    await dr.locator('button:has-text("分配方案")').click(); await page.waitForTimeout(500);
    await choose('随访项目', '项目' + S); await page.waitForTimeout(600);
    await choose('负责医生', '王医生' + S);
    await ok(); await page.waitForTimeout(500);
    await dr.locator('.el-table__row:has-text("进行中")').waitFor({ timeout: 3000 });
    await shot('plan');
  });
  await check('随访任务填写+完成', async () => {
    const dr = page.locator('.el-drawer:visible').first();
    await dr.locator('.el-tabs__item:has-text("随访任务")').click(); await page.waitForTimeout(900);
    await dr.locator('.el-table__row').last().locator('button:has-text("填写")').click(); await page.waitForTimeout(1200);
    const fd = page.locator('.el-drawer:visible').last();
    await fd.locator('.el-form-item:has-text("空腹血糖") input').fill('9.5');
    await fd.locator('.el-radio:has-text("口渴")').click();
    await fd.locator('button:has-text("提交本表单")').click(); await page.waitForTimeout(1000);
    const done = fd.locator('button:has-text("完成随访任务")');
    if (await done.count()) { await done.click(); await page.waitForTimeout(1000); }
    await fd.locator('text=已执行').waitFor({ timeout: 3000 });
    await shot('fill');
    await page.keyboard.press('Escape'); await page.waitForTimeout(400); await page.keyboard.press('Escape'); await page.waitForTimeout(400);
  });
  await check('预警记录处理', async () => {
    await nav('预警记录');
    await row('高血糖' + S).waitFor({ timeout: 3000 });
    await rowBtn('高血糖' + S, '处理'); await confirmBox('已电话随访');
    await row('高血糖' + S).locator('text=已处理').waitFor({ timeout: 3000 });
  });
  await check('文章提交+审核', async () => {
    await nav('文章'); await page.click('.toolbar button:has-text("新增")');
    await fill('标题', '糖尿病饮食' + S); await fill('内容', '少糖少油'); await ok();
    await rowBtn('糖尿病饮食' + S, '提交审核'); await rowBtn('糖尿病饮食' + S, '通过'); await confirmBox('ok');
    await row('糖尿病饮食' + S).locator('text=正式').waitFor({ timeout: 3000 });
  });
  await check('任务日历', async () => {
    await nav('任务日历'); await page.waitForTimeout(800);
    const n = await page.locator('.task').count(); if (!n) throw new Error('no tasks in calendar'); await shot('calendar');
  });
  await check('数据治理导出+摘要', async () => {
    await nav('数据治理');
    const card = page.locator('.el-card').first();
    await item(card, 'CRF表单').locator('.el-select').click(); await page.waitForTimeout(600);
    await page.locator(`.el-select-dropdown:visible .el-select-dropdown__item:has-text("血糖表${S}")`).click();
    const [dl] = await Promise.all([page.waitForEvent('download', { timeout: 8000 }), page.click('button:has-text("导出宽表")')]);
    { const p = await dl.path(); console.log('   download:', dl.suggestedFilename(), require('fs').statSync(p).size, require('fs').readFileSync(p).slice(0,2).toString()); }
    const c2 = page.locator('.el-card').nth(1);
    await c2.locator('.el-select').click(); await page.waitForTimeout(600);
    await page.locator(`.el-select-dropdown:visible .el-select-dropdown__item:has-text("李患者${S}")`).click();
    await c2.locator('button:has-text("生成摘要")').click(); await page.waitForTimeout(800);
    await c2.locator('text=空腹血糖').first().waitFor({ timeout: 3000 }); await shot('govern');
  });
  await check('列表导出/修改/删除/搜索', async () => {
    await nav('用药字典');
    const [dl] = await Promise.all([page.waitForEvent('download', { timeout: 8000 }), page.click('.toolbar button:has-text("导出")')]);
    { const p = await dl.path(); console.log('   download:', dl.suggestedFilename(), require('fs').statSync(p).size, require('fs').readFileSync(p).slice(0,2).toString()); }
    await fill('药物名称', '二甲双胍' + S, page.locator('.el-card').first()); await page.click('button:has-text("搜索")'); await page.waitForTimeout(700);
    await rowBtn('二甲双胍' + S, '修改'); await fill('剂量', '1g'); await ok();
    await row('二甲双胍' + S).locator('text=1g').waitFor({ timeout: 3000 });
    await page.click('.toolbar button:has-text("新增")'); await fill('药物名称', '待删' + S); await ok();
    await page.click('button:has-text("重置")'); await page.waitForTimeout(700);
    await rowBtn('待删' + S, '删除'); await confirmBox();
    if (await row('待删' + S).count()) throw new Error('not deleted');
  });
  await check('工作台任务触发', async () => {
    await nav('工作台'); await page.click('button:has-text("滚动生成随访任务")'); await page.waitForTimeout(1000);
  });
  console.log('---- problems ----\n' + problems.join('\n'));
  await browser.close();
})();
