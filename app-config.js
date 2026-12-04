// I-EDIT ITO: ilagay ang GitHub username/repository mo (kung saan mo in-upload ang BataGames-App).
// Halimbawa: window.BATA_REPO = "juan/buhay-bata";
window.BATA_REPO = "YOUR-USERNAME/YOUR-REPO";
(function () {
  var base = "https://github.com/" + window.BATA_REPO + "/releases/latest/download/";
  window.BATA_LINKS = { android: base + "Buhay-Bata.apk", windows: base + "BuhayBata-Windows.zip", mac: base + "BuhayBata-Mac.dmg", linux: base + "BuhayBata-Linux.zip" };
  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-app]").forEach(function (a) { a.href = window.BATA_LINKS[a.getAttribute("data-app")]; });
  });
})();
