package com.replayexchange.ordergateway.model;

import quickfix.SessionID;

/**
 * Business session identity connects the configured participant to its FIX connection and default
 * account.
 */
public record GatewaySession(
    int id, String name, SessionID sessionId, String defaultAccount, int heartbeatSeconds) {}
