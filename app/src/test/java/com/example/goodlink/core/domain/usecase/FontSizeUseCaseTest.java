package com.example.goodlink.core.domain.usecase;

import static org.junit.Assert.assertEquals;

import com.example.goodlink.core.domain.settings.FontSettingsGateway;

import org.junit.Test;

/** Tamanho da fonte do app (A7): grava e lê sempre dentro dos limites (12 a 22). */
public class FontSizeUseCaseTest {

    private static final class FakeGateway implements FontSettingsGateway {
        float stored;
        @Override public float getFontSize() { return stored; }
        @Override public void setFontSize(float fontSize) { stored = fontSize; }
    }

    @Test
    public void gravaDentroDosLimites() {
        FakeGateway g = new FakeGateway();
        SetFontSizeUseCase set = new SetFontSizeUseCase(g);
        set.execute(16f);
        assertEquals(16f, g.stored, 0f);
        set.execute(40f);
        assertEquals(22f, g.stored, 0f);
        set.execute(5f);
        assertEquals(12f, g.stored, 0f);
    }

    @Test
    public void leValorAntigoForaDosLimitesJaAjustado() {
        FakeGateway g = new FakeGateway();
        g.stored = 30f;
        assertEquals(22f, new GetFontSizeUseCase(g).execute(), 0f);
        g.stored = 14f;
        assertEquals(14f, new GetFontSizeUseCase(g).execute(), 0f);
    }
}
