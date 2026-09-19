package com.example.group_chat.user.entity;

import com.example.group_chat.enums.GlobalRole;
import com.example.group_chat.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false , unique = true)
    private String email;

    @Column(length = 500)
    private String bio;

    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.OFFLINE;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user-roles",
            joinColumns = @JoinColumn(name = "user_id")

    )
    @Column(name = "roles" , nullable = false)
    private Set<GlobalRole> roles;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}


