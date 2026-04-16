# Backend-Frontend Integration Setup

## Overview

Your Skill Learning Planner now has a complete backend-frontend integration:

- **Backend**: Java-based REST API server (runs on `http://localhost:8080`)
- **Frontend**: Web-based UI that communicates with the backend via HTTP

## Architecture

```
┌─────────────────┐         HTTP         ┌──────────────────┐
│   Web Browser   │◄──────────────────►│  Java API Server │
│  (JavaScript)   │    JSON/REST       │   (Port 8080)    │
└─────────────────┘                    └──────────────────┘
                                              │
                                              ▼
                                    ┌──────────────────┐
                                    │  SkillManager    │
                                    │  (Data & Logic)  │
                                    └──────────────────┘
                                              │
                                              ▼
                                    ┌──────────────────┐
                                    │ skills_data.dat  │
                                    │  (Persistence)   │
                                    └──────────────────┘
```

## Running the Integration

### Step 1: Start the Java Backend

1. Open a terminal in the Java project directory
2. Compile the project:
   ```bash
   cd Java/src
   javac skillplanner/*.java skillplanner/managers/*.java skillplanner/models/*.java
   ```

3. Run the main class (from the Java directory):
   ```bash
   java -cp src skillplanner.Main
   ```

### Expected Output:
```
Loading demo data...
Demo data loaded successfully!

✓ API Server started successfully!
✓ Open Web Frontend: file:///path/to/Web/index.html

API Running at: http://localhost:8080
```

### Step 2: Open the Web Frontend

1. Open [Web/index.html](../Web/index.html) in your browser
2. The frontend will automatically connect to the backend
3. You should see the dashboard with your skills

## API Endpoints

The backend exposes the following REST endpoints:

### Skills Management

- `GET /api/skills` - Get all skills
- `GET /api/skills/{id}` - Get a specific skill
- `POST /api/skills` - Create a new skill
- `PUT /api/skills/{id}` - Update a skill
- `DELETE /api/skills/{id}` - Delete a skill

### Statistics

- `GET /api/stats` - Get overall statistics

### Request/Response Examples

#### Create a Skill
```bash
POST http://localhost:8080/api/skills
Content-Type: application/json

{
  "name": "Learn Python",
  "category": "Programming",
  "targetDate": "2026-12-16",
  "priority": "HIGH",
  "description": "Master Python fundamentals"
}
```

#### Get All Skills
```bash
GET http://localhost:8080/api/skills
```

Response:
```json
[
  {
    "id": "skill_123",
    "name": "Learn Java",
    "category": "Programming",
    "priority": "HIGH",
    "completion": 40,
    "archived": false,
    "totalHours": 12.5,
    "weeklyHours": 3.0,
    "milestones": [],
    "targetDate": "2026-10-16",
    "description": "Learn Java fundamentals"
  }
]
```

## File Structure

```
Java/
├── src/
│   └── skillplanner/
│       ├── Main.java                (Entry point - starts API server)
│       ├── ApiServer.java           (NEW - REST API implementation)
│       ├── managers/
│       │   └── SkillManager.java    (Updated - added updateSkill method)
│       └── models/
│           ├── Skill.java
│           ├── Milestone.java
│           ├── StudySession.java
│           └── Priority.java

Web/
├── index.html                       (Updated - added API client script)
├── css/
│   └── style.css
└── js/
    ├── api-client.js               (NEW - API communication layer)
    └── app.js                      (Updated - uses API endpoints)
```

## Configuration

### API Base URL

The frontend is configured to use `http://localhost:8080/api`. To change this:

1. Edit [Web/js/api-client.js](../Web/js/api-client.js)
2. Modify the `API_BASE_URL` constant:
   ```javascript
   const API_BASE_URL = 'http://your-server:port/api';
   ```

### Fallback to Local Storage

If the API is unavailable, the frontend will fall back to using localStorage:

In [Web/js/api-client.js](../Web/js/api-client.js):
```javascript
const USE_API = true; // Set to false to use localStorage instead
```

## CORS (Cross-Origin Resource Sharing)

The API server has CORS enabled to allow requests from different origins. This is configured in the `enableCORS()` method in `ApiServer.java`.

To restrict CORS (production):

Edit [Java/src/skillplanner/ApiServer.java](../Java/src/skillplanner/ApiServer.java):
```java
private void enableCORS(HttpExchange exchange) {
    exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "http://your-domain:port");
    // ... rest of CORS headers
}
```

## Data Persistence

- **Backend** saves data to: `Java/skills_data.dat` (serialized Java objects)
- **Frontend** has a fallback cache in browser localStorage under key `skillPlannerData`

Both systems help ensure your data isn't lost even if one fails.

## Features Enabled by Integration

✅ **Real-time Sync**: Changes in one frontend session are immediately visible to others
✅ **Persistent Storage**: Data survives browser refreshes and closing the window
✅ **Multi-Session**: Multiple browser tabs can access the same data
✅ **API Access**: Build mobile apps or integrations that use the same backend
✅ **Data Security**: Centralized backend can add authentication, validation, etc.

## Troubleshooting

### "Failed to fetch skills" error
1. Check that the Java backend is running on port 8080
2. Check browser console for CORS errors
3. Set `USE_API = false` in `api-client.js` to use localStorage

### "API Server already in use" error
- Another process is using port 8080
- Change the port in `ApiServer.java`:
  ```java
  private static final int PORT = 8081; // Change to a different port
  ```

### No data appearing in frontend
1. Check that demo data loaded in the console output
2. Check browser Network tab to see if API requests are succeeding
3. Look for errors in browser DevTools console

## Next Steps

To extend the integration:

1. **Add Authentication**: Modify `ApiServer.java` to validate API keys or JWT tokens
2. **Database Integration**: Replace file-based storage with a SQL/NoSQL database
3. **Mobile App**: Use the same REST API endpoints to build a React Native or Flutter app
4. **Docker Deployment**: Containerize the Java backend for easy deployment
5. **Advanced Filtering**: Add query parameters to API endpoints (e.g., `/api/skills?category=Programming`)

## Development Notes

### Adding New API Endpoints

1. Add handler method in `ApiServer.java`:
   ```java
   private void handleNewEndpoint(HttpExchange exchange) throws IOException {
       // Implementation
   }
   ```

2. Register in the `start()` method:
   ```java
   server.createContext("/api/new", this::handleNewEndpoint);
   ```

3. Call from frontend in `api-client.js`:
   ```javascript
   async function callNewEndpoint() {
       return await makeRequest('/new', 'GET');
   }
   ```

### Modifying SkillManager

If you add new methods to `SkillManager.java`, create corresponding API endpoints in `ApiServer.java` to expose them to the frontend.

## Testing the API

Use tools like **Postman** or **curl** to test endpoints:

```bash
# Get all skills
curl http://localhost:8080/api/skills

# Get statistics
curl http://localhost:8080/api/stats

# Create a new skill
curl -X POST http://localhost:8080/api/skills \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Skill","category":"Testing","targetDate":"2026-12-16","priority":"HIGH"}'
```

---

**Backend-Frontend integration complete! Your Skill Planner is now fully connected.** 🎉
