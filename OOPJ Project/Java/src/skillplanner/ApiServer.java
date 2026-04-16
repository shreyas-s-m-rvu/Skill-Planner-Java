package skillplanner;

import com.sun.net.httpserver.*;
import skillplanner.managers.SkillManager;
import skillplanner.models.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.*;

/**
 * REST API Server for Skill Learning Planner
 * Provides HTTP endpoints for frontend to communicate with backend
 */
public class ApiServer {
    private HttpServer server;
    private SkillManager skillManager;
    private static final int PORT = 8080;
    private static final String BASE_URL = "http://localhost:" + PORT;

    public ApiServer(SkillManager skillManager) {
        this.skillManager = skillManager;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Register endpoints
        server.createContext("/api/skills", this::handleSkills);
        server.createContext("/api/skills/", this::handleSkillDetail);
        server.createContext("/api/stats", this::handleStats);
        server.setExecutor(null);
        
        server.start();
        System.out.println("API Server started at " + BASE_URL);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // Handle /api/skills (GET all, POST new)
    private void handleSkills(HttpExchange exchange) throws IOException {
        enableCORS(exchange);
        
        if ("GET".equals(exchange.getRequestMethod())) {
            handleGetAllSkills(exchange);
        } else if ("POST".equals(exchange.getRequestMethod())) {
            handlePostSkill(exchange);
        } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
        } else {
            sendError(exchange, 405, "Method not allowed");
        }
    }

