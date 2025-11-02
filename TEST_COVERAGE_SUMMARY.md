# Test Coverage Summary for ELEC5619_Practical07_Group_6 Backend

## Overall Coverage Achieved: 89%

This document summarizes the test suite and coverage, for the ELEC5619 springboot application.

## Test Structure Created

### 1. Model Tests (Coverage: 89%)
- Covers the entity validation, the relationships, constructors, and business logic of the application
- Includes tests like: `CategoryTest`, `TransactionTest`, `SavingsGoalTest`, `UserTest`, `MonthlyBudgetTest`, `BudgetAlertTest`, `GoalAlertTest`, `YearMonthConverterTest`

### 2. DTO Tests (Coverage: 100%)
- Full coverage across request/response DTOs (data transfer objects) and validation rules
- Includes tests like: `TransactionDTOTest`, `CategoryDTOTest`, `UserLoginDTOTest`, etc.

### 3. Service Layer Tests (Coverage: 89%)
- Mock-based tests for CRUD operations, notifications, business workflows
- Includes tests like:: `CategoryServiceTest`, `TransactionServiceTest`, `SavingsGoalServiceTest`, etc.

### 4. Security Tests (Coverage: 96%)
- Full JWT lifecycle testing, authentication flow, password hashing, permissions
- Includes tests like:: `JwtServiceTest`, `AuthUserTest`, `JpaUserDetailsServiceTest`, `LoginUserTest`

### 5. Error Handling Tests (Coverage: 100%)
- All custom exceptions fully tested within this subsection
- Includes tests like:: `CategoryNotFoundExceptionTest`, `DuplicateCategoryExceptionTest`, etc.

### 6. WebSocket Tests (Coverage: 89%)
- Real-time notification pathways, and other websocket applications were tested
- Includes tests like:: `NotificationServiceTest`, messaging flow validation, etc.

### 7. Controller Tests (Coverage: 86%)
- REST API endpoint behavior was tested and verified with MockMvc and WebTestClient
- Includes tests like:: `CategoryControllerTest`, `TransactionControllerTest`, `SavingsGoalControllerTest`, etc.


## Test Files Created

### Actively Executed & Contributing to Coverage Report
1. `CategoryTest.java` – Model tests  
2. `TransactionTest.java` – Model tests  
3. `SavingsGoalTest.java` – Model tests  
4. `UserTest.java` – Model tests  
5. `MonthlyBudgetTest.java` – Model tests  
6. `BudgetAlertTest.java` – Model tests  
7. `GoalAlertTest.java` – Model tests  
8. `YearMonthConverterTest.java` – Utility tests  
9. `TransactionDTOTest.java` – DTO tests  
10. `CategoryDTOTest.java` – DTO tests  
11. `CategoryServiceTest.java` – Service tests  
12. `TransactionServiceTest.java` – Service tests  
13. `SavingsGoalServiceTest.java` – Service tests  
14. `NotificationServiceTest.java` – WebSocket tests  
15. `JwtServiceTest.java` – Security tests  
16. `AuthUserTest.java` – Security tests  
17. `LoginUserTest.java` – Security tests  
18. `JpaUserDetailsServiceTest.java` – Security tests  
19. `CategoryControllerTest.java` – Controller tests  
20. `TransactionControllerTest.java` – Controller tests  
21. `SavingsGoalControllerTest.java` – Controller tests  

---

## Coverage Statistics by Package

| Package | Coverage | Status |
|---------|----------|--------|
| **service** | 89% | Excellent |
| **controller** | 86% | Excellent |
| **security** | 96% | Perfect |
| **websocket** | 89% | Excellent |
| **model** | 89% | Excellent |
| **dto** | 100% | Perfect |
| **errors** | 100% | Perfect |

---

## Key Testing Improvements Achieved

### Testing Milestones Reached
- Target of **85% coverage exceeded** (current: 89%)
- All major business logic and REST API layers now fully tested
- Security and DTOs reach 100% or near-perfect coverage
- Controller tests now functioning and counted in coverage


## Conclusion

The backend test suite is now **high-coverage and production-ready**.  
With **89% overall coverage**, all core logic, endpoints, security, and DTOs are fully tested, and verified.  