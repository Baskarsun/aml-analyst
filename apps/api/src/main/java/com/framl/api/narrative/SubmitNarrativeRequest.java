package com.framl.api.narrative;

import lombok.Data;

@Data
public class SubmitNarrativeRequest {
    private String alertId;
    private String finalText;
}
