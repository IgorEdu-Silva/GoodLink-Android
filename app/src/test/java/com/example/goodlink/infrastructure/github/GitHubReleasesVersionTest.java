package com.example.goodlink.infrastructure.github;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** CFG-19: comparação da tag da release com a versão instalada. */
public class GitHubReleasesVersionTest {

    @Test public void tagMaiorEhNova() {
        assertTrue(GitHubReleases.isNewer("v1.6", "1.5"));
        assertTrue(GitHubReleases.isNewer("v2.0", "1.5"));
        assertTrue(GitHubReleases.isNewer("1.5.1", "1.5"));
        assertTrue(GitHubReleases.isNewer("v1.10", "1.9"));
    }

    @Test public void tagIgualOuMenorNaoEhNova() {
        assertFalse(GitHubReleases.isNewer("v1.0", "1.5"));
        assertFalse(GitHubReleases.isNewer("v1.5", "1.5"));
        assertFalse(GitHubReleases.isNewer("1.5.0", "1.5"));
    }

    @Test public void tagInvalidaNaoEhNova() {
        assertFalse(GitHubReleases.isNewer("", "1.5"));
        assertFalse(GitHubReleases.isNewer(null, "1.5"));
    }
}
