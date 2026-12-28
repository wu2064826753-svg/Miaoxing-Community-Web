document.addEventListener("DOMContentLoaded",function(){

/* ====================
   导航高亮
==================== */

const currentPage =
window.location.pathname.split("/").pop();

document.querySelectorAll(".main-nav a")
.forEach(link=>{

const href = link.getAttribute("href");

if(href === currentPage){

link.parentElement.classList.add("active");

}

});

/* ====================
   收藏按钮
   已迁移至 breed-detail.html 内联脚本 + js/favorites.js
   （原代码在 DOMContentLoaded 时绑定，但按钮是异步动态渲染的，导致永远绑不上）
==================== */

/* ====================
   卡片进入动画
==================== */

const cards =
document.querySelectorAll(
".breed-card,.article-card,.recommend-card,.entry-card"
);

const observer =
new IntersectionObserver(entries=>{

entries.forEach(entry=>{

if(entry.isIntersecting){

entry.target.style.opacity = "1";

entry.target.style.transform =
"translateY(0)";

}

});

},{
threshold:0.1
});

cards.forEach(card=>{

card.style.opacity="0";
card.style.transform=
"translateY(40px)";
card.style.transition=
".8s ease";

observer.observe(card);

});

/* ====================
   平滑滚动
==================== */

document.querySelectorAll('a[href^="#"]')
.forEach(anchor=>{

anchor.addEventListener("click",function(e){

e.preventDefault();

const target =
document.querySelector(
this.getAttribute("href")
);

if(target){

target.scrollIntoView({

behavior:"smooth"

});

}

});

});

/* ====================
   返回顶部按钮
==================== */

const topBtn =
document.createElement("div");

topBtn.className = "back-top";

topBtn.innerHTML =
'<i class="fa-solid fa-arrow-up"></i>';

document.body.appendChild(topBtn);

topBtn.style.cssText = `
position:fixed;
right:30px;
bottom:30px;
width:50px;
height:50px;
border-radius:50%;
display:flex;
align-items:center;
justify-content:center;
background:linear-gradient(
135deg,
#fff0b5,
#d8a34b
);
color:#111;
cursor:pointer;
z-index:999;
opacity:0;
transition:.3s;
`;

window.addEventListener("scroll",()=>{

if(window.scrollY > 500){

topBtn.style.opacity = "1";

}else{

topBtn.style.opacity = "0";

}

});

topBtn.addEventListener("click",()=>{

window.scrollTo({

top:0,
behavior:"smooth"

});

});

});