package com.agri.agent.repository;
import com.agri.agent.memory.FarmEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface FarmEventRepository extends JpaRepository<FarmEvent,Long> {
    long countByEventType(String eventType);

    long countByEventTypeAndEventTimeAfter(String eventType, Instant eventTime);

    @Query("select count(distinct e.farmerId) from FarmEvent e "
            + "where e.farmerId is not null")
    long countDistinctFarmersWithAgentEvents();

    long countByFarmIdAndFarmerId(Long farmId, Long farmerId);

    long countByFarmIdAndFarmerIdAndEventType(
            Long farmId,
            Long farmerId,
            String eventType
    );

    List<FarmEvent> findTop12ByConversationIdAndFarmerIdOrderByEventTimeDescIdDesc(
            String conversationId,
            Long farmerId
    );

    List<FarmEvent> findTop20ByFarmIdAndFarmerIdOrderByEventTimeDesc(
            Long farmId,
            Long farmerId
    );
}
