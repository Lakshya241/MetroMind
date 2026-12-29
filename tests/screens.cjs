// Run after building bin/MetroMind.html. See docs/design.md for prerequisites.
const {chromium}=require('playwright');
const {pathToFileURL}=require('node:url');
const fs=require('node:fs');
const assert=require('node:assert/strict');
(async()=>{
    const browser=await chromium.launch({channel:process.env.CHROME_CHANNEL || 'chrome'});
    const output='bin/review';
    fs.mkdirSync(output,{recursive:true});
    const violations=new Set();
    try {
        for (const [width,height] of [[1440,900],[1024,768],[768,1024],[390,844],[320,690]]) {
            for (const mode of ['light','dark']) {
                const page=await browser.newPage({viewport:{width,height},colorScheme:mode, reducedMotion:'reduce'});
                page.on('pageerror',error=>violations.add(error.message));
                await page.goto(pathToFileURL('bin/MetroMind.html').href);
                await page.waitForSelector('[data-ready="true"]',{timeout:5000});
                await page.evaluate(fs.readFileSync(require.resolve('axe-core/axe.min.js'),'utf8'));
                const click=id=>page.locator('#'+id).click({timeout:3000});
                async function capture(screen) {
                    const id=width+'-'+mode+'-'+screen;
                    await page.screenshot({path:output+'/'+id+'.png',fullPage:!await page.locator('#overlay').isVisible()});
                    const overflow=await page.evaluate(()=>document.documentElement.scrollWidth>innerWidth+1);
                    if(overflow)violations.add('overflow '+id);
                    if(width!==390 && width!==1440) return;
                    const issues=await page.evaluate(async()=> (await axe.run({
                        runOnly:{type:'tag',values:['wcag2a','wcag2aa','wcag21a','wcag21aa']}
                    })).violations.map(v=>[v.id,v.nodes.slice(0,3).map(n=>n.target.join(' '))]));
                    issues.forEach(i=>violations.add(mode+' '+screen+' '+JSON.stringify(i)));
                }
                await capture('planner');
                assert.equal(await page.textContent('#comparison'),'Save 3 min for ₹9 more');
                await click('theme');
                assert.equal(await page.evaluate(()=>document.documentElement.classList.contains('dark')),mode==='light');
                await click('theme');
                await click('from');
                assert.equal(await page.evaluate(()=>document.activeElement.id),'query');
                await capture('origin');
                await page.fill('#query','zzzz');
                await capture('empty');
                await page.keyboard.press('Escape');
                assert.equal(await page.evaluate(()=>document.activeElement.id),'from');
                await click('to');
                await capture('destination');
                await page.keyboard.press('Escape');
                await click('directory');
                await capture('directory');
                await page.fill('#query','PL06');
                await page.keyboard.press('Enter');
                await capture('station');
                await click('back');
                assert.equal(await page.inputValue('#query'),'PL06');
                await click('clear');
                await page.locator('[data-line="0"]').click();
                await capture('filtered');
                await click('close');
                await click('stops');
                await capture('stops');
                await page.locator('.leg summary').first().click();
                await capture('collapsed');
                await click('close');
                await click('wallet');
                await capture('card');
                await click('close');
                await click('pay');
                await capture('review');
                await page.locator('.fare-rule summary').click();
                await capture('formula');
                await page.locator('.fare-rule summary').click();
                await click('confirm');
                await capture('refusal');
                await page.locator('[data-add="100"]').click();
                assert.match(await page.textContent('#after'),/₹64/);
                await capture('funded');
                await click('confirm');
                assert.equal(await page.textContent('#credit'),'₹64');
                assert.equal(await page.evaluate(()=>document.activeElement.id),'play');
                await capture('success');
                await page.keyboard.press('ArrowRight');
                await capture('step');
                for(let i=1;i<8;i++)await click('next');
                assert.equal(await page.textContent('#phase'),'Arrived');
                await capture('arrived');
                await page.focus('#play');
                await page.keyboard.press('r');
                assert.equal(await page.textContent('#phase'),'Ready');
                await click('play');
                await page.waitForTimeout(1200);
                await click('play');
                await capture('paused');
                await page.locator('.route').first().focus();
                await page.keyboard.press('2');
                assert.match(await page.textContent('#pay'),/₹45/);
                await capture('fastest');
                await page.selectOption('#hour','8');
                assert.match(await page.textContent('#pay'),/₹50/);
                await page.evaluate(()=>{options=[];trips[from*stations.length+to]=[];plan()});
                await capture('unavailable');
                await page.close();
                console.log(width,mode);
            }
        }
        console.log('Issues:',Array.from(violations));
        if(violations.size)process.exitCode=1;
    } finally {await browser.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});
