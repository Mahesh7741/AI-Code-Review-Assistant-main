package com.aicodereviewer.dao.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "repositories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Repository {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String fullName;

    @Column(nullable = false)
    private String owner;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Boolean webhookRegistered;

    private Long webhookId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime registeredAt;
}
