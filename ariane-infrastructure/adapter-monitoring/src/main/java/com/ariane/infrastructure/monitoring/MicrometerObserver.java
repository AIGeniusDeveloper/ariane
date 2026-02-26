package com.ariane.infrastructure.monitoring;

import com.ariane.domain.ArianeState;
import com.ariane.domain.port.ArianeObserver;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MicrometerObserver implements ArianeObserver {

    private final Counter retryCounter;
    private final Counter stepCounter;
    private final Counter logicViolations;
    private final Counter anchorSuccess;

    public MicrometerObserver(MeterRegistry registry) {
        this.retryCounter = Counter.builder("ariane.workflow.retry.total")
                .description("Total number of retries in the workflow")
                .register(registry);
        this.stepCounter = Counter.builder("ariane.workflow.step.completed")
                .description("Total number of completed nodes")
                .register(registry);
        this.logicViolations = Counter.builder("ariane.logic.violations.total")
                .description("Total number of semantic logic violations")
                .register(registry);
        this.anchorSuccess = Counter.builder("ariane.blockchain.anchor.success")
                .description("Total number of successful blockchain notarizations")
                .register(registry);
    }

    @Override
    public void onStepCompleted(String nodeName, ArianeState state) {
        stepCounter.increment();
        System.out.println("[MONITORING] Step completed: " + nodeName);
    }

    @Override
    public void onLogicViolation(String ruleName, String detail) {
        logicViolations.increment();
        System.out.println("[MONITORING] Logic violation: " + ruleName + " - " + detail);
    }

    @Override
    public void onAnchorSuccess(String txHash) {
        anchorSuccess.increment();
        System.out.println("[MONITORING] Anchor success: " + txHash);
    }
}
