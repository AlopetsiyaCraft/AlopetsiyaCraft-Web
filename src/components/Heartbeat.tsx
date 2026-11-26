"use client";

import { useEffect } from "react";
import { useSession } from "next-auth/react";

export default function Heartbeat() {
  const { data: session } = useSession();

  useEffect(() => {
    if (!session) return;

    async function sendHeartbeat() {
      try {
        await fetch("/api/user/heartbeat", { method: "POST" });
      } catch {}
    }

    sendHeartbeat();

    // Фоновые вкладки браузер тормозит до одного тика в минуту. Поэтому
    // при возврате на вкладку шлём heartbeat сразу, не дожидаясь таймера.
    function onVisible() {
      if (document.visibilityState === "visible") sendHeartbeat();
    }

    const interval = setInterval(sendHeartbeat, 15000);
    window.addEventListener("focus", sendHeartbeat);
    document.addEventListener("visibilitychange", onVisible);

    return () => {
      clearInterval(interval);
      window.removeEventListener("focus", sendHeartbeat);
      document.removeEventListener("visibilitychange", onVisible);
    };
  }, [session]);

  return null;
}
