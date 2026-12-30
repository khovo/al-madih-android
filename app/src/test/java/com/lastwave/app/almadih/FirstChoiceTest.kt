package com.lastwave.app.almadih

import com.google.common.truth.Truth.assertThat
import com.lastwave.app.data.local.AppLanguage
import com.lastwave.app.data.support.SupportPromptPolicy
import com.lastwave.app.data.support.SupportPromptState
import org.junit.Test

class FirstChoiceTest {
    @Test fun aNewInstallStartsInEnglishAndAnUpdateKeepsAmharic() {
        assertThat(AppLanguage.firstChoice(updatedInstall = false)).isEqualTo(AppLanguage.ENGLISH)
        assertThat(AppLanguage.firstChoice(updatedInstall = true)).isEqualTo(AppLanguage.AMHARIC)
        assertThat(AppLanguage.fromTag(null)).isEqualTo(AppLanguage.ENGLISH)
        assertThat(AppLanguage.fromTag("am")).isEqualTo(AppLanguage.AMHARIC)
    }

    @Test fun supportCardWaitsForListeningAndStaysAwayAfterOptOut() {
        val policy = SupportPromptPolicy()
        val day = 86_400_000L
        assertThat(policy.canShow(SupportPromptState(), day, 1)).isFalse()
        val listened = SupportPromptState(playbackMs = 10 * 60_000L)
        assertThat(policy.canShow(listened, day, 1)).isTrue()
        assertThat(policy.canShow(listened.copy(lastShownAtMs = day, lastShownEpochDay = 1, todayCount = 1), 2 * day, 2)).isFalse()
        assertThat(policy.canShow(listened.copy(optedOut = true), day, 1)).isFalse()
    }
}
