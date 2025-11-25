package com.storytail.user.model.entity;

import com.storytail.user.model.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "children")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Child {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "special_needs", nullable = false, length = 20)
    private SpecialNeeds specialNeeds;

    // Conditional fields
    @Enumerated(EnumType.STRING)
    @Column(name = "adhd_type", length = 40)
    private ADHDType adhdType;

    @Enumerated(EnumType.STRING)
    @Column(name = "asd_level", length = 10)
    private ASDLevel asdLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "dyslexia_level", length = 20)
    private DyslexiaLevel dyslexiaLevel;

    @Column(name = "desired_lesson", nullable = false, length = 500)
    private String desiredLesson;

    @Column(name = "special_interests", length = 500)
    private String specialInterests;

    @Enumerated(EnumType.STRING)
    @Column(name = "story_style", nullable = false, length = 20)
    private StoryStyle storyStyle;

    @Enumerated(EnumType.STRING)
    @Column(name = "reading_device", nullable = false, length = 20)
    private ReadingDevice readingDevice;

    @Column(name = "photo_url", nullable = false, length = 500)
    private String photoUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}