    // Handle /api/skills/:id (GET, PUT, DELETE)
    private void handleSkillDetail(HttpExchange exchange) throws IOException {
        enableCORS(exchange);
        
        String path = exchange.getRequestURI().getPath();
        String skillId = path.replace("/api/skills/", "");
        
        if ("GET".equals(exchange.getRequestMethod())) {
            handleGetSkill(exchange, skillId);
        } else if ("PUT".equals(exchange.getRequestMethod())) {
            handlePutSkill(exchange, skillId);
        } else if ("DELETE".equals(exchange.getRequestMethod())) {
            handleDeleteSkill(exchange, skillId);
        } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
        } else {
            sendError(exchange, 405, "Method not allowed");
        }
    }

    // Handle /api/stats (GET statistics)
    private void handleStats(HttpExchange exchange) throws IOException {
        enableCORS(exchange);
        
        if ("GET".equals(exchange.getRequestMethod())) {
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"totalSkills\":").append(skillManager.getTotalSkills()).append(",");
            json.append("\"activeSkills\":").append(skillManager.getActiveSkillsCount()).append(",");
            json.append("\"totalHours\":").append(skillManager.getTotalHoursSpent()).append(",");
            json.append("\"weeklyHours\":").append(skillManager.getTotalWeeklyHours()).append(",");
            json.append("\"avgCompletion\":").append(skillManager.getAverageCompletionPercentage());
            json.append("}");
            
            sendJSON(exchange, 200, json.toString());
        } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
        } else {
            sendError(exchange, 405, "Method not allowed");
        }
    }

    private void handleGetAllSkills(HttpExchange exchange) throws IOException {
        List<Skill> skills = skillManager.getAllSkills();
        StringBuilder json = new StringBuilder();
        json.append("[");
        
        for (int i = 0; i < skills.size(); i++) {
            if (i > 0) json.append(",");
            json.append(skillToJSON(skills.get(i)));
        }
        
        json.append("]");
        sendJSON(exchange, 200, json.toString());
    }

    private void handleGetSkill(HttpExchange exchange, String skillId) throws IOException {
        Skill skill = skillManager.getSkill(skillId);
        if (skill != null) {
            sendJSON(exchange, 200, skillToJSON(skill));
        } else {
            sendError(exchange, 404, "Skill not found");
        }
    }

    private void handlePostSkill(HttpExchange exchange) throws IOException {
        try {
            Map<String, String> data = parseJSON(readBody(exchange));
            
            Skill skill = new Skill(
                data.get("name"),
                data.get("category"),
                LocalDate.parse(data.get("targetDate")),
                Priority.valueOf(data.get("priority"))
            );
            
            if (data.containsKey("description")) {
                skill.setDescription(data.get("description"));
            }
            
            skillManager.addSkill(skill);
            sendJSON(exchange, 201, skillToJSON(skill));
        } catch (Exception e) {
            sendError(exchange, 400, "Invalid request: " + e.getMessage());
        }
    }

    private void handlePutSkill(HttpExchange exchange, String skillId) throws IOException {
        try {
            Skill skill = skillManager.getSkill(skillId);
            if (skill == null) {
                sendError(exchange, 404, "Skill not found");
                return;
            }
            
            Map<String, String> data = parseJSON(readBody(exchange));
            
            if (data.containsKey("name")) skill.setName(data.get("name"));
            if (data.containsKey("category")) skill.setCategory(data.get("category"));
            if (data.containsKey("description")) skill.setDescription(data.get("description"));
            if (data.containsKey("targetDate")) skill.setTargetCompletionDate(LocalDate.parse(data.get("targetDate")));
            if (data.containsKey("priority")) skill.setPriority(Priority.valueOf(data.get("priority")));
            if (data.containsKey("archived")) skill.setArchived(Boolean.parseBoolean(data.get("archived")));
            
            skillManager.updateSkill(skill);
            sendJSON(exchange, 200, skillToJSON(skill));
        } catch (Exception e) {
            sendError(exchange, 400, "Invalid request: " + e.getMessage());
        }
    }

    private void handleDeleteSkill(HttpExchange exchange, String skillId) throws IOException {
        skillManager.removeSkill(skillId);
        sendJSON(exchange, 200, "{\"message\":\"Skill deleted\"}");
    }

    // JSON conversion helpers
    private String skillToJSON(Skill skill) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"id\":\"").append(escapeJSON(skill.getId())).append("\",");
        json.append("\"name\":\"").append(escapeJSON(skill.getName())).append("\",");
        json.append("\"category\":\"").append(escapeJSON(skill.getCategory())).append("\",");
        json.append("\"description\":\"").append(escapeJSON(skill.getDescription() != null ? skill.getDescription() : "")).append("\",");
        json.append("\"targetDate\":\"").append(skill.getTargetCompletionDate()).append("\",");
        json.append("\"priority\":\"").append(skill.getPriority()).append("\",");
        json.append("\"completion\":").append(skill.getCompletionPercentage()).append(",");
        json.append("\"archived\":").append(skill.isArchived()).append(",");
        json.append("\"totalHours\":").append(skill.getTotalHoursSpent()).append(",");
        json.append("\"weeklyHours\":").append(skill.getWeeklyHours()).append(",");
        
        // Add milestones
        json.append("\"milestones\":[");
        List<Milestone> milestones = skill.getMilestones();
        if (milestones != null && !milestones.isEmpty()) {
            for (int i = 0; i < milestones.size(); i++) {
                if (i > 0) json.append(",");
                Milestone m = milestones.get(i);
                json.append("{");
                json.append("\"id\":\"").append(escapeJSON(m.getId())).append("\",");
                json.append("\"name\":\"").append(escapeJSON(m.getName())).append("\",");
                json.append("\"description\":\"").append(escapeJSON(m.getDescription() != null ? m.getDescription() : "")).append("\",");
                json.append("\"targetDate\":\"").append(m.getTargetDate()).append("\",");
                json.append("\"status\":\"").append(m.getStatus()).append("\"");
                json.append("}");
            }
        }
        json.append("]");
        
        json.append("}");
        return json.toString();
    }
    
    private String escapeJSON(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    // Utility methods
    private String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }
    
    private Map<String, String> parseJSON(String json) {
        Map<String, String> map = new HashMap<>();
        // Simple JSON parser for key-value pairs
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);
        
        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            int colonIndex = pair.indexOf(":");
            if (colonIndex > 0) {
                String key = pair.substring(0, colonIndex).trim()
                    .replace("\"", "").trim();
                String value = pair.substring(colonIndex + 1).trim()
                    .replace("\"", "").trim();
                map.put(key, value);
            }
        }
        return map;
    }

    
    private void sendJSON(HttpExchange exchange, int code, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] response = json.getBytes();
        exchange.sendResponseHeaders(code, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    private void sendError(HttpExchange exchange, int code, String message) throws IOException {
        String error = "{\"error\":\"" + escapeJSON(message) + "\"}";
        sendJSON(exchange, code, error);
    }

    private void enableCORS(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }
}
