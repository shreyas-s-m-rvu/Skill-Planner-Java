# Java Backend - Skill Learning Planner

## 📦 Project Setup

This is the backend Java application for the Skill Learning Planner. It implements core OOPJ concepts with a console-based user interface.

## 🏗️ Project Structure

```
src/skillplanner/
├── models/
│   ├── Priority.java          - Enum for skill priority
│   ├── Milestone.java         - Milestone model
│   ├── StudySession.java      - Study session model
│   └── Skill.java             - Main skill model
├── managers/
│   └── SkillManager.java      - Business logic manager
└── Main.java                  - Application entry point
```

## 🔧 Compilation

### Option 1: Command Line (Windows)
```batch
# From project root
cd Java

# Create output directory
mkdir bin

# Compile all Java files
javac -d bin -sourcepath src src/skillplanner/*.java src/skillplanner/models/*.java src/skillplanner/managers/*.java
```

### Option 2: Using IDE (NetBeans, Eclipse, IntelliJ)
1. Create a new Java project
2. Copy the `src` folder contents
3. Build project (IDE handles compilation)

## ▶️ Running the Application

### From Command Line
```batch
# Change to Java directory
cd Java

# Run with compiled classes
java -cp bin skillplanner.Main
```

### From IDE
1. Right-click on Main.java
2. Select "Run File" or press Shift+F6 (NetBeans)

## 📊 Features Demo

### 1. View Dashboard
- See all active skills
- Check completion percentages
- View skill priorities

### 2. Add New Skill
```
Name: Learn Java
Category: Programming
Target Date: 2026-10-07
Priority: HIGH
```

### 3. Log Study Session
- Select a skill
- Enter hours studied
- Add notes about what you learned

### 4. View Reports
- Total skills and hours
- Most active skill this month
- Skills approaching deadlines
- Skills with low progress

### 5. Export Data
- Export all data to CSV
- Filename: `skills_export.csv`

## 💾 Data Storage

### Default Storage Location
- **File**: `skills_data.dat`
- **Location**: Where you run the application
- **Format**: Java serialization (binary)

### First Run
- Application includes demo data
- 4 sample skills pre-loaded
- You can delete demo skills and add your own

## 🎓 OOPJ Concepts Covered

### 1. Classes & Inheritance
```java
// Class declaration with serialization
public class Skill implements Serializable, Comparable<Skill> {
    // Fields, constructors, methods
}
```

### 2. Collections (ArrayList, List, Stream API)
```java
List<Skill> skills = new ArrayList<>();
List<Skill> filtered = skills.stream()
    .filter(s -> !s.isArchived())
    .collect(Collectors.toList());
```

### 3. Enums
```java
public enum Priority {
    HIGH(3), MEDIUM(2), LOW(1);
}

public enum MilestoneStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED;
}
```

### 4. File I/O & Serialization
```java
// Save to file
ObjectOutputStream oos = new ObjectOutputStream(
    new FileOutputStream(dataFilePath));
oos.writeObject(skills);

// Load from file
ObjectInputStream ois = new ObjectInputStream(
    new FileInputStream(dataFilePath));
List<Skill> skills = (List<Skill>) ois.readObject();
```

### 5. Compare Interface
```java
public class Skill implements Comparable<Skill> {
    @Override
    public int compareTo(Skill other) {
        // Custom comparison logic
    }
}
```

### 6. Date & Time
```java
LocalDate targetDate = LocalDate.now().plusMonths(6);
boolean isDue = targetDate.isBefore(LocalDate.now());
```

## 🚀 Sample Menu Walkthrough

```
========== SKILL LEARNING PLANNER ==========
1. View All Skills
2. Add New Skill
3. View Skill Details
4. Log Study Session
5. View Reports & Analytics
6. Export to CSV
7. Exit

Choose an option: 1

========== ALL SKILLS ==========
Learn Java | Priority: HIGH | Completion: 40% | Hours: 8.5
Data Structures & Algorithms | Priority: HIGH | Completion: 35% | Hours: 7.5
Learn Guitar | Priority: MEDIUM | Completion: 20% | Hours: 2.5
```

## 📋 Key Methods in SkillManager

```java
// CRUD Operations
void addSkill(Skill skill)
void removeSkill(String skillId)
Skill getSkill(String skillId)
List<Skill> getAllSkills()

// Filtering
List<Skill> getSkillsByCategory(String category)
List<Skill> getSkillsByPriority(Priority priority)
List<Skill> getLaggingSkills()
List<Skill> getSkillsDueWithinDays(int days)

// Sorting
List<Skill> getSortedSkills()

// Statistics
int getTotalSkills()
double getTotalHoursSpent()
double getTotalWeeklyHours()
Skill getMostActiveSkillThisMonth()
double getAverageCompletionPercentage()

// Data Management
void saveToFile()
void loadFromFile()
void exportToCSV(String csvFilePath)
```

## 🔍 Debugging Tips

### Issue: "File not found" on first run
**Solution**: This is normal. Application will create the file on first save.

### Issue: "ClassNotFoundException" when loading
**Solution**: Ensure all .class files are generated in bin/ directory

### Issue: Data not saving
**Solution**: 
1. Check file permissions in current directory
2. Ensure `skills_data.dat` is not read-only
3. Verify disk space availability

## 📝 Code Quality

### Following Best Practices
- ✅ Meaningful variable names
- ✅ Proper encapsulation (private fields)
- ✅ Clear method documentation
- ✅ Consistent indentation
- ✅ Error handling with try-catch
- ✅ Stream API for modern Java

### Object-Oriented Principles
- **Encapsulation**: Private fields with getters/setters
- **Single Responsibility**: Each class has one purpose
- **DRY Principle**: No repeated code
- **Composition**: Skill contains Milestones and Sessions

## 🧪 Testing Suggestions

1. **Add multiple skills** with different priorities
2. **Log sessions** for various time periods
3. **Mark milestones** as complete
4. **Check statistics** update correctly
5. **Export to CSV** and verify format
6. **Load application again** to test persistence

## 🎯 Learning Outcomes

By studying this code, you'll learn:
- How to structure a Java application
- Real-world use of Collections
- File I/O and data persistence
- Design patterns (Manager pattern)
- Functional programming (Stream API)
- Date/Time handling
- Serialization concepts

## 📚 Unit Breakdown

### Priority.java (~20 lines)
- Enum example
- Demonstrates how to create fixed value types

### Milestone.java (~80 lines)
- Serializable class
- Nested enum for status
- Date handling with LocalDate

### StudySession.java (~80 lines)
- Model class for sessions
- Helper methods for date checking
- toString() for easy display

### Skill.java (~250 lines)
- Main model class
- Implements Comparable for sorting
- Contains collections
- Complex methods for statistics
- Stream API usage

### SkillManager.java (~200 lines)
- Business logic layer
- CRUD operations
- Collections operations
- File I/O and CSV export

### Main.java (~300 lines)
- Console user interface
- Menu system
- Demo data loading
- User input handling

## 🎓 Total Lines of Code
**~930 lines of well-documented, production-quality code**

Perfect for showcasing OOPJ learning in your college project!

---

**Happy Coding! 🚀**
