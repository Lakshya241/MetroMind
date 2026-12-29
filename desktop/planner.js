'use strict';
const $ = id => document.getElementById(id);
const names = ['Purple','Green','Yellow','Pink','Blue'];
const priorities = ['Fewest stops','Shortest distance','Fastest','Fewest changes'];
const symbols = {
    theme:'M20 14A9 9 0 0 1 10 3A9 9 0 1 0 20 14Z',
    sun:'M17 12A5 5 0 1 1 7 12A5 5 0 1 1 17 12M12 1V3M12 21V23M1 12H3M21 12H23M4 4L6 6M18 18L20 20M4 20L6 18M18 6L20 4',
    swap:'M7 20V4L3 8M7 4L11 8M17 4V20L13 16M17 20L21 16',
    close:'M5 5L19 19M5 19L19 5', play:'M6 3L20 12L6 21Z',
    pause:'M8 4V20M16 4V20', reset:'M4 11A8 8 0 1 1 6 18M4 4V11H11'
};
function icon(id, key=id) {
    $(id).innerHTML='<svg class="symbol" viewBox="0 0 24 24" aria-hidden="true"><path d="'+symbols[key]+'"/></svg>';
}
const shortNames = {PL06:'Majestic',GL13:'RV Road',GL01:'Madavara',PL16:'Whitefield',PK08:'Cantonment',
    YL03:'Jayadeva',BL12:'KIAL Airport',GL07:'Mantri Square',GL09:'KR Market',PL05:'KSR Bengaluru',BL03:'Bellandur'};
const label = i => shortNames[stations[i][0]] || stations[i][1];
const index = code => stations.findIndex(s=>s[0]===code);
const xy = i => stations[i].slice(2);
const membership = stations.map((_,i)=>Array.from(new Set(tracks.filter(([a,b])=>a===i||b===i).map(e=>e[2]))));
let from=index('GL14'), to=index('PL09'), options=[], route, balance=0, lastFocus;
let dark=matchMedia('(prefers-color-scheme: dark)').matches;
let colors, zoom=1, dx=0, dy=0, position=0, frame=0, lastTick=0;
const reduced=matchMedia('(prefers-reduced-motion: reduce)');
const money = p => '₹'+(p/100).toFixed(2).replace(/\.00$/,'');
const peak = () => {
    const h=Number($('hour').value);
    return (h>=8&&h<10)||(h>=17&&h<20);
};
const fare = r => peak() ? r.peak : r.off;
const lines = r => r.lines.filter((v,i)=>v!==r.lines[i-1]);
const chip = line => '<span class="chip" style="--line:'+colors[line]+'">'+names[line]+'</span>';
function theme() {
    document.documentElement.classList.toggle('dark',dark);
    colors=dark ? ['#c89aff','#52d69e','#ffd04f','#ff87b0','#72bcff'] : ['#783cbd','#007d51','#a66a00','#c22264','#1264bc'];
    icon('theme',dark?'sun':'theme');
    $('theme').setAttribute('aria-label','Switch to '+(dark?'light':'dark')+' theme');
    colors.forEach((color,i)=>document.documentElement.style.setProperty('--route-'+i,color));
    $('legend').innerHTML=names.map((n,i)=>'<span class="line" style="--line:'+colors[i]+'">'+n+'</span>').join('')+
        '<span class="hub">Interchange</span>';
    if(route) { cards(); draw(); }
}

