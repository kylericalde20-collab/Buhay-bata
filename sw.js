/* tiny service worker: lets the site install as an app and keeps the menu working offline */
const C='bata-v2',F=['menu/','menu/assets/sc_sunset.png','menu/assets/sc_morning.png','menu/assets/sc_night.png','menu/assets/logo.png','exit.js','manifest.webmanifest'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(C).then(c=>c.addAll(F)).catch(()=>{}));self.skipWaiting()});
self.addEventListener('activate',e=>e.waitUntil(self.clients.claim()));
self.addEventListener('fetch',e=>{if(e.request.method!=='GET')return;e.respondWith(fetch(e.request).then(r=>{const c=r.clone();if(r.ok&&new URL(e.request.url).origin===location.origin)caches.open(C).then(k=>k.put(e.request,c));return r}).catch(()=>caches.match(e.request)))});
