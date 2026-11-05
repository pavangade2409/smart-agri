# Smart Agri - Test Cases

## 1. Scope

This suite covers authentication, authorization, farm management, crops, sensors, soil health, weather, irrigation, farmer agent, frontend routing, mobile build, and deployment configuration.

## 2. Test Data

| Data | Value |
|---|---|
| Valid farmer | farmer@example.com / Password1! |
| Demo farmer | Use the account configured in the current deployment |
| Valid phone | 9876543210 |
| Another user | Create a separate registered farmer |
| Admin | Existing or newly assigned admin account |

## 3. Automated Test Execution

Run all backend services and frontend tests:

```powershell
.\run-all-tests.ps1
```

Run frontend only:

```powershell
cd frontend
npm install
npm test
npm run build
```

Run one backend service:

```powershell
cd backend\farm-service
.\mvnw.cmd test
```

## 4. Authentication Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| AUTH-001 | P0 | Email registration | Submit valid email, password, name and phone | Account is created and success response is returned |
| AUTH-002 | P0 | Duplicate registration | Register with an existing email or phone | Request is rejected without creating a duplicate |
| AUTH-003 | P0 | Password validation | Register with short or weak password | Validation error identifies password requirement |
| AUTH-004 | P0 | Email login | Use valid registered credentials | Access token and user profile are returned |
| AUTH-005 | P0 | Invalid login | Use wrong password or unknown email | Authentication fails without token |
| AUTH-006 | P0 | Registration OTP | Request OTP for a valid unregistered phone | OTP delivery is initiated |
| AUTH-007 | P0 | OTP login | Request OTP, enter valid code | Login succeeds and token is returned |
| AUTH-008 | P0 | Incorrect OTP | Enter wrong OTP | Verification fails and attempts are recorded |
| AUTH-009 | P0 | Expired OTP | Wait until expiry and verify | OTP is rejected |
| AUTH-010 | P0 | OTP attempt limit | Submit five incorrect codes | OTP is rejected and no further verification is allowed |
| AUTH-011 | P0 | Current user | Request users/me with valid token | Only the authenticated user's profile is returned |
| AUTH-012 | P0 | Unauthorized endpoint | Call protected API without token | 401 is returned |
| AUTH-013 | P1 | Profile update ownership | Non-admin updates another user's profile | 403 is returned |
| AUTH-014 | P1 | Admin profile update | Admin updates another user | Update succeeds |
| AUTH-015 | P1 | Token expiry | Use an expired JWT | Request returns 401 and requires login |

## 5. Farm and Plot Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| FARM-001 | P0 | Create farm | Submit valid farm data as authenticated farmer | Farm is created with current user as owner |
| FARM-002 | P0 | Invalid farm | Submit missing required data | Validation errors are returned |
| FARM-003 | P0 | List own farms | Open farms page | Only the logged-in farmer's farms are displayed |
| FARM-004 | P0 | Read another farmer's farm | Use URL/API of a different owner's farm | 403 or 404 is returned |
| FARM-005 | P0 | Update own farm | Update allowed farm fields | Changes persist |
| FARM-006 | P0 | Update another farm | Attempt update by another user | Request is denied |
| FARM-007 | P0 | Delete own farm | Delete an owned farm | Farm is deleted or rejected if dependencies exist |
| FARM-008 | P1 | Create plot | Create plot under an owned farm | Plot is created |
| FARM-009 | P0 | Create plot under foreign farm | Create plot for another owner's farm | Request is denied |
| FARM-010 | P1 | List plots | Open farm plots | Plots are scoped to owned farm |
| FARM-011 | P1 | Delete plot | Delete owned plot | Plot and dependent data are handled safely |

## 6. Crop Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| CROP-001 | P0 | List catalog | Open crops page | Available crop catalog is displayed |
| CROP-002 | P0 | Create planting | Select active crop and owned farm | Planting is created |
| CROP-003 | P0 | Inactive crop | Attempt planting with inactive crop | Request is rejected |
| CROP-004 | P0 | Invalid planting date | Set harvest before sowing | Validation error is returned |
| CROP-005 | P0 | Foreign farm planting | Use farm owned by another user | Ownership check denies access |
| CROP-006 | P1 | Update planting | Change valid crop details | Updated values persist |
| CROP-007 | P1 | Delete planting | Remove an owned planting | Planting is deleted |
| CROP-008 | P1 | Crop disease analysis | Submit supported crop image/details | Disease result or clear fallback is returned |

