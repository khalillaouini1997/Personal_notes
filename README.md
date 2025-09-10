# Personal Task Manager

A full‑stack personal task manager built with Spring Boot (Java) and Angular. It supports JWT authentication with refresh tokens, user profile management, and a clean UI with pagination, filtering, optimistic updates, and toasts.

## Features

- Authentication
  - Signup and login
  - JWT access tokens + refresh tokens (auto refresh on 401)
  - Logout
- Tasks
  - List your tasks
  - Pagination and filtering (by status and title search)
  - Create, update, delete
  - Task detail view and edit
  - Optimistic updates with toast notifications
- User Profile
  - View current profile
  - Update email
  - Change password
- UI/UX
  - Top bar navigation (Tasks, Profile, Logout)
  - Dedicated Create Task page with redirect back to list
  - Minimal shell (login as default route)
  - Global dark theme styling

## Tech Stack

- Backend: Spring Boot, Spring Security, JPA/Hibernate, MapStruct, JJWT
- Frontend: Angular 17 (standalone APIs), RxJS, ngx‑toastr
- Database: MySQL 8.4
- Containerization: Docker & Docker Compose

## Project Structure

```
backend/Personal Task Manager/       # Spring Boot API
frontend/personal-task-manager-frontend/  # Angular SPA
docker-compose.yml                  # Multi-container setup
```

## 🚀 Quick Start with Docker (Recommended)

### Prerequisites

- Docker Desktop installed and running
- Git (to clone the repository)

### One-Command Setup

1. **Clone and start the application:**
   ```bash
   git clone <your-repo-url>
   cd personal-notes
   docker compose up -d --build
   ```

2. **Access the application:**
   - **Frontend**: http://localhost:8081
   - **Backend API**: http://localhost:8080
   - **API Documentation**: http://localhost:8080/swagger-ui/index.html
   - **Database**: localhost:3307 (user: `ptm`, password: `ptmpass`, database: `ptm`)

3. **Stop the application:**
   ```bash
   docker compose down
   ```

### Docker Services

The application runs with three containers:
- **Frontend**: Angular app served by nginx
- **Backend**: Spring Boot API with Java 21
- **Database**: MySQL 8.4 with persistent storage

## 🛠️ Manual Development Setup

### Prerequisites

- Java 21+ (or compatible with your Spring Boot version)
- Node.js 18+ and npm
- MySQL 8.4+

### Backend Setup

1. **Database Setup:**
   ```bash
   # Create MySQL database
   mysql -u root -p
   CREATE DATABASE ptm;
   CREATE USER 'ptm'@'localhost' IDENTIFIED BY 'ptmpass';
   GRANT ALL PRIVILEGES ON ptm.* TO 'ptm'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Environment Configuration:**
   Create a `.env` file in the backend directory:
   ```env
   DB_URL=jdbc:mysql://localhost:3306/ptm?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
   DB_USERNAME=ptm
   DB_PASSWORD=ptmpass
   JWT_SECRET=your_super_secret_jwt_key_at_least_32_characters_long
   JWT_EXPIRATION=86400000
   ```

3. **Run the API:**
   ```bash
   cd backend/Personal Task Manager
   # On Windows:
   mvnw.cmd spring-boot:run
   # On Unix:
   ./mvnw spring-boot:run
   ```
   API will start at `http://localhost:8080`.

### Frontend Setup

1. **Install dependencies:**
   ```bash
   cd frontend/personal-task-manager-frontend
   npm install
   ```

2. **Start the dev server:**
   ```bash
   npm start
   ```
   App runs at `http://localhost:4200` and opens to the Login page.

## 🌐 Cloud Deployment

### Single VM Deployment

1. **Provision a Linux VM** (Ubuntu 20.04+ recommended)
2. **Install Docker:**
   ```bash
   sudo apt-get update -y
   sudo apt-get install -y ca-certificates curl gnupg
   sudo install -m 0755 -d /etc/apt/keyrings
   curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
   echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo $VERSION_CODENAME) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
   sudo apt-get update -y
   sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
   ```

