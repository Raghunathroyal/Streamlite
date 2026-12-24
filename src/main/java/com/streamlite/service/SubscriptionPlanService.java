package com.streamlite.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.streamlite.plan.SubscriptionPlan;
import com.streamlite.repository.SubscriptionPlanRepository;

@Service
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;

    public SubscriptionPlanService(SubscriptionPlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public List<SubscriptionPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public SubscriptionPlan createPlan(SubscriptionPlan plan) {
        return planRepository.save(plan);
    }
}


