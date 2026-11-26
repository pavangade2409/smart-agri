package com.agri.agent.memory;

import com.agri.agent.repository.ConversationRepository;
import com.agri.agent.repository.FarmEventRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FarmMemoryServiceTest {

    private final FarmEventRepository events = mock(FarmEventRepository.class);
    private final ConversationRepository conversations = mock(ConversationRepository.class);
    private final FarmMemoryService memory = new FarmMemoryService(events, conversations);

    @Test
    void loadsBoundedHistoryOnlyForConversationOwner() {
        FarmEvent response = event("AGENT_RESPONSE", "Use the latest moisture reading.");
        FarmEvent question = event("FARMER_QUERY", "I planted cotton last month.");
        when(events.findTop12ByConversationIdAndFarmerIdOrderByEventTimeDescIdDesc("c-1", 42L))
                .thenReturn(List.of(response, question));

        String history = memory.conversationHistory("c-1", 42L);

        assertEquals(
                "Farmer: I planted cotton last month.\nAssistant: Use the latest moisture reading.",
                history
        );
        verify(events).findTop12ByConversationIdAndFarmerIdOrderByEventTimeDescIdDesc("c-1", 42L);
    }

    @Test
    void returnsHelpfulMessageWhenConversationHasNoHistory() {
        when(events.findTop12ByConversationIdAndFarmerIdOrderByEventTimeDescIdDesc("c-1", 42L))
                .thenReturn(List.of());

        assertEquals(
                "No earlier turns in this conversation.",
                memory.conversationHistory("c-1", 42L)
        );
    }

    @Test
    void rejectsConversationOwnedByAnotherFarmer() {
        Conversation conversation = new Conversation();
        conversation.setConversationId("c-1");
        conversation.setFarmerId(99L);
        when(conversations.findByConversationId("c-1"))
                .thenReturn(Optional.of(conversation));

        assertThrows(
                FarmMemoryService.ConversationAccessException.class,
                () -> memory.saveConversation("c-1", 42L, null)
        );
        verify(conversations, never()).save(conversation);
    }

    private FarmEvent event(String type, String data) {
        FarmEvent event = new FarmEvent();
        event.setEventType(type);
        event.setEventData(data);
        return event;
    }
}
