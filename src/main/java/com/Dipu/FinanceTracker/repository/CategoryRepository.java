package com.Dipu.FinanceTracker.repository;

import com.Dipu.FinanceTracker.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    List<CategoryEntity> findByProfileId(Long profileId);

    Optional<CategoryEntity> findByIdAndProfile_Id(Long id, Long profileId);

    List<CategoryEntity> findByTypeAndProfile_Id(String type, Long profileId);

    boolean existsByNameAndProfileId(String name, Long profileId);
}
