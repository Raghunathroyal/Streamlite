package com.streamlite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.streamlite.plan.SubscriptionPlan;

public interface SubscriptionPlanRepository
        extends JpaRepository<SubscriptionPlan, Long> {

}

