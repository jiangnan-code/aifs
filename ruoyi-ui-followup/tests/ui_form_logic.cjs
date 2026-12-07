// 表单设计器：计算公式、显示条件、预览、上移排序
const { chromium } = require('playwright');
const URL = process.env.UI_URL || 'http://localhost:5173';
const S = String(Date.now()).slice(-5);
(async () => {
  const b = await chromium.launch();
  const page = await b.newPage({ viewport: { width: 1440, height: 900 } });
  page.setDefaultTimeout(8000);
  const problems = [];
  page.on('pageerror', (e) => problems.push(e.message));
  page.on('response', async (r) => { if (r.url().includes('/dev-api/')) { try { const j = await r.json(); if (j.code && j.code !== 200) problems.push(r.url() + ' ' + j.msg); } catch (e) {} } });
  const dlg = () => page.locator('.el-dialog:visible').last();
  const fill = async (label, v) => dlg().locator(`.el-form-item:has(.el-form-item__label:text-is("${label}"))`).first().locator('input:visible, textarea:visible').first().fill(String(v));
  const choose = async (label, opt) => {
    await dlg().locator(`.el-form-item:has(.el-form-item__label:text-is("${label}")) .el-select`).first().click(); await page.waitForTimeout(400);
    await page.locator(`.el-select-dropdown:visible .el-select-dropdown__item:has-text("${opt}")`).first().click();
  };
  const ok = async () => { await dlg().locator('.el-dialog__footer button.el-button--primary').click(); await page.waitForTimeout(900); };

  await page.goto(URL + '/#/login'); await page.fill('input[placeholder="密码"]', 'admin123'); await page.click('button:has-text("登 录")'); await page.waitForURL(/dashboard/);
  await page.click('.el-menu-item:has-text("CRF表单")'); await page.waitForTimeout(800);
  await page.click('.toolbar button:has-text("新增")'); await fill('表单名称', '体测表' + S); await ok();
  await page.locator(`.el-table__row:has-text("体测表${S}") button:has-text("变量")`).click(); await page.waitForTimeout(800);
  const dr = page.locator('.el-drawer:visible');
  const vars = [
    { code: 'h', name: '身高', type: 'number' }, { code: 'w', name: '体重', type: 'number' },
    { code: 'bmi', name: 'BMI', type: 'number', formula: '#w / ((#h / 100) ^ 2)' },
    { code: 'sym', name: '不适', type: 'radio', options: '["无","有"]' },
    { code: 'detail', name: '不适描述', type: 'text', showIf: "#sym == '有'" }
  ];
  for (const v of vars) {
    await dr.locator('.toolbar button:has-text("新增")').click(); await page.waitForTimeout(400);
    await fill('变量编码', v.code); await fill('变量名称', v.name); await choose('变量类型', v.type);
    if (v.options) await fill('选项', v.options);
    if (v.formula) await fill('计算公式', v.formula);
    if (v.showIf) await fill('显示条件', v.showIf);
    await ok();
  }
  // 上移：把“体重”移到“身高”前
  await dr.locator('.el-table__row:has-text("体重")').locator('button').first().click(); await page.waitForTimeout(1500);
  const first = await dr.locator('.el-table__row').first().innerText();
  if (!first.includes('体重')) problems.push('上移排序未生效：' + first.split('\n')[0]);
  // 预览：公式与显示条件
  await dr.locator('button:has-text("预览表单")').click(); await page.waitForTimeout(800);
  const pv = dlg();
  await pv.locator('.el-form-item:has-text("身高") input').fill('170');
  await pv.locator('.el-form-item:has-text("体重") input').fill('65');
  await pv.locator('.el-form-item:has-text("身高") input').press('Tab'); await page.waitForTimeout(500);
  const bmi = await pv.locator('.el-form-item:has-text("BMI") input').inputValue();
  if (bmi !== '22.49') problems.push('BMI 公式结果错误：' + bmi);
  if (await pv.locator('.el-form-item:has-text("不适描述")').count()) problems.push('显示条件未隐藏字段');
  await pv.locator('.el-radio:has-text("有")').click(); await page.waitForTimeout(300);
  if (!(await pv.locator('.el-form-item:has-text("不适描述")').count())) problems.push('显示条件满足后字段未显示');
  await page.screenshot({ path: require('path').join(process.env.SHOT_DIR || require('os').tmpdir(), 'form-logic.png') });
  console.log(problems.length ? 'FAIL\n' + problems.join('\n') : 'OK  表单设计器：公式、显示条件、预览、排序');
  await b.close();
})();
