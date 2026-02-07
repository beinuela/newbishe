# Setup Notes (Local)

## Backend configuration

The backend now reads connection and JWT settings from environment variables.
Create a local `.env` file (or export variables in your shell) based on:

```
DB_URL=jdbc:mysql://localhost:3306/emergency_supply?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=
JWT_SECRET=ChangeMe_Replace_In_Env
JWT_EXPIRATION=86400000
```

Default fallback values are defined in `backend/src/main/resources/application.yml`.

## CORS

Allowed origins are configured under `security.cors.allowed-origins` in
`backend/src/main/resources/application.yml`.

## Tests

See the test profile notes in `backend/src/test/resources/application-test.yml`.
