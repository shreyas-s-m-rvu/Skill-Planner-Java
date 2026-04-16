# Integration Architecture & Data Flow

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Your Browser                             │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                  Web/index.html                          │   │
│  │  ┌──────────────────────────────────────────────────┐   │   │
│  │  │         JavaScript Application Logic             │   │   │
│  │  │  ┌────────────────────────────────────────────┐  │   │   │
│  │  │  │      app.js - UI & Interactions           │  │   │   │
│  │  │  │  ┌────────────────────────────────────┐   │  │   │   │
│  │  │  │  │  updateDashboard()                 │   │  │   │   │
│  │  │  │  │  showAddSkill()                    │   │  │   │   │
│  │  │  │  │  logSession()                      │   │  │   │   │
│  │  │  │  │  viewSkillDetails()                │   │  │   │   │
│  │  │  │  └────────────────────────────────────┘   │  │   │   │
│  │  │  │          ↑          ↓                       │  │   │   │
│  │  │  │  ┌────────────────────────────────────┐   │  │   │   │
│  │  │  │  │   api-client.js - API Layer        │   │  │   │   │
│  │  │  │  │  ┌────────────────────────────────┐│   │  │   │   │
│  │  │  │  │  │ fetchAllSkills()               ││   │  │   │   │
│  │  │  │  │  │ createSkill()                  ││   │  │   │   │
│  │  │  │  │  │ updateSkill()                  ││   │  │   │   │
│  │  │  │  │  │ deleteSkill()                  ││   │  │   │   │
│  │  │  │  │  │ makeRequest()                  ││   │  │   │   │
│  │  │  │  │  └────────────────────────────────┘│   │  │   │   │
│  │  │  │  └────────────────────────────────────┘   │  │   │   │
│  │  │  └────────────────────────────────────────────┘  │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  │                localStorage (Backup)                     │   │
│  │         ┌──────────────────────────────────┐           │   │
│  │         │   Skills Data JSON Cache         │           │   │
│  │         └──────────────────────────────────┘           │   │
│  └──────────────────────────────────────────────────────────┘   │
│                          ↑                                       │
│                  HTTP/JSON (Port 8080)                          │
│                          ↓                                       │
└─────────────────────────────────────────────────────────────────┘
                          ▲
                          │
                          │ fetch() / XMLHttpRequest
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                     Java Backend Server                          │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              ApiServer.java (Port 8080)                  │   │
│  │  ┌──────────────────────────────────────────────────┐   │   │
│  │  │ Routes & Handlers                                │   │   │
│  │  │ ┌────────────────────────────────────────────┐  │   │   │
│  │  │ │ handleSkills()       - GET/POST /skills    │  │   │   │
│  │  │ │ handleSkillDetail()  - GET/PUT/DELETE      │  │   │   │
│  │  │ │ handleStats()        - GET /stats          │  │   │   │
│  │  │ │ skillToJSON()        - Serialization       │  │   │   │
│  │  │ └────────────────────────────────────────────┘  │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  │          ↑          ↑          ↑          ↑            │   │
│  │          │          │          │          │            │   │
│  │  ┌───────┴──────────┴──────────┴──────────┴────────┐   │   │
│  │  │         Main.java                              │   │   │
│  │  │  ┌──────────────────────────────────────────┐  │   │   │
│  │  │  │ public static void main()                │  │   │   │
│  │  │  │ - Initialize SkillManager                │  │   │   │
│  │  │  │ - Load demo data                         │  │   │   │
│  │  │  │ - Start ApiServer                        │  │   │   │
│  │  │  │ - Wait for connections                   │  │   │   │
│  │  │  └──────────────────────────────────────────┘  │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  │          ↑                                               │   │
│  │  ┌───────┴──────────────────────────────────────────┐   │   │
│  │  │    SkillManager.java                            │   │   │
│  │  │  ┌────────────────────────────────────────────┐ │   │   │
│  │  │  │ CRUD Operations                            │ │   │   │
│  │  │  │ - addSkill()                               │ │   │   │
│  │  │  │ - getSkill()                               │ │   │   │
│  │  │  │ - getAllSkills()                           │ │   │   │
│  │  │  │ - updateSkill() ← NEW                      │ │   │   │
│  │  │  │ - removeSkill()                            │ │   │   │
│  │  │  │ - getStatistics()                          │ │   │   │
│  │  │  └────────────────────────────────────────────┘ │   │   │
│  │  │  ┌────────────────────────────────────────────┐ │   │   │
│  │  │  │ Data Persistence                          │ │   │   │
│  │  │  │ - saveToFile() → skills_data.dat          │ │   │   │
│  │  │  │ - loadFromFile()                          │ │   │   │
│  │  │  └────────────────────────────────────────────┘ │   │   │
│  │  └────────────────────────────────────────────────────┘   │   │
│  │          ↓                                                │   │
│  │  ┌───────┴──────────────────────────────────────────┐   │   │
│  │  │    Model Classes                               │   │   │
│  │  │  - Skill.java                                   │   │   │
│  │  │  - Milestone.java                              │   │   │
│  │  │  - StudySession.java                           │   │   │
│  │  │  - Priority.java (enum)                        │   │   │
│  │  └────────────────────────────────────────────────────┘   │   │
│  └──────────────────────────────────────────────────────────┘   │
│          ↓                                                       │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │           File System                                    │   │
│  │  ┌──────────────────────────────────────────────────┐   │   │
│  │  │  skills_data.dat (Serialized Java Objects)      │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

