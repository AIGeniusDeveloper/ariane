package com.ariane.domain.port;

import com.ariane.domain.ArianeState;

public interface ArianeObserver {
    void onStepCompleted(String nodeName, ArianeState state);

    void onLogicViolation(String ruleName, String detail);

    void onAnchorSuccess(String txHash);
}
