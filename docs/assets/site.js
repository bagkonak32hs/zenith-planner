// Language selection: ?lang= wins, then the saved choice, then the browser language.
(function () {
  var root = document.documentElement;
  var param = new URLSearchParams(location.search).get("lang");
  var saved = null;
  try { saved = localStorage.getItem("zp-lang"); } catch (e) {}
  var lang = param || saved || ((navigator.language || "").toLowerCase().indexOf("tr") === 0 ? "tr" : "en");
  if (lang !== "tr" && lang !== "en") lang = "en";

  function apply(next) {
    root.setAttribute("data-lang", next);
    root.setAttribute("lang", next);
    var buttons = document.querySelectorAll(".lang button");
    for (var i = 0; i < buttons.length; i++) {
      buttons[i].setAttribute("aria-pressed", String(buttons[i].dataset.set === next));
    }
    var t = document.querySelector('meta[name="title-' + next + '"]');
    if (t) document.title = t.content;
  }

  apply(lang);
  document.addEventListener("DOMContentLoaded", function () {
    apply(root.getAttribute("data-lang"));
    document.addEventListener("click", function (e) {
      var b = e.target.closest(".lang button");
      if (!b) return;
      try { localStorage.setItem("zp-lang", b.dataset.set); } catch (err) {}
      apply(b.dataset.set);
    });
  });
})();
