import { randomUUID } from "crypto";

/**
 * Одноразовые тикеты для входа в сайт из игры (WebGUI).
 *
 * Мод AlopetsiyaWeb просит тикет по нику и IP, получает URL вида
 * /api/auth/mc-auto?ticket=… и открывает его во встроенном браузере.
 * Тикет живёт 90 секунд и срабатывает один раз.
 */
type Ticket = {
    userId: number;
    nickname: string;
    ip: string;
    expiresAt: number;
};

const TTL_MS = 90_000;

// globalThis, чтобы карта не терялась при горячей перезагрузке в dev.
const store: Map<string, Ticket> =
    (globalThis as { __mcTickets?: Map<string, Ticket> }).__mcTickets ??
    ((globalThis as { __mcTickets?: Map<string, Ticket> }).__mcTickets = new Map());

export function issueTicket(input: { userId: number; nickname: string; ip: string }): string {
    const now = Date.now();
    for (const [key, ticket] of store) {
        if (ticket.expiresAt <= now) store.delete(key);
    }
    const ticket = randomUUID();
    store.set(ticket, { ...input, expiresAt: now + TTL_MS });
    return ticket;
}

export function consumeTicket(ticket: string): Ticket | null {
    const found = store.get(ticket);
    if (!found) return null;
    store.delete(ticket);
    if (found.expiresAt <= Date.now()) return null;
    return found;
}
