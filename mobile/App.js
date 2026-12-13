import React,{useState} from 'react';
import {SafeAreaView,ScrollView,Text,View,TouchableOpacity,StyleSheet,StatusBar} from 'react-native';
import VL from './engine';
const M=n=>(n<0?'-':'')+'PKR '+(Math.abs(n)>=1e6?(Math.abs(n)/1e6).toFixed(2)+'M':Math.round(Math.abs(n)/1e3)+'K');
const Chip=({l,on,f})=><TouchableOpacity onPress={f} style={[s.chip,on&&s.on]}><Text style={on?s.onT:s.t}>{l}</Text></TouchableOpacity>;
const Step=({l,v,f})=><View style={s.step}><Text style={s.t}>{l}: {Math.round(v*100)}%</Text><View style={{flexDirection:'row'}}><Chip l="-10%" f={()=>f(Math.max(.6,+(v-.1).toFixed(2)))}/><Chip l="+10%" f={()=>f(Math.min(1.4,+(v+.1).toFixed(2)))}/></View></View>;
export default function App(){
const [ty,setTy]=useState('cafe'),[c,setC]=useState('Islamabad'),[an,setAn]=useState(null),[j,setJ]=useState({cust:1,tk:1,rent:1}),[b,setB]=useState(8e6);
const t=VL.TYPES[ty],L=VL.AREAS.filter(a=>a.c===c).map(a=>({a,r:VL.calc(a,t,j)})).sort((p,q)=>q.r.score-p.r.score);
const cur=L.find(x=>x.a.n===an)||L[0],{a,r}=cur,w=VL.swot(a,r),mx=Math.max(...r.cum.map(Math.abs))||1;
return <SafeAreaView style={s.bg}><StatusBar barStyle="dark-content"/><ScrollView contentContainerStyle={{padding:16}}>
<Text style={s.h1}>VentureLens AI</Text><Text style={s.mut}>Find the best neighbourhood for your business.</Text>
<Text style={s.h2}>Business</Text><View style={s.wrap}>{Object.entries(VL.TYPES).map(([k,v])=><Chip key={k} l={v.n} on={k===ty} f={()=>setTy(k)}/>)}</View>
<Text style={s.h2}>City</Text><View style={s.wrap}>{['Islamabad','Rawalpindi'].map(x=><Chip key={x} l={x} on={x===c} f={()=>{setC(x);setAn(null)}}/>)}</View>
<Text style={s.h2}>Budget</Text><View style={s.wrap}>{[4e6,8e6,12e6,20e6].map(x=><Chip key={x} l={M(x)} on={x===b} f={()=>setB(x)}/>)}</View>
<Text style={s.h2}>Ranking</Text>{L.map(({a:q,r:z})=><TouchableOpacity key={q.n} onPress={()=>setAn(q.n)} style={[s.card,q.n===a.n&&{borderColor:'#0b7a63',borderWidth:2}]}><Text style={s.t}>{q.n}  {z.score}/100</Text><View style={s.bar}><View style={[s.fill,{width:z.score+'%'}]}/></View></TouchableOpacity>)}
<View style={s.card}><Text style={s.h2}>{t.n} in {a.n}</Text><Text style={s.big}>{r.score}<Text style={s.mut}> / 100</Text></Text>
<Text style={s.t}>Startup: {M(r.startup)}</Text><Text style={s.t}>Revenue/month: {M(r.rev)}</Text><Text style={[s.t,r.profit<0&&{color:'#b4410f'}]}>Profit/month: {M(r.profit)}</Text><Text style={s.t}>Break-even: {r.be?r.be.toFixed(1)+' months':'No payback'}</Text>
<Text style={{color:r.startup>b?'#b4410f':'#0b7a63',marginTop:6}}>{r.startup>b?'Over budget by '+M(r.startup-b):'Fits your budget'}</Text>
<View style={s.chart}>{r.cum.map((v,i)=><View key={i} style={{flex:1,justifyContent:'center'}}><View style={{height:Math.abs(v)/mx*60,backgroundColor:v<0?'#b4410f':'#0b7a63',alignSelf:'stretch',marginHorizontal:1,marginTop:v<0?60:60-Math.abs(v)/mx*60}}/></View>)}</View><Text style={s.mut}>Cumulative cash, months 0 to 12</Text></View>
<View style={s.card}><Text style={s.h2}>What if...</Text><Step l="Customers" v={j.cust} f={v=>setJ({...j,cust:v})}/><Step l="Price" v={j.tk} f={v=>setJ({...j,tk:v})}/><Step l="Rent" v={j.rent} f={v=>setJ({...j,rent:v})}/></View>
<View style={s.card}><Text style={s.h2}>SWOT</Text>{[['Strengths',w.s],['Weaknesses',w.w],['Opportunities',w.o],['Threats',w.t]].map(([k,x])=><Text key={k} style={s.t}>{k}: {x.join('; ')||'None flagged'}</Text>)}</View>
<Text style={s.mut}>Illustrative seed data, not measured market data.</Text></ScrollView></SafeAreaView>}
const s=StyleSheet.create({bg:{flex:1,backgroundColor:'#eef2f1'},h1:{fontSize:28,fontWeight:'700',color:'#12242b'},h2:{fontSize:17,fontWeight:'600',marginTop:14,marginBottom:6,color:'#12242b'},mut:{color:'#5b6b70'},t:{color:'#12242b',fontSize:15,marginVertical:2},wrap:{flexDirection:'row',flexWrap:'wrap'},chip:{borderWidth:1,borderColor:'#c5d0cf',borderRadius:18,paddingHorizontal:12,paddingVertical:7,margin:3,backgroundColor:'#fff'},on:{backgroundColor:'#0b7a63',borderColor:'#0b7a63'},onT:{color:'#fff'},card:{backgroundColor:'#fff',borderRadius:10,padding:14,marginVertical:6,borderWidth:1,borderColor:'#d5dedd'},bar:{height:6,backgroundColor:'#d5dedd',borderRadius:3,marginTop:6},fill:{height:6,backgroundColor:'#0b7a63',borderRadius:3},big:{fontSize:52,fontWeight:'700',color:'#0b7a63'},chart:{flexDirection:'row',height:120,marginTop:10},step:{marginVertical:4}});