function plan() {
    pause();
    for (const [id,i,letter] of [['from',from,'A'],['to',to,'B']]) {
        $(id).innerHTML='<span class="letter">'+letter+'</span><span class="station"><small>'+id+'</small>'+label(i)+'</span>'+
            '<span class="badge" style="--line:var(--route-'+membership[i][0]+')">'+stations[i][0]+'</span>';
        $(id).title=stations[i][1];
        $(id).setAttribute('aria-description','Select station');
    }
    options=trips[from*stations.length+to];
    const unavailable=!options.length;
    $('comparison').hidden=true;
    for (const id of ['pay','play','reset','stops']) $(id).disabled=unavailable;
    if(unavailable) {
        route=null;
        $('options').innerHTML='';
        $('notice').textContent='No journey available. Choose two different connected stations.';
        $('pay').textContent='Review ride';
        $('current').textContent='No route';
        $('progress').value=0;
        $('counter').textContent='';
        draw();
        return;
    }
    zoom=1; dx=dy=0;
    route=options[0];
    cards();
    choose(0);
}
function cards() {
    $('options').innerHTML=options.map((r,i)=>{
        const n=lines(r).length-1;
        const goal=r.goals.length===4?'All four priorities':r.goals.map(g=>priorities[g]).join(' &amp; ');
        const via=r.lines.flatMap((l,j)=>j && l!==r.lines[j-1]?[label(r.path[j])]:[]);
        const legs=lines(r).map((l,j)=>chip(l)+(via[j]?' <span>→ '+via[j]+' →</span> ':'')).join('');
        return '<button class="route" aria-pressed="'+(route===r)+'"><span class="row"><strong>'+goal+
            '</strong><span class="price">'+money(fare(r))+'</span></span><span class="stats"><b>'+r.min+
            ' min</b> · '+r.lines.length+' stops · '+n+' change'+(n===1?' at '+via[0]:'s')+' · '+r.km+
            ' km</span><span class="routefoot">'+legs+'</span></button>';
    }).join('');
    Array.from($('options').children).forEach((b,i)=>b.onclick=()=>choose(i));
    const fastest=options.find(r=>r.goals.includes(2));
    const cheapest=options[0];
    if(fastest && fastest.min<cheapest.min && fare(fastest)>fare(cheapest)) {
        const saved=Math.round((cheapest.min-fastest.min)*10)/10;
        $('comparison').textContent='Save '+saved+' min for '+money(fare(fastest)-fare(cheapest))+' more';
        $('comparison').hidden=false;
    }
}
function choose(i) {
    route=options[i];
    Array.from($('options').children).forEach((b,j)=>b.setAttribute('aria-pressed',String(i===j)));
    $('pay').innerHTML='<span>Review ride &amp; pay fare</span><strong>'+money(fare(route))+' →</strong>';
    $('notice').textContent=peak()?'Peak fare · ₹5 per stop':'10% off-peak discount · ₹4.50 per stop';
    pause();
    position=0;
    draw();
}

