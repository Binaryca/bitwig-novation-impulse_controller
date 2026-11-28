package net.tlipinski.bitwig.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PreferencesTest {

    @Test
    void noteInputIsTheSafeDefault() {
        assertEquals(-1, Preferences.targetIndex("note input"));
        assertEquals(-1, Preferences.targetIndex("unknown"));
    }

    @Test
    void cursorParameterNamesMapToZeroBasedIndices() {
        assertEquals(0, Preferences.targetIndex("cursor parameter 1"));
        assertEquals(7, Preferences.targetIndex("cursor parameter 8"));
    }

    @Test
    void invalidCursorParameterNamesFallBackToNoteInput() {
        assertEquals(-1, Preferences.targetIndex("cursor parameter 0"));
        assertEquals(-1, Preferences.targetIndex("cursor parameter 9"));
        assertEquals(-1, Preferences.targetIndex("cursor parameter x"));
    }
}
