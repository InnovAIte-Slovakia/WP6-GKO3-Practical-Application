// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * Read side of the allowed set for the user interface: which triggers of a profile the current user
 * may switch off or on again, and which of them are on right now.
 *
 * <p>The profile is read on behalf of the system, because a user may see a profile that does not
 * belong to them (the administrator defines the profiles). Only the current user's own override is
 * used, so one user never sees another user's choices. The result contains only items the profile
 * allows; nothing outside the allowed set is ever returned.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationAllowedSetService {

    @Autowired
    NotificationProfiles notificationProfiles

    /**
     * @param profileCode code of the profile the caller wants the allowed set of
     * @param tctx        transaction context of the request, supplies the current user
     * @return the allowed set with the state of each item for the current user, or {@code null} when
     *         the profile does not exist
     */
    Map view(String profileCode, TransactionContext tctx) {
        if (profileCode == null || profileCode.trim().isEmpty()) {
            return null
        }
        Map profile = notificationProfiles.all().find { Map p -> NotificationSupport.stringValue(p.get('code')) == profileCode.trim() }
        if (profile == null) {
            return null
        }
        String profileType = NotificationSupport.stringValue(profile.get(NotificationProfiles.PROFILE_KEY_PROPERTY))
        String user = tctx?.currentUser

        Map override = null
        if (user != null) {
            Map<String, Collection<Map>> byUser = notificationProfiles.overridesOf([user], profileType)
            Collection<Map> own = byUser.get(user)
            override = own == null ? null : NotificationEffectiveProfile.choose(profile, own)
        }

        boolean outdated = override != null && NotificationEffectiveProfile.isOutdated(profile, override)
        List<Map> items = new ArrayList<>()
        for (NotificationAllowedSet.Item item : NotificationAllowedSet.items(profile, outdated ? null : override)) {
            Map row = new LinkedHashMap<String, Object>()
            row.put('kind', item.kind)
            row.put('code', item.code)
            row.put('enabled', item.enabled)
            items.add(row)
        }

        Map result = new LinkedHashMap<String, Object>()
        result.put('profile', profileCode.trim())
        result.put('profileType', profileType)
        result.put('items', items)
        result.put('overrideCode', outdated || override == null ? null : NotificationSupport.stringValue(override.get('code')))
        result.put('ignoredBecause', outdated ? 'outdated' : null)
        result.put('muted', override != null && NotificationEffectiveProfile.asBooleanValue(override.get('muted')))
        return result
    }
}
