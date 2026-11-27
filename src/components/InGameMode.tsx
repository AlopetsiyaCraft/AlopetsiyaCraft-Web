"use client";

import { useEffect } from "react";

/** localStorage flag: this browser is the in-game Rinku/CEF window. */
const STORAGE_KEY = "alopetsiya-ingame";

/**
 * The in-game browser is an offscreen Chromium surface. Continuous CSS
 * animations (pulse dots, the achievements marquee) make it repaint every
 * frame, which shows up as low FPS in Minecraft. The mod opens the site with
 * `?ingame=1`; remember that and switch the decorative animations off.
 *
 * The flag is stored in localStorage, so it survives the login redirect and
 * later navigations inside the same CEF profile.
 */
export default function InGameMode() {
  useEffect(() => {
    try {
      const params = new URLSearchParams(window.location.search);
      if (params.get("ingame") === "1") {
        localStorage.setItem(STORAGE_KEY, "1");
      }
      if (localStorage.getItem(STORAGE_KEY) === "1") {
        document.documentElement.classList.add("ingame");
      }
    } catch {
      // Private mode / blocked storage: the site still works, just with
      // animations left on.
    }
  }, []);

  return null;
}
