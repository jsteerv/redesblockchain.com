package com.redesblockchain.modules.savings.infrastructure;

import com.redesblockchain.modules.savings.domain.MovimientoPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoPlanRepository extends JpaRepository<MovimientoPlan, Long> {

    /** Extracto de un plan en orden cronologico (idx_movement_plan). */
    List<MovimientoPlan> findByPlanIdOrderByCreatedAtAscIdAsc(Long planId);
}
