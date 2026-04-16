# Skill Learning Planner - Project Documentation

## 📚 Overview

**Skill Learning Planner** is a comprehensive application for managing your learning goals. It combines a powerful Java backend (for college project marks) with a beautiful, responsive web frontend for easy access and visualization of your progress.

## 🎯 Project Structure

```
OOPJ Project/
├── Java/                          # Java Backend (OOPJ Project Code)
│   ├── src/skillplanner/
│   │   ├── models/
│   │   │   ├── Priority.java      # Enum for skill priority levels
│   │   │   ├── Milestone.java     # Milestone model class
│   │   │   ├── StudySession.java  # Study session tracking class
│   │   │   └── Skill.java         # Main Skill model class
│   │   ├── managers/
│   │   │   └── SkillManager.java  # Business logic and data management
│   │   └── Main.java              # Console application entry point
│   └── README.md                  # Java project documentation
│
├── Web/                           # Web Frontend (Dynamic Website)
│   ├── index.html                 # Main HTML file
│   ├── css/
│   │   └── style.css              # Beautiful styling
│   └── js/
│       └── app.js                 # Complete application logic
│
└── data/                          # Data files
    └── (CSV exports will be saved here)
```

## 💻 Java Backend (OOPJ Concepts)

### Object-Oriented Features

#### 1. **Classes & Objects**
```java
// Models represent real-world entities
public class Skill { }           // Main skill entity
public class Milestone { }        // Breaking skill into steps
public class StudySession { }    // Tracking study time
```

#### 2. **Enums**
```java
public enum Priority {
    HIGH, MEDIUM, LOW              // Fixed set of priority levels
}

public enum MilestoneStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED
}
```

#### 3. **Collections Framework**
```java
// ArrayList for dynamic storage
private List<Skill> skills = new ArrayList<>();
private List<Milestone> milestones = new ArrayList<>();
private List<StudySession> studySessions = new ArrayList<>();

// Stream API for filtering and mapping
skills.stream()
    .filter(s -> !s.isArchived())
    .sorted()
    .collect(Collectors.toList());
```

#### 4. **Serialization (File I/O)**
```java
// Save objects to file
ObjectOutputStream oos = new ObjectOutputStream(...);
oos.writeObject(skills);

// Load objects from file
ObjectInputStream ois = new ObjectInputStream(...);
List<Skill> skills = (List<Skill>) ois.readObject();
```

#### 5. **Design Patterns**
- **Manager Pattern**: `SkillManager` handles all CRUD operations
- **Singleton-like**: Single SkillManager instance manages all data
- **Builder Pattern**: Fluent API for complex object creation

### Key Classes

#### **Skill.java**
- Core model representing a skill
- Contains collections of milestones and study sessions
- Implements `Comparable` for sorting by priority
- Calculates progress percentage automatically
- Methods for statistics (hours spent, weekly/monthly tracking)

```java
public class Skill implements Serializable, Comparable<Skill> {
    private String id;
    private String name;
    private String category;
    private Priority priority;
    private List<Milestone> milestones;
    private List<StudySession> studySessions;
    
    // Methods to calculate completion %, hours, etc.
    public int getCompletionPercentage() { }
    public double getTotalHoursSpent() { }
    public boolean isLaggingBehind() { }
}
```

#### **Milestone.java**
- Represents smaller goals within a skill
- Has status for tracking progress
- Target date for deadline management
- Enum for status (NOT_STARTED, IN_PROGRESS, COMPLETED)

#### **StudySession.java**
- Records each study session
- Tracks date, hours spent, and notes
- Helper methods to check if session is from this week/month

#### **SkillManager.java**
- Central management class (Business Logic Layer)
- CRUD operations for skills
- Filtering and sorting capabilities
- Data persistence (save/load from file)
- CSV export functionality
- Statistics and reporting

```java
public class SkillManager {
    // CRUD
    public void addSkill(Skill skill) { }
    public List<Skill> getAllSkills() { }
    public void removeSkill(String skillId) { }
    
    // Filtering
    public List<Skill> getSkillsByCategory(String category) { }
    public List<Skill> getLaggingSkills() { }
    public List<Skill> getSkillsDueWithinDays(int days) { }
    
    // Statistics
    public double getTotalHoursSpent() { }
    public Skill getMostActiveSkillThisMonth() { }
    
    // Persistence
    public void saveToFile() { }
    public void exportToCSV(String csvFilePath) { }
}
```

## 🌐 Web Frontend

### Features

#### 1. **Dashboard**
- Real-time statistics cards (Active Skills, Weekly Hours, Total Hours, Avg Completion)
- Grid view of all skills with visual progress bars
- Quick actions (Log Session, Edit)
- Alert system for deadlines and motivation

#### 2. **Skill Management**
- Add new skills with categories and priorities
- Define milestones for each skill
- Visual progress tracking
- Display skill details, milestones, and session history

