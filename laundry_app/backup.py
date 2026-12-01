"""Backup dan restore database (tanpa perlu mysqldump)."""
from datetime import date, datetime
from decimal import Decimal

import db


def _sql(v):
    if v is None:
        return "NULL"
    if isinstance(v, (int, float, Decimal)):
        return str(v)
    if isinstance(v, (datetime, date)):
        return f"'{v}'"
    s = str(v).replace("\\", "\\\\").replace("'", "\\'")
    s = s.replace("\n", "\\n").replace("\r", "\\r").replace("\0", "\\0")
    return f"'{s}'"


def backup(path):
    """Simpan seluruh tabel + data ke file .sql. Return (jumlah tabel, jumlah baris)."""
    conn = db.get_connection()
    try:
        cur = conn.cursor()
        cur.execute("SHOW TABLES")
        tables = [r[0] for r in cur.fetchall()]
        lines = ["-- Backup Aplikasi Manajemen Laundry",
                 f"-- Dibuat: {datetime.now():%Y-%m-%d %H:%M:%S}",
                 "SET FOREIGN_KEY_CHECKS=0;"]
        total = 0
        for t in tables:
            cur.execute(f"SHOW CREATE TABLE `{t}`")
            ddl = " ".join(cur.fetchone()[1].split())
            lines += [f"DROP TABLE IF EXISTS `{t}`;", ddl + ";"]
            cur.execute(f"SELECT * FROM `{t}`")
            cols = ", ".join(f"`{d[0]}`" for d in cur.description)
            for row in cur.fetchall():
                vals = ", ".join(_sql(v) for v in row)
                lines.append(f"INSERT INTO `{t}` ({cols}) VALUES ({vals});")
                total += 1
        lines.append("SET FOREIGN_KEY_CHECKS=1;")
        with open(path, "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
        return len(tables), total
    finally:
        conn.close()


def restore(path):
    """Kembalikan database dari file hasil backup(). Data saat ini DIGANTI."""
    with open(path, encoding="utf-8") as f:
        stmts = [ln.strip() for ln in f if ln.strip() and not ln.startswith("--")]
    if not any(s.startswith("CREATE TABLE") for s in stmts):
        raise ValueError("File ini bukan hasil backup dari aplikasi ini.")
    conn = db.get_connection()
    try:
        cur = conn.cursor()
        for s in stmts:
            cur.execute(s[:-1] if s.endswith(";") else s)
        conn.commit()
    finally:
        conn.close()
