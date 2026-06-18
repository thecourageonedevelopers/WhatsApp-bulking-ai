package com.covwhatsapp.platform.ai.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ToolExecutionResult {
    private final String toolName;
    private final String result;
    private final boolean success;
}
