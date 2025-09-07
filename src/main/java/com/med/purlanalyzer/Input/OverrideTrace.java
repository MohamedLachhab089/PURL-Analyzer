package com.med.purlanalyzer.Input;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OverrideTrace {
    @Builder.Default
    private List<String> traceEntries = new ArrayList<>();
}