3. **Deploy the application:**
   ```bash
   git clone <your-repo-url>
   cd personal-notes
   
   # Create production environment file
   cat > .env << 'EOF'
   MYSQL_ROOT_PASSWORD=strong_root_password_here
   MYSQL_DATABASE=ptm
   MYSQL_USER=ptm
   MYSQL_PASSWORD=strong_database_password_here
   JWT_SECRET=your_production_jwt_secret_at_least_32_characters_long
   JWT_EXPIRATION=86400000
   EOF
   
   # Update docker-compose.yml for production:
   # - Change frontend ports to "80:80"
   # - Remove backend and database port mappings
   # - Use .env file for secrets
   
   sudo docker compose up -d --build
   ```

4. **Configure firewall:**
   ```bash
   sudo ufw allow 80
   sudo ufw allow 443  # if using HTTPS
   ```

### Production Considerations

- **Security:**
  - Change all default passwords
  - Use strong JWT secrets (32+ characters)
  - Don't expose database ports publicly
  - Use HTTPS with reverse proxy (nginx/Caddy)
  - Set up proper firewall rules

- **Database:**
  - Consider using managed database services (AWS RDS, Google Cloud SQL)
  - Set up regular backups
  - Monitor performance

- **Monitoring:**
  - Set up application monitoring
  - Configure log aggregation
  - Monitor resource usage

### Docker Commands Reference

```bash
# Start all services
docker compose up -d

# Start with rebuild
docker compose up -d --build

# View logs
docker compose logs -f
docker compose logs -f backend
docker compose logs -f frontend

# Stop services
docker compose down

# Stop and remove volumes (⚠️ deletes database data)
docker compose down -v

# View running containers
docker compose ps

# Execute commands in containers
docker compose exec backend bash
docker compose exec db mysql -u ptm -p ptm
```

## Usage Flow

1. Sign up via the Signup page.
2. Log in with your credentials.
3. Manage tasks:
   - Use the Create Task button to add a new task
   - Use the filters and pagination to navigate
   - Edit inline (title, description, status) and Save
   - Delete tasks as needed
4. Profile:
   - View/update your email
   - Change your password

## API Overview

Base URL: `http://localhost:8080`

- Auth
  - `POST /auth/signup`: Create user (body: `{ username, email, password }`) → `UserDTO`
  - `POST /auth/login`: Login → `{ accessToken, refreshToken }`
  - `POST /auth/refresh`: Refresh access token (body: `{ refreshToken }`) → `string` (access token)
- Tasks (JWT required)
  - `POST /tasks`: Create (body: `TaskCreateDTO`) → `TaskDTO`
  - `GET /tasks`: List → `TaskDTO[]` or `PagedResponse<TaskDTO>` when query params provided
    - Query params: `page`, `size`, `status` (PENDING|IN_PROGRESS|COMPLETED), `search` (title)
  - `GET /tasks/{id}`: Get one → `TaskDTO`
  - `PUT /tasks/{id}`: Update (body: `TaskCreateDTO`) → `TaskDTO`
  - `DELETE /tasks/{id}`: Delete → `200 OK`
- Users (JWT required)
  - `GET /users/me`: Current user → `UserDTO`
  - `PUT /users/me`: Update email (body: `UserDTO` subset) → `UserDTO`
  - `PUT /users/me/password`: Change password (body: `{ currentPassword, newPassword }`) → `200 OK`

DTOs (simplified):
- `TaskCreateDTO`: `{ title: string, description?: string, dueDate?: string (ISO), status?: string }`
- `TaskDTO`: `{ id, title, description, dueDate, status, ownerUsername }`
- `UserDTO`: `{ id, username, email }`

## Frontend Configuration

Config file: `src/app/app.config.ts`
- `apiBaseUrl`: Backend URL (default `http://localhost:8080`)
- `jwtTokenKey`: LocalStorage key for access token
- `refreshTokenKey`: LocalStorage key for refresh token

Providers:
- Router (standalone routes)
- HttpClient with JWT/refresh interceptor
- Animations and Toastr

