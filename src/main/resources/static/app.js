const $=id=>document.getElementById(id);let lastRows=[];let dataPoints=[{x:'0',y:'1'},{x:'1',y:'1'},{x:'2',y:'3'},{x:'3',y:'13'}];
const configs={
 bisection:{show:['a','b','tolerance','maxIterations'],expr:true,a:'Lower bound a',b:'Upper bound b'},'false-position':{show:['a','b','tolerance','maxIterations'],expr:true,a:'Lower bound a',b:'Upper bound b'},newton:{show:['x0','tolerance','maxIterations'],expr:true},secant:{show:['x0','x1','tolerance','maxIterations'],expr:true},'fixed-point':{show:['x0','tolerance','maxIterations'],expr:true,second:true},
 'linear-interpolation':{show:['a','b','x0','y0','y1'],expr:false,a:'Known x₀',b:'Known x₁'},
 'quadratic-interpolation':{show:['x0'],expr:false,data:true,n:3,x0:'Evaluation x'},
 'cubic-interpolation':{show:['x0'],expr:false,data:true,n:4,x0:'Evaluation x'},
 'quadratic-spline':{show:['a','b','x0','h'],expr:false,data:true,n:3,a:'Output lower bound a',b:'Output upper bound b',x0:'Evaluation x'},
 'cubic-spline':{show:['a','b','x0','h'],expr:false,data:true,n:3,a:'Output lower bound a',b:'Output upper bound b',x0:'Evaluation x'},'error-analysis':{show:['a','b'],expr:false,a:'Exact value',b:'Approximate value'},
 'differentiate-forward':{show:['x0','h'],expr:true},'differentiate-central':{show:['x0','h'],expr:true},trapezoidal:{show:['a','b','h'],expr:true},simpson:{show:['a','b','h'],expr:true},euler:{show:['x0','y0','b','h','maxIterations'],expr:true,b:'Endpoint x'},rk4:{show:['x0','y0','b','h','maxIterations'],expr:true,b:'Endpoint x'}
};
function syncDataPoints(){
 const rows=[...$('dataPointRows').querySelectorAll('.data-point-row')];
 if(rows.length){
  dataPoints=rows.map(row=>{
   const fields=row.querySelectorAll('input');
   return {x:fields[0]?.value??'',y:fields[1]?.value??''};
  });
 }
 $('n').value=dataPoints.length;
 $('xValues').value=dataPoints.map(p=>p.x).join(', ');
 $('yValues').value=dataPoints.map(p=>p.y).join(', ');
 $('dataPointCount').textContent=dataPoints.length+' points';
 return dataPoints;
}
function renderDataPoints(){
 const wrap=$('dataPointRows');wrap.innerHTML='';
 dataPoints.forEach((point,index)=>{
  const row=document.createElement('div');row.className='data-point-row';
  const number=document.createElement('span');number.className='data-point-index';number.textContent=String(index+1);
  const x=document.createElement('input');x.type='number';x.step='any';x.value=point.x;x.placeholder='x';x.setAttribute('aria-label','x value for point '+(index+1));
  const y=document.createElement('input');y.type='number';y.step='any';y.value=point.y;y.placeholder='y';y.setAttribute('aria-label','y value for point '+(index+1));
  x.addEventListener('input',()=>{point.x=x.value;syncDataPoints();configure();});
  y.addEventListener('input',()=>{point.y=y.value;syncDataPoints();configure();});
  const remove=document.createElement('button');remove.type='button';remove.className='remove-data-point';remove.textContent='×';remove.title='Remove point '+(index+1);remove.disabled=dataPoints.length<=3;
  remove.disabled=dataPoints.length<=3||['quadratic-interpolation','cubic-interpolation'].includes($('method').value);
  remove.addEventListener('click',()=>{syncDataPoints();if(dataPoints.length>3&&!['quadratic-interpolation','cubic-interpolation'].includes($('method').value)){dataPoints.splice(index,1);renderDataPoints();configure();}});
  row.append(number,x,y,remove);wrap.appendChild(row);
 });
 const fixedCount=['quadratic-interpolation','cubic-interpolation'].includes($('method').value);$('addDataPoint').hidden=fixedCount;$('addDataPoint').disabled=dataPoints.length>=100||fixedCount;
 syncDataPoints();
}
function configure(){
 const method=$('method').value,c=configs[method];
 const exactCount=method==='cubic-interpolation'?4:method==='quadratic-interpolation'?3:null;
 if(exactCount){
  const visibleRows=[...$('dataPointRows').querySelectorAll('.data-point-row')];
  if(visibleRows.length){
   dataPoints=visibleRows.map(row=>{
    const fields=row.querySelectorAll('input');
    return {x:fields[0]?.value??'',y:fields[1]?.value??''};
   });
  }
  dataPoints=dataPoints.slice(0,exactCount);
  while(dataPoints.length<exactCount)dataPoints.push({x:'',y:''});
 }else{
  syncDataPoints();
 }
 document.querySelectorAll('[data-for]').forEach(el=>el.hidden=!c.show.includes(el.dataset.for));
 $('expression').closest('.field').hidden=!c.expr;
 $('secondField').hidden=!c.second;
 $('dataPointsField').hidden=!c.data;
 $('splineHint').hidden=!['quadratic-spline','cubic-spline'].includes(method);
 $('iterationsField').hidden=!c.show.includes('maxIterations');
 if(c.a)$('labelA').textContent=c.a;
 if(c.b)$('labelB').textContent=c.b;
 const required=(method==='quadratic-interpolation'||method==='cubic-interpolation')?c.n:null;
 if(required){
  const diff=dataPoints.length-required;
  const incomplete=dataPoints.some(p=>String(p.x).trim()===''||String(p.y).trim()==='');
  $('dataPointsHint').textContent=diff===0&&incomplete?'Complete both x and y values for all '+required+' data points.':diff===0?'This method uses exactly '+required+' data points.':diff<0?'Add '+(-diff)+' more data point'+(diff===-1?'':'s')+'; this method requires exactly '+required+'.':'This method requires exactly '+required+' points.';
 }else if(['quadratic-spline','cubic-spline'].includes(method)){
  $('dataPointsHint').textContent='Enter at least 3 points. Add as many x/y pairs as needed; x values must be strictly increasing.';
 }else{
  $('dataPointsHint').textContent='Enter matching x/y pairs. Use Add input to add more points.';
 }
 $('empty').hidden=false;$('result').hidden=true;$('error').hidden=true;
}
$('method').addEventListener('change',()=>{syncDataPoints();configure();renderDataPoints();});
$('addDataPoint').addEventListener('click',()=>{syncDataPoints();if(dataPoints.length<100){dataPoints.push({x:'',y:''});renderDataPoints();configure();}});
configure();renderDataPoints();
function insertAtCursor(text){const el=$('expression');el.focus();const start=el.selectionStart??el.value.length,end=el.selectionEnd??el.value.length;el.setRangeText(text,start,end,'end');}
$('moreKeyboard').addEventListener('click',()=>{const panel=$('advancedKeyboard'),open=panel.hidden;panel.hidden=!open;$('moreKeyboard').textContent=open?'− Hide extra input':'＋ More input';$('moreKeyboard').setAttribute('aria-expanded',String(open));});
$('keyboard').addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;if(b.dataset.insert)insertAtCursor(b.dataset.insert);if(b.dataset.action==='clear'){$('expression').value='';$('expression').focus();}if(b.dataset.action==='back'){const el=$('expression'),s=el.selectionStart??el.value.length,en=el.selectionEnd??s;if(s===en&&s>0)el.setRangeText('',s-1,s,'end');else el.setRangeText('',s,en,'end');el.focus();}if(b.classList.contains('group-more')){const group=b.closest('.keyboard-group'),extras=group.querySelectorAll('.extra-key'),show=[...extras].some(x=>x.hidden);extras.forEach(x=>x.hidden=!show);b.textContent=show?'Less':'More';}});
$('clearBtn').addEventListener('click',()=>{['expression','secondExpression'].forEach(id=>$(id).value='');['a','b','x0','y0','x1','y1'].forEach(id=>$(id).value='');$('h').value='0.1';$('tolerance').value='0.000001';$('maxIterations').value='100';dataPoints=[{x:'0',y:'1'},{x:'1',y:'1'},{x:'2',y:'3'},{x:'3',y:'13'}];configure();renderDataPoints();$('expression').focus();});
function num(id){const n=Number($(id).value);if(!Number.isFinite(n))throw new Error('Please enter a valid finite number for '+id+'.');return n;}
$('calculate').addEventListener('click',async()=>{const btn=$('calculate');btn.disabled=true;btn.textContent='Calculating…';$('error').hidden=true;$('result').hidden=true;$('empty').hidden=true;try{const points=configs[$('method').value].data?syncDataPoints():dataPoints;if(configs[$('method').value].data&&points.some(p=>String(p.x).trim()===''||String(p.y).trim()===''))throw new Error('Complete both x and y values for every data point.');const data={method:$('method').value,n:points.length,xPoints:points.map(p=>Number(p.x)),yPoints:points.map(p=>Number(p.y)),xValues:points.map(p=>p.x).join(', '),yValues:points.map(p=>p.y).join(', '),expression:$('expression').value,secondExpression:$('secondExpression').value,a:num('a'),b:num('b'),x0:num('x0'),y0:num('y0'),x1:num('x1'),y1:num('y1'),h:num('h'),tolerance:num('tolerance'),maxIterations:Number($('maxIterations').value)};const response=await fetch('/api/calculate',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});const result=await response.json();if(!response.ok)throw new Error(result.error||'Calculation failed.');showResult(result);}catch(err){$('error').textContent=err.message||'Unexpected error.';$('error').hidden=false;}finally{btn.disabled=false;btn.innerHTML='Calculate <span>→</span>';}});
function fmt(v){if(v===null||v===undefined)return '—';if(typeof v!=='number')return String(v);return Number(v).toPrecision(12).replace(/(?:\.0+|(?:(\.\d*?)0+))$/,'$1');}
function showResult(r){lastRows=r.rows||[];const body=$('tableBody'),head=$('tableHead'),wrap=document.querySelector('.table-wrap');const isSpline=String(r.label||'').toLowerCase().includes('spline');$('result').hidden=false;$('resultLabel').textContent=r.label||'Result';$('resultValue').textContent=fmt(r.result??r.absoluteError);$('resultMeta').textContent=r.evaluationX!==undefined?`Evaluated at x = ${fmt(r.evaluationX)}${isSpline?' · '+lastRows.length+' output rows':''}`:r.subintervals?`${r.subintervals} subintervals · step ${fmt(r.stepSize)}`:r.endpoint!==undefined?`Endpoint x = ${fmt(r.endpoint)}`:r.converged?'Converged within the requested tolerance':'';body.innerHTML='';head.innerHTML='';const hasSplineValues=lastRows.length>0&&Object.hasOwn(lastRows[0],'splineValue');wrap.classList.toggle('spline-table',hasSplineValues);let keys=lastRows.length?Object.keys(lastRows[0]):[];if(keys.length){keys.forEach(k=>{const th=document.createElement('th');th.textContent=({x:'x',splineValue:'Spline value'}[k]||k);head.appendChild(th);});lastRows.forEach(row=>{const tr=document.createElement('tr');keys.forEach(k=>{const td=document.createElement('td');td.textContent=fmt(row[k]);tr.appendChild(td);});body.appendChild(tr);});}else{head.innerHTML='<th>Measure</th><th>Value</th>';[['Absolute error',r.absoluteError],['Relative error',r.relativeError],['Percent error',r.percentError]].filter(x=>x[1]!==undefined).forEach(x=>{const tr=document.createElement('tr');x.forEach(v=>{const td=document.createElement('td');td.textContent=fmt(v);tr.appendChild(td);});body.appendChild(tr);});}}
$('export').addEventListener('click',()=>{if(!lastRows.length)return;const keys=Object.keys(lastRows[0]);const csv=[keys.join(','),...lastRows.map(r=>keys.map(k=>JSON.stringify(r[k]??'')).join(','))].join('\n');const a=document.createElement('a');a.href=URL.createObjectURL(new Blob([csv],{type:'text/csv'}));a.download='numerical-methods-results.csv';a.click();URL.revokeObjectURL(a.href);});
document.querySelectorAll('.nav').forEach(btn=>btn.addEventListener('click',()=>{document.querySelectorAll('.nav').forEach(b=>b.classList.remove('active'));btn.classList.add('active');$('solver').hidden=btn.dataset.section!=='solver';$('guide').hidden=btn.dataset.section!=='guide';}));
