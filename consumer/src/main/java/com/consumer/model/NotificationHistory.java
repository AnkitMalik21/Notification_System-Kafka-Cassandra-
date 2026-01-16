package com.consumer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("notification_history")
public class NotificationHistory {

    @PrimaryKeyColumn(name = "user_id",type = PrimaryKeyType.PARTITIONED)
    private String userId;

    @PrimaryKeyColumn(name = "notification_time",ordinal = 1,
    type = PrimaryKeyType.CLUSTERED,ordering = Ordering.DESCENDING)
    private Instant notificationTime;

    @Column("notification_id")
    private UUID notificationId;

    @Column("type")
    private String type;

    @Column("message")
    private String message;

    @Column("priority")
    private String priority;

    @Column("status")
    private String status; //SENT, FAILED

    @Column("retry_count")
    private Integer retryCount;

    @Column("created_at")
    private Instant createdAt;

    @Column("error_message")
    private String errorMessage;
}
