package com.consumer.repository;

import com.consumer.model.NotificationHistory;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends CassandraRepository<NotificationHistory,String> {

    // Find all notification for a user (automatically sorted by time DESC)
    List<NotificationHistory> findByUserId(String userId);

    // Find recent notification for a user
    @Query("SELECT * FROM notification_history WHERE user_id = ?0 LIMIT ?1")
    List<NotificationHistory> findRecentByUserId(String userId,int limit);

    //Find failed notifications for retry
    @Query("SELECT * FROM notification_history where user_id = ?0 AND status = 'FAILED' ALLOW FILTERING")
    List<NotificationHistory> findFailedByUserId(String userId);

}
