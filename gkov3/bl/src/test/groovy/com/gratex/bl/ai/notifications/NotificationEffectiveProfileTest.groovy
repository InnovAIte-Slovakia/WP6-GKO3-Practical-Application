// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEffectiveProfile
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Tests of the effective settings a user gets from a profile after their override is applied.
 * An override only narrows: it removes triggers, restricts to a project, mutes, and switches
 * author exclusion and delivery. It never adds anything.
 */
@CompileStatic
class NotificationEffectiveProfileTest {

    private static final Map PROFILE = [
            code: 'NPR-TSK-1', states: ['testing', 'approved'], transitions: ['wf-a-b'], fields: ['TSK.taskPriority', 'TSK.name'],
            excludeAuthor: true, version: [major: 2, minor: 0],
    ] as Map

    private static Map override(Map values) {
        return ([code: 'NOV-1', subjectType: 'USER', subject: 'jano', profileType: 'TSK'] + values) as Map
    }

    private static NotificationEffectiveProfile.Result apply(Collection<Map> overrides, List<String> projects = ['ROOT', 'CHILD']) {
        return NotificationEffectiveProfile.apply(PROFILE, overrides, projects)
    }

    // ---- no override -----------------------------------------------------

    @Test
    void withoutAnOverrideTheProfileApplies() {
        NotificationEffectiveProfile.Result result = apply(null)

        assertTrue(result.receives())
        assertEquals(['testing', 'approved'], result.states)
        assertEquals(['wf-a-b'], result.transitions)
        assertEquals(['TSK.taskPriority', 'TSK.name'], result.fields)
        assertNull(result.overrideCode)
        assertEquals('IMMEDIATE', result.delivery)
    }

    @Test
    void emptyOverrideListBehavesLikeNone() {
        assertEquals(['testing', 'approved'], apply([]).states)
    }

    // ---- narrowing --------------------------------------------------------

    @Test
    void removedStatesAreDroppedAndTheOthersKept() {
        NotificationEffectiveProfile.Result result = apply([override([removeStates: ['testing']])])

        assertEquals(['approved'], result.states)
        assertEquals('NOV-1', result.overrideCode)
    }

    @Test
    void removedTransitionsAndFieldsAreDropped() {
        NotificationEffectiveProfile.Result result = apply([override([
                removeTransitions: ['wf-a-b'], removeFields: ['TSK.name']])])

        assertTrue(result.transitions.isEmpty())
        assertEquals(['TSK.taskPriority'], result.fields)
    }

    @Test
    void removingSomethingTheProfileDoesNotHaveIsHarmless() {
        NotificationEffectiveProfile.Result result = apply([override([removeStates: ['nothing']])])

        assertEquals(['testing', 'approved'], result.states)
    }

    @Test
    void overrideCannotAddATrigger() {
        // the model has no add fields; even if such a key is present it is not read
        NotificationEffectiveProfile.Result result = apply([override([addStates: ['analysis'], states: ['analysis']])])

        assertEquals(['testing', 'approved'], result.states)
    }

    @Test
    void profileRecordIsNotModified() {
        apply([override([removeStates: ['testing']])])

        assertEquals(['testing', 'approved'], PROFILE.get('states'))
    }

    // ---- mute -------------------------------------------------------------------

    @Test
    void mutedUserReceivesNothing() {
        NotificationEffectiveProfile.Result result = apply([override([muted: true])])

        assertFalse(result.receives())
        assertTrue(result.muted)
    }

    @Test
    void notMutedByDefault() {
        assertTrue(apply([override([removeStates: ['testing']])]).receives())
    }

    // ---- author exclusion and delivery ---------------------------------------------

    @Test
    void overrideMayTurnTheAuthorExclusionOff() {
        assertFalse(apply([override([excludeAuthor: false])]).excludeAuthor)
    }

    @Test
    void authorExclusionFollowsTheProfileWhenTheOverrideIsSilent() {
        assertTrue(apply([override([removeStates: ['testing']])]).excludeAuthor)
    }

    @Test
    void deliveryFromTheOverrideIsUsed() {
        assertEquals('DAILY_DIGEST', apply([override([delivery: 'DAILY_DIGEST'])]).delivery)
    }

    @Test
    void inheritDeliveryMeansImmediate() {
        assertEquals('IMMEDIATE', apply([override([delivery: 'INHERIT'])]).delivery)
    }

    // ---- project ------------------------------------------------------------------------

    @Test
    void projectRestrictionMatchesTheDocumentsOwnProject() {
        assertTrue(apply([override([project: 'CHILD'])]).receives())
    }

    @Test
    void projectRestrictionExcludesAnotherProject() {
        NotificationEffectiveProfile.Result result = apply([override([project: 'OTHER'])])

        assertFalse(result.receives())
        assertTrue(result.outsideProject)
    }

    @Test
    void parentProjectDoesNotMatchWithoutIncludeSubProjects() {
        assertFalse(apply([override([project: 'ROOT'])]).receives())
    }