## 7. Sensor and Soil Health Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| SENSOR-001 | P0 | Create sensor | Create sensor for an owned farm | Sensor is created and displayed |
| SENSOR-002 | P0 | Foreign farm sensor | Create sensor under another owner's farm | Request is denied |
| SENSOR-003 | P1 | Add reading | Submit valid sensor reading | Reading is stored and listed |
| SENSOR-004 | P1 | Invalid reading | Submit non-numeric or invalid range | Validation error is returned |
| SENSOR-005 | P1 | NPK measurement | Submit valid NPK and sampling data | Measurement is stored |
| SENSOR-006 | P1 | Invalid NPK value | Submit negative or out-of-range value | Validation error is returned |
| SENSOR-007 | P1 | Soil health page | Select owned farm and view results | Soil metrics are displayed correctly |

## 8. Weather Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| WEATHER-001 | P1 | Load current weather | Enter valid location | Current weather data is returned |
| WEATHER-002 | P1 | Invalid location | Enter blank or unknown location | User-friendly error is displayed |
| WEATHER-003 | P1 | Provider unavailable | Stop external weather provider | Timeout or fallback is handled without crashing |

## 9. Irrigation Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| IRR-001 | P0 | Create irrigation zone | Create zone under owned farm | Zone is created |
| IRR-002 | P0 | Foreign farm zone | Use another owner's farm | Request is denied |
| IRR-003 | P1 | Issue irrigation command | Submit valid command for owned zone | Command status and details are returned |
| IRR-004 | P1 | Invalid zone command | Use unknown or foreign zone | Request is rejected |
| IRR-005 | P1 | List commands | Open irrigation page | Only authorized commands are displayed |

## 10. Farmer Agent Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| AGENT-001 | P0 | Ask valid question | Submit agricultural question with token | Relevant response is returned |
| AGENT-002 | P1 | Empty question | Submit blank message | Validation error is shown |
| AGENT-003 | P1 | Unauthorized request | Call agent API without token | 401 is returned |
| AGENT-004 | P1 | AI provider unavailable | Disable provider credentials | Clear fallback response is returned |
| AGENT-005 | P1 | Conversation context | Ask follow-up using same conversation | Context remains consistent |

## 11. Frontend and Navigation Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| UI-001 | P0 | Protected route | Visit dashboard without login | Redirected to login |
| UI-002 | P0 | Login redirect | Login successfully | Redirected to dashboard |
| UI-003 | P0 | Logout/expired session | Remove token and reload | Protected pages redirect to login |
| UI-004 | P1 | Browser navigation | Open every sidebar route | Correct page loads |
| UI-005 | P1 | Mobile layout | Run at 360px, 768px and desktop widths | No page overflow or inaccessible controls |
| UI-006 | P1 | Loading state | Delay API response | Loading feedback is visible |
| UI-007 | P1 | API error state | Return 400, 401, 403 or 500 | User-friendly error appears |
| UI-008 | P1 | Empty state | Open a feature with no records | Empty-state message appears |
| UI-009 | P1 | Android build | Run npm run android:build | App assets and Android project compile |

## 12. API Gateway and Deployment Test Cases

| ID | Priority | Test | Steps | Expected Result |
|---|---|---|---|---|
| DEP-001 | P0 | Gateway auth route | Call /api/auth through gateway | Request reaches auth service |
| DEP-002 | P0 | Gateway protected route | Call protected service route with token | Request is authorized and routed |
| DEP-003 | P1 | Service health | Call configured actuator health endpoints | Healthy services report UP |
| DEP-004 | P0 | Production frontend origin | Open deployed frontend and login | No CORS or origin errors |
| DEP-005 | P0 | Refresh protected route | Hard-refresh /farms | SPA route loads without 404 |
| DEP-006 | P1 | Database migration | Start services with a fresh database | Flyway/migrations complete successfully |
| DEP-007 | P1 | Missing configuration | Start service without required environment variables | Startup fails clearly or safe fallback is used |
| DEP-008 | P1 | HTTPS | Open production application | Secure requests and redirects work |
