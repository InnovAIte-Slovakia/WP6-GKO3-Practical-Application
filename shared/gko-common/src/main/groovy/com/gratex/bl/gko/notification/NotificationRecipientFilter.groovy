// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import groovy.transform.CompileStatic

/**
 * Pure filtering of a recipient list after the profile function produced it.
 *
 * <p>Implements the author exclusion setting: by default the author of a change does not get a
 * notification about their own action. The setting {@code excludeAuthor} lives on the profile
 * (default {@code true}) and a user's override may change it for that user. When the event has no
 * author (batch, cron, event processing) nobody is excluded.</p>
 *
 * <p>Recipients are compared as given: both the author and the recipients are user codes, or both
 * are e-mail addresses. A recipient that is an e-mail address is therefore never matched against
 * an author's user code here; resolving codes to addresses happens later, in the collector.
 * Comparison ignores case, because logins and addresses are case-insensitive in practice.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
final class NotificationRecipientFilter {

    /** Profile default when {@code excludeAuthor} is not set. */
    static final boolean EXCLUDE_AUTHOR_DEFAULT = true

    private NotificationRecipientFilter() {
    }

    /**
     * @param profileValue       {@code excludeAuthor} from the profile, {@code null} when unset
     * @param overrideValue      {@code excludeAuthor} from the user's override, {@code null} when unset;
     *                           takes precedence over the profile
     * @return whether the author is to be excluded
     */
    static boolean excludeAuthor(Object profileValue, Object overrideValue) {
        if (overrideValue != null) {
            return asBoolean(overrideValue)
        }
        if (profileValue != null) {
            return asBoolean(profileValue)
        }
        return EXCLUDE_AUTHOR_DEFAULT
    }

    /**
     * Removes empty entries and duplicates (keeping the first occurrence and the original order)
     * and, when requested, the author.
     *
     * @param recipients    recipients as produced by the profile function; may be {@code null}
     * @param author        author of the change, {@code null} when there is none
     * @param excludeAuthor whether the author is to be removed
     * @return a new list; never {@code null}; the input is not modified
     */
    static List<String> apply(Collection<String> recipients, String author, boolean excludeAuthor) {
        List<String> result = new ArrayList<>()
        if (recipients == null) {
            return result
        }
        Set<String> seen = new HashSet<>()
        for (String recipient : recipients) {
            if (recipient == null) {
                continue
            }
            String trimmed = recipient.trim()
            if (trimmed.isEmpty()) {
                continue
            }
            if (excludeAuthor && author != null && sameIgnoringCase(trimmed, author)) {
                continue
            }
            if (seen.add(trimmed.toLowerCase())) {
                result.add(trimmed)
            }
        }
        return result
    }

    private static boolean sameIgnoringCase(String a, String b) {
        return a.trim().equalsIgnoreCase(b.trim())
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value
        }
        return Boolean.parseBoolean(String.valueOf(value))
    }
}
