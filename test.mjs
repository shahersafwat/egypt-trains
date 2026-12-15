import puppeteer from '/tmp/tr/node_modules/puppeteer-core/lib/puppeteer/puppeteer-core.js';
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';
import { createHash } from 'node:crypto';

const ROOT='/tmp/tr/ship/assets/';
const types={'.html':'text/html','.js':'text/javascript','.css':'text/css'};
const srv=createServer(async(req,res)=>{const u=req.url.split('?')[0];const p=ROOT+(u==='/'?'trains.html':u.slice(1));
  try{const b=await readFile(p);res.writeHead(200,{'Content-Type':types[p.slice(p.lastIndexOf('.'))]||'application/octet-stream'});res.end(b);}catch(e){res.writeHead(404);res.end();}});
await new Promise(r=>srv.listen(0,'127.0.0.1',r));
const base=`http://127.0.0.1:${srv.address().port}/trains.html`;
const browser=await puppeteer.launch({executablePath:'/usr/bin/google-chrome',headless:true,args:['--no-sandbox','--disable-dev-shm-usage']});
const out={};

function stub(mode){
  window.__c={share:[],urls:[],toasts:[]};
  window.AndroidAlarm={
    available:()=>true, cancel:()=>true, set:()=>true,
    openUrlPkg:(u,p)=>{ window.__c.urls.push([u,p]); return p==='com.whatsapp'; }
  };
  if(mode!=='missing'){
    window.AndroidAlarm.shareApkDirect=(n,title)=>{
      window.__c.share.push({name:n,title:title});
      if(mode==='fail') return 'direct:java.lang.SecurityException: Permission Denial: opening provider com.instinct.trains.ApkProvider';
      return 'ok:direct:160791:/data/app/~~abc==/com.instinct.trains-xyz==/base.apk';
    };
  }
}

async function openPage(theme, lang, mode, contact='201234567890'){
  const p=await browser.newPage();
  const errs=[]; p.on('pageerror',e=>errs.push(e.message.split('\n')[0]));
  p.on('console',m=>{ if(m.type()==='error') errs.push('console:'+m.text().slice(0,120)); });
  await p.evaluateOnNewDocument(stub, mode);
  await p.emulateMediaFeatures([{name:'prefers-color-scheme',value:theme}]);
  await p.setViewport({width:393,height:860,isMobile:true,hasTouch:true,deviceScaleFactor:2});
  await p.goto(base); await p.evaluate(()=>document.fonts.ready);
  await p.evaluate((t,l,c)=>{
    try{ localStorage.setItem('tt_theme',t); localStorage.setItem('tt_lang',l);
      if(c===null) localStorage.removeItem('tt_contact'); else localStorage.setItem('tt_contact',c);
    }catch(e){}
  }, theme, lang, contact);
  await p.reload(); await p.evaluate(()=>document.fonts.ready);
  await p.evaluate(()=>{ document.getElementById('gear').click(); });
  await new Promise(r=>setTimeout(r,350));
  return {p,errs};
}

// ---- light + dark: look, geometry, tap ----
for(const theme of ['light','dark']){
  const {p,errs}=await openPage(theme,'ar','ok');
  await p.evaluate(()=>{ const el=document.getElementById('do-share-app'); el.scrollIntoView({block:'center'}); });
  await new Promise(r=>setTimeout(r,300));
  const geo=await p.evaluate(()=>{
    const wa=document.getElementById('contact-wa'), sh=document.getElementById('do-share-app');
    const a=wa.getBoundingClientRect(), b=sh.getBoundingClientRect();
    const sheet=document.getElementById('setSheet');
    const cs=getComputedStyle(wa), cs2=getComputedStyle(sh);
    return {theme:document.documentElement.getAttribute('data-theme'),
      credit:document.getElementById('tCredit').innerText.trim(),
      creditName:document.querySelector('#tCredit .cname').textContent,
      waLabel:wa.innerText.trim(), shLabel:sh.innerText.trim(),
      waAria:wa.getAttribute('aria-label'), shAria:sh.getAttribute('aria-label'),
      waW:Math.round(a.width*10)/10, waH:Math.round(a.height*10)/10,
      shW:Math.round(b.width*10)/10, shH:Math.round(b.height*10)/10,
      gap:Math.round(Math.abs(a.x-b.x)-a.width),
      radius:[cs.borderTopLeftRadius,cs2.borderTopLeftRadius],
      bg:[cs.backgroundColor,cs2.backgroundColor],
      glyphWa:getComputedStyle(document.querySelector('#contact-wa .cgl')).color,
      sheetOpen:sheet.classList.contains('open'),
      sheetScroll:[sheet.scrollHeight,sheet.clientHeight],
      tilesInView: b.top>=0 && b.bottom<=window.innerHeight,
      errHidden:document.getElementById('shareErr').hidden,
      bodyText:document.getElementById('setSheet').innerText.replace(/\s+/g,' ').slice(0,400)};
  });
  const file=`/downloads/tr-${theme}.png`;
  await p.screenshot({path:file});
  const sha=createHash('sha256').update(await readFile(file)).digest('hex').slice(0,12);
  const tap=await p.evaluate(()=>{ window.__c.share.length=0; document.getElementById('do-share-app').click();
    return new Promise(r=>setTimeout(()=>r({calls:window.__c.share, errHidden:document.getElementById('shareErr').hidden,
      toasts:[document.getElementById('ttToast').textContent]}),400)); });
  // second tap inside debounce window must not add a call
  const dbl=await p.evaluate(()=>{ document.getElementById('do-share-app').click(); document.getElementById('do-share-app').click();
    return new Promise(r=>setTimeout(()=>r(window.__c.share.length),300)); });
  out[theme]={geo,file,sha,tap,dbl,errs};
  await p.close();
}

