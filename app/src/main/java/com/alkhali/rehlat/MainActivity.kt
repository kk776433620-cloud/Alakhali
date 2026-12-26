package com.alkhali.rehlat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings

class MainActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 20, 28)
        window.navigationBarColor = Color.rgb(8, 20, 28)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this)
        web.setBackgroundColor(Color.rgb(8, 24, 32))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
        web.webViewClient = WebViewClient()
        web.overScrollMode = View.OVER_SCROLL_NEVER
        setContentView(web)
        web.loadDataWithBaseURL("file:///android_asset/", page, "text/html", "UTF-8", null)
    }

    private val page = """<!doctype html>
<html lang="ar" dir="rtl">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<style>
*{box-sizing:border-box}html,body{margin:0;width:100%;height:100%;overflow:hidden;background:#081820;color:#fff;font-family:system-ui,sans-serif}
#scene{position:absolute;inset:0;width:100%;height:100%;display:block}
.head{position:absolute;top:17px;left:0;right:0;text-align:center;pointer-events:none;text-shadow:0 2px 8px #000}
.head h1{margin:0;color:#f1d69a;font-size:25px}.head small{color:#e1e9df}
.stats{position:absolute;top:91px;left:10px;right:10px;display:flex;justify-content:center;gap:7px;pointer-events:none}
.stat{background:#102a32eF;border:1px solid #b99a5b77;border-radius:14px;padding:8px 7px;text-align:center;flex:1;max-width:145px;min-width:0;backdrop-filter:blur(5px)}
.stat b{display:block;color:#f3d99e;font-size:clamp(17px,4.8vw,22px)}.stat span{font-size:clamp(9px,2.6vw,11px);color:#d4e0dc}
.controls{position:absolute;bottom:0;left:0;right:0;padding:18px 18px 26px;text-align:center;background:linear-gradient(0deg,#030e15f2,transparent)}
button{width:100%;max-width:440px;border:1px solid #c6a55e;border-radius:18px;padding:16px;background:linear-gradient(135deg,#1b9666,#0b6547);color:white;font-size:19px;font-weight:800;font-family:inherit;box-shadow:0 7px 24px #0007}
.note{font-size:11px;color:#d0ddd5;margin-top:8px}.goal{max-width:440px;margin:0 auto 13px;text-align:right;color:#f1d69a;font-size:12px}.track{height:7px;border-radius:8px;background:#ffffff30;margin-top:6px;overflow:hidden}.fill{height:100%;width:0;background:linear-gradient(90deg,#e7c36f,#f6e3a9);border-radius:8px;transition:width .25s}.subnote{font-size:10px;color:#c5d3cc;margin-top:5px}button:active{transform:scale(.985)}button:focus-visible{outline:3px solid #f3d99e;outline-offset:3px}
#loading{position:absolute;inset:0;display:grid;place-items:center;background:#081820;color:#f1d69a;font-size:16px}
</style>
</head>
<body>
<canvas id="scene"></canvas>
<div class="head"><h1>رِحْلَةُ الاسْتِغْفَار</h1><small>خطوة بعد خطوة… ولسانك رطب بذكر الله</small></div>
<div class="stats"><div class="stat"><b id="total">0</b><span>إجمالي الاستغفار</span></div><div class="stat"><b id="today">0</b><span>استغفار اليوم</span></div><div class="stat"><b id="load">24</b><span>الحصى المتبقية</span></div></div>
<div class="controls"><div class="goal"><div><span>هدف اليوم</span> <b id="goalText">0 / 100</b></div><div class="track"><div class="fill" id="goalFill"></div></div></div><button id="dhikr" aria-label="سجّل استغفارة">أستغفر الله وأتوب إليه</button><div class="note">مع كل استغفارة تسقط حصاة من الحمل</div><div class="subnote">تقدمك محفوظ على هذا الجهاز • يعمل دون إنترنت</div></div>
<div id="loading">جارٍ تجهيز الرحلة ثلاثية الأبعاد…</div>
<script type="module">
import * as THREE from './three.module.js';
const canvas=document.getElementById('scene');
let renderer;
try{renderer=new THREE.WebGLRenderer({canvas:canvas,antialias:true,alpha:false});}catch(e){document.getElementById('loading').textContent='هذا الجهاز لا يدعم عرض المشهد ثلاثي الأبعاد. حدّث Android System WebView ثم أعد المحاولة.';throw e;}
renderer.setPixelRatio(Math.min(window.devicePixelRatio||1,1.5));
renderer.setSize(innerWidth,innerHeight);
renderer.shadowMap.enabled=true;
renderer.shadowMap.type=THREE.PCFSoftShadowMap;
renderer.outputColorSpace=THREE.SRGBColorSpace;
renderer.toneMapping=THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure=1.15;
const scene=new THREE.Scene();
scene.background=new THREE.Color(0x9bb8b8);
scene.fog=new THREE.Fog(0x9bb8b8,13,32);
const camera=new THREE.PerspectiveCamera(42,innerWidth/innerHeight,.1,100);
camera.position.set(0,3.5,8.6);camera.lookAt(0,1.25,0);
scene.add(new THREE.HemisphereLight(0xddeeff,0x4a4935,2.0));
const sun=new THREE.DirectionalLight(0xffe2b5,3.1);sun.position.set(-4,8,5);sun.castShadow=true;sun.shadow.mapSize.set(1024,1024);sun.shadow.camera.left=-8;sun.shadow.camera.right=8;sun.shadow.camera.top=8;sun.shadow.camera.bottom=-8;scene.add(sun);
function mat(color,roughness){return new THREE.MeshStandardMaterial({color:color,roughness:roughness===undefined?.82:roughness})}
function addMesh(geo,material,parent,x,y,z){const m=new THREE.Mesh(geo,material);m.position.set(x,y,z);m.castShadow=true;m.receiveShadow=true;parent.add(m);return m}
const ground=addMesh(new THREE.PlaneGeometry(100,100),mat(0x53634b),scene,0,-.08,0);ground.rotation.x=-Math.PI/2;
const path=addMesh(new THREE.PlaneGeometry(3.1,55),mat(0x9b8662),scene,0,-.045,-7);path.rotation.x=-Math.PI/2;
for(let i=0;i<18;i++){let side=i%2?1:-1;let rock=addMesh(new THREE.DodecahedronGeometry(.35+Math.random()*.5,0),mat(i%2?0x6b715e:0x777766),scene,side*(2.2+Math.random()*3),.1,-13+Math.random()*23);rock.rotation.set(Math.random(),Math.random(),Math.random());rock.scale.y=.45}
for(let i=0;i<9;i++){let m=addMesh(new THREE.ConeGeometry(2+Math.random()*2,3+Math.random()*3,5),mat(i%2?0x657d76:0x71877c),scene,(i-4)*4,1.2,-17-Math.random()*4);m.rotation.z=(Math.random()-.5)*.25}
const sunBall=addMesh(new THREE.SphereGeometry(.48,24,16),new THREE.MeshBasicMaterial({color:0xffe6b2}),scene,3.5,5,-18);
// أشجار وشجيرات موزعة على جانبي الطريق لإعطاء عمق بصري للمشهد
const bark=mat(0x60432c),leafA=mat(0x405f43),leafB=mat(0x58734b),leafC=mat(0x71865a);
for(let i=0;i<22;i++){
  const side=i%2===0?-1:1, z=-19+i*1.35, x=side*(3.1+(i%4)*.52);
  const tree=new THREE.Group();scene.add(tree);tree.position.set(x,0,z);
  addMesh(new THREE.CylinderGeometry(.09,.15,1.05,7),bark,tree,0,.5,0);
  addMesh(new THREE.ConeGeometry(.72,1.45,7),i%3===0?leafC:leafA,tree,0,1.48,0);
  addMesh(new THREE.ConeGeometry(.54,1.15,7),leafB,tree,0,2.12,0);
}
for(let i=0;i<65;i++){
  const side=i%2===0?-1:1;
  const bush=addMesh(new THREE.DodecahedronGeometry(.18+Math.random()*.2,1),i%3===0?leafC:leafB,scene,side*(1.8+Math.random()*3.8),.12,-20+Math.random()*38);
  bush.scale.y=.55;
}
const person=new THREE.Group();scene.add(person);person.position.set(0,0,.2);
const skin=mat(0xb77d59),shirt=mat(0x344b5b),pants=mat(0x202b32),boots=mat(0x171d20),hair=mat(0x171716),strap=mat(0x4b3020),basketMat=mat(0x8c6035);
const torso=addMesh(new THREE.CapsuleGeometry(.34,.62,5,10),shirt,person,0,1.48,0);
const neck=addMesh(new THREE.CylinderGeometry(.11,.13,.18,12),skin,person,0,1.98,0);
const head=addMesh(new THREE.SphereGeometry(.27,24,18),skin,person,0,2.27,0);
addMesh(new THREE.SphereGeometry(.275,20,12,0,Math.PI*2,0,Math.PI*.55),hair,person,0,2.36,-.015);
const face=addMesh(new THREE.BoxGeometry(.18,.055,.018),mat(0x8c543d),person,0,2.24,.252);
const eyeMat=new THREE.MeshBasicMaterial({color:0x211b18});
addMesh(new THREE.SphereGeometry(.025,10,8),eyeMat,person,-.085,2.29,.248);
addMesh(new THREE.SphereGeometry(.025,10,8),eyeMat,person,.085,2.29,.248);
addMesh(new THREE.SphereGeometry(.035,10,8),skin,person,0,2.22,.275);
const belt=addMesh(new THREE.TorusGeometry(.25,.025,6,20),mat(0x493326),person,0,1.2,0);belt.rotation.x=Math.PI/2;
const leftLeg=new THREE.Group();leftLeg.position.set(-.16,1.13,0);person.add(leftLeg);
const rightLeg=new THREE.Group();rightLeg.position.set(.16,1.13,0);person.add(rightLeg);
for(const leg of [leftLeg,rightLeg]){addMesh(new THREE.CylinderGeometry(.105,.13,.67,12),pants,leg,0,-.36,0);addMesh(new THREE.BoxGeometry(.2,.13,.34),boots,leg,0,-.72,.09)}
const leftArm=new THREE.Group();leftArm.position.set(-.39,1.78,0);person.add(leftArm);
const rightArm=new THREE.Group();rightArm.position.set(.39,1.78,0);person.add(rightArm);
for(const arm of [leftArm,rightArm]){addMesh(new THREE.CylinderGeometry(.09,.12,.58,12),shirt,arm,0,-.27,0);addMesh(new THREE.SphereGeometry(.105,12,10),skin,arm,0,-.59,.015)}
const basket=new THREE.Group();basket.position.set(.35,1.55,-.28);person.add(basket);
const pack=addMesh(new THREE.CylinderGeometry(.32,.38,.55,12,1,true),basketMat,basket,0,0,0);pack.rotation.z=-.08;
addMesh(new THREE.TorusGeometry(.32,.045,8,20),mat(0xc79a58),basket,0,.28,0);
const stones=[];
const stoneMat=[mat(0x99958a),mat(0x777a73),mat(0xb1a58d)];
for(let i=0;i<24;i++){const s=addMesh(new THREE.DodecahedronGeometry(.12,0),stoneMat[i%3],basket,(Math.random()-.5)*.48,.34+Math.floor(i/8)*.1,(Math.random()-.5)*.34);s.rotation.set(Math.random()*3,Math.random()*3,Math.random()*3);stones.push(s)}
const fallen=[];
let total=+(localStorage.rehlatTotal||0);
let day=new Date().toLocaleDateString('en-CA');
let today=localStorage.rehlatDay===day?+(localStorage.rehlatToday||0):0;
let count=stones.length;
function updateStats(){document.getElementById('total').textContent=total.toLocaleString('en-US');document.getElementById('today').textContent=today.toLocaleString('en-US');document.getElementById('load').textContent=count;const goal=100;const progress=Math.min(100,Math.round(today/goal*100));document.getElementById('goalText').textContent=today.toLocaleString('en-US')+' / '+goal;document.getElementById('goalFill').style.width=progress+'%';document.getElementById('goalFill').setAttribute('aria-valuenow',progress);}
function refreshDay(){const currentDay=new Date().toLocaleDateString('en-CA');if(currentDay!==day){day=currentDay;today=0;localStorage.rehlatDay=day;localStorage.rehlatToday='0';updateStats()}}
updateStats();
// تحديث اليوم تلقائياً عند العودة للتطبيق بعد منتصف الليل.
document.addEventListener('visibilitychange',()=>{if(!document.hidden)refreshDay()});
const clock=new THREE.Clock();
let animationFrame=0;
function animate(){animationFrame=requestAnimationFrame(animate);if(document.hidden)return;const t=clock.getElapsedTime();const swing=Math.sin(t*4.2)*.42;leftLeg.rotation.x=swing;rightLeg.rotation.x=-swing;leftArm.rotation.x=-swing*.65;rightArm.rotation.x=swing*.65;person.position.y=Math.abs(Math.sin(t*4.2))*.035;person.position.z=.2+Math.sin(t*.55)*.08;person.rotation.y=Math.sin(t*.55)*.035;
for(let i=fallen.length-1;i>=0;i--){const o=fallen[i];o.velocity.y-=.012;o.mesh.position.add(o.velocity);o.mesh.rotation.x+=.08;o.mesh.rotation.z+=.05;if(o.mesh.position.y<.12){o.mesh.position.y=.12;o.velocity.set(0,0,0);o.done=true}if(o.done)o.age++;if(o.age>180){scene.remove(o.mesh);fallen.splice(i,1)}}
renderer.render(scene,camera)}
animate();
document.getElementById('loading').style.display='none';
addEventListener('resize',()=>{camera.aspect=innerWidth/innerHeight;camera.updateProjectionMatrix();renderer.setSize(innerWidth,innerHeight);renderer.setPixelRatio(Math.min(window.devicePixelRatio||1,1.5))});
document.getElementById('dhikr').addEventListener('click',()=>{refreshDay();total++;today++;try{if(navigator.vibrate)navigator.vibrate(18)}catch(e){}localStorage.rehlatTotal=total;localStorage.rehlatToday=today;localStorage.rehlatDay=day;if(count>0){const mesh=stones.pop();count--;basket.remove(mesh);scene.add(mesh);mesh.position.set(person.position.x+.42,1.8,person.position.z-.3);fallen.push({mesh:mesh,velocity:new THREE.Vector3(.28,.12,.48),age:0,done:false})}else{const pebble=addMesh(new THREE.DodecahedronGeometry(.12,0),stoneMat[total%3],scene,.42,1.8,0);fallen.push({mesh:pebble,velocity:new THREE.Vector3(.28,.12,.48),age:0,done:false})}updateStats()});
</script></body></html>"""
}
