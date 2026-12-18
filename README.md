# SystemAdmin

Internal service that writes `role_permissions`. Public callers use IndexShelf. Only a `SUPER_ADMIN` JWT is accepted there, and IndexShelf forwards the call with `X-Internal-Api-Key`.

Local port: `8084`. Database: the same PostgreSQL database as UserManagement (`roles`, `permissions`, `role_permissions`).

## Docker Compose (app → Neon)

```bash
cp .env.example .env   # then edit NEON_HOST / DB_PASSWORD
docker compose up --build
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

This starts SystemAdmin on port `8084`. Default profile is `dev`. Stop with `docker compose down`.

Production profile:

```bash
SPRING_PROFILES_ACTIVE=prod docker compose up --build
```

## Assign permissions to a role

`POST http://localhost:8083/api/role-permissions` on IndexShelf (`SUPER_ADMIN` JWT).

```json
{"roleId": 2, "permissionIds": [1, 2]}
```

- `roleId` must already exist in `roles`.
- Every `permissionId` must already exist in `permissions`.
- One call assigns all of those permissions to the same role.
- The same `roleId` can be sent again with different permission ids.
- A pair that is already stored returns `409`, and none of the ids in that request are saved. A missing role or permission returns `404`.

Role ids seeded by UserManagement: `1` SUPER_ADMIN, `2` ADMIN, `3` LIBRARIAN, `4` BORROWER.

## Assign every permission to MASTER_ADMIN

`POST http://localhost:8083/api/role-permissions/master-admin` on IndexShelf (`SUPER_ADMIN` JWT). No request body.

The user with libraryId `MASTER_ADMIN` must already exist and have role `SUPER_ADMIN`. The call grants every row in `permissions` to that role. Permissions already stored are left in place, so the call can be repeated. Returns **200** with `libraryId`, `roleId`, `roleName`, and `permissionIds`.
