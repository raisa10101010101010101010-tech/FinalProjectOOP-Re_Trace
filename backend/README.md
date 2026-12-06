# Re:Trace Backend (Spring Boot)

Backend auth + score untuk game Re:Trace.

## Menjalankan
1. Buka folder `backend/` sebagai Maven project di IntelliJ (JDK 17 atau 21).
2. Run `BackendApplication`. Tanpa konfigurasi apa pun backend memakai H2 lokal (`backend/data/`).
3. Untuk PostgreSQL/Neon, set environment variable:
   `DB_URL=jdbc:postgresql://HOST/DBNAME?sslmode=require`, `DB_USER`, `DB_PASSWORD`.

## Endpoint
| Method | Path | Auth | Body / Query |
|---|---|---|---|
| GET | /health | - | - |
| POST | /api/auth/register | - | `{"username","password"}` |
| POST | /api/auth/login | - | `{"username","password"}` -> `{token,...}` |
| GET | /api/auth/me | Bearer | - |
| POST | /api/scores | Bearer | `{"gameType":"SNAKE","stage":0,"point":120,"difficulty":"NORMAL"}` |
| GET | /api/scores/{scoreId} | - | - |
| GET | /api/scores/top | - | `?gameType=SNAKE&stage=0&limit=10` |
| GET | /api/scores/me | Bearer | - |

Header auth: `Authorization: Bearer <token>`
