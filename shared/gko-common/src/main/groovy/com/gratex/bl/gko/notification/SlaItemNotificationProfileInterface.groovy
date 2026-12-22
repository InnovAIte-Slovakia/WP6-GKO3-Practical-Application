// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.notification

import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Common part of the notification profiles of the four SLA item types: issue ({@code ISU}), bug
 * ({@code SBUG}), change request ({@code SCHR}) and support request ({@code SSUP}).
 *
 * <p>It is abstract: each of the four concrete models only names its class type, its profile key
 * and its code type, and inherits the fields and the default functions from here. Methods are
 * shared by inheritance because {@code from(...)} composes only the data model, not the methods.</p>
 *
 * <p>The recipients are the static recipients, plus the members of the item's projects holding a
 * role of {@link #RECIPIENT_ROLES}, plus the users assigned to the item. These defaults are meant
 * to be refined by the developer in the concrete model.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
abstract class SlaItemNotificationProfileInterface extends EntityModel implements NotificationProfileType, NotificationProfileDefaults, ProjectMembersRecipients {

    /** Project roles whose members are notified about an SLA item. */
    static final List<String> RECIPIENT_ROLES = [
            UserProjectSecurity.ADMIN, UserProjectSecurity.APPROVER, UserProjectSecurity.SOLVER,
            UserProjectSecurity.SUPERVISOR,
    ]

    /** Fields of an SLA item that hold a user assigned to it. */
    static final List<String> ASSIGNEE_FIELDS = ['solver', 'supervisor', 'domainExpert']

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

    /** @return code type used in generated profile codes, e.g. {@code ISU} */
    abstract String getTypeCode()

    /** @return display name of the model, e.g. {@code Issue Notification Profile} */
    abstract String getModelName()

    @Override
    def init() {
        from(baseNotificationProfileInterface.model, object([:])
                .name(modelName)
                .description("Selects which workflow transitions and field changes of ${typeCode} items produce a notification".toString()))
                .json(false)
                .initRule('generateId', ctx -> NotificationProfileSupport.initCode(ctx, typeCode))
                                .inputValidation('checkTriggers', ctx ->
                        NotificationProfileSupport.validateOnSave(ctx, classTypes, notificationTransitionsRepository, notificationFieldsRepository))
                .saveRule('releaseNotificationProfiles', ctx -> notificationProfiles.invalidate())
    }

    @Override
    Set<String> getClassTypes() {
        return [typeCode] as Set
    }

    @Override
    Collection<String> recipients(NotificationEvent event, Map profile, Collection<String> staticRecipients) {
        LinkedHashSet<String> result = new LinkedHashSet<>(staticRecipients)
        result.addAll(projectMembers(event.projectCodes, RECIPIENT_ROLES))
        for (String field : ASSIGNEE_FIELDS) {
            Object assignee = event.entity.get(field)
            if (assignee != null && !String.valueOf(assignee).trim().isEmpty()) {
                result.add(String.valueOf(assignee))
            }
        }
        return new ArrayList<String>(result)
    }
}
