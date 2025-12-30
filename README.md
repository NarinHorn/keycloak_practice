# Keycloak Spring Boot Integration Project

A comprehensive Spring Boot application that integrates with Keycloak for authentication, authorization, and user management. This project demonstrates how to implement OAuth2 Resource Server with JWT token validation, user management, role management, and authentication flows.

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [Process Flows](#process-flows)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [Code Examples](#code-examples)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Project Overview

This project provides a RESTful API for:
- **Authentication**: User login with JWT token generation
- **User Management**: Create, retrieve, and manage users in Keycloak
- **Role Management**: Create and manage realm roles
- **Authorization**: Protect endpoints using JWT tokens
- **Token Management**: Refresh access tokens

### Key Features

- ✅ OAuth2 Resource Server with JWT validation
- ✅ Keycloak Admin Client integration
- ✅ User CRUD operations
- ✅ Role management
- ✅ Token-based authentication
- ✅ Swagger UI for API documentation
- ✅ Global exception handling
- ✅ Custom error responses

---

## 🏗️ Architecture

### System Architecture

```
┌─────────────┐         ┌──────────────┐         ┌─────────────┐
│   Client    │────────▶│ Spring Boot  │────────▶│  Keycloak   │
│ Application │         │   API (8081) │         │   (8080)    │
└─────────────┘         └──────────────┘         └─────────────┘
                              │
                              │
                        ┌─────▼─────┐
                        │ PostgreSQL │
                        │  Database │
                        └───────────┘
```

### Application Layers

```
┌─────────────────────────────────────────┐
│         Controllers Layer                │
│  (AuthController, UserController, etc.) │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│         Services Layer                    │
│  (KeycloakTokenService, UserService, etc.)│
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│      Keycloak Admin Client               │
│      (Keycloak API Integration)         │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│           Keycloak Server                │
└─────────────────────────────────────────┘
```

---

## 🛠️ Technology Stack

- **Java**: 21
- **Spring Boot**: 4.0.0
- **Spring Security**: OAuth2 Resource Server
- **Keycloak**: 26.0.5 (Admin Client)
- **Lombok**: For reducing boilerplate code
- **SpringDoc OpenAPI**: 2.8.5 (Swagger UI)
- **Jackson**: For JSON serialization
- **Gradle**: Build tool
- **Docker**: For Keycloak deployment

---

## 📦 Prerequisites

- Java 21 or higher
- Gradle 8.x or higher
- Docker and Docker Compose (for Keycloak)
- Keycloak Server (can be run via Docker Compose)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

---

## 🚀 Setup & Installation

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd keycloak
```

### Step 2: Start Keycloak with Docker Compose

```bash
docker-compose up -d
```

This will start:
- Keycloak on `http://localhost:8080`
- PostgreSQL database for Keycloak

### Step 3: Configure Keycloak

1. Access Keycloak Admin Console: `http://localhost:8080`
2. Login with:
   - Username: `admin`
   - Password: `admin`
3. Create a Realm:
   - Click "Create Realm"
   - Name: `androshield`
   - Click "Create"
4. Create a Client:
   - Go to "Clients" → "Create client"
   - Client ID: `androshield-app-client`
   - Client authentication: `ON` (Confidential)
   - Click "Next" → "Save"
   - Go to "Credentials" tab and copy the "Secret"
   - Set "Direct access grants" to `ON` (for password grant)

### Step 4: Configure Application

1. Set environment variable:
   ```bash
   export CLIENT_SECRET=<your-keycloak-client-secret>
   ```

   Or create a `.env` file:
   ```
   CLIENT_SECRET=your-secret-here
   ```

2. Update `application.yml` if needed (defaults should work)

### Step 5: Build and Run

```bash
./gradlew build
./gradlew bootRun
```

The application will start on `http://localhost:8081`

### Step 6: Access Swagger UI

Open your browser and navigate to:
```
http://localhost:8081/swagger-ui/index.html
```

---

## ⚙️ Configuration

### Application Configuration (`application.yml`)

```yaml
spring:
  application:
    name: keycloak
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080/realms/androshield

keycloak:
  realm: androshield
  endpoint: http://localhost:8080
  application:
    client-id: androshield-app-client
    client-secret: ${CLIENT_SECRET}

server:
  port: 8081
```

### Security Configuration

The application uses Spring Security with OAuth2 Resource Server:

- **Public Endpoints**: `/api/auth/**`, `/swagger-ui/**`, `/api/public/**`
- **Protected Endpoints**: All other endpoints require JWT token
- **Token Validation**: Automatic JWT validation using Keycloak's issuer URI

---

## 🔄 Process Flows

### 1. User Login Flow

```
┌─────────┐                    ┌──────────────┐                    ┌──────────┐
│ Client  │                    │ Spring Boot  │                    │ Keycloak │
└────┬────┘                    └──────┬───────┘                    └────┬─────┘
     │                                 │                                 │
     │ 1. POST /api/auth/login        │                                 │
     │    {username, password}        │                                 │
     ├───────────────────────────────▶│                                 │
     │                                 │                                 │
     │                                 │ 2. POST /realms/.../token       │
     │                                 │    {grant_type: password, ...}  │
     │                                 ├───────────────────────────────▶│
     │                                 │                                 │
     │                                 │ 3. Validate credentials         │
     │                                 │                                 │
     │                                 │ 4. Return tokens                │
     │                                 │    {access_token, refresh_token}│
     │                                 │◀───────────────────────────────┤
     │                                 │                                 │
     │ 5. Return LoginResponse         │                                 │
     │    {accessToken, refreshToken}  │                                 │
     │◀───────────────────────────────┤                                 │
     │                                 │                                 │
```

**Code Flow:**

```java
// 1. Client sends request
POST /api/auth/login
{
  "username": "user@example.com",
  "password": "password123"
}

// 2. AuthController receives request
@PostMapping("/login")
public ResponseEntity<ApiStructureResponse<LoginResponse>> login(
    @RequestBody LoginRequest loginRequest) {
    LoginResponse loginResponse = keycloakTokenService.login(loginRequest);
    return response(HttpStatus.OK, "Login successfully", loginResponse);
}

// 3. KeycloakTokenService calls Keycloak
public LoginResponse login(LoginRequest loginRequest) {
    // Build token URL
    String tokenUrl = ".../protocol/openid-connect/token";
    
    // Prepare form data
    body.add("grant_type", "password");
    body.add("username", loginRequest.username());
    body.add("password", loginRequest.password());
    
    // Call Keycloak
    ResponseEntity<Map> response = restTemplate.postForEntity(...);
    
    // Extract tokens and return
    return LoginResponse.builder()
        .accessToken(...)
        .refreshToken(...)
        .build();
}
```

### 2. User Creation Flow

```
┌─────────┐                    ┌──────────────┐                    ┌──────────┐
│ Client  │                    │ Spring Boot  │                    │ Keycloak │
└────┬────┘                    └──────┬───────┘                    └────┬─────┘
     │                                 │                                 │
     │ 1. POST /api/user               │                                 │
     │    {username, email, ...}       │                                 │
     ├───────────────────────────────▶│                                 │
     │                                 │                                 │
     │                                 │ 2. Build UserRepresentation     │
     │                                 │                                 │
     │                                 │ 3. POST /admin/realms/.../users │
     │                                 │    {UserRepresentation}         │
     │                                 ├───────────────────────────────▶│
     │                                 │                                 │
     │                                 │ 4. Create user                  │
     │                                 │    Return 201 with Location     │
     │                                 │◀───────────────────────────────┤
     │                                 │                                 │
     │                                 │ 5. Extract user ID from header  │
     │                                 │                                 │
     │                                 │ 6. GET /admin/realms/.../users/{id}│
     │                                 ├───────────────────────────────▶│
     │                                 │                                 │
     │                                 │ 7. Return user details          │
     │                                 │◀───────────────────────────────┤
     │                                 │                                 │
     │ 8. Return UserResponse          │                                 │
     │    {id, username, email, ...}   │                                 │
     │◀───────────────────────────────┤                                 │
     │                                 │                                 │
```

**Code Flow:**

```java
// 1. Client sends request
POST /api/user
{
  "username": "newuser",
  "email": "newuser@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "password": "securePassword123"
}

// 2. UserController receives request
@PostMapping
public ResponseEntity<UserResponse> createUser(
    @RequestBody UserCreateRequest userCreateRequest) {
    var createdUser = userService.createUser(userCreateRequest);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(mapToUserResponse(createdUser));
}

// 3. UserService creates user in Keycloak
public UserDto createUser(UserCreateRequest userCreateRequest) {
    // Build UserRepresentation
    UserRepresentation user = new UserRepresentation();
    user.setUsername(userCreateRequest.username());
    user.setEmail(userCreateRequest.email());
    // ... set other fields
    
    // Create user in Keycloak
    Response response = usersResourceInstance().create(user);
    
    // Extract user ID from Location header
    String userId = extractUserIdFromLocation(response);
    
    // Fetch created user
    UserRepresentation createdUser = usersResourceInstance()
        .get(userId)
        .toRepresentation();
    
    // Map to DTO and return
    return mapToUserDto(createdUser);
}
```

### 3. Token Validation Flow (Protected Endpoint)

```
┌─────────┐                    ┌──────────────┐                    ┌──────────┐
│ Client  │                    │ Spring Boot  │                    │ Keycloak │
└────┬────┘                    └──────┬───────┘                    └────┬─────┘
     │                                 │                                 │
     │ 1. GET /api/user                │                                 │
     │    Authorization: Bearer <token>│                                 │
     ├───────────────────────────────▶│                                 │
     │                                 │                                 │
     │                                 │ 2. Extract JWT from header      │
     │                                 │                                 │
     │                                 │ 3. Validate JWT signature        │
     │                                 │    (using issuer-uri)           │
     │                                 │                                 │
     │                                 │ 4. GET /.well-known/openid-config│
     │                                 │    (if needed for JWKS)         │
     │                                 ├───────────────────────────────▶│
     │                                 │                                 │
     │                                 │ 5. Return JWKS                  │
     │                                 │◀───────────────────────────────┤
     │                                 │                                 │
     │                                 │ 6. Validate token               │
     │                                 │    - Signature valid?            │
     │                                 │    - Not expired?                │
     │                                 │    - Issuer matches?             │
     │                                 │                                 │
     │                                 │ 7. Extract user info from token  │
     │                                 │                                 │
     │                                 │ 8. Process request               │
     │                                 │                                 │
     │ 9. Return response               │                                 │
     │◀───────────────────────────────┤                                 │
     │                                 │                                 │
```

**Code Flow:**

```java
// 1. Client sends request with token
GET /api/user
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...

// 2. Spring Security intercepts request
// SecurityConfig.java
.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}))

// 3. JWT is automatically validated
// Spring Security validates:
// - Token signature (using Keycloak's public key)
// - Token expiration
// - Issuer (must match issuer-uri)

// 4. If valid, request proceeds to controller
@GetMapping
public ResponseEntity<List<UserResponse>> findAll() {
    // User is authenticated, process request
    var users = userService.getAll();
    return ResponseEntity.ok(userResponses);
}
```

### 4. Token Refresh Flow

```
┌─────────┐                    ┌──────────────┐                    ┌──────────┐
│ Client  │                    │ Spring Boot  │                    │ Keycloak │
└────┬────┘                    └──────┬───────┘                    └────┬─────┘
     │                                 │                                 │
     │ 1. POST /api/auth/refresh       │                                 │
     │    refreshToken=...             │                                 │
     ├───────────────────────────────▶│                                 │
     │                                 │                                 │
     │                                 │ 2. POST /realms/.../token       │
     │                                 │    {grant_type: refresh_token,  │
     │                                 │     refresh_token: ...}         │
     │                                 ├───────────────────────────────▶│
     │                                 │                                 │
     │                                 │ 3. Validate refresh token        │
     │                                 │                                 │
     │                                 │ 4. Return new tokens             │
     │                                 │    {access_token, refresh_token}│
     │                                 │◀───────────────────────────────┤
     │                                 │                                 │
     │ 5. Return new LoginResponse     │                                 │
     │◀───────────────────────────────┤                                 │
     │                                 │                                 │
```

---

## 📚 API Documentation

### Authentication Endpoints

#### 1. Login

**Endpoint:** `POST /api/auth/login`

**Request:**
```json
{
  "username": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "message": "Login successfully",
  "payload": {
    "accessToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 300,
    "scope": "profile email"
  },
  "status": "200 OK",
  "timestamp": "2025-12-28T10:00:00Z"
}
```

**Code:**
```java
@PostMapping("/login")
public ResponseEntity<ApiStructureResponse<LoginResponse>> login(
    @RequestBody LoginRequest loginRequest) {
    LoginResponse loginResponse = keycloakTokenService.login(loginRequest);
    return response(HttpStatus.OK, "Login successfully", loginResponse);
}
```

#### 2. Refresh Token

**Endpoint:** `POST /api/auth/refresh?refreshToken={token}`

**Response:**
```json
{
  "message": "Refresh token successfully",
  "payload": {
    "accessToken": "new-access-token...",
    "refreshToken": "new-refresh-token...",
    "tokenType": "Bearer",
    "expiresIn": 300,
    "scope": "profile email"
  },
  "status": "200 OK",
  "timestamp": "2025-12-28T10:00:00Z"
}
```

### User Management Endpoints

#### 1. Get All Users

**Endpoint:** `GET /api/user`

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:**
```json
[
  {
    "id": "user-uuid-123",
    "username": "user@example.com",
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }
]
```

#### 2. Get User by ID

**Endpoint:** `GET /api/user/{id}`

**Response:**
```json
{
  "id": "user-uuid-123",
  "username": "user@example.com",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### 3. Create User

**Endpoint:** `POST /api/user`

**Request:**
```json
{
  "username": "newuser",
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "id": "new-user-uuid",
  "username": "newuser",
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Smith"
}
```

#### 4. Assign Role to User

**Endpoint:** `PUT /api/user/{userId}/assign/role/{roleName}`

**Response:** `204 No Content`

### Role Management Endpoints

#### 1. Get All Roles

**Endpoint:** `GET /api/role`

**Response:**
```json
{
  "message": "All roles retrieve successfully",
  "payload": [
    {
      "name": "admin",
      "description": "Administrator role"
    },
    {
      "name": "user",
      "description": "Regular user role"
    }
  ],
  "status": "200 OK",
  "timestamp": "2025-12-28T10:00:00Z"
}
```

#### 2. Create Role

**Endpoint:** `POST /api/role`

**Request:**
```json
{
  "name": "manager",
  "description": "Manager role with elevated permissions"
}
```

**Response:**
```json
{
  "message": "User has been created successfully",
  "status": "201 CREATED",
  "timestamp": "2025-12-28T10:00:00Z"
}
```

---

## 📁 Project Structure

```
src/main/java/com/hrd/keycloak/
├── base/                          # Base classes
│   ├── BaseController.java       # Base controller with response helpers
│   └── baseResponse/
│       └── ApiStructureResponse.java
├── config/                        # Configuration classes
│   ├── JacksonConfig.java         # Jackson ObjectMapper configuration
│   ├── KeycloakAdminConfig.java   # Keycloak Admin Client bean
│   ├── KeycloakPropertiesConfig.java  # Keycloak properties
│   ├── RestTemplateConfig.java    # RestTemplate bean
│   └── SecurityConfig.java        # Spring Security configuration
├── controller/                    # REST Controllers
│   ├── AuthController.java        # Authentication endpoints
│   ├── RoleController.java        # Role management endpoints
│   └── UserController.java        # User management endpoints
├── exceptions/                    # Exception handling
│   ├── GlobalException.java      # Global exception handler
│   ├── helper/
│   │   ├── CustomAccessDeniedHandler.java
│   │   └── CustomAuthenticationEntryPoint.java
│   ├── response/
│   │   └── ErrorResponse.java
│   └── [Various exception classes]
├── model/                         # Data models
│   ├── dto/                       # Data Transfer Objects
│   │   ├── RoleDto.java
│   │   └── UserDto.java
│   ├── request/                   # Request DTOs
│   │   ├── LoginRequest.java
│   │   └── UserCreateRequest.java
│   └── response/                  # Response DTOs
│       ├── LoginResponse.java
│       └── UserResponse.java
└── service/                       # Business logic
    ├── KeycloakTokenService.java
    ├── KeycloakTokenServiceImpl.java
    ├── RoleService.java
    ├── RoleServiceImpl.java
    ├── UserService.java
    └── UserServiceImpl.java
```

---

## 💻 Code Examples

### Example 1: Complete Login Flow

```java
// 1. Client makes request
POST http://localhost:8081/api/auth/login
Content-Type: application/json

{
  "username": "user@example.com",
  "password": "password123"
}

// 2. AuthController handles request
@RestController
@RequestMapping("/api/auth")
public class AuthController extends BaseController {
    
    private final KeycloakTokenService keycloakTokenService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiStructureResponse<LoginResponse>> login(
            @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = keycloakTokenService.login(loginRequest);
        return response(HttpStatus.OK, "Login successfully", loginResponse);
    }
}

// 3. KeycloakTokenService authenticates with Keycloak
@Service
public class KeycloakTokenServiceImpl implements KeycloakTokenService {
    
    public LoginResponse login(LoginRequest loginRequest) {
        // Build Keycloak token endpoint URL
        String tokenUrl = String.format(
            "%s/realms/%s/protocol/openid-connect/token",
            propertiesConfig.getEndpoint(),
            propertiesConfig.getRealm()
        );
        
        // Prepare form data
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", propertiesConfig.getApplication().getClientId());
        body.add("client_secret", propertiesConfig.getApplication().getClientSecret());
        body.add("username", loginRequest.username());
        body.add("password", loginRequest.password());
        
        // Call Keycloak
        ResponseEntity<Map> response = restTemplate.postForEntity(
            tokenUrl, 
            new HttpEntity<>(body, headers), 
            Map.class
        );
        
        // Extract and return tokens
        Map<String, Object> tokenResponse = response.getBody();
        return LoginResponse.builder()
            .accessToken((String) tokenResponse.get("access_token"))
            .refreshToken((String) tokenResponse.get("refresh_token"))
            .tokenType((String) tokenResponse.get("token_type"))
            .expiresIn(((Number) tokenResponse.get("expires_in")).longValue())
            .scope((String) tokenResponse.get("scope"))
            .build();
    }
}
```

### Example 2: Creating a User

```java
// 1. Client request
POST http://localhost:8081/api/user
Content-Type: application/json

{
  "username": "newuser",
  "email": "newuser@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "password": "securePassword123"
}

// 2. UserController
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    private final UserService userService;
    
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody UserCreateRequest userCreateRequest) {
        var createdUser = userService.createUser(userCreateRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapToUserResponse(createdUser));
    }
}

