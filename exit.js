/* Shared EXIT button logic for the Bata Games site / app.
   Add  data-exit  to any button or link. In the installed app it closes the app; in a browser it returns to the site home. */
(function () {
  var base = (document.currentScript && document.currentScript.src) ? new URL('./', document.currentScript.src).href : '/';
  var css = '#bx{position:fixed;inset:0;z-index:99999;background:rgba(0,0,0,.65);display:none;align-items:center;justify-content:center;font-family:"Figtree",system-ui,sans-serif}' +
    '#bx div{background:#fff4dc;color:#2b160c;border:4px solid #2b160c;border-radius:20px;box-shadow:0 8px 0 #2b160c;padding:20px;width:min(340px,90vw);text-align:center}' +
    '#bx h3{font:400 30px "Lilita One",system-ui,sans-serif;color:#0b3c8c;margin:0 0 4px}#bx p{margin:0 0 14px;font-weight:700}' +
    '#bx button{font:400 20px "Lilita One",system-ui,sans-serif;border:3px solid #2b160c;border-radius:999px;padding:10px 18px;margin:4px;box-shadow:0 4px 0 #2b160c;cursor:pointer;background:#f9b934;color:#2b160c}' +
    '#bx button.y{background:#d93a2b;color:#fff}';
  function mk() {
    if (document.getElementById('bx')) return;
    var st = document.createElement('style'); st.textContent = css; document.head.appendChild(st);
    var d = document.createElement('div'); d.id = 'bx';
    d.innerHTML = '<div><h3>LUMABAS?</h3><p>Aalis ka na ba sa laro?</p><button id="bxn">Hindi</button><button class="y" id="bxy">Oo, lumabas</button></div>';
    document.body.appendChild(d);
    document.getElementById('bxn').onclick = function () { d.style.display = 'none'; };
    document.getElementById('bxy').onclick = function () { BataExit.now(); };
  }
  var BataExit = {
    ask: function () { mk(); document.getElementById('bx').style.display = 'flex'; },
    now: function () {
      try { if (window.Capacitor && Capacitor.Plugins && Capacitor.Plugins.App) Capacitor.Plugins.App.exitApp(); } catch (e) { }
      try { if (navigator.app && navigator.app.exitApp) navigator.app.exitApp(); } catch (e) { }
      try { window.close(); } catch (e) { }
      setTimeout(function () { location.href = base; }, 250);
    }
  };
  window.BataExit = BataExit;
  document.addEventListener('click', function (e) { var t = e.target.closest && e.target.closest('[data-exit]'); if (t) { e.preventDefault(); BataExit.ask(); } });
})();
