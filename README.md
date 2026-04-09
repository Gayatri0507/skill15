# Corporate Portal - JWT Authentication & RBAC

## Run
```
mvn clean install
mvn spring-boot:run
```
Server: http://localhost:8080

## Default Users
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| employee | emp123 | EMPLOYEE |

## Endpoints
| Method | URL | Role Required |
|--------|-----|---------------|
| POST | /login | Public |
| POST | /admin/add | ADMIN |
| DELETE | /admin/delete?username=X | ADMIN |
| GET | /admin/employees | ADMIN |
| GET | /employee/profile | EMPLOYEE |

## Postman Steps
1. POST /login → copy the "token" value
2. In headers add: Authorization: Bearer <token>
3. Call secured endpoints