// 3. UserService implementation
@Service
public class UserServiceImpl implements UserService {
    
    public UserDto createUser(UserCreateRequest userCreateRequest) {
        // Build UserRepresentation for Keycloak
        UserRepresentation user = new UserRepresentation();
        user.setUsername(userCreateRequest.username());
        user.setEmail(userCreateRequest.email());
        user.setFirstName(userCreateRequest.firstName());
        user.setLastName(userCreateRequest.lastName());
        user.setEnabled(true);
        user.setEmailVerified(false);
        
        // Set credentials
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(userCreateRequest.password());
        credential.setTemporary(false);
        user.setCredentials(Collections.singletonList(credential));
        
        // Create user in Keycloak
        Response response = usersResourceInstance().create(user);
        
        // Extract user ID from Location header
        String location = response.getLocation().toString();
        String userId = location.substring(location.lastIndexOf('/') + 1);
        
        // Fetch created user
        UserRepresentation createdUser = usersResourceInstance()
            .get(userId)
            .toRepresentation();
        
        // Map to DTO
        return mapToUserDto(createdUser);
    }
}
```

### Example 3: Accessing Protected Endpoint

```java
// 1. Client request with JWT token
GET http://localhost:8081/api/user
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...

// 2. Spring Security automatically validates token
// SecurityConfig.java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/**").permitAll()
            .anyRequest().authenticated()
        );
    return http.build();
}

