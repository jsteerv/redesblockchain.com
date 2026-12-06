package com.redesblockchain.modules.savings.infrastructure;

import com.redesblockchain.modules.savings.domain.PlanAhorro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanAhorroRepository extends JpaRepository<PlanAhorro, Long> {

    /** Planes del mas reciente al mas antiguo. */
    List<PlanAhorro> findAllByOrderByCreatedAtDescIdDesc();
}
