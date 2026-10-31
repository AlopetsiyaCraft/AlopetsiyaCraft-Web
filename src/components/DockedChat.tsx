"use client";

import LiveChat from "./LiveChat";
import { useChatDock } from "@/lib/chat-dock";
import { useIsMobile } from "@/lib/useIsMobile";

/**
 * Чат в ленте главной страницы. Показывается, когда чат закреплён (pinned);
 * после открепления вместо него на всех страницах плавающее окно.
 * На телефоне чат всегда встроен: закреплять его там нельзя.
 */
export default function DockedChat({ isLoggedIn }: { isLoggedIn: boolean }) {
  const { pinned } = useChatDock();
  const isMobile = useIsMobile();

  if (!pinned && !isMobile) return null;

  return (
    <div className="mb-6">
      <LiveChat isLoggedIn={isLoggedIn} />
    </div>
  );
}