// 3. Controller receives authenticated request
@GetMapping
public ResponseEntity<List<UserResponse>> findAll() {
    // User is authenticated, process request
    var users = userService.getAll();
    return ResponseEntity.ok(userResponses);
}
```

---

## 🧪 Testing

### Using Postman

1. **Login:**
   ```
   POST http://localhost:8081/api/auth/login
   Body (JSON):
   {
     "username": "user@example.com",
     "password": "password123"
   }
   ```

2. **Copy the access token from response**

3. **Access protected endpoint:**
   ```
   GET http://localhost:8081/api/user
   Headers:
   Authorization: Bearer <access_token>
   ```

### Using cURL

```bash
# Login
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user@example.com","password":"password123"}'

# Get users (replace TOKEN with actual token)
curl -X GET http://localhost:8081/api/user \
  -H "Authorization: Bearer TOKEN"
```

### Using Swagger UI

1. Navigate to `http://localhost:8081/swagger-ui/index.html`
2. Click "Authorize" button
3. Enter: `Bearer <your-token>`
4. Test endpoints directly from Swagger UI

---

## 🔧 Troubleshooting

### Common Issues

#### 1. 401 Unauthorized on Login

**Problem:** Invalid credentials or Keycloak configuration issue.

**Solution:**
- Verify user exists in Keycloak
- Check client secret is correct
- Ensure "Direct access grants" is enabled for client
- Check Keycloak logs

