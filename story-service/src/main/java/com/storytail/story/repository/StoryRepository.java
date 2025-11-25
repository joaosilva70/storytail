package com.storytail.story.repository;

import com.storytail.story.model.entity.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoryRepository extends JpaRepository<Story, Long> {

    List<Story> findByUserId(Long userId);

    Optional<Story> findByIdAndUserId(Long id, Long userId);
}