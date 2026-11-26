package com.agri.agent.memory;

import com.agri.agent.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class FarmMemoryService {
    private static final int MAX_HISTORY_CHARS = 6000;

    private final FarmEventRepository events;
    private final ConversationRepository conversations;

    public FarmMemoryService(FarmEventRepository events, ConversationRepository conversations){
        this.events=events; this.conversations=conversations;
    }

    public void saveEvent(Long farmerId, Long farmId, Long plotId, String type, String data){
        saveEvent(null, farmerId, farmId, plotId, type, data);
    }

    public void saveEvent(
            String conversationId,
            Long farmerId,
            Long farmId,
            Long plotId,
            String type,
            String data
    ){
        FarmEvent e=new FarmEvent();
        e.setFarmerId(farmerId); e.setFarmId(farmId); e.setPlotId(plotId);
        e.setConversationId(conversationId);
        e.setEventType(type); e.setEventData(data);
        events.save(e);
    }

    public String conversationHistory(String conversationId, Long farmerId){
        if (conversationId == null || conversationId.isBlank()) {
            return "No earlier turns in this conversation.";
        }

        List<FarmEvent> recent = new ArrayList<>(events
                .findTop12ByConversationIdAndFarmerIdOrderByEventTimeDescIdDesc(
                        conversationId,
                        farmerId
                ));
        Collections.reverse(recent);

        StringBuilder history = new StringBuilder();
        for (FarmEvent event : recent) {
            String role = "FARMER_QUERY".equals(event.getEventType())
                    ? "Farmer" : "Assistant";
            String text = event.getEventData() == null
                    ? "" : event.getEventData().trim();
            if (text.length() > 1200) {
                text = text.substring(0, 1200) + "…";
            }
            String turn = role + ": " + text + "\n";
            if (history.length() + turn.length() > MAX_HISTORY_CHARS) {
                break;
            }
            history.append(turn);
        }
        return history.length() == 0
                ? "No earlier turns in this conversation."
                : history.toString().trim();
    }

    public void saveConversation(String id, Long farmerId, Long farmId){
        var existing = conversations.findByConversationId(id);
        if (existing.isPresent()) {
            Conversation conversation = existing.get();
            if (!farmerId.equals(conversation.getFarmerId())) {
                throw new ConversationAccessException();
            }
            if (conversation.getFarmId() == null && farmId != null) {
                conversation.setFarmId(farmId);
                conversations.save(conversation);
            } else if (farmId != null && !farmId.equals(conversation.getFarmId())) {
                throw new ConversationAccessException();
            }
            return;
        }
        Conversation c=new Conversation();
        c.setConversationId(id); c.setFarmerId(farmerId); c.setFarmId(farmId);
        conversations.save(c);
    }

    public static class ConversationAccessException extends RuntimeException {
        public ConversationAccessException() {
            super("Conversation not found");
        }
    }
}
