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
 * Notification profile of tasks (class type {@code TSK}).
 *
 * <p>This model is also the template for the other typed profile models: the first part declares
 * the fields of the profile, the second part holds the three developer written functions.</p>
 *
 * <p>The recipients of a task notification are the static recipients entered in the user interface,
 * plus the members of the task's projects holding one of the project roles of
 * {@link #RECIPIENT_ROLES}, plus the users assigned directly to the task. Membership is inherited
 * downwards, so the members of every parent project are included.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class TaskNotificationProfileModel extends EntityModel implements NotificationProfileType, NotificationProfileDefaults, ProjectMembersRecipients {

    /** Configuration key of the profile repository; names the bean {@code notificationProfileTaskRepository}. */
    static final String PROFILE_KEY = 'notificationProfileTask'

    /** Code type used in generated profile codes: {@code NPR-TSK-...}. */
    static final String TYPE_CODE = 'TSK'

    /**
     * Project roles whose members are notified. {@code supervisor} and {@code salesUser} are SLA
     * flags and do not apply to tasks.
     */
    static final List<String> RECIPIENT_ROLES = [
            UserProjectSecurity.ADMIN, UserProjectSecurity.APPROVER, UserProjectSecurity.TESTER,
            UserProjectSecurity.SOLVER, UserProjectSecurity.ANALYST,
    ]

    /** Task fields that hold a user assigned directly to the task. */
    static final List<String> ASSIGNEE_FIELDS = ['approver', 'tester', 'solver', 'analyst']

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
        from(baseNotificationProfileInterface.model, object([
                recipientRoles: array(string())
                        .name('Recipient roles')
                        .description('Notify only the project members and the users assigned to the task in these roles. Empty: all roles.'),
        ])
                .name('Task Notification Profile')
                .description('Selects which workflow transitions and field changes of tasks produce a notification'))
                .json(false)
                .initRule('generateId', ctx -> NotificationProfileSupport.initCode(ctx, TYPE_CODE))
                                .inputValidation('checkTriggers', ctx ->
                        NotificationProfileSupport.validateOnSave(ctx, classTypes, notificationTransitionsRepository, notificationFieldsRepository))
                .inputValidation('checkRecipientRoles', ctx ->
                        TaskRecipientSelection.validate((Map) ctx.entity, RECIPIENT_ROLES).each { String problem -> ctx.error(problem) })
                .saveRule('releaseNotificationProfiles', ctx -> notificationProfiles.invalidate())
    }

    // ------------------------------------------------------------------
    // NotificationProfileType
    // ------------------------------------------------------------------

    @Override
    String getProfileKey() {
        return PROFILE_KEY
    }

    @Override
    Set<String> getClassTypes() {
        return ['TSK'] as Set
    }

    /**
     * The default {@code condition} (accept everything) is kept on purpose: a task profile reacts
     * to whatever its triggers select. A condition is written here when a profile must react only
     * under an extra circumstance, for example:
     * <pre>
     *   boolean condition(NotificationEvent event, Map profile) {
     *       return event.changedTo('taskPriority', ['critical'])
     *   }
     * </pre>
     * That would apply to every profile of this type, so it is not enabled by default.
     */

    /**
     * Static recipients, plus the members of the task's projects with a notified role, plus the
     * users assigned directly to the task. The assigned users are added even when they are no
     * longer project members, so a notification does not miss the person the task is assigned to.
     */
    @Override
    Collection<String> recipients(NotificationEvent event, Map profile, Collection<String> staticRecipients) {
        LinkedHashSet<String> result = new LinkedHashSet<>(staticRecipients)
        result.addAll(projectMembers(event.projectCodes, TaskRecipientSelection.projectRoles(profile, RECIPIENT_ROLES)))
        for (String field : TaskRecipientSelection.assigneeFields(profile, ASSIGNEE_FIELDS)) {
            Object assignee = event.entity.get(field)
            if (assignee != null && !String.valueOf(assignee).trim().isEmpty()) {
                result.add(String.valueOf(assignee))
            }
        }
        return new ArrayList<String>(result)
    }
}