    @Test
    void parentProjectMatchesWithIncludeSubProjects() {
        assertTrue(apply([override([project: 'ROOT', includeSubProjects: true])]).receives())
    }

    @Test
    void documentWithoutProjectsNeverMatchesAProjectRestriction() {
        assertFalse(apply([override([project: 'ROOT', includeSubProjects: true])], []).receives())
    }

    @Test
    void noProjectRestrictionMatchesEveryProject() {
        assertTrue(apply([override([removeStates: ['testing']])], ['ANY']).receives())
    }

    // ---- specific beats general --------------------------------------------------------------

    @Test
    void specificOverrideBeatsTheGeneralOne() {
        Map general = override([code: 'NOV-1', removeStates: ['testing']])
        Map specific = override([code: 'NOV-2', profile: 'NPR-TSK-1', removeStates: ['approved']])

        NotificationEffectiveProfile.Result result = apply([general, specific])

        assertEquals('NOV-2', result.overrideCode)
        assertEquals(['testing'], result.states)
    }

    @Test
    void generalOverrideIsUsedWhenNoSpecificOneExists() {
        Map general = override([code: 'NOV-1', removeStates: ['testing']])
        Map other = override([code: 'NOV-2', profile: 'NPR-TSK-OTHER', removeStates: ['approved']])

        NotificationEffectiveProfile.Result result = apply([general, other])

        assertEquals('NOV-1', result.overrideCode)
    }

    @Test
    void blankProfileMeansTheOverrideIsGeneral() {
        // a client may send an empty string instead of leaving the field out
        NotificationEffectiveProfile.Result result = apply([override([profile: '  ', removeStates: ['testing']])])

        assertEquals('NOV-1', result.overrideCode)
        assertEquals(['approved'], result.states)
    }

    @Test
    void blankProjectIsNoRestriction() {
        assertTrue(apply([override([project: '   ', removeStates: ['testing']])], ['ANY']).receives())
    }

    @Test
    void overrideOfAnotherProfileIsNotUsed() {
        Map other = override([profile: 'NPR-TSK-OTHER', removeStates: ['approved']])

        NotificationEffectiveProfile.Result result = apply([other])

        assertNull(result.overrideCode)
        assertEquals(['testing', 'approved'], result.states)
    }

    @Test
    void choiceAmongEqualOverridesIsRepeatable() {
        Map b = override([code: 'NOV-B', removeStates: ['approved']])
        Map a = override([code: 'NOV-A', removeStates: ['testing']])

        assertEquals('NOV-A', apply([b, a]).overrideCode)
        assertEquals('NOV-A', apply([a, b]).overrideCode)
    }

    // ---- versions ----------------------------------------------------------------------------------

    @Test
    void overrideMadeForTheCurrentMajorApplies() {
        assertEquals(['approved'], apply([override([removeStates: ['testing'], profileMajor: 2])]).states)
    }

    @Test
    void overrideMadeForAnotherMajorIsIgnored() {
        NotificationEffectiveProfile.Result result = apply([override([removeStates: ['testing'], profileMajor: 1])])

        assertEquals(['testing', 'approved'], result.states, 'the user gets the profile as it is')
        assertEquals('outdated', result.ignoredBecause)
        assertNull(result.overrideCode)
    }

    @Test
    void mutedStaysInForceEvenWhenTheOverrideIsOutdated() {
        // a change of the profile must never switch notifications on again by surprise
        NotificationEffectiveProfile.Result result = apply([override([muted: true, profileMajor: 1])])

        assertFalse(result.receives())
        assertEquals('outdated', result.ignoredBecause)
    }

    @Test
    void outdatedOverrideDoesNotRestrictToAProject() {
        NotificationEffectiveProfile.Result result = apply([override([project: 'OTHER', profileMajor: 1])])

        assertTrue(result.receives())
    }

    @Test
    void overrideWithoutARecordedVersionIsTreatedAsCurrent() {
        assertEquals(['approved'], apply([override([removeStates: ['testing']])]).states)
    }

    @Test
    void profileWithoutAVersionIsMajorOne() {
        assertEquals(1, NotificationEffectiveProfile.major([code: 'x'] as Map))
        assertEquals(2, NotificationEffectiveProfile.major(PROFILE))
    }

    @Test
    void majorGivenAsTextIsUnderstood() {
        Map profile = [code: 'NPR-TSK-1', states: ['a'], version: [major: '3']] as Map
        Map made = override([removeStates: ['a'], profileMajor: '3'])

        assertTrue(NotificationEffectiveProfile.apply(profile, [made], []).states.isEmpty())
        assertFalse(NotificationEffectiveProfile.isOutdated(profile, made))
    }

    @Test
    void unparsableVersionCountsAsOutdated() {
        assertTrue(NotificationEffectiveProfile.isOutdated(PROFILE, override([profileMajor: 'two'])))
    }
}
