# Bai tap Tuan 10 - Nimbus JWT tren Spring Boot 3 & Spring Security 6 (Refresh & Revoke Token trong DB)

Thuc hien theo tai lieu `04_JWT.pdf` va mo rong:
- Su dung thu vien **Nimbus JOSE + JWT** (`com.nimbusds:nimbus-jose-jwt:9.41.1`) thay the `jjwt`
- Quan ly Token trong Database (bang `tokens`: `token`, `refreshToken`, `revoked`, `expired`, `createdAt`, `expiresAt`, `user_id`)
- `JwtAuthenticationFilter` xac minh chu ky HS256 bang Nimbus va kiem tra trang thai `revoked`/`expired` trong DB
- API:
  - `POST /auth/signup`: Dang ky tai khoan
  - `POST /auth/login`: Dang nhap, luu token vao DB, tra ve `{ token, refreshToken, expiresIn }`
  - `POST /auth/refresh-token`: Cap lai Access Token + Refresh Token moi va thu hoi cap token cu (Token Rotation)
  - `POST /auth/revoke` (hoac `/auth/logout`): Thu hoi Access Token trong DB
  - `GET /users/me`: Lay thong tin user dang xac thuc tu Bearer JWT
  - `GET /users/`: Lay danh sach tat ca users
- Giao dien Thymeleaf + jQuery AJAX:
  - `http://localhost:8005/login`
  - `http://localhost:8005/user/profile` (co nut **Refresh Token** va **Revoke & Logout**)

## Chay ung dung
```bash
mvn spring-boot:run
```
Tai khoan mac dinh (duoc seed san): `trungnh@hcmute.edu.vn` / `123456`
