# Bai tap Tuan 10 - Demo JWT tren Spring Boot 3 & Spring Security 6

Thuc hien theo tai lieu `04_JWT.pdf`:
- Xac thuc & phan quyen Stateless voi JWT (`jjwt 0.12.6`, HS256)
- `JwtAuthenticationFilter` (`OncePerRequestFilter`) & `SecurityConfiguration`
- `GlobalExceptionHandler` (`@RestControllerAdvice` tra ve `ProblemDetail`)
- API:
  - `POST /auth/signup`: Dang ky tai khoan
  - `POST /auth/login`: Dang nhap, tra ve `{ token, expiresIn }`
  - `GET /users/me`: Lay thong tin user dang xac thuc tu Bearer JWT
  - `GET /users/`: Lay danh sach tat ca users
- Giao dien Thymeleaf + jQuery AJAX (`localStorage.token`):
  - `http://localhost:8005/login`
  - `http://localhost:8005/user/profile`

## Chay ung dung
```bash
mvn spring-boot:run
```
Tai khoan mac dinh (duoc seed san): `trungnh@hcmute.edu.vn` / `123456`
