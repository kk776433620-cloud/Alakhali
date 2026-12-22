package com.alkhali.rehlat

import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.View
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 20, 28)
        window.navigationBarColor = Color.rgb(8, 20, 28)
        web = WebView(this)
        web.setBackgroundColor(Color.rgb(8, 20, 28))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.cacheMode = WebSettings.LOAD_DEFAULT
        web.settings.loadsImagesAutomatically = true
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        web.webChromeClient = WebChromeClient()
        web.webViewClient = WebViewClient()
        web.overScrollMode = View.OVER_SCROLL_NEVER
        setContentView(web)
        web.loadDataWithBaseURL("https://tevy.dev/", page, "text/html", "UTF-8", null)
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    private val page = """
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
<meta name="theme-color" content="#081820">
<style>
@import url('https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700;800&display=swap');
*{box-sizing:border-box}html,body{margin:0;width:100%;height:100%;overflow:hidden;background:#081820;color:#fff;font-family:Cairo,sans-serif}
#scene{position:absolute;inset:0;width:100%;height:100%;display:block}
.hud{position:absolute;z-index:3;top:0;left:0;right:0;padding:22px 18px 12px;background:linear-gradient(180deg,rgba(3,14,21,.78),transparent);text-align:center;pointer-events:none}
h1{font-size:25px;margin:0;color:#f1d69a;font-weight:800;text-shadow:0 2px 8px #000}
.sub{font-size:12px;color:#d3dedb;margin-top:2px}
.stats{position:absolute;z-index:3;top:105px;left:16px;right:16px;display:flex;gap:10px;justify-content:center;pointer-events:none}
.stat{min-width:118px;padding:8px 14px;border:1px solid rgba(238,210,151,.25);border-radius:14px;background:rgba(7,28,34,.68);backdrop-filter:blur(8px);text-align:center}
.stat b{display:block;font-size:22px;color:#f3d99e;line-height:1.2}.stat span{font-size:11px;color:#d4e0dc}
.controls{position:absolute;z-index:4;bottom:0;left:0;right:0;padding:16px 18px 26px;background:linear-gradient(0deg,rgba(3,14,21,.94),transparent);text-align:center}
button{width:100%;max-width:440px;border:0;border-radius:18px;padding:17px 12px;background:linear-gradient(135deg,#1b9666,#0b6547);color:white;font-family:inherit;font-size:19px;font-weight:800;box-shadow:0 8px 24px rgba(0,0,0,.3)}
button:active{transform:scale(.985);filter:brightness(1.12)}
.note{font-size:10px;color:#b7c8c2;margin-top:8px}
#loading{position:absolute;z-index:5;inset:0;display:flex;align-items:center;justify-content:center;background:#081820;color:#f1d69a;font-size:16px;text-align:center;padding:30px}
#error{display:none;color:#ffd1c7;font-size:12px;margin-top:10px}
</style>
</head>
<body>
<canvas id="scene"></canvas>
<div class="hud"><h1>رِحْلَةُ الاسْتِغْفَار</h1><div class="sub">خطوةٌ بعد خطوة… ولسانُك رطبٌ بذكر الله</div></div>
<div class="stats">
 <div class="stat"><b id="total">0</b><span>إجمالي الاستغفار</span></div>
 <div class="stat"><b id="today">0</b><span>استغفار اليوم</span></div>
</div>
<div class="controls">
 <button id="dhikr">أستغفر الله وأتوب إليه</button>
 <div class="note">كل ضغطة تُسقط حصاة في المشهد كتذكير بصري، والقبول والثواب بيد الله.</div>
 <div id="error"></div>
</div>
<div id="loading">جارٍ تحميل المشهد ثلاثي الأبعاد…</div>
<script type="importmap">
{"imports":{"three":"https://cdn.jsdelivr.net/npm/three@0.160.0/build/three.module.js","three/addons/":"https://cdn.jsdelivr.net/npm/three@0.160.0/examples/jsm/"}}
</script>
<script type="module">
import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';

const canvas=document.getElementById('scene');
const renderer=new THREE.WebGLRenderer({canvas,antialias:true,alpha:false});
renderer.setPixelRatio(Math.min(window.devicePixelRatio||1,2));
renderer.setSize(window.innerWidth,window.innerHeight);
renderer.shadowMap.enabled=true;
renderer.shadowMap.type=THREE.PCFSoftShadowMap;
renderer.outputColorSpace=THREE.SRGBColorSpace;
renderer.toneMapping=THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure=1.12;

const scene=new THREE.Scene();
scene.background=new THREE.Color(0x081820);
scene.fog=new THREE.FogExp2(0x102b35,0.035);
const camera=new THREE.PerspectiveCamera(42,window.innerWidth/window.innerHeight,0.1,100);
camera.position.set(0.15,1.55,5.6);
camera.lookAt(0,1.0,0);

scene.add(new THREE.HemisphereLight(0x9bbbd0,0x253321,2.0));
const moonLight=new THREE.DirectionalLight(0xffdfad,3.0);
moonLight.position.set(-3,7,4);moonLight.castShadow=true;
moonLight.shadow.mapSize.set(1024,1024);scene.add(moonLight);
const fill=new THREE.PointLight(0x4c9b9b,18,12);fill.position.set(3,2,3);scene.add(fill);

const ground=new THREE.Mesh(new THREE.PlaneGeometry(80,80),new THREE.MeshStandardMaterial({color:0x263b32,roughness:1}));
ground.rotation.x=-Math.PI/2;ground.position.y=-0.03;ground.receiveShadow=true;scene.add(ground);
const path=new THREE.Mesh(new THREE.PlaneGeometry(2.8,60),new THREE.MeshStandardMaterial({color:0x625747,roughness:1}));
path.rotation.x=-Math.PI/2;path.position.set(0,0.002,-8);path.receiveShadow=true;scene.add(path);

function hill(x,z,sx,sy,sz,color){
 const m=new THREE.Mesh(new THREE.SphereGeometry(1,32,20),new THREE.MeshStandardMaterial({color,roughness:1}));
 m.position.set(x,sy*.18,z);m.scale.set(sx,sy,sz);m.receiveShadow=true;scene.add(m);
}
hill(-7, -10,5,4,3,0x1b3436);hill(6,-12,6,5,4,0x1a3034);
hill(-4,-22,8,7,5,0x142a31);hill(8,-25,9,8,6,0x14282e);
const moon=new THREE.Mesh(new THREE.SphereGeometry(.42,32,32),new THREE.MeshBasicMaterial({color:0xffe8bd}));
moon.position.set(3.2,5.4,-13);scene.add(moon);
const moonGlow=new THREE.PointLight(0xffdca3,24,22);moonGlow.position.copy(moon.position);scene.add(moonGlow);

const totalEl=document.getElementById('total'),todayEl=document.getElementById('today');
const dateKey=new Date().toISOString().slice(0,10);
let total=Number(localStorage.getItem('journey_total')||0);
let today=localStorage.getItem('journey_day')===dateKey?Number(localStorage.getItem('journey_today')||0):0;
totalEl.textContent=total;todayEl.textContent=today;

const characterRoot=new THREE.Group();scene.add(characterRoot);
let mixer=null,walkAction=null,loaded=false;
const loader=new GLTFLoader();
loader.load('https://tevy.dev/models/casual-walker/v1/lod0.glb',gltf=>{
 const model=gltf.scene;
 model.traverse(o=>{if(o.isMesh){o.castShadow=true;o.receiveShadow=true;if(o.material){o.material.side=THREE.DoubleSide;}}});
 model.scale.setScalar(1.0);
 model.rotation.y=0;
 characterRoot.add(model);
 mixer=new THREE.AnimationMixer(model);
 const walk=gltf.animations.find(a=>a.name.toLowerCase().includes('walk'))||gltf.animations[0];
 if(walk){walkAction=mixer.clipAction(walk);walkAction.play();}
 loaded=true;
 document.getElementById('loading').style.display='none';
 addBasket();
},undefined,error=>{
 console.warn('Remote GLB unavailable; using built-in 3D character.',error);
 makeFallbackCharacter();
 loaded=true;
 document.getElementById('loading').style.display='none';
 document.getElementById('error').style.display='none';
 addBasket();
});

function makeFallbackCharacter(){
 const skin=new THREE.MeshStandardMaterial({color:0xb87950,roughness:.85});
 const cloth=new THREE.MeshStandardMaterial({color:0x263d50,roughness:.9});
 const trousers=new THREE.MeshStandardMaterial({color:0x202b30,roughness:1});
 const shoes=new THREE.MeshStandardMaterial({color:0x171b1d,roughness:1});
 const hair=new THREE.MeshStandardMaterial({color:0x171311,roughness:1});
 function part(geometry,material,x,y,z,sx=1,sy=1,sz=1){
  const m=new THREE.Mesh(geometry,material);m.position.set(x,y,z);m.scale.set(sx,sy,sz);m.castShadow=true;m.receiveShadow=true;characterRoot.add(m);return m;
 }
 // A complete locally-generated 3D walker, so the scene never stays on a loading screen.
 part(new THREE.SphereGeometry(.19,24,20),skin,0,1.63,0,1,.95,.9);
 part(new THREE.SphereGeometry(.195,24,20),hair,0,1.77,-.015,1,.62,.95);
 part(new THREE.BoxGeometry(.08,.12,.08),skin,0,1.40,0);
 part(new THREE.CapsuleGeometry(.24,.43,6,12),cloth,0,1.10,0,1,.95,.72);
 part(new THREE.CapsuleGeometry(.105,.48,5,10),trousers,-.12,.55,0,.9,1,.9);
 part(new THREE.CapsuleGeometry(.105,.48,5,10),trousers,.12,.55,0,.9,1,.9);
 part(new THREE.BoxGeometry(.17,.10,.29),shoes,-.12,.25,.045);
 part(new THREE.BoxGeometry(.17,.10,.29),shoes,.12,.25,.045);
 const armL=part(new THREE.CapsuleGeometry(.075,.43,5,10),cloth,-.29,1.12,0,1,1,1);
 const armR=part(new THREE.CapsuleGeometry(.075,.43,5,10),cloth,.29,1.12,0,1,1,1);
 armL.rotation.z=-.22;armR.rotation.z=.22;
 part(new THREE.SphereGeometry(.07,16,12),skin,-.32,.88,.015);
 part(new THREE.SphereGeometry(.07,16,12),skin,.32,.88,.015);
}


let basket=null;
function addBasket(){
 basket=new THREE.Group();
 const wood=new THREE.MeshStandardMaterial({color:0x85532e,roughness:.9});
 const dark=new THREE.MeshStandardMaterial({color:0x49301e,roughness:1});
 const body=new THREE.Mesh(new THREE.CylinderGeometry(.22,.17,.34,16,1,true),wood);
 body.position.set(.38,1.15,-.17);body.rotation.z=-.12;body.castShadow=true;basket.add(body);
 const base=new THREE.Mesh(new THREE.CylinderGeometry(.17,.17,.035,16),dark);
 base.position.set(.38,.98,-.17);basket.add(base);
 for(let i=0;i<9;i++){
  const a=i*Math.PI*2/9;
  const bar=new THREE.Mesh(new THREE.BoxGeometry(.018,.34,.018),dark);
  bar.position.set(.38+Math.cos(a)*.195,1.15,-.17+Math.sin(a)*.195);bar.rotation.y=-a;basket.add(bar);
 }
 const rim=new THREE.Mesh(new THREE.TorusGeometry(.22,.025,8,24),wood);
 rim.rotation.x=Math.PI/2;rim.position.set(.38,1.32,-.17);basket.add(rim);
 characterRoot.add(basket);
 for(let i=0;i<8;i++) addBasketStone(i);
}
const basketStones=[];
function addBasketStone(i){
 const mat=new THREE.MeshStandardMaterial({color:[0x817d73,0x9a9384,0x655f55][i%3],roughness:1});
 const stone=new THREE.Mesh(new THREE.DodecahedronGeometry(.07,1),mat);
 stone.scale.set(1.25,.75,1);stone.position.set(.28+(i%3)*.095,1.25+Math.floor(i/3)*.07,-.16+(i%2)*.08);
 stone.rotation.set(i*.7,i*.9,i*.3);stone.castShadow=true;basket.add(stone);basketStones.push(stone);
}

const fallen=[];
function dropStone(){
 if(!loaded||!basket)return;
 total++;today++;
 totalEl.textContent=total;todayEl.textContent=today;
 localStorage.setItem('journey_total',String(total));
 localStorage.setItem('journey_today',String(today));
 localStorage.setItem('journey_day',dateKey);
 const stone=basketStones.pop();
 if(stone) basket.remove(stone);
 const mat=new THREE.MeshStandardMaterial({color:0x8c877b,roughness:1});
 const rock=new THREE.Mesh(new THREE.DodecahedronGeometry(.075,1),mat);
 rock.position.set(.4,1.32,-.17);rock.castShadow=true;scene.add(rock);
 fallen.push({mesh:rock,velocity:0,done:false});
}
document.getElementById('dhikr').addEventListener('click',dropStone);

const clock=new THREE.Clock();
function animate(){
 requestAnimationFrame(animate);
 const dt=Math.min(clock.getDelta(),.04);
 if(mixer)mixer.update(dt);
 characterRoot.position.z=-.12+Math.sin(clock.elapsedTime*.7)*.08;
 characterRoot.position.y=Math.abs(Math.sin(clock.elapsedTime*7))*.018;
 if(basket)basket.rotation.z=Math.sin(clock.elapsedTime*7)*.018;
 for(const item of fallen){
  if(!item.done){
   item.velocity+=9.8*dt;
   item.mesh.position.y-=item.velocity*dt;
   item.mesh.rotation.x+=dt*3;item.mesh.rotation.z+=dt*2;
   if(item.mesh.position.y<=.09){item.mesh.position.y=.09;item.done=true;}
  }
 }
 while(fallen.length>80){const old=fallen.shift();scene.remove(old.mesh);old.mesh.geometry.dispose();old.mesh.material.dispose();}
 renderer.render(scene,camera);
}
animate();
window.addEventListener('resize',()=>{
 camera.aspect=window.innerWidth/window.innerHeight;camera.updateProjectionMatrix();
 renderer.setSize(window.innerWidth,window.innerHeight);
});
</script>
</body>
</html>
    """.trimIndent()
}
