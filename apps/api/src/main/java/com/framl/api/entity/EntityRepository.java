package com.framl.api.entity;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EntityRepository extends Neo4jRepository<EntityNode, String> {

    @Query("MATCH (e:Entity {id: $entityId})-[r:SENT_MONEY]->() " +
           "WHERE r.timestamp >= $since " +
           "RETURN avg(r.amount)")
    Double findAverageTransactionAmount(@Param("entityId") String entityId, @Param("since") OffsetDateTime since);

    @Query("MATCH (e:Entity {id: $entityId})-[r:SENT_MONEY]->() " +
           "WHERE r.timestamp >= $since " +
           "RETURN count(r)")
    Integer countRecentTransactions(@Param("entityId") String entityId, @Param("since") OffsetDateTime since);

    @Query("MATCH (e:Entity {id: $entityId})-[r:SENT_MONEY]->(receiver:Entity) " +
           "RETURN receiver.id AS receiverId, count(r) AS frequency " +
           "ORDER BY frequency DESC " +
           "LIMIT 5")
    List<String> findCommonCounterparties(@Param("entityId") String entityId);
}
