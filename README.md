# Project Overview
## 1. Problem:
The “Personal Finance & Budget Tracker” addresses the challenge of managing expenses across different accounts and payment methods, poor saving habits, and a lack of financial clarity. Many individuals struggle to understand their finances and where their money is going, identify spending patterns, and stay motivated to reach saving goals.

## Main features:
- Expense Aggregation: a centralized dashboard to log and categorize all daily, weekly, and monthly expenses
- Spending Visualization: interactive charts and graphs to visualize spending habits over time, broken down by category (e.g. food, rent, entertainment)
- Set saving goals: functionality to set and track specific saving goals, providing a clear path towards financial objectives
- Custom Budgeting: set monthly or category-specific budgets with alerts for overspending

## High-level goals
The primary goal is to empower users to take control of their financial well-being. By offering a clear overview of their spending, the tracker aims to help users identify areas for improvement, cultivate better spending habits and ultimately achieve their financial goals.

## 2. Roles and Responsibilities
Please note that for this section, every team member will be programming throughout this project. The team roles and responsibilities are as follows :

### Product Owner - Autumn Nguyen
As the Product Owner, Autumn is the individual who sets the long term vision, goals and objectives of the project. Her main week to week tasks are to manage the product backlog, ensuring high priority work gets delivered sprint by sprint and to manage communication between our end stakeholder, our group tutor.

### Scrum Master - Aviral Singhal
As the Scrum Master, Aviral will ensure we follow Agile processes and the methodologies that underpin it. His main week to week tasks are to facilitate the Scrum spaces, most importantly our weekly stand ups and to remove any bottleneck/blockers in our development process.

### Developer - Tiffany Leung
As a developer, Tiffany will work with the development team (everyone) to design, build and deploy any deliverables via sprint increments throughout the project. Her main tasks week to week are to program and commit her changes to our shared git repository and work in collaboration with the product owner to ensure the correct backlog tasks are prioritised and delivered.

### Developer - Hugo Sun
As a developer, Hugo will work with everyone to design, build and deploy any deliverables via sprint increments throughout the project. His main tasks week to week are to program and commit his changes to our shared git repository and work in collaboration with the product owner to ensure the correct backlog tasks are prioritised and delivered.

### Tester - Andrew Guo
As a tester, Andrew will work with the development team (everyone) to test and ensure any deliverables via sprint increments throughout the project are of the quality, reliability and functionality desired. His main tasks week to week are to write tests for the codebase and document any bugs found and work in collaboration with the product owner to ensure that the backlog items meet the acceptance criteria.

## 3. Running the Application

### With Docker (Recommended)
```bash
cd infra
docker compose -f compose.dev.yaml up --build
```

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Database (PostgreSQL):
  - From inside other Docker containers (e.g. backend):
    - Host: db
    - Port: 5432
    - Database: appdb
    - User: app
    - Password: app

  - From your host machine (tools like pgAdmin or psql):
    - Host: localhost
    - Port: 5433
    - Database: appdb
    - User: app
    - Password: app

### Without Docker
#### Backend
1. Ensure Java 21 (JDK 21) is installed.
2. Run the server:

Linux / macOS
```bash
cd backend
./gradlew bootRun
```

Windows
```bash
cd backend
gradlew.bat bootRun
```

#### Frontend
1. Ensure Node.js v20+ is installed.
2. Install dependencies:
```bash
cd frontend
npm ci
```
3. Run the development server:
```bash
npm run dev
```

- Frontend will start on http://localhost:5173
- All /api/* requests are proxied to the backend on http://localhost:8080


#### Database
If not using Docker, you must install PostgreSQL 16+ locally and create a database with matching credentials:
- Host: localhost
- Port: 5432
- Database: appdb
- Username: app
- Password: app

(Or update the Spring Boot application-dev.properties file with your own database details.)