// The schematic is also available as a station directory and an ordered text itinerary.
const majorLabels = {
    PL01:[0,23],PL03:[-10,-12],PL06:[-15,-17],PL08:[-16,-16],PL09:[0,27],PL12:[14,22],PL16:[0,-16],
    GL01:[-15,5],GL04:[-14,5],GL06:[-16,5],GL10:[-14,5],GL12:[-14,5],GL13:[-16,5],GL14:[-20,5],GL17:[0,24],
    YL03:[-15,-16],YL05:[-12,25],YL09:[0,-15],YL11:[0,24],PK01:[-12,5],PK05:[14,5],PK08:[15,5],PK10:[12,-12],
    BL05:[14,5],BL08:[14,4],BL09:[0,23],BL12:[16,5]
};
function draw() {
    const small=$('map').clientWidth<580;
    let markup='';
    const active=route?route.path:[];
    for (const [a,b,line] of tracks) {
        const [x,y]=xy(a), [u,v]=xy(b);
        markup+='<line x1="'+x+'" y1="'+y+'" x2="'+u+'" y2="'+v+'" stroke="'+colors[line]+'" stroke-width="4" stroke-linecap="round"/>';
    }
    if(route) {
        const points=active.map(xy).join(' ');
        markup+='<polyline points="'+points+'" fill="none" stroke="var(--panel)" stroke-width="16" stroke-linejoin="round"/>';
        route.lines.forEach((line,i)=>{
            markup+='<polyline points="'+xy(active[i])+' '+xy(active[i+1])+'" fill="none" stroke="'+colors[line]+'" stroke-width="10" stroke-linecap="round"/>';
        });
    }
    const boxes=[];
    const nodes=stations.map((s,i)=>i);
    const priority=i=>i===from||i===to ? 3 : membership[i].length>1 ? 2 : active.includes(i)?1:0;
    nodes.sort((a,b)=>priority(b)-priority(a));
    for (const i of nodes) {
        const [id,name,x,y]=stations[i], hub=membership[i].length>1, end=i===from||i===to;
        const size=end? (small?22:16) : hub?9:active.includes(i)?6:4;
        const rim=end?'#073f35':hub?'var(--ink)':colors[membership[i][0]];
        markup+='<g class="point" data-stop="'+i+'" transform="translate('+x+' '+y+')"><title>'+name+'</title>'+
            '<circle r="'+size+'" fill="'+(end?'#ffca48':'var(--panel)')+'" stroke="'+rim+'" stroke-width="'+(hub||end?4:2)+'"/>'+
            (end?'<text text-anchor="middle" style="fill:#102620;stroke:none;font-size:'+(small?26:17)+'px;font-weight:bold" y="'+(small?9:6)+'">'+(i===from?'A':'B')+'</text>':'')+
            '<circle r="13" fill="transparent" stroke="none" style="stroke:none"/></g>';
        if(!end && !hub && zoom<1.7 && (!majorLabels[id]||small)) continue;
        const font=(small?27:hub||end?15:14)/Math.sqrt(zoom);
        let [ox,oy]=majorLabels[id]||[12,-12];
        const width=label(i).length*font*.56;
        if(small && zoom<1.7 && !end && !['PL06','PL12'].includes(id)) continue;
        if(small && zoom<1.7) {
            if(id==='PL06') {ox=-12;oy=-24;}
            if(id==='PL12') {ox=14;oy=-24;}
            if(end) { ox=x>450?22:-28; oy=44; }
            if(id==='GL14') { ox=-26;oy=-30; }
        }
        if(id==='YL05') { ox=-10;oy=-18; }
        let left=Math.max(8,Math.min(892-width,x+ox-(ox<0?width:ox===0?width/2:0)));
        let base=Math.max(font+5,Math.min(555,y+oy));
        const overlaps=()=>boxes.some(([l,t,w,h])=>left<l+w+5 && left+width+5>l && base>t-h-5 && base-font-5<t);
        if(overlaps() && end) base+=font+12;
        if(overlaps() && !end) continue;
        boxes.push([left,base,width,font]);
        markup+='<text data-stop="'+i+'" class="point '+(hub||end?'major':'')+'" style="font-size:'+font+'px" x="'+left+'" y="'+base+'">'+label(i)+'</text>';
    }
    $('map').innerHTML=markup+'<circle id="train" visibility="hidden" r="11" stroke="white" stroke-width="4" fill="#102620"/>';
    viewport();
    if(route) paint();
}
function viewport() {
    $('map').setAttribute('viewBox', [450-450/zoom+dx,285-285/zoom+dy,900/zoom,570/zoom].join(' '));
}
function magnify(factor) {
    zoom=Math.max(1,Math.min(4,zoom*factor));
    dx=dy=0;
    draw();
}
let drag;
function pan(x,y) {
    const bound=1-1/zoom;
    dx=Math.max(-450*bound,Math.min(450*bound,x));
    dy=Math.max(-285*bound,Math.min(285*bound,y));
    viewport();
}
$('map').onpointerdown=e=>{
    const target=e.target.closest('[data-stop]');
    drag={x:e.clientX,y:e.clientY,dx,dy,target};
    $('map').setPointerCapture(e.pointerId);
};
$('map').onpointermove=e=>{
    if(!drag)return;
    const scale=900/zoom/$('map').clientWidth;
    pan(drag.dx+(drag.x-e.clientX)*scale,drag.dy+(drag.y-e.clientY)*scale);
};
$('map').onpointerup=e=>{
    if(drag && drag.target && Math.hypot(drag.x-e.clientX,drag.y-e.clientY)<6)
        station(Number(drag.target.getAttribute('data-stop')));
    drag=null;
};
$('map').onpointercancel=()=>drag=null;
$('map').addEventListener('wheel',e=>{
    if(e.ctrlKey||window.innerWidth<=880)return;
    e.preventDefault();
    magnify(e.deltaY>0?.8:1.25);
},{passive:false});
$('plus').onclick=()=>magnify(1.4);
$('minus').onclick=()=>magnify(1/1.4);
$('fit').onclick=()=>magnify(0);
$('fit').onkeydown=e=>{
    const move={ArrowLeft:[-35,0],ArrowRight:[35,0],ArrowUp:[0,-35],ArrowDown:[0,35]}[e.key];
    if(move){e.preventDefault();pan(dx+move[0],dy+move[1]);}
};
$('fit').title='Fit map. When zoomed, use arrow keys here to pan.';
window.addEventListener('resize',draw);

