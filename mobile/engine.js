const VL=(()=>{
const clamp=(x,a=0,b=100)=>Math.max(a,Math.min(b,x));
const TYPES={
cafe:{n:'Café',capex:3500000,sq:900,tk:850,cu:110,cogs:.34,staff:260000,inc:62},
gym:{n:'Gym',capex:6000000,sq:2500,tk:3000,cu:45,cogs:.05,staff:300000,inc:68},
pharmacy:{n:'Pharmacy',capex:4500000,sq:600,tk:1400,cu:90,cogs:.72,staff:150000,inc:52},
bakery:{n:'Bakery',capex:2500000,sq:700,tk:650,cu:150,cogs:.45,staff:200000,inc:55},
salon:{n:'Salon',capex:2800000,sq:800,tk:2800,cu:20,cogs:.15,staff:230000,inc:66},
tutoring:{n:'Tutoring centre',capex:1500000,sq:1200,tk:6000,cu:12,cogs:.05,staff:220000,inc:58}};
const A=(c,n,rent,foot,inc,comp)=>({c,n,rent,foot,inc,comp});
const AREAS=[A('Islamabad','F-7 Markaz',260,88,85,80),A('Islamabad','F-10 Markaz',200,80,80,70),A('Islamabad','G-11 Markaz',130,70,62,50),A('Islamabad','I-8 Markaz',150,72,60,62),A('Islamabad','Blue Area',300,90,78,85),A('Islamabad','DHA Phase 2',140,60,72,40),
A('Rawalpindi','Saddar',190,92,55,88),A('Rawalpindi','Satellite Town',110,75,58,65),A('Rawalpindi','Commercial Market',130,78,56,70),A('Rawalpindi','Bahria Town Ph 7',120,66,74,45),A('Rawalpindi','Chaklala Scheme 3',90,62,52,40),A('Rawalpindi','Gulraiz',85,58,54,35)];
function calc(a,t,j){j=j||{cust:1,tk:1,rent:1};
const cust=t.cu*(.45+a.foot/100*1.1)*(1-a.comp/100*.45)*j.cust;
const ticket=t.tk*(.8+a.inc/100*.5)*j.tk;
const rev=cust*ticket*28, rent=a.rent*t.sq*j.rent;
const cost=rev*t.cogs+t.staff+rent+rev*.04+60000, profit=rev-cost;
const startup=t.capex+rent*3+400000, margin=rev?profit/rev:-1;
const fit=clamp(100-Math.abs(a.inc-t.inc)*1.2), ps=clamp(50+margin*250);
const score=Math.round(.28*a.foot+.22*fit+.25*(100-a.comp)+.25*ps);
const cum=[...Array(13).keys()].map(m=>-startup+profit*m);
return{cust,ticket,rev,rent,cost,profit,startup,margin,fit,ps,score,cum,be:profit>0?startup/profit:null};}
function swot(a,r){const s=[],w=[],o=[],t=[];
a.foot>=75?s.push('High foot traffic'):w.push('Moderate foot traffic');
r.fit>=75?s.push('Customer income matches this business'):w.push('Income level is a weak match');
a.comp<=50?o.push('Few direct competitors: room to lead the area'):t.push('Crowded area: expect price pressure');
r.margin>.2?s.push('Healthy estimated margin'):w.push('Thin margin leaves little room for error');
a.rent>=200?t.push('High rent can erase profit if sales dip'):o.push('Manageable rent keeps break-even closer');
return{s,w,o,t};}
return{TYPES,AREAS,calc,swot};})();
export default VL;
