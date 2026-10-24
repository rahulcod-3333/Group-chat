package com.example.group_chat.room.entity;

import com.example.group_chat.enums.AiPersonality;
import com.example.group_chat.enums.RoomStatus;
import com.example.group_chat.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "rooms",
        indexes = {
                @Index(name = "idx_room_owner", columnList = "owner_id"),
                @Index(name = "idx_room_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "max_members", nullable = false)
    private Integer maxMembers;

    @Column(nullable = false)
    private boolean privateRoom = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status = RoomStatus.WAITING;

    @Column(nullable = false)
    private boolean aiEnabled = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AiPersonality aiPersonality = AiPersonality.NONE;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
