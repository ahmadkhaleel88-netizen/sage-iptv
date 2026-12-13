package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CacheLanguagesTest {
    @Test fun sameChoiceMissesNothing() = assertFalse(LoadLogic.cacheMissesLanguages(setOf("de", "fr"), setOf("de", "fr")))

    @Test fun moreHiddenNowIsFilteredWhileReading() = assertFalse(LoadLogic.cacheMissesLanguages(setOf("de"), setOf("de", "fr")))

    @Test fun languageShownAgainIsMissingUntilTheFullLoad() = assertTrue(LoadLogic.cacheMissesLanguages(setOf("de", "fr"), setOf("de")))

    @Test fun oldCacheWithoutRecordCountsAsComplete() = assertFalse(LoadLogic.cacheMissesLanguages(null, setOf("de")))
}
