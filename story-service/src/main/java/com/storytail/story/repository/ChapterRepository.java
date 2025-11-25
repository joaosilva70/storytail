package com.storytail.story.repository;

import com.storytail.story.model.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findByStoryIdOrderByNumeroAsc(Long storyId);

    Optional<Chapter> findByStoryIdAndNumero(Long storyId, Integer numero);

    long countByStoryId(Long storyId);
}