function paint() {
    const n=route.lines.length;
    const i=Math.min(n-1,Math.floor(position));
    const [x,y]=xy(route.path[i]), [u,v]=xy(route.path[i+1]);
    const t=reduced.matches && position<n?0:position-i;
    $('train').setAttribute('cx',x+t*(u-x));
    $('train').setAttribute('cy',y+t*(v-y));
    $('train').setAttribute('visibility',position>0&&position<n?'visible':'hidden');
    $('progress').value=position/n;
    const j=Math.floor(position);
    const change=j>0 && route.lines[j]!==route.lines[j-1];
    const announcement=position===0?'Preview journey':j===n?'Arrived at '+label(to):(change?'Change at ':'')+label(route.path[j]);
    if($('current').textContent!==announcement) $('current').textContent=announcement;
    $('counter').textContent=j+' / '+n+' stops';
}
function pause() {
    cancelAnimationFrame(frame);
    frame=0;
    icon('play');
    $('play').setAttribute('aria-label','Play journey');
}
function restart() {
    pause();
    position=0;
    if(route) paint();
}
function tick(now) {
    position=Math.min(route.lines.length,position+Math.max(0,now-lastTick)/1150);
    lastTick=now;
    paint();
    if(position===route.lines.length) pause();
    else frame=requestAnimationFrame(tick);
}
function play() {
    if(frame) return pause();
    if(position>=route.lines.length) restart();
    icon('play','pause');
    $('play').setAttribute('aria-label','Pause journey');
    lastTick=performance.now();
    frame=requestAnimationFrame(tick);
}
$('play').onclick=play;
$('reset').onclick=restart;
document.addEventListener('visibilitychange',()=>{if(document.hidden)pause();});
function modal(title,body) {
    pause();
    if($('overlay').hidden) lastFocus=document.activeElement;
    $('heading').textContent=title;
    $('content').innerHTML=body;
    $('overlay').hidden=false;
    $('modal').scrollTop=0;
    $('close').focus();
    $('app').setAttribute('aria-hidden','true');
    $('app').inert=true;
    document.body.style.overflow='hidden';
}
function dismiss() {
    $('app').inert=false;
    $('app').removeAttribute('aria-hidden');
    $('overlay').hidden=true;
    $('content').innerHTML='';
    document.body.style.overflow='';
    if(lastFocus && lastFocus!==document.body) lastFocus.focus();
    else $('from').focus();
}
$('close').onclick=dismiss;
$('overlay').onclick=e=>{ if(e.target===$('overlay')) dismiss(); };
document.addEventListener('keydown',e=>{
    if($('overlay').hidden) return;
    if(e.key==='Escape') dismiss();
    if(e.key!=='Tab') return;
    const controls=$('modal').querySelectorAll('input,button:not(:disabled)');
    const first=controls[0], last=controls[controls.length-1];
    if(e.shiftKey && document.activeElement===first){e.preventDefault();last.focus();}
    if(!e.shiftKey && document.activeElement===last){e.preventDefault();first.focus();}
});
function assign(i,start) {
    if(start) from=i; else to=i;
    dismiss();
    plan();
}
function search(start) {
    modal(start===null?'All stations':start?'Depart from':'Travel to','<label for="query">Station name or code</label><input id="query" type="search" autocomplete="off">'+
        '<div id="found"></div><p id="matches" role="status"></p>');
    function filter() {
        const q=$('query').value.trim().toLowerCase();
        $('found').innerHTML='';
        stations.forEach(([id,name],i)=>{
            if((start!==null && i===(start?to:from)) || !(id+' '+name+' '+label(i)).toLowerCase().includes(q))return;
            const b=document.createElement('button');
            b.innerHTML=name+'<small>'+id+' · '+membership[i].map(l=>names[l]).join(' / ')+'</small>';
            b.onclick=()=>start===null?station(i):assign(i,start);
            $('found').appendChild(b);
        });
        const n=$('found').children.length;
        $('matches').textContent=n?n+(n===1?' station':' stations'):'No matches. Try a shorter name or station code.';
        $('found').scrollTop=0;
    }
    $('query').oninput=filter;
    $('query').onkeydown=e=>{
        if(e.key!=='Enter') return;
        e.preventDefault();
        if($('found').firstChild) $('found').firstChild.click();
    };
    filter();
    $('query').focus();
}
function station(i) {
    modal('Station details','<div class="code">'+stations[i][0]+'</div><h3>'+stations[i][1]+'</h3>'+
        membership[i].map(chip).join(' ')+'<button id="start" class="action">Set as origin</button>'+
        '<button id="end" class="secondary">Set as destination</button>');
    $('start').disabled=i===to;
    $('end').disabled=i===from;
    $('start').onclick=()=>assign(i,true);
    $('end').onclick=()=>assign(i,false);
}
function itinerary() {
    modal('Journey stops','<p>'+route.min+' min · '+route.lines.length+' stops · '+route.km+' km</p>'+
        route.path.map((s,i)=>{
            const l=route.lines[i], change=i && l!==route.lines[i-1];
            const action=i===route.lines.length?'Arrive':!i?'Board '+names[l]+' Line':change?'Change to '+names[l]+' Line':'';
            return '<div class="stop" style="--line:'+colors[l===undefined?route.lines[i-1]:l]+'">'+
                (action?'<strong>'+action+'</strong><br>':'')+stations[s][1]+' <small>'+stations[s][0]+'</small></div>';
        }).join(''));
}
function wallet(review) {
    const cost=review?fare(route):0;
    modal(review?'Review ride':'Travel card',
        '<div class="pass"><b>MetroMind / DEMO</b><small>Available balance</small><strong id="amount">'+money(balance)+'</strong>'+
        '<svg aria-hidden="true" viewBox="0 0 140 136"><g fill="none" stroke="#ffca48" stroke-width="5">'+
        [0,17,34].map(x=>'<path d="M'+x+' 146 v-38 l72 -72 v-46"/>').join('')+
        '</g><circle cx="108" cy="71" r="14" fill="#073f35" stroke="white" stroke-width="5"/></svg></div>'+
        '<div class="tops">'+[50,100,200].map(n=>'<button data-add="'+n+'">+ ₹'+n+'</button>').join('')+'</div>'+
        '<p>Demo credit resets when you close or reload the planner.</p><p id="feedback" role="status"></p>'+
        (review?'<hr><h3>'+label(from)+' → '+label(to)+'</h3><p>'+route.lines.length+' stops · '+route.min+
        ' min · '+$('hour').selectedOptions[0].text+'</p><div class="row receipt"><span>'+route.lines.length+' × '+money(cost/route.lines.length)+'</span><b>'+money(cost)+'</b></div>'+
        '<p id="after"></p><button id="confirm" class="action">Pay '+money(cost)+' from card</button>':''));
    function projected() {
        if(review) $('after').textContent=balance>=cost?'Balance after ride · '+money(balance-cost):'';
    }
    projected();
    if(review && cost>balance) $('feedback').textContent='Add at least '+money(cost-balance)+' to ride.';
    document.querySelectorAll('[data-add]').forEach(b=>b.onclick=()=>{
        const amount=Number(b.dataset.add)*100;
        balance+=amount;
        projected();
        $('credit').textContent=$('amount').textContent=money(balance);
        $('wallet').setAttribute('aria-label','Travel card '+money(balance));
        $('feedback').className='';
        $('feedback').textContent='Added '+money(amount)+'. Balance '+money(balance)+'.';
    });
    if(review) $('confirm').onclick=()=>{
        if(balance<cost) {
            $('feedback').className='error';
            $('feedback').textContent='Ride refused. Add '+money(cost-balance)+' more. Your balance is unchanged.';
            return;
        }
        $('confirm').disabled=true;
        balance-=cost;
        $('credit').textContent=money(balance);
        $('wallet').setAttribute('aria-label','Travel card '+money(balance));
        dismiss();
        $('notice').textContent='Ride confirmed · '+money(cost)+' paid · '+money(balance)+' left';
        restart();
        if(!reduced.matches) play();
    };
}
function init() {
    for(let i=0;i<24;i++) $('hour').add(new Option(String(i).padStart(2,'0')+':00',String(i)));
    $('hour').value='10';
    $('hour').onchange=plan;
    $('swap').onclick=()=>{[from,to]=[to,from];plan();};
    $('from').onclick=()=>search(true);
    $('to').onclick=()=>search(false);
    $('wallet').onclick=()=>wallet(false);
    $('wallet').setAttribute('aria-label','Travel card '+money(balance));
    $('current').setAttribute('aria-live','polite');
    $('pay').onclick=()=>wallet(true);
    $('theme').onclick=()=>{dark=!dark;theme();};
    $('stops').onclick=itinerary;
    $('count').textContent='BLR · '+stations.length+' stations · Offline';
    $('directory').onclick=()=>search(null);
    ['swap','close','reset'].forEach(id=>icon(id));
    theme();
    plan();
    document.body.dataset.ready='true';
}
try { init(); } catch(e) {
    $('notice').textContent='Could not load the network. Rebuild MetroMind and try again.';
    document.body.dataset.error=String(e);
    throw e;
}