// ---- failure path: inline error, visible, persists ----
{
  const {p,errs}=await openPage('light','ar','fail');
  await p.evaluate(()=>{ document.getElementById('do-share-app').scrollIntoView({block:'center'}); });
  await new Promise(r=>setTimeout(r,250));
  const res=await p.evaluate(()=>{ document.getElementById('do-share-app').click();
    return new Promise(r=>setTimeout(()=>{
      const e=document.getElementById('shareErr');
      r({hidden:e.hidden, text:e.textContent, display:getComputedStyle(e).display,
         toast:document.getElementById('ttToast').textContent, stored:localStorage.getItem('tt_share_err')});
    },400)); });
  await p.screenshot({path:'/downloads/tr-share-fail-toast.png'});
  await new Promise(r=>setTimeout(r,2900));
  await p.evaluate(()=>{ const e=document.getElementById('shareErr'); e.scrollIntoView({block:'center'}); });
  await new Promise(r=>setTimeout(r,300));
  await p.screenshot({path:'/downloads/tr-share-fail.png'});
  const vis=await p.evaluate(()=>{ const e=document.getElementById('shareErr'); const r=e.getBoundingClientRect();
    const sh=document.getElementById('setSheet'); const sr=sh.getBoundingClientRect();
    return {top:Math.round(r.top),bottom:Math.round(r.bottom),inSheet:r.top>=sr.top-1&&r.bottom<=sr.bottom+1,
      tilePressed:document.getElementById('do-share-app').classList.contains('is-pressed')}; });
  await p.reload(); await p.evaluate(()=>document.fonts.ready);
  await p.evaluate(()=>document.getElementById('gear').click());
  await new Promise(r=>setTimeout(r,300));
  const after=await p.evaluate(()=>{ const e=document.getElementById('shareErr'); e.scrollIntoView({block:'center'});
    return {hidden:e.hidden,text:e.textContent}; });
  out.fail={res,after,vis,errs};
  await p.close();
}

// ---- whatsapp chain + fallbacks ----
{
  const {p,errs}=await openPage('light','ar','ok');
  const wa=await p.evaluate(()=>{ document.getElementById('contact-wa').click();
    return new Promise(r=>setTimeout(()=>r(window.__c.urls),200)); });
  out.whatsapp={urls:wa,errs};
  await p.close();
}
{
  const p=await browser.newPage();
  const errs=[]; p.on('pageerror',e=>errs.push(e.message.split('\n')[0]));
  await p.evaluateOnNewDocument(()=>{
    window.__c={urls:[]};
    window.AndroidAlarm={available:()=>true,cancel:()=>true,set:()=>true,
      openUrlPkg:(u,pkg)=>{ window.__c.urls.push([u,pkg]); return pkg===null; },
      shareApkDirect:()=>'ok:direct:1:/x'};
  });
  await p.setViewport({width:393,height:860,isMobile:true,hasTouch:true});
  await p.goto(base); await p.evaluate(()=>document.fonts.ready);
  await p.evaluate(()=>document.getElementById('gear').click());
  await new Promise(r=>setTimeout(r,250));
  const tel=await p.evaluate(()=>{ document.getElementById('contact-wa').click();
    return new Promise(r=>setTimeout(()=>r(window.__c.urls),200)); });
  out.telFallback={urls:tel,errs};
  await p.close();
}

