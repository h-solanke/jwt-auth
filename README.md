# JWT demo (Spring Boot 4.2, Java 17+)

Run:   mvn spring-boot:run      (or open in IntelliJ and run JwtDemoApplication)
Test:  mvn test

Demo accounts: user / password123, admin / admin12345

| Method | URL                  | Access        |
|--------|----------------------|---------------|
| POST   | /api/auth/register   | public        |
| POST   | /api/auth/login      | public        |
| GET    | /api/public/hello    | public        |
| GET    | /api/user/me         | any logged in |
| GET    | /api/admin/dashboard | ADMIN         |

Use requests.http (IntelliJ) or curl:

    curl -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"user","password":"password123"}'
    curl localhost:8080/api/user/me -H "Authorization: Bearer PASTE_TOKEN"

Suggested reading order: SecurityConfig, AuthController, JwtService,
JwtAuthenticationFilter, InMemoryUserService.

Learning project: before production use a database, a secret from a vault
or environment variable, HTTPS, refresh tokens and login rate limiting.
