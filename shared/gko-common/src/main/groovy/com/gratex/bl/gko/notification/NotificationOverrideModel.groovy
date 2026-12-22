// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.model.EnumEntity
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * A user's own adjustment of notification profiles. One collection serves every profile type.
 *
 * <p><b>An override only narrows.</b> It can remove states, transitions and fields, restrict the
 * user to a project, mute the profile and choose the author exclusion and the delivery mode. It
 * cannot add anything, so it never enlarges the circle of people the profile function decided to
 * notify (see {@link NotificationOverrides}). There is therefore no {@code add...} field.</p>
 *
 * <p>The owner is the logged in user. The {@code subject} field is set by the server and cannot be
 * supplied by the client, the same pattern as the user interface settings. Only the user type
 * {@code USER} is allowed in this version.</p>
 *
 * <p>An override is tied to the profile it was made for, either one profile ({@code profile} set)
 * or a whole profile type ({@code profile} empty), and to the {@code major} version of the profile it
 * was made for. When the profile's major version changes, the override is ignored (see
 * {@link NotificationEffectiveProfile#isOutdated}).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationOverrideModel extends EntityModel {

    /** Configuration key of the override repository. */
    static final String KEY = 'notificationOverride'

    /** The only subject type supported in this version. */
    static final String USER = 'USER'

    @Autowired
    EnumEntity enumEntity

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired @Lazy
    NotificationProfileTypeRegistry notificationProfileTypeRegistry

    @Autowired @Lazy
    NotificationProfiles notificationProfiles

    @Override
    def init() {
        from(enumEntity.model, object([
                subjectType      : string().required().defaultValue(USER).enumValues([USER])
                        .name('Subject type').description('Whom the override belongs to. Only USER is supported.'),
                subject          : string().ref(userInfoRepository).calculated()
                        .name('Subject').description('The user the override belongs to. Set by the server to the logged in user.'),
                profileType      : string().required()
                        .name('Profile type').description('Profile repository key of the profile type the override is for, e.g. notificationProfileTask.'),
                profile          : string()
                        .name('Profile').description('Code of one profile. Empty: the override applies to every profile of the type.'),
                profileMajor     : int32()
                        .name('Profile major version').description('Major version of the profile the override was made for. Set by the server.'),
                removeStates     : array(string())
                        .name('Removed states').description('States the user does not want to be notified about.'),
                removeTransitions: array(string())
                        .name('Removed transitions').description('Transitions the user does not want to be notified about.'),
                removeFields     : array(string())
                        .name('Removed fields').description('Fields whose change the user does not want to be notified about.'),
                project          : string()
                        .name('Project').description('Restricts the notification to documents of this project. Empty: every project.'),
                includeSubProjects: bool().defaultValue(false)
                        .name('Include sub projects').description('Also documents of the projects below the chosen one.'),
                excludeAuthor    : bool()
                        .name('Exclude author').description('Overrides the profile: do not notify me about my own changes. Empty: follow the profile.'),
                delivery         : string().defaultValue(NotificationEffectiveProfile.INHERIT)
                        .enumValues([NotificationEffectiveProfile.INHERIT, NotificationEffectiveProfile.IMMEDIATE, NotificationEffectiveProfile.DAILY_DIGEST])
                        .name('Delivery').description('Immediately, once a day, or as the profile says.'),
                muted            : bool().defaultValue(false)
                        .name('Muted').description('Receive nothing from this profile or profile type.'),
        ]).name('Notification Override')
                .description('A user narrows what they receive from a notification profile'))
                .json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    if (!map.get('code')) {
                        map.put('code', 'NOV-' + UUID.randomUUID().toString().replace('-', '').substring(0, 16).toUpperCase())
                    }
                })
                .initRule('setSubject', ctx -> assignSubject(ctx))
                .saveRule('enforceSubject', ctx -> assignSubject(ctx))
                .saveRule('releaseNotificationOverrides', ctx -> notificationProfiles.invalidateOverrides())
                .inputValidation('checkOverride', ctx -> {
                    Map entity = (Map) ctx.entity
                    List<String> problems = NotificationOverrideValidation.validate(entity, notificationProfileTypeRegistry.classTypesByKey())
                    if (problems.isEmpty()) {
                        // the user may only remove what the administrator allowed in the profile(s)
                        Collection<Map> profiles = notificationProfiles.profilesFor(
                                NotificationSupport.stringValue(entity.get('profileType')),
                                NotificationSupport.stringValue(entity.get('profile')))
                        problems.addAll(NotificationAllowedSet.validateSubset(profiles, entity))
                    }
                    problems.each { String problem -> ctx.error(problem) }
                })
    }

    /** The owner of an override is always the logged in user; the client cannot choose it. */
    private static void assignSubject(com.gratex.bl.interfaces.EntityContext ctx) {
        String currentUser = ctx.transactionContext.currentUser
        if (currentUser != null) {
            ((Map) ctx.entity).put('subject', currentUser)
        }
    }
}