## Notable Frontend Modules/Components

- Auth
  - `AuthService`: signup/login/logout, token storage, refresh
  - `authInterceptor`: adds `Authorization` header, retries on 401 with refresh
  - `authGuard`: protects routes
- Tasks
  - `TaskService`: CRUD, paged listing
  - `TaskListComponent`: list, filters, pagination, inline edit/delete
  - `TaskCreateComponent`: create form with redirect
  - `TaskDetailComponent`: view/edit single task
- Users
  - `UserService`: profile and password endpoints
  - `ProfileComponent`: profile UI
- Layout
  - `TopBarComponent`: navigation bar and logout

## Development Notes

- The app uses Angular standalone components and functional providers/guards/interceptors.
- The interceptor avoids attaching tokens to `/auth/*` and handles token refresh on 401.
- The backend `JwtAuthFilter` validates tokens and skips `/auth/*` paths.
- CORS configuration allows the Angular dev origin.

## 🔧 Development Scripts

### Frontend
```bash
cd frontend/personal-task-manager-frontend
npm start          # run Angular dev server
npm run build      # production build
npm test           # run tests
```

### Backend
```bash
cd backend/Personal Task Manager
./mvnw spring-boot:run    # run API
./mvnw test              # run tests
./mvnw clean package     # build JAR
```

### Docker Development
```bash
# Rebuild and restart specific service
docker compose up -d --build backend
docker compose up -d --build frontend

# View real-time logs
docker compose logs -f backend
docker compose logs -f frontend

# Access container shell
docker compose exec backend bash
docker compose exec frontend sh
```

## 🐛 Troubleshooting

### Common Issues

1. **Port conflicts:**
   - MySQL port 3306 already in use → Use port 3307 in docker-compose.yml
   - Backend port 8080 in use → Change SERVER_PORT environment variable

2. **JWT secret too short:**
   - Error: "WeakKeyException: The specified key byte array is 128 bits"
   - Solution: Use JWT secret with 32+ characters

3. **Database connection issues:**
   - Check MySQL container is healthy: `docker compose ps`
   - Verify database credentials in environment variables
   - Check network connectivity: `docker compose exec backend ping db`

4. **Frontend build failures:**
   - Clear npm cache: `docker compose exec frontend npm cache clean --force`
   - Rebuild without cache: `docker compose build --no-cache frontend`

### Health Checks

```bash
# Check all services
docker compose ps

# Test endpoints
curl http://localhost:8081          # Frontend
curl http://localhost:8080/actuator/health  # Backend health
curl http://localhost:8080/swagger-ui/index.html  # API docs

# Database connection
docker compose exec db mysql -u ptm -p ptm -e "SHOW TABLES;"
```

## 📁 Project Architecture

```
personal-notes/
├── backend/Personal Task Manager/
│   ├── src/main/java/com/kl/personaltaskmanager/
│   │   ├── controller/          # REST controllers
│   │   ├── service/            # Business logic
│   │   ├── repository/         # Data access
│   │   ├── security/           # JWT & auth
│   │   └── dto/               # Data transfer objects
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   ├── application-dev.properties
│   │   └── application-prod.properties
│   ├── Dockerfile
│   └── pom.xml
├── frontend/personal-task-manager-frontend/
│   ├── src/app/
│   │   ├── auth/              # Authentication components
│   │   ├── tasks/             # Task management
│   │   ├── users/             # User profile
│   │   └── shared/            # Shared components
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docker-compose.yml
└── README.md
```

## 🚀 Roadmap / Ideas

- **Enhanced Features:**
  - Sorting by due date/status
  - Task labels and priorities
  - File attachments
  - Multi‑user sharing / teams
  - Task templates
  - Recurring tasks

- **Infrastructure:**
  - CI/CD pipeline
  - Automated testing
  - Performance monitoring
  - Backup automation
  - Multi-environment support

- **Security:**
  - OAuth2 integration
  - Rate limiting
  - Audit logging
  - Data encryption at rest

## 📄 License

This project is provided as‑is for personal/learning purposes.
