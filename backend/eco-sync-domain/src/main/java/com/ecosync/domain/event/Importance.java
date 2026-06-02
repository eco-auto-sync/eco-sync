package com.ecosync.domain.event;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum Importance {
    HIGH, MEDIUM, LOW;

    public Set<Importance> allowedSet() {
        return Arrays.stream(values())
                .filter(i -> i.ordinal() <= this.ordinal())
                .collect(Collectors.toSet());
    }
}
