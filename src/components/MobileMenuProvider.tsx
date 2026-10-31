"use client";

import { createContext, useContext, useMemo, useState } from "react";

interface MobileMenuContextValue {
  open: boolean;
  setOpen: (open: boolean) => void;
}

const MobileMenuContext = createContext<MobileMenuContextValue | null>(null);

/**
 * Состояние мобильного меню (бургер → сайдбар).
 * Живёт в общем провайдере, потому что кнопка открытия находится в разных
 * местах: в шапке сайта и в нижнем навбаре страницы пользователя.
 */
export function MobileMenuProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useState(false);
  const value = useMemo(() => ({ open, setOpen }), [open]);

  return <MobileMenuContext.Provider value={value}>{children}</MobileMenuContext.Provider>;
}

export function useMobileMenu(): MobileMenuContextValue {
  const context = useContext(MobileMenuContext);
  if (!context) {
    throw new Error("useMobileMenu должен использоваться внутри MobileMenuProvider");
  }
  return context;
}
