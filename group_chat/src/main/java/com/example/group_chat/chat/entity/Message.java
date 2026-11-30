package com.example.group_chat.chat.entity;

import com.example.group_chat.room.entity.Room;
import com.example.group_chat.user.entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "messages",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_message_room_sender_client",
                        columnNames = {
                                "room_id",
                                "sender_id",
                                "client_message_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_message_room_created",
                        columnList = "room_id, created_at"
                ),
                @Index(
                        name = "idx_message_sender",
                        columnList = "sender_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(name = "client_message_id", updatable = false)
    private UUID clientMessageId;

    @Column(nullable = false)
    private String content;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}