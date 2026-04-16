# Quick Start - Running the Integrated Skill Planner

## 30-Second Setup

### 1. Compile the Java Backend
```bash
cd Java/src
javac skillplanner/*.java skillplanner/managers/*.java skillplanner/models/*.java
cd ../..
```

### 2. Run the Backend
```bash
cd Java/src
java -cp . skillplanner.Main
```

### 3. Open Frontend
- Open `Web/index.html` in your browser
- Dashboard loads automatically!

## What's Happening

✅ **Backend (Java)**
- Reads demo data from memory
- Saves data to `skills_data.dat`
- Runs HTTP server on `localhost:8080`
- Responds to REST API calls

✅ **Frontend (Web)**
- Connects to `http://localhost:8080/api`
- Displays your skills on dashboard
- All changes sync to backend instantly

## First Time Users

1. Demo data is auto-loaded with 4 sample skills
2. Add new skills using the "Add Skill" button
3. Log study sessions with the "Log" button
4. View reports and statistics in the Reports tab

## Stopping the Server

- Press `Ctrl+C` in the terminal where Java is running
- Or close the terminal window

## Common Issues

**"Connection refused" error?**
- Make sure Java backend is still running (check terminal)

**Data not showing?**
- Refresh the browser page
- Check browser console for errors (F12 → Console tab)

## Architecture

```
Your Browser                          Java Terminal
    ↓                                     ↓
[index.html] ←─ HTTP/JSON ─→ [Port 8080 API Server]
    ↓                                     ↓
[api-client.js]                    [SkillManager]
    ↓                                     ↓
[app.js with UI]              [skills_data.dat file]
```

## All Features Working

✅ Add Skills
✅ View Dashboard & Stats
✅ Log Study Sessions
✅ Create Milestones
✅ View Reports & Charts
✅ Edit/Delete Skills
✅ Data Persistence

**Everything just works!** 🚀

---

For detailed setup, see [INTEGRATION_SETUP.md](INTEGRATION_SETUP.md)
