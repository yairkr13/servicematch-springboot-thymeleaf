package com.yair_omer.ex4.servicematch.dto;

import java.util.List;
import java.util.Map;

public class JobDescriptionDto {
    private String title;
    private String summary;
    private List<String> responsibilities;
    private List<String> requirements;
    private List<String> nice_to_have;
    private Map<String, String> section_headers;

    public JobDescriptionDto() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getResponsibilities() {
        return responsibilities;
    }

    public void setResponsibilities(List<String> responsibilities) {
        this.responsibilities = responsibilities;
    }

    public List<String> getRequirements() {
        return requirements;
    }

    public void setRequirements(List<String> requirements) {
        this.requirements = requirements;
    }

    public List<String> getNice_to_have() {
        return nice_to_have;
    }

    public void setNice_to_have(List<String> nice_to_have) {
        this.nice_to_have = nice_to_have;
    }

    public Map<String, String> getSection_headers() {
        return section_headers;
    }

    public void setSection_headers(Map<String, String> section_headers) {
        this.section_headers = section_headers;
    }

    public String toReadableDescription() {
        StringBuilder sb = new StringBuilder();
        
        // Get translated headers or use defaults
        String responsibilitiesHeader = getTranslatedHeader("responsibilities", "Key Responsibilities");
        String requirementsHeader = getTranslatedHeader("requirements", "Requirements");
        String niceToHaveHeader = getTranslatedHeader("nice_to_have", "Nice to Have");
        
        if (summary != null && !summary.trim().isEmpty()) {
            sb.append(summary.trim()).append("\n\n");
        }
        
        if (responsibilities != null && !responsibilities.isEmpty()) {
            sb.append(responsibilitiesHeader).append(":\n");
            for (String responsibility : responsibilities) {
                sb.append("• ").append(responsibility.trim()).append("\n");
            }
            sb.append("\n");
        }
        
        if (requirements != null && !requirements.isEmpty()) {
            sb.append(requirementsHeader).append(":\n");
            for (String requirement : requirements) {
                sb.append("• ").append(requirement.trim()).append("\n");
            }
            sb.append("\n");
        }
        
        if (nice_to_have != null && !nice_to_have.isEmpty()) {
            sb.append(niceToHaveHeader).append(":\n");
            for (String niceToHave : nice_to_have) {
                sb.append("• ").append(niceToHave.trim()).append("\n");
            }
        }
        
        return sb.toString().trim();
    }
    
    private String getTranslatedHeader(String key, String defaultValue) {
        if (section_headers != null && section_headers.containsKey(key)) {
            String header = section_headers.get(key);
            return (header != null && !header.trim().isEmpty()) ? header.trim() : defaultValue;
        }
        return defaultValue;
    }
}