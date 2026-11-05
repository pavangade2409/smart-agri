package com.agri.agent.ai;
import org.springframework.stereotype.Service;
@Service
public class ResponseService {
    public String clean(String response) {
        if (response == null || response.isBlank()) {
            throw new IllegalStateException("Farmer Agent returned an empty response");
        }
        return response.trim();
    }
}