#### 2. 400 Bad Request on User Creation

**Problem:** Invalid user data or Keycloak validation failure.

**Solution:**
- Check username doesn't contain spaces
- Ensure password meets Keycloak password policy
- Verify email format is valid
- Check Keycloak error response for details

#### 3. Token Validation Fails

**Problem:** JWT token not accepted by Spring Security.

**Solution:**
- Verify `issuer-uri` in `application.yml` matches Keycloak realm
- Check token hasn't expired
- Ensure token is from correct realm
- Verify Keycloak is accessible

#### 4. Keycloak Connection Error

**Problem:** Cannot connect to Keycloak.

**Solution:**
- Verify Keycloak is running: `docker ps`
- Check Keycloak URL in `application.yml`
- Verify network connectivity
- Check Keycloak logs: `docker logs <container-id>`

---

## 📝 Key Configuration Files

### SecurityConfig.java

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/swagger-ui/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}));
        return http.build();
    }
}
```

### KeycloakAdminConfig.java

```java
@Configuration
public class KeycloakAdminConfig {
    
    @Bean
    public Keycloak keycloak(KeycloakPropertiesConfig config) {
        return KeycloakBuilder.builder()
            .serverUrl(config.getEndpoint())
            .realm(config.getRealm())
            .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
            .clientId(config.getApplication().getClientId())
            .clientSecret(config.getApplication().getClientSecret())
            .build();
    }
}
```

---

## 🎓 Learning Resources

- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
- [Keycloak Admin Client](https://www.keycloak.org/docs-api/latest/rest-api/)

---

## 📄 License

This project is for educational purposes.

---

## 👥 Contributors

- Developed by HRD Team

---

## 📞 Support

For issues and questions:
1. Check the Troubleshooting section
2. Review Keycloak logs
3. Check application logs
4. Verify configuration

---

**Last Updated:** December 2025

