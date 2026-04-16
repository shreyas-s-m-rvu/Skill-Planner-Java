package skillplanner;

import skillplanner.managers.SkillManager;
import skillplanner.models.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Main class for Skill Learning Planner
 * Demonstrates the OOPJ concepts: Classes, Objects, Collections, Inheritance
 * File I/O, Enums, and Data Persistence
 */
public class Main {
    private static SkillManager skillManager;
    private static Scanner scanner;
    private static ApiServer apiServer;
    
    public static void main(String[] args) {
        String dataFile = "skills_data.dat";
        skillManager = new SkillManager(dataFile);
        scanner = new Scanner(System.in);
        
        // Demo data for testing
        if (skillManager.getTotalSkills() == 0) {
            loadDemoData();
        }
        
        // Start API Server
        try {
            apiServer = new ApiServer(skillManager);
            apiServer.start();
            System.out.println("\n✓ API Server started successfully!");
            System.out.println("✓ Open Web Frontend: file://" + System.getProperty("user.dir") + "/Web/index.html");
            System.out.println("\nAPI Running at: http://localhost:8080");
        } catch (IOException e) {
            System.err.println("Failed to start API server: " + e.getMessage());
            return;
        }
        
        // Keep application running
        System.out.println("\nPress Enter to show console menu or close to exit...");
        String choice = scanner.nextLine();
        if (!choice.isEmpty()) {
            displayMenu();
        } else {
            System.out.println("API Server running... Press Ctrl+C to stop.");
            try {
                Thread.currentThread().join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    private static void loadDemoData() {
        System.out.println("Loading demo data...");
        
        // Skill 1: Learn Java
        Skill skillJava = new Skill("Learn Java", "Programming", 
            LocalDate.now().plusMonths(6), Priority.HIGH);
        skillJava.setDescription("Master Java fundamentals and advanced concepts");
        
        skillJava.addMilestone(new Milestone("Java Basics", 
            "Variables, loops, conditionals", LocalDate.now().plusDays(30)));
        skillJava.addMilestone(new Milestone("OOP Concepts", 
            "Classes, Inheritance, Polymorphism", LocalDate.now().plusDays(60)));
        skillJava.addMilestone(new Milestone("Collections Framework", 
            "ArrayList, HashMap, Sets", LocalDate.now().plusDays(90)));
        
        skillJava.addStudySession(new StudySession(skillJava.getId(), LocalDate.now(), 2.5, "Completed variables and loops"));
        skillJava.addStudySession(new StudySession(skillJava.getId(), LocalDate.now().minusDays(1), 3.0, "Started OOP concepts"));
        
        skillManager.addSkill(skillJava);
        
        // Skill 2: Learn DSA
        Skill skillDSA = new Skill("Data Structures & Algorithms", "Computer Science", 
            LocalDate.now().plusMonths(8), Priority.HIGH);
        skillDSA.setDescription("Master fundamental DSA for interviews");
        
        skillDSA.addMilestone(new Milestone("Arrays & Strings", 
            "Array operations and string manipulation", LocalDate.now().plusDays(20)));
        skillDSA.addMilestone(new Milestone("Linked Lists", 
            "Single and doubly linked lists", LocalDate.now().plusDays(45)));
        skillDSA.addMilestone(new Milestone("Trees & Graphs", 
            "BST, AVL, Graph traversal", LocalDate.now().plusDays(75)));
        
        skillDSA.addStudySession(new StudySession(skillDSA.getId(), LocalDate.now(), 4.0, "Arrays and sorting"));
        skillDSA.addStudySession(new StudySession(skillDSA.getId(), LocalDate.now().minusDays(2), 3.5, "String problems"));
        
        skillManager.addSkill(skillDSA);
        
        // Skill 3: Learn Guitar
        Skill skillGuitar = new Skill("Learn Guitar", "Music", 
            LocalDate.now().plusMonths(12), Priority.MEDIUM);
        skillGuitar.setDescription("Become a proficient guitarist");
        
        skillGuitar.addMilestone(new Milestone("Basic Chords", 
            "Major and minor chords", LocalDate.now().plusDays(30)));
        skillGuitar.addMilestone(new Milestone("Fingerpicking", 
            "Fingerpicking patterns and techniques", LocalDate.now().plusDays(60)));
        
        skillGuitar.addStudySession(new StudySession(skillGuitar.getId(), LocalDate.now().minusDays(3), 1.5, "Practiced G and D chords"));
        
        skillManager.addSkill(skillGuitar);
        
        // Skill 4: Web Development
        Skill skillWeb = new Skill("Web Development", "Programming", 
            LocalDate.now().plusMonths(10), Priority.MEDIUM);
        skillWeb.setDescription("Full stack web development");
        
        skillWeb.addMilestone(new Milestone("HTML/CSS Basics", 
            "HTML structure and CSS styling", LocalDate.now().plusDays(14)));
        skillWeb.addMilestone(new Milestone("JavaScript", 
            "JavaScript fundamentals", LocalDate.now().plusDays(45)));
        skillWeb.addMilestone(new Milestone("React Framework", 
            "React and component-based development", LocalDate.now().plusDays(80)));
        
        skillWeb.addStudySession(new StudySession(skillWeb.getId(), LocalDate.now().minusDays(5), 2.0, "HTML structure"));
        skillWeb.addStudySession(new StudySession(skillWeb.getId(), LocalDate.now().minusDays(4), 2.5, "CSS flexbox and grid"));
        
        skillManager.addSkill(skillWeb);
        
        System.out.println("Demo data loaded successfully!\n");
    }
    
    private static void displayMenu() {
        while (true) {
            System.out.println("\n========== SKILL LEARNING PLANNER ==========");
            System.out.println("1. View All Skills");
            System.out.println("2. Add New Skill");
            System.out.println("3. View Skill Details");
            System.out.println("4. Log Study Session");
            System.out.println("5. View Reports & Analytics");
            System.out.println("6. Export to CSV");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    viewAllSkills();
                    break;
                case "2":
                    addNewSkill();
                    break;
                case "3":
                    viewSkillDetails();
                    break;
                case "4":
                    logStudySession();
                    break;
                case "5":
                    viewReports();
                    break;
                case "6":
                    exportToCSV();
                    break;
                case "7":
                    System.out.println("Thank you for using Skill Learning Planner!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void viewAllSkills() {
        List<Skill> skills = skillManager.getActiveSkills();
        
        if (skills.isEmpty()) {
            System.out.println("No active skills found.");
            return;
        }
        
        System.out.println("\n========== ALL SKILLS ==========");
        for (Skill skill : skillManager.getSortedSkills()) {
            if (!skill.isArchived()) {
                System.out.printf("%s | Priority: %s | Completion: %d%% | Hours: %.1f%n",
                    skill.getName(), skill.getPriority(), 
                    skill.getCompletionPercentage(), skill.getTotalHoursSpent());
            }
        }
    }
    
    private static void addNewSkill() {
        System.out.println("\n========== ADD NEW SKILL ==========");
        System.out.print("Skill name: ");
        String name = scanner.nextLine();
        
        System.out.print("Category: ");
        String category = scanner.nextLine();
        
        System.out.print("Target completion date (YYYY-MM-DD): ");
        LocalDate targetDate = LocalDate.parse(scanner.nextLine());
        
        System.out.print("Priority (HIGH/MEDIUM/LOW): ");
        Priority priority = Priority.fromString(scanner.nextLine());
        
        Skill skill = new Skill(name, category, targetDate, priority);
        skillManager.addSkill(skill);
        
        System.out.println("Skill added successfully! ID: " + skill.getId());
    }
    
    private static void viewSkillDetails() {
        System.out.print("Enter skill name: ");
        String name = scanner.nextLine();
        
        Skill skill = skillManager.getAllSkills().stream()
            .filter(s -> s.getName().equalsIgnoreCase(name))
            .findFirst()
            .orElse(null);
        
        if (skill == null) {
            System.out.println("Skill not found.");
            return;
        }
        
        System.out.println("\n========== SKILL DETAILS ==========");
        System.out.println("Name: " + skill.getName());
        System.out.println("Category: " + skill.getCategory());
        System.out.println("Priority: " + skill.getPriority());
        System.out.println("Completion: " + skill.getCompletionPercentage() + "%");
        System.out.println("Total Hours: " + skill.getTotalHoursSpent());
        System.out.println("Milestones: " + skill.getTotalMilestonesCount());
        System.out.println("Completed: " + skill.getCompletedMilestonesCount());
        
        System.out.println("\nMilestones:");
        for (Milestone m : skill.getMilestones()) {
            System.out.println("  - " + m.getName() + " [" + m.getStatus() + "]");
        }
        
        System.out.println("\nRecent Sessions:");
        for (StudySession s : skill.getStudySessions()) {
            System.out.println("  - " + s.getSessionDate() + ": " + s.getHoursSpent() + " hours");
        }
    }
    
    private static void logStudySession() {
        System.out.print("Enter skill name: ");
        String name = scanner.nextLine();
        
        Skill skill = skillManager.getAllSkills().stream()
            .filter(s -> s.getName().equalsIgnoreCase(name))
            .findFirst()
            .orElse(null);
        
        if (skill == null) {
            System.out.println("Skill not found.");
            return;
        }
        
        System.out.print("Hours spent: ");
        double hours = Double.parseDouble(scanner.nextLine());
        
        System.out.print("Notes: ");
        String notes = scanner.nextLine();
        
        StudySession session = new StudySession(skill.getId(), LocalDate.now(), hours, notes);
        skill.addStudySession(session);
        skillManager.addSkill(skill);
        
        System.out.println("Session logged successfully!");
    }
    
    private static void viewReports() {
        System.out.println("\n========== REPORTS & ANALYTICS ==========");
        System.out.println("Total Skills: " + skillManager.getTotalSkills());
        System.out.println("Active Skills: " + skillManager.getActiveSkillsCount());
        System.out.println("Total Hours Spent: " + skillManager.getTotalHoursSpent());
        System.out.println("This Week Hours: " + skillManager.getTotalWeeklyHours());
        System.out.println("Average Completion: " + String.format("%.1f", skillManager.getAverageCompletionPercentage()) + "%");
        
        Skill mostActive = skillManager.getMostActiveSkillThisMonth();
        if (mostActive != null) {
            System.out.println("Most Active This Month: " + mostActive.getName() + 
                " (" + mostActive.getMonthlyHours() + " hours)");
        }
        
        List<Skill> lagging = skillManager.getLaggingSkills();
        if (!lagging.isEmpty()) {
            System.out.println("\nLagging Skills:");
            for (Skill skill : lagging) {
                System.out.println("  - " + skill.getName() + " (" + 
                    skill.getCompletionPercentage() + "%)");
            }
        }
    }
    
    private static void exportToCSV() {
        System.out.print("Enter CSV filename (default: skills_export.csv): ");
        String filename = scanner.nextLine();
        if (filename.isEmpty()) {
            filename = "skills_export.csv";
        }
        skillManager.exportToCSV(filename);
    }
}
