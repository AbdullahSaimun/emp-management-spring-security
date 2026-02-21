
# Employee Management System

A secure and scalable **Employee Management System** built using **Spring Boot 3**, **Spring Security**, **JWT**, and **Refresh Token authentication**.

This project demonstrates:

* Proper entity modeling with JPA relationships
* Role-based access control (RBAC)
* Stateless JWT authentication
* Refresh token mechanism
* Secure logout implementation
* Clean security architecture

---

# 🚀 Tech Stack

* Java 17+
* Spring Boot 3+
* Spring Security
* Spring Data JPA (Hibernate)
* PostgreSQL
* JWT (io.jsonwebtoken)
* Maven

---

# 📦 Project Structure

```
com.saimun.employeemanagement
├── common
├── controller
├── datainitializer
├── dto
├── exception
├── service
├── repo
├── model
├── security
└── config
```

---

# 🧱 Domain Models & Relationships

The system is designed with proper relational mapping to maintain clean database structure and scalability.

---

## 1️⃣ Department

Represents an organizational unit.

**Relationship**

* One Department → Many Users
* One Department → Many Employees

```java
@Entity
public class Department {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String name;

  @OneToMany(mappedBy = "department",
          cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private Set<User> users;

  @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
  private Set<Employee> employees;
}
```

---

## 2️⃣ Role

Defines system roles such as ADMIN, HR, USER.

**Relationship**

* Many Users ↔ Many Roles

```java
@Entity
public class Role {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String name;

  @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
  private Set<User> users;
}

```

---

## 3️⃣ User

Represents authenticated system user.

**Relationships**

* Many Users → One Department
* Many Users ↔ Many Roles

```java
@Entity
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String username;

  @Column(nullable = false)
  private String password;

  @ManyToOne(fetch = FetchType.LAZY)
  private Department department;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "user_roles",
          joinColumns = @JoinColumn(name = "user_id"),
          inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles;


}
```

---

## 4️⃣ Employee

Represents employee profile information.

**Relationship**

* One Employee ↔ One Department

```java
@Entity
public class Employee {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String email;

  @Column(nullable = false)
  private Double salary;

  // Employee belongs to one department
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id", nullable = false)
  private Department department;
}
```

---

## 5️⃣ RefreshToken

Used for secure session management.

**Relationship**

* Many Refresh Tokens → One User

```java
@Entity
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    private Date expiryDate;

    private boolean revoked;
}
```

---

# 🔐 Security Architecture

The system uses **stateless authentication**.

There is no HTTP session stored in server memory.

Authentication is handled using:

* Access Token (JWT)
* Refresh Token (stored in database)

---

# 🔑 Authentication Flow

### 1️⃣ Login

* User submits username & password
* Credentials validated via AuthenticationManager
* System generates:

  * Access Token (15 minutes validity)
  * Refresh Token (7 days validity, stored in DB)

Response:

```json
{
  "accessToken": "jwt-token",
  "refreshToken": "uuid-refresh-token"
}
```

---

### 2️⃣ Access Secured APIs

For all protected endpoints:

```
Authorization: Bearer <access_token>
```

Spring Security validates:

* Signature
* Expiration
* Extracts roles
* Sets Authentication in SecurityContext

---

### 3️⃣ Refresh Access Token

When access token expires:

```
POST /auth/refresh
```

Request:

```json
{
  "refreshToken": "uuid-refresh-token"
}
```

Process:

* Validate refresh token in DB
* Check expiry
* Check revoked status
* Generate new access token

Response:

```json
{
  "accessToken": "new-jwt-token"
}
```

---

### 4️⃣ Logout

```
POST /auth/logout
```

Request:

```json
{
  "refreshToken": "uuid-refresh-token"
}
```

Process:

* Mark refresh token as revoked
* User cannot generate new access tokens
* Access token expires naturally

---

# ⚙️ Security Configuration

* CSRF disabled (REST API)
* Stateless session policy
* JWT filter before UsernamePasswordAuthenticationFilter
* `/auth/**` endpoints are public
* All other endpoints require authentication

---

# 🔒 Security Best Practices Applied

* BCrypt password encoding
* Short-lived access token (15 min)
* Server-side refresh token validation
* Token revocation support
* Role-based authorization
* Department-based contextual claims
* Clean separation of security layer

---

# 🧠 Design Decisions

### Why Stateless?

* Scalable
* Microservice-ready
* No memory session dependency

### Why Short Access Token?

* Limits damage if stolen
* Improves security posture

### Why Store Refresh Token in DB?

* Allows logout
* Allows token revocation
* Supports single-session control
* Enables forced logout by admin

---

# 📈 Possible Future Improvements

* Refresh token rotation
* HTTP-only cookie storage
* Device-based session tracking
* Token versioning per user
* Login attempt throttling
* Audit logging
* API documentation (Swagger/OpenAPI)

---

# ▶️ Running the Application

1. Clone repository
2. Configure database in `application.yml`
3. Run:

```
mvn spring-boot:run
```

Application URL:

```
http://localhost:8080
```

---

# 🎯 Summary

This project demonstrates:

* Clean domain modeling
* Proper entity relationships
* Production-level JWT security
* Secure refresh token implementation
* Stateless authentication architecture
* Secure logout handling