#### 3. **Study Session Logger**
- Log hours spent on any skill
- Add notes for each session
- Track date and time

#### 4. **Reports & Analytics**
- Weekly performance chart
- Skills progress visualization
- Category distribution pie chart
- Most active skill display
- Lagging skills alert table

#### 5. **Data Management**
- LocalStorage persistence (browser storage)
- Export data to JSON
- Import data from JSON
- Clear all data option

### Technologies Used

- **HTML5**: Semantic structure
- **CSS3**: Modern styling with gradients, flexbox, grid
- **JavaScript (Vanilla)**: No framework dependencies
- **Chart.js**: Beautiful data visualization
- **Font Awesome**: Icons

## 🚀 How to Use

### Java Application

1. **Compile**
```bash
javac -d bin src/skillplanner/**/*.java
```

2. **Run**
```bash
java -cp bin skillplanner.Main
```

3. **Features via Console**
   - View all skills
   - Add new skill
   - View skill details
   - Log study sessions
   - View reports and analytics
   - Export to CSV

### Web Application

1. **Open**
   - Simply open `Web/index.html` in any modern web browser
   - No server required (uses LocalStorage)

2. **Navigation**
   - Dashboard: View all skills and statistics
   - Add Skill: Create new learning goals
   - Reports: View charts and analytics
   - Settings: Export/Import data

## 📊 Data Structure

### Skill Object
```json
{
  "id": "SKILL_1234567890",
  "name": "Learn Java",
  "category": "Programming",
  "priority": "HIGH",
  "targetDate": "2026-10-07",
  "description": "Master Java fundamentals",
  "completion": 40,
  "archived": false,
  "milestones": [ ... ],
  "sessions": [ ... ]
}
```

### Milestone Object
```json
{
  "id": "MILESTONE_1234567890",
  "name": "Java Basics",
  "targetDate": "2026-05-07",
  "status": "COMPLETED"
}
```

### Study Session Object
```json
{
  "id": "SESSION_1234567890",
  "date": "2026-04-07",
  "hours": 2.5,
  "notes": "Learned about loops and conditionals"
}
```

## 🎓 OOPJ Concepts Demonstrated

| Concept | Where Used | Example |
|---------|-----------|---------|
| **Classes** | All model files | Skill, Milestone, StudySession |
| **Objects** | SkillManager | Creating and managing skill instances |
| **Inheritance** | Could extend with UI classes | Abstract base for UI components |
| **Polymorphism** | Comparable interface | Sorting skills by different criteria |
| **Encapsulation** | All classes | Private fields with public getters/setters |
| **Collections** | SkillManager, Skill | ArrayList, List, Stream API |
| **Enums** | Priority, MilestoneStatus | Fixed value sets |
| **Serialization** | SkillManager.saveToFile() | ObjectInputStream/ObjectOutputStream |
| **File I/O** | Data persistence | CSV export, Object serialization |
| **Date & Time** | All date-related methods | LocalDate for deadline tracking |
| **Interfaces** | Serializable, Comparable | Implements for skill objects |

## 💾 Data Persistence

### Java Application
- **Format**: Binary serialization (.dat file)
- **Location**: `skillsData.dat` in project directory
- **Auto-save**: Saves after each operation
- **Auto-load**: Loads on startup

### Web Application
- **Format**: JSON in browser LocalStorage
- **Persistence**: Survives browser refresh
- **Export**: Download as JSON file
- **Import**: Load from JSON file
- **Size Limit**: ~5-10MB (browser dependent)

## 🎨 UI Features

### Beautiful Design
- Modern gradient backgrounds
- Smooth animations and transitions
- Responsive layout (mobile, tablet, desktop)
- Consistent color scheme
- Intuitive user interface

### Interactive Elements
- Hover effects on cards
- Modal dialogs for details
- Collapsible sections
- Real-time validation
- Toast notifications

## 🔧 Future Enhancements

- Connect Java backend to web frontend via REST API
- Add user authentication
- Cloud synchronization
- Mobile app version
- Collaboration features
- Advanced analytics
- Spaced repetition scheduling
- Achievement badges

## 📝 Sample Data

The application comes with pre-loaded demo data:
- Learn Java (Programming)
- Data Structures & Algorithms
- Learn Guitar (Music)

This allows immediate exploration of features.

## 🐛 Troubleshooting

### Java Application
- **NoSuchFileException**: First run creates data.dat
- **ClassNotFoundException**: Ensure all classes are compiled

### Web Application
- **Data not persisting**: Check if browser allows LocalStorage
- **Charts not showing**: Ensure all scripts loaded (check console)
- **Responsive issues**: Clear browser cache and refresh

## 📄 License

This project is created for educational purposes as part of OOPJ coursework.

## 👨‍💻 Author Notes

This project demonstrates:
- Clean code with proper class organization
- Business logic separation (Manager pattern)
- Data persistence with multiple formats
- User-friendly interface design
- Scalable architecture for future features

---

**Happy Learning! 🚀📚**
