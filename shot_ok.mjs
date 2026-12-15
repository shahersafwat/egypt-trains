import puppeteer from '/tmp/tr/node_modules/puppeteer-core/lib/puppeteer/puppeteer-core.js';
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';
const ROOT='/tmp/tr/ship/assets/';
const types={'.html':'text/html','.js':'text/javascript'};
const srv=createServer(async(req,res)=>{const u=req.url.split('?')[0];const p=ROOT+(u==='/'?'trains.html':u.slice(1));
  try{const b=await readFile(p);res.writeHead(200,{'Content-Type':types[p.slice(p.lastIndexOf('.'))]||'application/octet-stream'});res.end(b);}catch(e){res.writeHead(404);res.end();}});
await new Promise(r=>srv.listen(0,'127.0.0.1',r));
const b=await puppeteer.launch({executablePath:'/usr/bin/google-chrome',headless:true,args:['--no-sandbox','--disable-dev-shm-usage']});
for(const theme of ['light','dark']){
  const p=await b.newPage();
  await p.evaluateOnNewDocument((mode)=>{
    window.__c={share:[]};
    window.AndroidAlarm={available:()=>true,cancel:()=>true,set:()=>true,openUrlPkg:()=>true,
      shareApkDirect:(n,t)=>{window.__c.share.push({n,t}); return 'ok:direct:160791:/data/app/~~abc==/com.instinct.trains/base.apk';}};
  }, theme);
  await p.emulateMediaFeatures([{name:'prefers-color-scheme',value:theme}]);
  await p.setViewport({width:393,height:860,isMobile:true,hasTouch:true,deviceScaleFactor:2});
  await p.goto(`http://127.0.0.1:${srv.address().port}/trains.html`); await p.evaluate(()=>document.fonts.ready);
  await p.evaluate((t)=>{ try{localStorage.setItem('tt_theme',t);localStorage.setItem('tt_lang','ar');}catch(e){} },theme);
  await p.reload(); await p.evaluate(()=>document.fonts.ready);
  await p.evaluate(()=>document.getElementById('gear').click());
  await new Promise(r=>setTimeout(r,300));
  await p.evaluate(()=>{ document.getElementById('do-share-app').scrollIntoView({block:'center'}); });
  await new Promise(r=>setTimeout(r,200));
  await p.evaluate(()=>document.getElementById('do-share-app').click());
  await new Promise(r=>setTimeout(r,450));
  await p.screenshot({path:`/downloads/tr-share-ok-${theme}.png`});
  console.log(theme, JSON.stringify(await p.evaluate(()=>({calls:window.__c.share, toast:document.getElementById('ttToast').textContent}))));
  await p.close();
}
await b.close(); srv.close();
