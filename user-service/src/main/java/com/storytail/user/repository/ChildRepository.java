package com.storytail.user.repository;

import com.storytail.user.model.entity.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChildRepository extends JpaRepository<Child, Long> {

    List<Child> findByUserId(Long userId);

    Optional<Child> findByUserIdAndId(Long userId, Long childId);

    Long countByUserId(Long userId);

    boolean existsByUserIdAndId(Long userId, Long childId);
}