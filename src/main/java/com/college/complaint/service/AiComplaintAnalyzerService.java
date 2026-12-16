package com.college.complaint.service;

import com.college.complaint.entity.ComplaintCategory;
import com.college.complaint.enums.SolverType;
import com.college.complaint.repository.ComplaintCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

/**
 * Deterministic AI-assisted complaint analyzer that classifies complaints,
 * predicts resolution time, assesses priority, and recommends a solver specialization.
 */
@Service
public class AiComplaintAnalyzerService {

    private final ComplaintCategoryRepository categoryRepository;

    public AiComplaintAnalyzerService(ComplaintCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public record AiAnalysisResult(
            String suggestedCategory,
            SolverType recommendedSolverType,
            String priority,
            String estimatedTime
    ) {
    }

    public AiAnalysisResult analyze(String requestedCategory, String location, String description) {
        String text = ((requestedCategory != null ? requestedCategory : "") + " "
                + (location != null ? location : "") + " "
                + (description != null ? description : "")).toLowerCase(Locale.ROOT);

        String suggestedCategory = detectCategory(requestedCategory, text);
        SolverType solverType = detectSolverType(suggestedCategory, text);
        String priority = detectPriority(text);
        String estimatedTime = estimateResolutionTime(suggestedCategory, priority);

        return new AiAnalysisResult(suggestedCategory, solverType, priority, estimatedTime);
    }

    private String detectCategory(String requestedCategory, String text) {
        if (requestedCategory != null && !requestedCategory.isBlank()
                && !"Auto (AI Detect)".equalsIgnoreCase(requestedCategory.trim())) {
            return requestedCategory.trim();
        }
        if (containsAny(text, "light", "fan", "ac", "air conditioner", "switch", "socket", "wire", "wiring",
                "power", "electricity", "short circuit", "spark", "bulb", "tube", "breaker", "mcb", "projector")) {
            return "Electrical";
        }
        if (containsAny(text, "water", "tap", "pipe", "leak", "leakage", "drain", "sink", "toilet",
                "flush", "washroom", "bathroom", "purifier", "geyser", "plumb")) {
            return "Plumbing";
        }
        if (containsAny(text, "hostel", "warden", "mess", "roommate", "curfew", "ragging", "security", "noise", "night")) {
            return "Hostel & Discipline";
        }
        if (containsAny(text, "clean", "dirty", "dustbin", "garbage", "sweep", "chair", "table", "desk",
                "bench", "door", "window", "lock", "washing machine", "broom", "caretaker")) {
            return "Cleanliness & Maintenance";
        }
        return "General Campus Issue";
    }

    private SolverType detectSolverType(String category, String text) {
        Optional<ComplaintCategory> configured = categoryRepository.findByNameIgnoreCase(category);
        if (configured.isPresent()) {
            return configured.get().getDefaultSolverType();
        }
        if (containsAny(text, "electric", "light", "fan", "ac", "switch", "power", "spark", "short circuit")) {
            return SolverType.ELECTRICIAN;
        }
        if (containsAny(text, "water", "tap", "pipe", "leak", "drain", "washroom", "toilet", "purifier", "plumb")) {
            return SolverType.PLUMBER;
        }
        if (containsAny(text, "hostel", "warden", "mess", "curfew", "ragging", "roommate")) {
            return SolverType.WARDEN;
        }
        return SolverType.CARETAKER;
    }

    private String detectPriority(String text) {
        if (containsAny(text, "spark", "fire", "short circuit", "shock", "flood", "burst", "emergency",
                "urgent", "smoke", "no electricity", "no water", "broken lock", "safety", "ragging")) {
            return "HIGH";
        }
        if (containsAny(text, "leak", "not working", "broken", "fan", "light", "washroom", "toilet", "purifier", "ac")) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String estimateResolutionTime(String category, String priority) {
        int baseHours = categoryRepository.findByNameIgnoreCase(category)
                .map(ComplaintCategory::getEstimatedHours)
                .orElse(4);

        if ("HIGH".equals(priority)) {
            int fastHours = Math.max(1, baseHours / 2);
            return fastHours + (fastHours == 1 ? " Hour" : " Hours") + " (Priority)";
        }
        if ("LOW".equals(priority)) {
            int relaxedHours = baseHours + 2;
            return relaxedHours + " Hours";
        }
        return baseHours + " Hours";
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }
}
