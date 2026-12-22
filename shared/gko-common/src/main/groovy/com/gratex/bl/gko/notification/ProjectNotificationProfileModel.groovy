// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Notification profile of projects (class type {@code PRJ}). A project is not a part of a task
 * family, so it has its own model composed directly from {@link BaseNotificationProfileInterface}.
 *
 * <p>The recipients are the static recipients plus the members of the project and of its parent
 * projects holding a role of {@link #RECIPIENT_ROLES}. For a project {@code projectCodes} contains
 * its own code, so its own members are included.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class ProjectNotificationProfileModel extends EntityModel implements NotificationProfileType, NotificationProfileDefaults, ProjectMembersRecipients {

    /** Configuration key of the profile repository; names the bean {@code notificationProfileProjectRepository}. */
    static final String PROFILE_KEY = 'notificationProfileProject'

    /** Code type used in generated profile codes: {@code NPR-PRJ-...}. */
    static final String TYPE_CODE = 'PRJ'

    /** Project roles whose members are notified about a project. */
    static final List<String> RECIPIENT_ROLES = [UserProjectSecurity.ADMIN, UserProjectSecurity.APPROVER]

    @Autowired
    BaseNotificationProfileInterface baseNotificationProfileInterface

    @Autowired @Lazy
    EntityRepository projectMemberRepository

    @Autowired @Lazy
    NotificationProfiles notificationProfiles

    /** Code tables used to validate a profile on save; absent in an application that does not define them. */
    @Autowired(required = false) @Lazy
    EntityRepository notificationTransitionsRepository

    @Autowired(required = false) @Lazy
    EntityRepository notificationFieldsRepository

    @Override
    EntityRepository getProjectMemberRepository() {
        return projectMemberRepository
    }

    @Override
    def init() {
        from(baseNotificationProfileInterface.model, object([:])
                .name('Project Notification Profile')
                .description('Selects which workflow transitions and field changes of projects produce a notification'))
                .json(false)
                .initRule('generateId', ctx -> NotificationProfileSupport.initCode(ctx, TYPE_CODE))
                                .inputValidation('checkTriggers', ctx ->
                        NotificationProfileSupport.validateOnSave(ctx, classTypes, notificationTransitionsRepository, notificationFieldsRepository))
                .saveRule('releaseNotificationProfiles', ctx -> notificationProfiles.invalidate())
    }

    @Override
    String getProfileKey() {
        return PROFILE_KEY
    }

    @Override
    Set<String> getClassTypes() {
        return ['PRJ'] as Set
    }

    @Override
    Collection<String> recipients(NotificationEvent event, Map profile, Collection<String> staticRecipients) {
        LinkedHashSet<String> result = new LinkedHashSet<>(staticRecipients)
        result.addAll(projectMembers(event.projectCodes, RECIPIENT_ROLES))
        return new ArrayList<String>(result)
    }
}