// ---- english + missing bridge method ----
{
  const {p,errs}=await openPage('dark','en','missing');
  await p.evaluate(()=>document.getElementById('do-share-app').scrollIntoView({block:'center'}));
  await new Promise(r=>setTimeout(r,250));
  const en=await p.evaluate(()=>{ document.getElementById('do-share-app').click();
    return new Promise(r=>setTimeout(()=>r({credit:document.getElementById('tCredit').innerText.trim(),
      wa:document.getElementById('tWa').textContent, sh:document.getElementById('tShare').textContent,
      note:document.getElementById('tNote').textContent.slice(0,60),
      err:document.getElementById('shareErr').textContent, hidden:document.getElementById('shareErr').hidden,
      dir:document.documentElement.dir}),400)); });
  await p.screenshot({path:'/downloads/tr-en-dark.png'});
  out.english={en,errs};
  await p.close();
}


// ---- no contact number: tile hidden, single column ----
{
  const {p,errs}=await openPage('light','ar','ok',null);
  const res=await p.evaluate(()=>{
    const wa=document.getElementById('contact-wa'), sh=document.getElementById('do-share-app');
    const box=document.querySelector('#setSheet .ctiles');
    return {waDisplay:getComputedStyle(wa).display, waW:Math.round(wa.getBoundingClientRect().width),
      shW:Math.round(sh.getBoundingClientRect().width), boxClass:box.className,
      input:document.getElementById('waInput').value, clearHidden:document.getElementById('waClear').hidden};
  });
  out.noNumber={res,errs};
  await p.close();
}

// ---- saving a number in settings shows the tile, clearing hides it again ----
{
  const {p,errs}=await openPage('light','ar','ok',null);
  const saved=await p.evaluate(()=>{ const i=document.getElementById('waInput'); i.value='\u0662\u0660\u0661\u0662\u0663\u0664\u0665\u0666\u0667\u0668\u0669\u0660';
    document.getElementById('waSave').click();
    return new Promise(r=>setTimeout(()=>r({stored:localStorage.getItem('tt_contact'),
      display:getComputedStyle(document.getElementById('contact-wa')).display,
      boxClass:document.querySelector('#setSheet .ctiles').className,
      input:document.getElementById('waInput').value,
      clearHidden:document.getElementById('waClear').hidden}),250)); });
  const urls=await p.evaluate(()=>{ window.__c.urls.length=0; document.getElementById('contact-wa').click();
    return new Promise(r=>setTimeout(()=>r(window.__c.urls),200)); });
  const bad=await p.evaluate(()=>{ const i=document.getElementById('waInput'); i.value='+20 11'; document.getElementById('waSave').click();
    return new Promise(r=>setTimeout(()=>r({stored:localStorage.getItem('tt_contact'), toast:document.getElementById('ttToast').textContent}),200)); });
  const cleared=await p.evaluate(()=>{ document.getElementById('waClear').click();
    return new Promise(r=>setTimeout(()=>r({stored:localStorage.getItem('tt_contact'),
      display:getComputedStyle(document.getElementById('contact-wa')).display}),250)); });
  out.contactSave={saved,urls,bad,cleared,errs};
  await p.close();
}

// ---- scrollability and drag guard ----
{
  const {p,errs}=await openPage('light','ar','ok');
  const r=await p.evaluate(()=>{
    const sh=document.getElementById('setSheet');
    const before=sh.scrollTop; sh.scrollTop=150; const after=sh.scrollTop;
    const tile=document.getElementById('do-share-app');
    const t=new Touch({identifier:1,target:tile,clientX:100,clientY:400});
    tile.dispatchEvent(new TouchEvent('touchstart',{touches:[t],bubbles:true,cancelable:true}));
    const draggingAfterTile=sh.classList.contains('dragging');
    tile.dispatchEvent(new TouchEvent('touchend',{touches:[],bubbles:true,cancelable:true}));
    const grab=document.getElementById('grabSet');
    const t2=new Touch({identifier:2,target:grab,clientX:100,clientY:400});
    grab.dispatchEvent(new TouchEvent('touchstart',{touches:[t2],bubbles:true,cancelable:true}));
    const draggingAfterGrab=sh.classList.contains('dragging');
    grab.dispatchEvent(new TouchEvent('touchend',{touches:[],bubbles:true,cancelable:true}));
    return {before,after,scrollable:after>before,draggingAfterTile,draggingAfterGrab,
            sheetScroll:[sh.scrollHeight,sh.clientHeight]};
  });
  out.scroll=r; out.scrollErrs=errs;
  await p.close();
}

console.log(JSON.stringify(out,null,1));
await browser.close(); srv.close();
