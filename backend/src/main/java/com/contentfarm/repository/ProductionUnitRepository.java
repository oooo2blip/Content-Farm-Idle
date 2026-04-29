package com.contentfarm.repository;

import com.contentfarm.entity.ProductionUnit;
import com.contentfarm.entity.ProductionUnit.UnitType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionUnitRepository extends JpaRepository<ProductionUnit, Long> {
    Optional<ProductionUnit> findByType(UnitType type);
}
