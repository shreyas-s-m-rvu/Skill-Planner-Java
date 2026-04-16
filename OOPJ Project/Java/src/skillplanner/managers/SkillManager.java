package skillplanner.managers;

import skillplanner.models.*;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all skills and provides CRUD operations
 * Handles data persistence to CSV and serialization
 */
public class SkillManager {
    private List<Skill> skills;
    private final String dataFilePath;
    
    public SkillManager(String dataFilePath) {
        this.dataFilePath = dataFilePath;
        this.skills = new ArrayList<>();
        loadFromFile();
    }
    
    // CRUD Operations
    public void addSkill(Skill skill) {
        skills.add(skill);
        saveToFile();
    }
    
    public void removeSkill(String skillId) {
        skills.removeIf(s -> s.getId().equals(skillId));
        saveToFile();
    }
    
    public void updateSkill(Skill updatedSkill) {
        for (int i = 0; i < skills.size(); i++) {
            if (skills.get(i).getId().equals(updatedSkill.getId())) {
                skills.set(i, updatedSkill);
                saveToFile();
                return;
            }
        }
    }
    
    public Skill getSkill(String skillId) {
        return skills.stream()
            .filter(s -> s.getId().equals(skillId))
            .findFirst()
            .orElse(null);
    }
    
    public List<Skill> getAllSkills() {
        return new ArrayList<>(skills);
    }
    
    public List<Skill> getActiveSkills() {
        return skills.stream()
            .filter(s -> !s.isArchived())
            .collect(Collectors.toList());
    }
    
    public List<Skill> getArchivedSkills() {
        return skills.stream()
            .filter(Skill::isArchived)
            .collect(Collectors.toList());
    }
    
    // Filtering and Sorting
    public List<Skill> getSkillsByCategory(String category) {
        return skills.stream()
            .filter(s -> s.getCategory().equalsIgnoreCase(category))
            .collect(Collectors.toList());
    }
    
    public List<Skill> getSkillsByPriority(Priority priority) {
        return skills.stream()
            .filter(s -> s.getPriority() == priority)
            .collect(Collectors.toList());
    }
    
    public List<Skill> getSortedSkills() {
        List<Skill> sorted = new ArrayList<>(skills);
        Collections.sort(sorted);
        return sorted;
    }
    
    public List<Skill> getLaggingSkills() {
        return getActiveSkills().stream()
            .filter(Skill::isLaggingBehind)
            .collect(Collectors.toList());
    }
    
    public List<Skill> getSkillsDueWithinDays(int days) {
        return getActiveSkills().stream()
            .filter(s -> s.isDueWithinDays(days))
            .collect(Collectors.toList());
    }
    
    // Statistics
    public int getTotalSkills() {
        return skills.size();
    }
    
    public int getActiveSkillsCount() {
        return (int) skills.stream()
            .filter(s -> !s.isArchived())
            .count();
    }
    
    public double getTotalHoursSpent() {
        return skills.stream()
            .mapToDouble(Skill::getTotalHoursSpent)
            .sum();
    }
    
    public double getTotalWeeklyHours() {
        return skills.stream()
            .mapToDouble(Skill::getWeeklyHours)
            .sum();
    }
    
    public Skill getMostActiveSkillThisMonth() {
        return getActiveSkills().stream()
            .max(Comparator.comparingDouble(Skill::getMonthlyHours))
            .orElse(null);
    }
    
    public Skill getMostActiveSkillThisWeek() {
        return getActiveSkills().stream()
            .max(Comparator.comparingDouble(Skill::getWeeklyHours))
            .orElse(null);
    }
    
    public double getAverageCompletionPercentage() {
        if (skills.isEmpty()) {
            return 0;
        }
        return skills.stream()
            .mapToInt(Skill::getCompletionPercentage)
            .average()
            .orElse(0);
    }
    
    // Data Persistence
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(dataFilePath))) {
            oos.writeObject(skills);
        } catch (IOException e) {
            System.err.println("Error saving skills: " + e.getMessage());
        }
    }
    
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(dataFilePath))) {
            @SuppressWarnings("unchecked")
            List<Skill> loadedSkills = (List<Skill>) ois.readObject();
            skills = loadedSkills;
        } catch (FileNotFoundException e) {
            System.out.println("Data file not found. Starting with empty list.");
            skills = new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading skills: " + e.getMessage());
            skills = new ArrayList<>();
        }
    }
    
    public void exportToCSV(String csvFilePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFilePath))) {
            // Header
            writer.println("Skill ID,Name,Category,Priority,Completion %,Total Hours,Target Date,Status");
            
            // Data
            for (Skill skill : skills) {
                String status = skill.isArchived() ? "ARCHIVED" : "ACTIVE";
                String targetDate = skill.getTargetCompletionDate() != null ? 
                    skill.getTargetCompletionDate().toString() : "N/A";
                
                writer.printf("%s,%s,%s,%s,%d,%.2f,%s,%s%n",
                    skill.getId(),
                    skill.getName(),
                    skill.getCategory(),
                    skill.getPriority(),
                    skill.getCompletionPercentage(),
                    skill.getTotalHoursSpent(),
                    targetDate,
                    status);
            }
            System.out.println("Data exported to " + csvFilePath);
        } catch (IOException e) {
            System.err.println("Error exporting to CSV: " + e.getMessage());
        }
    }
    
    public void importFromCSV(String csvFilePath) {
        // This would be extended to parse CSV and create skill objects
        // For now, just a stub
        System.out.println("Import from CSV not yet implemented");
    }
}
