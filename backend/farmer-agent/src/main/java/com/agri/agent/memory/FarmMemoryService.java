package com.agri.agent.memory;

import com.agri.agent.repository.*;
import org.springframework.stereotype.Service;

@Service
public class FarmMemoryService {
    private final FarmEventRepository events;
    private final ConversationRepository conversations;

    public FarmMemoryService(FarmEventRepository events, ConversationRepository conversations){
        this.events=events; this.conversations=conversations;
    }

    public void saveEvent(Long farmerId, Long farmId, Long plotId, String type, String data){
        FarmEvent e=new FarmEvent();
        e.setFarmerId(farmerId); e.setFarmId(farmId); e.setPlotId(plotId);
        e.setEventType(type); e.setEventData(data);
        events.save(e);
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