## Data Flow Examples

### Creating a New Skill

```
User → [Add Skill Form] → [addSkill()] 
     ↓
[apiClient.createSkill()]
     ↓
[makeRequest('POST', '/skills', skill_data)]
     ↓
HTTP POST to http://localhost:8080/api/skills
     ↓
[ApiServer.handlePostSkill()]
     ↓
[SkillManager.addSkill(skill)]
     ↓
[SkillManager.saveToFile()]
     ↓
[skills_data.dat updated]
     ↓
Response: JSON with new skill + ID
     ↓
[Frontend updates UI]
     ↓
User sees new skill in dashboard
```

### Fetching All Skills

```
Page Load → [loadSkillsData()]
     ↓
[apiClient.fetchAllSkills()]
     ↓
[makeRequest('GET', '/skills')]
     ↓
HTTP GET to http://localhost:8080/api/skills
     ↓
[ApiServer.handleGetAllSkills()]
     ↓
[SkillManager.getAllSkills()]
     ↓
Response: JSON array of skills
     ↓
[skillsData = response]
     ↓
[updateDashboard()]
     ↓
[renderSkillCards()]
     ↓
User sees all skills displayed
```

### Updating a Skill

```
User → [Edit Skill] → [updateSkill()]
     ↓
[makeRequest('PUT', '/skills/{id}', updated_data)]
     ↓
HTTP PUT to http://localhost:8080/api/skills/{id}
     ↓
[ApiServer.handlePutSkill()]
     ↓
[SkillManager.updateSkill(skill)]
     ↓
[SkillManager.saveToFile()]
     ↓
Response: Updated skill JSON
     ↓
[Frontend updates local skillsData]
     ↓
[saveData(skillsData)] → localStorage backup
     ↓
User sees updated skill
```

## Request/Response Cycle

### HTTP Request

```
POST /api/skills HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Access-Control-Allow-Origin: *

{
  "name": "Learn Docker",
  "category": "DevOps",
  "targetDate": "2026-12-16",
  "priority": "MEDIUM",
  "description": "Master containerization"
}
```

### HTTP Response

```
HTTP/1.1 201 Created
Content-Type: application/json
Access-Control-Allow-Origin: *

{
  "id": "skill_abc123",
  "name": "Learn Docker",
  "category": "DevOps",
  "priority": "MEDIUM",
  "completion": 0,
  "archived": false,
  "targetDate": "2026-12-16",
  "description": "Master containerization",
  "totalHours": 0,
  "weeklyHours": 0,
  "milestones": []
}
```

## Endpoint Routing

```
HTTP Request → ApiServer
     ↓
Path analysis:
     ↓
/api/skills ────→ handleSkills()
                 ├─ GET → handleGetAllSkills()
                 └─ POST → handlePostSkill()
     ↓
/api/skills/{id} → handleSkillDetail()
                  ├─ GET → handleGetSkill()
                  ├─ PUT → handlePutSkill()
                  └─ DELETE → handleDeleteSkill()
     ↓
/api/stats ──────→ handleStats()
                 └─ GET → returns statistics JSON
     ↓
Response → Browser via HTTP
```

## Error Handling Flow

```
Browser Request
     ↓
Try-Catch in makeRequest() 
     ↓
Network Error? → Console.error() → Fallback to localStorage
     ↓
HTTP Error? → sendError() → JSON response {error: message}
     ↓
Frontend processes error → User sees alert
     ↓
App continues with localStorage data
```

## Fallback to localStorage

When API is unavailable:

```
Frontend detects API error
     ↓
makeRequest() throws exception
     ↓
loadSkillsData() catches error
     ↓
Falls back to loadData() from localStorage
     ↓
UI renders with cached data
     ↓
Changes saved locally to localStorage
     ↓
When backend comes back online, manual sync needed
```

## Startup Sequence

```
1. User starts Java program
   └─ Main.java runs

2. SkillManager loads data from disk
   └─ Creates List<Skill> from skills_data.dat

3. Demo data loaded if empty
   └─ 4 sample skills created

4. ApiServer initialized and started
   └─ Listens on localhost:8080

5. User opens Web/index.html in browser
   └─ JavaScript loads

6. DOMContentLoaded event fires
   └─ Calls loadSkillsData()

7. loadSkillsData() calls apiClient.fetchAllSkills()
   └─ Makes GET request to http://localhost:8080/api/skills

8. ApiServer responds with all skills as JSON
   └─ Frontend receives and displays

9. Dashboard rendered
   └─ User can interact with skills
```

---

**End-to-end integration complete! All components working together.** ✅
