package com.example.goodlink.core.domain.settings;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Tamanho de fonte do app sempre dentro dos limites (Aparência). */
public class FontSizePolicyTest {

    @Test
    public void limitaAoMinimoEAoMaximo() {
        assertEquals(FontSizeLimits.MIN_SP, FontSizePolicy.clamp(1f), 0f);
        assertEquals(FontSizeLimits.MAX_SP, FontSizePolicy.clamp(99f), 0f);
        assertEquals(16f, FontSizePolicy.clamp(16f), 0f);
    }
}
