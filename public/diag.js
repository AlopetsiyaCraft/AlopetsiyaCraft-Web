/*
 * Диагностика на клиенте: если JS-бандл не загрузился или React не гидрировался,
 * через 7 секунд вверху страницы появляется красная плашка с ошибкой.
 * Нужна, чтобы на телефоне было видно причину («ничего не нажимается»).
 */
(function () {
  if (typeof window === "undefined") return;

  var errors = [];

  window.addEventListener(
    "error",
    function (e) {
      try {
        if (e && e.target && e.target !== window && e.target.tagName) {
          errors.push("не загрузился " + e.target.tagName + ": " + (e.target.src || e.target.href || ""));
          return;
        }
        errors.push((e.message || "error") + " @ " + (e.filename || "") + ":" + (e.lineno || 0));
      } catch (_) {
        /* ignore */
      }
    },
    true
  );

  window.addEventListener("unhandledrejection", function (e) {
    try {
      errors.push("promise: " + ((e.reason && e.reason.message) || e.reason));
    } catch (_) {
      /* ignore */
    }
  });

  function show(lines) {
    if (document.getElementById("mc-diag")) return;
    var box = document.createElement("div");
    box.id = "mc-diag";
    box.style.cssText =
      "position:fixed;left:0;right:0;top:0;z-index:2147483647;background:#9b1c1c;color:#fff;" +
      "font:12px/1.45 ui-monospace,SFMono-Regular,Menlo,monospace;padding:10px;" +
      "max-height:45vh;overflow:auto;white-space:pre-wrap;border-bottom:3px solid #000";
    box.textContent = lines.join("\n");
    (document.body || document.documentElement).appendChild(box);
  }

  function check() {
    if (window.__mcHydrated) return;
    show([
      "Сайт не смог запустить JavaScript — поэтому кнопки не нажимаются.",
      "Браузер: " + navigator.userAgent,
      "Адрес: " + location.href,
      "",
      "Ошибки:",
      errors.length ? "- " + errors.slice(0, 8).join("\n- ") : "нет (скрипты, вероятно, заблокированы)",
      "",
      "Сфотографируйте этот текст и отправьте разработчику.",
    ]);
  }

  window.addEventListener("load", function () {
    window.setTimeout(check, 7000);
  });
})();
