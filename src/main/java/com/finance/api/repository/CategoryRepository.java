package com.finance.api.repository;

import com.finance.api.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    
    List<Category> findByUserId(UUID userId);
    
    List<Category> findByUserIdAndType(UUID userId, Category.Type type);
    
    Optional<Category> findByIdAndUserId(UUID id, UUID userId);
    
    boolean existsByIdAndUserId(UUID id, UUID userId);
    
    boolean existsByNameAndUserId(String name, UUID userId);
    
    @Query("SELECT COUNT(t) > 0 FROM Transaction t WHERE t.categoryId = :categoryId AND t.userId = :userId")
    boolean hasTransactions(@Param("categoryId") UUID categoryId, @Param("userId") UUID userId);
    
    List<Category> findByUserIdAndIsDefaultTrue(UUID userId);
}