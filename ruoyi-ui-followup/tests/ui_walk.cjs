const { chromium } = require('playwright');
const SHOTS = require('path').join(process.env.SHOT_DIR || require('os').tmpdir(), 'walk-');
(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1440, height: 900 } });
  const problems = [];
  let cur = 'login';
  page.on('console', (m) => { if (m.type() === 'error' || (m.type() === 'warning' && /Vue warn/.test(m.text()))) problems.push(`[${cur}] console ${m.type()}: ${m.text().slice(0, 300)}`); });
  page.on('pageerror', (e) => problems.push(`[${cur}] pageerror: ${e.message}`));
  page.on('response', async (r) => {
    if (!r.url().includes('/dev-api/')) return;
    try { const j = await r.json(); if (j.code && j.code !== 200) problems.push(`[${cur}] API ${r.request().method()} ${r.url().split('/dev-api')[1]} -> ${j.code} ${j.msg}`); } catch (e) {}
  });
  await page.goto('' + (process.env.UI_URL || 'http://localhost:5173') + '/#/login');
  // 账号密码可用环境变量覆盖，例如医生账号：UI_USER=139xxxx UI_PASS=123456
  await page.fill('input[placeholder="账号"]', process.env.UI_USER || 'admin');
  await page.fill('input[placeholder="密码"]', process.env.UI_PASS || 'admin123');
  await page.click('button:has-text("登 录")');
  await page.waitForURL(/dashboard/);
  await page.waitForTimeout(1000);
  const items = await page.$$eval('.el-menu-item', (els) => els.map((e) => e.textContent.trim()));
  console.log('menus:', items.join(','));
  for (const name of items) {
    cur = name;
    // 菜单名按全文匹配，避免“医生”点到“患者医生绑定”
    await page.locator('.el-menu-item').filter({ hasText: new RegExp(`^\\s*${name}\\s*$`) }).first().click();
    await page.waitForTimeout(1200);
    const rows = await page.$$eval('.el-table__body tr', (t) => t.length).catch(() => 0);
    await page.screenshot({ path: SHOTS + name + '.png' });
    // 打开新增弹窗检查表单渲染
    const add = await page.$('.toolbar button:has-text("新增")');
    if (add) {
      await add.click(); await page.waitForTimeout(600);
      const n = await page.$$eval('.el-dialog .el-form-item', (e) => e.length);
      await page.screenshot({ path: SHOTS + name + '-add.png' });
      await page.click('.el-dialog__footer button:has-text("取消")');
      await page.waitForTimeout(300);
      console.log(`${name}: rows=${rows} addFields=${n}`);
    } else console.log(`${name}: rows=${rows}`);
  }
  console.log('---- problems ----\n' + problems.join('\n'));
  await browser.close();
  // 有问题时退出码为 1，供 CI 判定
  if (problems.length) process.exitCode = 1;
})();
