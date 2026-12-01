"""Login dan hak akses pengguna."""
import hashlib

import db


def hash_password(password):
    return hashlib.sha256(password.encode("utf-8")).hexdigest()


def ensure_users():
    """Buat tabel users + akun bawaan jika belum ada."""
    db.execute("""CREATE TABLE IF NOT EXISTS users (
        id_user       INT AUTO_INCREMENT PRIMARY KEY,
        username      VARCHAR(50) NOT NULL UNIQUE,
        password_hash CHAR(64) NOT NULL,
        role          ENUM('admin','kasir') NOT NULL DEFAULT 'kasir')""")
    if db.fetch_all("SELECT COUNT(*) FROM users")[0][0] == 0:
        for u, p, r in (("admin", "admin123", "admin"), ("kasir", "kasir123", "kasir")):
            db.execute("INSERT INTO users (username, password_hash, role) VALUES (%s, %s, %s)",
                       (u, hash_password(p), r))


def login(username, password):
    rows = db.fetch_all(
        "SELECT id_user, username, role FROM users WHERE username=%s AND password_hash=%s",
        (username, hash_password(password)))
    if not rows:
        return None
    return {"id": rows[0][0], "username": rows[0][1], "role": rows[0][2]}
