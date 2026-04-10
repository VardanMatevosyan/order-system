package com.example.ordering.util;

import com.fasterxml.uuid.Generators;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UuidGenerator {

    public static String generate7() {
        return generateAsUuidV7().toString();
    }

    private static UUID generateAsUuidV7() {
        var generator = Generators.timeBasedEpochGenerator();
        return generator.generate();
    }

}
