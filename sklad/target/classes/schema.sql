PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS parts (
                                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                                     name TEXT NOT NULL,
                                     sku TEXT UNIQUE,
                                     quantity INTEGER NOT NULL CHECK(quantity >= 0),
    price_cents INTEGER NOT NULL CHECK(price_cents >= 0)
    );

CREATE TABLE IF NOT EXISTS orders (
                                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                                      part_id INTEGER NOT NULL,
                                      qty INTEGER NOT NULL CHECK(qty > 0),
    customer_name TEXT NOT NULL,
    status TEXT NOT NULL CHECK(status IN ('NEW','IN_PROGRESS','DONE','CANCELED')),
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY(part_id) REFERENCES parts(id)
    );

CREATE INDEX IF NOT EXISTS idx_parts_name ON parts(name);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);