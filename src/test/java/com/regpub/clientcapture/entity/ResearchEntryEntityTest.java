package com.regpub.clientcapture.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ResearchEntry Entity Unit Tests")
class ResearchEntryEntityTest {

    @Nested
    @DisplayName("replaceContacts()")
    class ReplaceContactsTests {

        @Test
        @DisplayName("Should replace contacts and set back-reference")
        void replaceContacts_shouldSetBackReference() {
            ResearchEntry entry = new ResearchEntry();

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("CEO");
            c1.setContactName("John");
            c1.setEmailId("john@test.com");

            entry.replaceContacts(new ArrayList<>(List.of(c1)));

            assertEquals(1, entry.getContacts().size());
            assertSame(entry, entry.getContacts().get(0).getResearchEntry());
        }

        @Test
        @DisplayName("Should skip blank contacts")
        void replaceContacts_shouldSkipBlank() {
            ResearchEntry entry = new ResearchEntry();

            ResearchContact blank = new ResearchContact();
            // All fields null/empty

            ResearchContact valid = new ResearchContact();
            valid.setDesignation("VP");
            valid.setContactName("Jane");
            valid.setEmailId("jane@test.com");

            entry.replaceContacts(new ArrayList<>(List.of(blank, valid)));

            assertEquals(1, entry.getContacts().size());
            assertEquals("Jane", entry.getContacts().get(0).getContactName());
        }

        @Test
        @DisplayName("Should clear existing contacts on replace")
        void replaceContacts_shouldClearExisting() {
            ResearchEntry entry = new ResearchEntry();

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("CEO");
            c1.setContactName("Old");
            c1.setEmailId("old@test.com");
            entry.replaceContacts(new ArrayList<>(List.of(c1)));

            ResearchContact c2 = new ResearchContact();
            c2.setDesignation("CTO");
            c2.setContactName("New");
            c2.setEmailId("new@test.com");
            entry.replaceContacts(new ArrayList<>(List.of(c2)));

            assertEquals(1, entry.getContacts().size());
            assertEquals("New", entry.getContacts().get(0).getContactName());
        }

        @Test
        @DisplayName("Should handle null contacts list")
        void replaceContacts_shouldHandleNull() {
            ResearchEntry entry = new ResearchEntry();
            entry.replaceContacts(null);

            assertNotNull(entry.getContacts());
            assertTrue(entry.getContacts().isEmpty());
        }
    }

    @Nested
    @DisplayName("syncLegacyContactFields()")
    class SyncLegacyFieldsTests {

        @Test
        @DisplayName("Should sync first contact to legacy fields")
        void syncLegacy_shouldCopyFirstContact() {
            ResearchEntry entry = new ResearchEntry();

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("Director");
            c1.setContactName("Alice");
            c1.setEmailId("alice@test.com");
            c1.setPhoneNo("+123");

            entry.replaceContacts(new ArrayList<>(List.of(c1)));
            entry.syncLegacyContactFields();

            assertEquals("alice@test.com", entry.getEmailId());
            assertEquals("+123", entry.getPhoneNo());
        }

        @Test
        @DisplayName("Should clear legacy fields when no contacts")
        void syncLegacy_shouldClearWhenEmpty() {
            ResearchEntry entry = new ResearchEntry();
            entry.setEmailId("old@test.com");
            entry.setPhoneNo("+000");

            entry.replaceContacts(new ArrayList<>());
            entry.syncLegacyContactFields();

            assertNull(entry.getEmailId());
            assertNull(entry.getPhoneNo());
        }
    }
}
