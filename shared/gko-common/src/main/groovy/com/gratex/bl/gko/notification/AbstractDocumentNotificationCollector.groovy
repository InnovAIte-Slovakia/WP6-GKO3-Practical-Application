// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.notification.DocumentNotificationCollector
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.object.MapExt
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware

import java.time.Instant

/**
 * Default implementation of the universal document notification collector.
 *
 * <p>The collector records transition attempts in the execution-scoped transaction context. When
 * the scope closes it resolves matching notification profiles, groups the attempts, and writes
 * PENDING records into the notification outbox. E-mail delivery is left to the asynchronous
 * dispatcher, so an HTTP request never waits for SMTP.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
class AbstractDocumentNotificationCollector implements DocumentNotificationCollector, ApplicationContextAware {

    protected static final Logger log = LoggerFactory.getLogger(DocumentNotificationCollector)

    protected static final String CLOSEABLE_NAME = 'documentNotificationCollector'

    ApplicationContext applicationContext

    protected final NotificationBeanResolver beanResolver = new NotificationBeanResolver()

    protected NotificationProfileEvaluator evaluator = new NotificationProfileEvaluator()

    @Override
    void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext
    }

    // ------------------------------------------------------------------
    // Public collector API
    // ------------------------------------------------------------------

    @Override
    boolean isActive() {
        TransactionContext tctx = resolveTransactionContext()
        if (tctx == null)
            return false
        CollectorState state = (CollectorState) tctx.getCloseable(CLOSEABLE_NAME)
        return state == null || !state.suppressed
    }

    @Override
    void onTransitionApplied(WorkflowInstance workflow, EntityContext context) {
        record(workflow, context, null, null)
    }

    @Override
    void onTransitionRejected(WorkflowInstance workflow, EntityContext context, Throwable error) {
        record(workflow, context, 'FAILURE', error)
    }

    @Override
    void onTransitionRejected(EntityContext context, String workflowId, String action, Throwable error) {
        if (context == null) {
            CollectorState state = stateOrNull(true)
            if (state == null)
                return
            // An already recorded transition will be finalized from lastTransactionError when the
            // scope closes; adding an orphan failure would duplicate it.
            if (!state.attempts.isEmpty())
                return
            state.attempts.add(createOrphanAttempt(state, workflowId, action, error))
            return
        }
        record(null, context, 'FAILURE', error, workflowId, action)
    }

    @Override
    void addField(String name, Object value) {
        CollectorState state = stateOrNull(true)
        if (state == null || state.suppressed || name == null)
            return
        state.fields[name] = value
    }

    @Override
    void addChangedField(String name, Object value) {
        CollectorState state = stateOrNull(true)
        if (state == null || state.suppressed || name == null)
            return
        state.changedFields[name] = value
    }

    @Override
    void addRecipient(String recipient) {
        CollectorState state = stateOrNull(true)
        if (state == null || state.suppressed || !recipient)
            return
        state.recipients.add(recipient)
    }

    @Override
    void addTag(String tag) {
        CollectorState state = stateOrNull(true)
        if (state == null || state.suppressed || !tag)
            return
        state.tags.add(tag)
    }

    @Override
    void addNote(String note) {
        CollectorState state = stateOrNull(true)
        if (state == null || state.suppressed || !note)
            return
        state.notes.add(note)
    }

    @Override
    void put(String key, Object value) {
        CollectorState state = stateOrNull(true)
        if (state == null || key == null)
            return
        state.attributes[key] = value
    }

    @Override
    Object get(String key) {
        CollectorState state = stateOrNull(false)
        return state == null || key == null ? null : state.attributes[key]
    }

    @Override
    void suppress() {
        CollectorState state = stateOrNull(true)
        if (state != null)
            state.suppressed = true
    }

    @Override
    boolean isSuppressed() {
        CollectorState state = stateOrNull(false)
        return state != null && state.suppressed
    }

    @Override
    Map<String, Object> snapshot() {
        CollectorState state = stateOrNull(false)
        if (state == null)
            return Collections.emptyMap()
        Map<String, Object> result = new LinkedHashMap<>()
        result.fields = NotificationSupport.sanitize(state.fields)
        result.changedFields = NotificationSupport.sanitize(state.changedFields)
        result.recipients = new ArrayList<String>(state.recipients)
        result.tags = new ArrayList<String>(state.tags)
        result.notes = new ArrayList<String>(state.notes)
        result.attributes = NotificationSupport.sanitize(state.attributes)
        result.attempts = state.attempts.collect { TransitionAttempt attempt -> attempt.toPlainMap() }
        return result
    }

    @Override
    void flush() {
        CollectorState state = stateOrNull(false)
        if (state != null)
            flushState(state)
    }

    // ------------------------------------------------------------------
    // State management
    // ------------------------------------------------------------------

    protected CollectorState stateOrNull(boolean create) {
        TransactionContext tctx = resolveTransactionContext()
        if (tctx == null)
            return null
        CollectorState state = (CollectorState) tctx.getCloseable(CLOSEABLE_NAME)
        if (state == null && create) {
            state = new CollectorState(this, tctx)
            tctx.putCloseable(CLOSEABLE_NAME, state)
        }
        return state
    }

    protected TransactionContext resolveTransactionContext() {
        if (applicationContext == null)
            return null
        try {
            return applicationContext.getBean(TransactionContext)
        } catch (Throwable ignored) {
            return null
        }
    }

    protected void record(WorkflowInstance workflow, EntityContext context, String forcedOutcome, Throwable error,
                          String fallbackWorkflowId = null, String fallbackAction = null) {
        if (context == null)
            return
        TransactionContext tctx = context.transactionContext
        if (tctx == null)
            return

        CollectorState state = stateOrNull(true)
        if (state == null)
            return

        String repositoryName = safeRepositoryName(context)
        if (isNotificationRepository(repositoryName) || isNotificationUser(tctx)) {
            // never collect notifications for the notification infrastructure itself
            state.suppressed = true
            return
        }
        if (state.suppressed)
            return

        // Building an attempt copies the entity, resolves referenced projects (repository reads)
        // and sanitizes snapshots. That work is wasted when no profile can ever match this
        // document, which is the case for most transitions in the system.
        if (!isWatched(context)) {
            return
        }

        if (forcedOutcome == 'FAILURE' || error != null) {
            // A failure hook may run after the same transition was already recorded by another
            // layer. Upgrade the existing attempt instead of producing a duplicate.
            String requestedAction = fallbackAction ?: workflow?.action
            String requestedWorkflow = fallbackWorkflowId ?: workflow?.workflowId
            TransitionAttempt existing = state.attempts.find { TransitionAttempt attempt ->
                attempt.outcome == null &&
                        attempt.action == requestedAction &&
                        (attempt.workflowId == requestedWorkflow || attempt.parentWorkflowId == requestedWorkflow)
            }
            if (existing != null) {
                existing.outcome = 'FAILURE'
                existing.errorCode = NotificationSupport.errorCode(error)
                existing.errorMessage = NotificationSupport.errorMessage(error)
                return
            }
        }

        TransitionAttempt attempt = buildAttempt(state, workflow, context, fallbackWorkflowId, fallbackAction,
                forcedOutcome == null && error == null)
        attempt.outcome = forcedOutcome
        if (forcedOutcome == 'FAILURE' || error != null) {
            attempt.outcome = 'FAILURE'
            attempt.errorCode = NotificationSupport.errorCode(error)
            attempt.errorMessage = NotificationSupport.errorMessage(error)
        }
        state.attempts.add(attempt)
    }

    /**
     * Cheap decision made from the class type alone, before any snapshot is built: is there at
     * least one enabled profile that could apply to a document of this class type?
     *
     * <p>Profiles are served from the cache, so this costs no database access after the first call.
     * When the class type cannot be determined the document is treated as watched, so a transition
     * is never lost because of a failed lookup.</p>
     */
    protected boolean isWatched(EntityContext context) {
        String classType = safeClassType(context, context.entity != null ? (Map) context.entity : context.valueMap)
        if (classType == null) {
            return true
        }
        return NotificationWatchedTypes.isWatched(classType, loadProfiles())
    }

    protected TransitionAttempt createOrphanAttempt(CollectorState state, String workflowId, String action, Throwable error) {
        TransitionAttempt attempt = new TransitionAttempt()
        attempt.transactionId = state.tctx.transactionId == null ? null : String.valueOf(state.tctx.transactionId)
        attempt.workflowId = workflowId
        attempt.action = action
        attempt.outcome = 'FAILURE'
        attempt.errorCode = NotificationSupport.errorCode(error)
        attempt.errorMessage = NotificationSupport.errorMessage(error)
        attempt.order = state.nextOrder()
        attempt.capturedAt = Instant.now().toString()
        return attempt
    }

    protected TransitionAttempt buildAttempt(CollectorState state, WorkflowInstance workflow, EntityContext context,
                                             String fallbackWorkflowId, String fallbackAction, boolean applied) {
        TransitionAttempt attempt = new TransitionAttempt()
        attempt.transactionId = context.transactionContext.transactionId == null ? null : String.valueOf(context.transactionContext.transactionId)
        attempt.order = state.nextOrder()
        attempt.capturedAt = Instant.now().toString()
        attempt.repository = safeRepositoryName(context)

        // For sub-workflows the value map contains the sub-model, but the notification belongs to
        // the root document; prefer the root entity for family/project matching.
        Map entity = context.entity != null ? (Map) context.entity : context.valueMap
        attempt.entityId = safeEntityId(context)
        attempt.documentId = safeRootEntityId(context) ?: attempt.entityId

        String workflowId = workflow?.workflowId ?: fallbackWorkflowId
        attempt.workflowId = workflowId
        String action = workflow?.action ?: fallbackAction
        attempt.action = action

        if (workflow != null) {
            List stack = workflow.stack
            if (stack != null && !stack.isEmpty()) {
                Map parent = (Map) stack[0]
                attempt.parentWorkflowId = (String) parent.workflowId
                attempt.subWorkflowId = workflow.workflowId
            }
            if (applied) {
                attempt.sourceState = workflow.originalState
                attempt.targetState = workflow.state
            } else {
                // The transition was rejected before it changed the state: the current state is
                // the source state and no target state is known.
                attempt.sourceState = workflow.state
                attempt.targetState = null
            }
        }

        attempt.classType = safeClassType(context, entity)
        attempt.directProject = firstProjectValue(entity, DEFAULT_FIELDS)
        attempt.projectValues = collectProjectValues(entity, DEFAULT_FIELDS)
        attempt.pathProjects = collectPathProjects(entity)
        attempt.referencedProjects = resolveReferencedProjects(attempt.projectValues.values())
        attempt.entitySnapshot = NotificationSupport.sanitize(entity, 200, 2000)
        Map originalEntity = null
        try {
            originalEntity = (Map) context.originalValueMap
        } catch (Throwable ignored) {
        }
        if (originalEntity == null) {
            try {
                originalEntity = (Map) context.original
            } catch (Throwable ignored) {
            }
        }
        attempt.originalEntitySnapshot = originalEntity != null
                ? (Map) NotificationSupport.sanitize(originalEntity, 200, 2000)
                : new LinkedHashMap<String, Object>()
        if (attempt.entityId == null)
            attempt.entityId = NotificationSupport.stringValue(entity.get('code'))
        if (attempt.documentId == null)
            attempt.documentId = attempt.entityId
        attempt.selfProject = attempt.classType == 'PRJ' ? attempt.entityId : null
        attempt.user = safeCurrentUser(context)
        attempt.projectCodes = NotificationEvent.projectCodesOf(entity?.get('path'), attempt.classType, attempt.entityId)
        attempt.notes = new ArrayList<String>(state.notes)
        attempt.tags = new ArrayList<String>(state.tags)
        attempt.collectedFields = NotificationSupport.sanitize(state.fields, 200, 2000) as Map
        attempt.changedFields = computeChangedFields(entity, originalEntity, attempt.originalEntitySnapshot, state)
        attempt.collectedRecipients = new ArrayList<String>(state.recipients)
        return attempt
    }

    protected static final List<String> DEFAULT_FIELDS = NotificationSupport.DEFAULT_PROJECT_FIELDS

    /**
     * Changed fields of the transition: the automatic diff of the entity against its original,
     * overridden by whatever the rules added with {@code addChangedField}.
     *
     * <p>The automatic diff needs both sides as model bound {@code MapExt}. When either is not (a
     * plain map in a unit test, or no original on create), there is nothing to diff automatically
     * and only the manual entries are reported. A failure of the diff never breaks the
     * transition: it is logged and the manual entries are still used.</p>
     */
    protected Map<String, Object> computeChangedFields(Map entity, Map originalEntity, Map<String, Object> originalSnapshot,
                                                       CollectorState state) {
        Map<String, Map<String, Object>> automatic = new LinkedHashMap<>()
        if (entity instanceof MapExt) {
            try {
                MapExt original = originalEntity instanceof MapExt ? (MapExt) originalEntity : null
                Map<String, Map<String, Object>> raw = NotificationDiff.diff((MapExt) entity, original)
                // the diff aliases unchanged parts of the live entity; copy to plain data
                automatic = (Map<String, Map<String, Object>>) NotificationSupport.sanitize(raw, 200, 2000)
            } catch (Throwable error) {
                log.warn('Unable to compute changed fields automatically, using only the fields added by rules', error)
            }
        }
        Map<String, Object> manual = (Map<String, Object>) NotificationSupport.sanitize(state.changedFields, 200, 2000)
        return (Map<String, Object>) NotificationDiff.merge(automatic, manual, originalSnapshot)
    }

    /**
     * @return author of the change, {@code null} for batch, cron or event processing without a user
     */
    protected String safeCurrentUser(EntityContext context) {
        try {
            return context.transactionContext?.currentUser
        } catch (Throwable ignored) {
            return null
        }
    }

    protected String safeRepositoryName(EntityContext context) {
        try {
            return context.repository?.name
        } catch (Throwable ignored) {
            return null
        }
    }

    protected String safeEntityId(EntityContext context) {
        try {
            Object id = context.entityId
            if (id != null)
                return String.valueOf(id)
        } catch (Throwable ignored) {
        }
        try {
            Object id = context.repository.entityId(context.valueMap)
            return id == null ? null : String.valueOf(id)
        } catch (Throwable ignored) {
            return null
        }
    }

    protected String safeRootEntityId(EntityContext context) {
        try {
            MapExt root = context.rootEntity
            if (root != null && context.repository != null) {
                Object id = context.repository.entityId(root)
                return id == null ? null : String.valueOf(id)
            }
        } catch (Throwable ignored) {
        }
        return null
    }

    protected String safeClassType(EntityContext context, Map entity) {
        String classType = NotificationSupport.stringValue(entity?.get('classType'))
        if (classType != null)
            return classType
        try {
            Object modelBean = context.repository?.modelBean
            if (modelBean instanceof ClassType)
                return ((ClassType) modelBean).classType
        } catch (Throwable ignored) {
        }
        return null
    }

    protected static Map<String, Object> collectProjectValues(Map entity, List<String> fields) {
        Map<String, Object> result = new LinkedHashMap<>()
        for (String field : fields) {
            Object value = entity?.get(field)
            String text = NotificationSupport.stringValue(value)
            if (text != null)
                result[field] = text
        }
        return result
    }

    protected static String firstProjectValue(Map entity, List<String> fields) {
        for (String field : fields) {
            String value = NotificationSupport.stringValue(entity?.get(field))
            if (value != null)
                return value
        }
        return null
    }

    protected static List<String> collectPathProjects(Map entity) {
        List<String> result = new ArrayList<>()
        Object path = entity?.get('path')
        if (path instanceof Iterable) {
            for (Object itemObject : (Iterable) path) {
                if (!(itemObject instanceof Map))
                    continue
                Map item = (Map) itemObject
                if (NotificationSupport.stringValue(item.get('classType')) != 'PRJ')
                    continue
                String parentId = NotificationSupport.stringValue(item.get('parentId'))
                String code = NotificationSupport.stringValue(item.get('code'))
                if (parentId != null && !result.contains(parentId))
                    result.add(parentId)
                if (code != null && !result.contains(code))
                    result.add(code)
            }
        }
        return result
    }

    protected List<Map<String, Object>> resolveReferencedProjects(Collection<String> projectCodes) {
        if (!projectCodes)
            return []
        EntityRepository projectRepository = beanOrNull('projectRepository') as EntityRepository
        if (projectRepository == null)
            return []
        List<Map<String, Object>> result = new ArrayList<>()
        for (String code : projectCodes) {
            if (code == null)
                continue
            try {
                MapExt project = projectRepository.getByEntityId(code)
                if (project == null)
                    continue
                Map<String, Object> info = new LinkedHashMap<>()
                info.code = code
                info.parentProject = NotificationSupport.stringValue(project.get('parentProject'))
                List<String> parents = collectPathProjects(project)
                String parentProject = (String) info.parentProject
                if (parentProject != null && !parents.contains(parentProject))
                    parents.add(parentProject)
                info.pathParentIds = parents
                result.add(info)
            } catch (Throwable ignored) {
            }
        }
        return result
    }

    // ------------------------------------------------------------------
    // Flush and outbox
    // ------------------------------------------------------------------

    protected void flushState(CollectorState state) {
        if (state == null)
            return

        List<TransitionAttempt> pending = state.attempts.findAll { TransitionAttempt attempt -> !attempt.flushed }
        if (pending.isEmpty())
            return

        Throwable transactionError = null
        try {
            transactionError = state.tctx?.entityManager?.lastTransactionError
        } catch (Throwable ignored) {
        }
        boolean committed = transactionError == null

        for (TransitionAttempt attempt : pending) {
            if (attempt.outcome == null) {
                attempt.outcome = committed ? 'SUCCESS' : 'FAILURE'
                if (!committed) {
                    attempt.errorCode = NotificationSupport.errorCode(transactionError)
                    attempt.errorMessage = NotificationSupport.errorMessage(transactionError)
                }
            }
            attempt.flushed = true
        }

        List<Map<String, Object>> records = buildOutboxRecords(pending)
        if (records.isEmpty())
            return
        persistRecords(records)
    }

    protected List<Map<String, Object>> buildOutboxRecords(List<TransitionAttempt> attempts) {
        List<Map> profiles = loadProfiles()
        if (profiles.isEmpty()) {
            log.debug('No notification profiles configured, skipping {} transition(s)', attempts.size())
            return []
        }

        NotificationProfileTypeRegistry registry =
                beanResolver.required(applicationContext, 'notificationProfileTypeRegistry') as NotificationProfileTypeRegistry

        Map<String, Map> matched = new LinkedHashMap<>()
        for (TransitionAttempt attempt : attempts) {
            NotificationEvent event = attempt.toEvent()
            // every type that covers the event applies; two types may cover the same class type
            List<NotificationProfileType> types = registry == null ? [] : registry.typesFor(event)
            for (NotificationProfileType type : types) {
                for (Map profile : profiles) {
                    if (profile.get(NotificationProfiles.PROFILE_KEY_PROPERTY) != type.profileKey)
                        continue
                    if (!profileMatches(profile, attempt))
                        continue
                    String key = "${profileKey(profile)}|${attempt.dedupeKey()}"
                    if (matched.containsKey(key))
                        continue
                    // condition and recipients are developer code; the evaluator contains its failures
                    NotificationProfileEvaluator.Outcome outcome = evaluator.evaluate(
                            type, profile, event, staticRecipients(profile, attempt))
                    if (!outcome.notify) {
                        log.debug('Profile {} rejected by {} for document {}', profileKey(profile), outcome.rejectedBy, attempt.documentId)
                        continue
                    }
                    matched[key] = [profile: profile, attempt: attempt, recipients: outcome.recipients]
                }
            }
        }

        Map<String, Map> groups = new LinkedHashMap<>()
        for (Map value : matched.values()) {
            Map profile = (Map) value.profile
            TransitionAttempt attempt = (TransitionAttempt) value.attempt
            String grouping = profile.get('grouping') ?: 'PER_TRANSACTION'
            String groupKey = groupKey(profile, attempt, grouping)
            Map group = groups[groupKey]
            if (group == null) {
                group = [profile: profile, grouping: grouping, attempts: [], recipients: []]
                groups[groupKey] = group
            }
            ((List) group.attempts).add(attempt)
            ((List) group.recipients).addAll((List) value.recipients)
        }

        List<Map<String, Object>> records = new ArrayList<>()
        for (Map group : groups.values()) {
            Map profile = (Map) group.profile
            List<TransitionAttempt> groupAttempts = (List<TransitionAttempt>) group.attempts
            groupAttempts.sort { TransitionAttempt a, TransitionAttempt b -> a.order <=> b.order }
            String outcome = groupAttempts.any { TransitionAttempt a -> a.outcome == 'FAILURE' } ? 'FAILURE' : 'SUCCESS'
            if (outcome == 'SUCCESS' && !truthyDefault(profile.get('notifyOnSuccess'), true))
                continue
            if (outcome == 'FAILURE' && !truthyDefault(profile.get('notifyOnFailure'), false))
                continue
            List<String> groupRecipients = (List<String>) group.recipients
            Map<String, Object> record = buildRecord(profile, (String) group.grouping, groupAttempts, outcome, groupRecipients)
            // The overrides and the author exclusion can leave nobody to notify; such a record would only
            // be SKIPPED by the dispatcher, so it is not written at all.
            if (((List) record.users).isEmpty()) {
                log.debug('Profile {} leaves no recipient after the overrides for document {}', profileKey(profile), groupAttempts.first().documentId)
                continue
            }
            records.add(record)
        }
        return records
    }

    protected Map<String, Object> buildRecord(Map profile, String grouping, List<TransitionAttempt> attempts, String outcome,
                                              List<String> functionRecipients) {
        TransitionAttempt first = attempts.first()
        TransitionAttempt last = attempts.last()
        TransitionAttempt firstFailure = attempts.find { TransitionAttempt a -> a.outcome == 'FAILURE' }

        // The recipients come from the profile type's recipients function, which received the static
        // recipients of the profile as its input. They are user codes, logins or e-mail addresses.
        List<String> recipientCodes = NotificationRecipientFilter.apply(functionRecipients, null, false)
        // Each user may have narrowed the profile with an override. An override never adds a recipient;
        // it only drops the user or changes how the user is treated, so it runs on the list as it is.
        List<NotificationOverrides.Recipient> narrowed = applyOverrides(profile, first, recipientCodes)
        // The author is a user code, so the exclusion runs on the codes before they are resolved to
        // e-mail addresses. It is decided per recipient because an override may switch it off.
        // All attempts of one record belong to one transaction and so to one author.
        recipientCodes = narrowed.findAll { NotificationOverrides.Recipient r ->
            !(r.settings.excludeAuthor && first.user != null && r.recipient.trim().equalsIgnoreCase(first.user.trim()))
        }.collect { NotificationOverrides.Recipient r -> r.recipient }
        List<String> recipients = resolveRecipients(recipientCodes)

        Map<String, Object> placeholders = new LinkedHashMap<>()
        placeholders.outcome = outcome
        placeholders.action = first.action
        placeholders.sourceState = first.sourceState
        placeholders.targetState = last.targetState
        placeholders.entityId = first.documentId
        placeholders.workflowId = first.workflowId
        placeholders.profile = profileKey(profile)
        placeholders.profileName = profile.get('name')
        placeholders.errorCode = firstFailure?.errorCode
        placeholders.errorMessage = firstFailure?.errorMessage

        String subjectTemplate = profile.get('subjectTemplate') ?: '[${outcome}] ${action} ${sourceState} -> ${targetState}'
        String textTemplate = profile.get('textTemplate') ?:
                'Document ${entityId} workflow ${workflowId}: ${action} ${sourceState} -> ${targetState} (${outcome})' +
                        '${errorCode}'

        int maxFields = numberValue(profile.get('maxFields'))
        if (maxFields <= 0)
            maxFields = 200
        int maxValueLength = numberValue(profile.get('maxValueLength'))
        if (maxValueLength <= 0)
            maxValueLength = 2000

        Map<String, Object> payload = new LinkedHashMap<>()
        payload.transitions = NotificationSupport.sanitize(
                attempts.collect { TransitionAttempt attempt -> attempt.toPlainMap() }, maxFields, maxValueLength)
        TransitionAttempt attemptWithOriginal = attempts.find { TransitionAttempt attempt -> !attempt.originalEntitySnapshot.isEmpty() }
        payload.original = NotificationSupport.sanitize(
                attemptWithOriginal?.originalEntitySnapshot ?: new LinkedHashMap<String, Object>(), maxFields, maxValueLength)
        payload.fields = NotificationSupport.sanitize(
                mergeMaps(attempts.collect { TransitionAttempt a -> a.collectedFields }), maxFields, maxValueLength)
        payload.changedFields = NotificationSupport.sanitize(
                mergeMaps(attempts.collect { TransitionAttempt a -> a.changedFields }), maxFields, maxValueLength)
        payload.tags = uniqueList(attempts.collectMany { TransitionAttempt a -> a.tags })
        payload.notes = uniqueList(attempts.collectMany { TransitionAttempt a -> a.notes })

        Map<String, Object> record = new LinkedHashMap<>()
        record.code = 'NOB-' + UUID.randomUUID().toString().replace('-', '').substring(0, 20)
        record.status = 'PENDING'
        record.transactionId = first.transactionId
        record.entityId = first.documentId
        record.workflowId = first.workflowId
        record.profile = profileKey(profile)
        record.grouping = grouping
        record.outcome = outcome
        record.action = first.action
        record.sourceState = first.sourceState
        record.targetState = last.targetState
        record.errorCode = firstFailure?.errorCode
        record.errorMessage = firstFailure?.errorMessage
        record.attemptCount = attempts.size()
        record.recipients = recipients
        record.users = recipientCodes
        record.subject = NotificationSupport.truncate(render(subjectTemplate, placeholders), 1000)
        record.text = NotificationSupport.truncate(render(textTemplate, placeholders), 20000)
        record.payload = payload
        record.created = Instant.now().toString()
        return record
    }

    protected void persistRecords(List<Map<String, Object>> records) {
        EntityService service = beanResolver.required(applicationContext, NotificationBeans.OUTBOX_SERVICE) as EntityService
        if (service == null) {
            log.warn('Notification outbox service is unavailable, dropping {} notification record(s)', records.size())
            return
        }
        int written = 0
        for (Map<String, Object> record : records) {
            try {
                service.create(record)
                written++
            } catch (Throwable error) {
                log.error('Unable to write notification outbox record for entity {}', record.entityId, error)
            }
        }
        if (written > 0)
            kickDispatcher()
    }

    protected void kickDispatcher() {
        try {
            Object dispatcher = applicationContext?.getBean(NotificationBeans.OUTBOX_DISPATCHER)
            if (dispatcher != null && dispatcher.respondsTo('kick'))
                dispatcher.kick()
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------
    // Profile matching
    // ------------------------------------------------------------------

    protected List<Map> loadProfiles() {
        NotificationProfiles profiles = beanResolver.required(applicationContext, 'notificationProfiles') as NotificationProfiles
        if (profiles == null)
            return []
        try {
            return profiles.all()
        } catch (Throwable error) {
            log.warn('Unable to load notification profiles', error)
            return []
        }
    }

    /**
     * A profile reacts to an attempt when {@link NotificationMatcher} says so. The matcher decides
     * only the data driven triggers (states, transitions, fields); an empty profile matches nothing.
     * Whether the document type is the profile's own is decided by the typed profile model in a
     * later step; until then no profile repository is registered and nothing is loaded.
     */
    protected boolean profileMatches(Map profile, TransitionAttempt attempt) {
        if (profile == null || attempt == null)
            return false
        return NotificationMatcher.match(profile, factsOf(attempt)).matched
    }

    protected static NotificationMatcher.Facts factsOf(TransitionAttempt attempt) {
        NotificationMatcher.Facts facts = new NotificationMatcher.Facts()
        facts.targetState = attempt.targetState
        facts.transition = attempt.transitionCode()
        facts.classType = attempt.classType
        facts.changedFields = attempt.changedFields == null ? [] : new ArrayList<String>(attempt.changedFields.keySet())
        return facts
    }

    /**
     * Applies the users' overrides to the recipients of a record. Failing to read the overrides must
     * not lose a notification, so on any failure the recipients are returned unchanged.
     */
    protected List<NotificationOverrides.Recipient> applyOverrides(Map profile, TransitionAttempt attempt, List<String> recipients) {
        String profileType = NotificationSupport.stringValue(profile.get(NotificationProfiles.PROFILE_KEY_PROPERTY))
        Map<String, Collection<Map>> overrides = [:]
        try {
            NotificationProfiles profiles = beanResolver.required(applicationContext, 'notificationProfiles') as NotificationProfiles
            if (profiles != null) {
                overrides = profiles.overridesOf(recipients, profileType)
            }
        } catch (Throwable error) {
            log.warn('Unable to read notification overrides, the profile applies unchanged', error)
        }
        return NotificationOverrides.apply(profile, attempt.toEvent(), recipients, overrides)
    }

    /**
     * The recipients handed to the profile type's {@code recipients} function: those configured on
     * the profile in the user interface, plus those a rule added during the transition with
     * {@code addRecipient}.
     */
    protected static List<String> staticRecipients(Map profile, TransitionAttempt attempt) {
        List<String> result = new ArrayList<>(NotificationSupport.stringList(profile.get('recipients')))
        if (attempt.collectedRecipients != null)
            result.addAll(attempt.collectedRecipients)
        return result
    }

    protected boolean documentInProject(TransitionAttempt attempt, String projectCode, boolean includeSubProjects, Map profile) {
        List<String> configuredFields = NotificationSupport.stringList(profile.get('projectFields'))
        if (!configuredFields)
            configuredFields = DEFAULT_FIELDS

        if (attempt.classType == 'PRJ') {
            if (projectCode == attempt.selfProject)
                return true
        } else {
            for (String field : configuredFields) {
                String value = NotificationSupport.stringValue(attempt.projectValues?.get(field))
                if (value == null)
                    value = NotificationSupport.stringValue(attempt.entitySnapshot?.get(field))
                if (value == projectCode)
                    return true
            }
            if (attempt.directProject == projectCode)
                return true
        }

        if (!includeSubProjects)
            return false

        if (attempt.pathProjects?.contains(projectCode))
            return true

        for (Map<String, Object> referenced : attempt.referencedProjects) {
            if (referenced.code == projectCode)
                return true
            if (referenced.parentProject == projectCode)
                return true
            if (((List) referenced.pathParentIds)?.contains(projectCode))
                return true
        }
        return false
    }

    protected String groupKey(Map profile, TransitionAttempt attempt, String grouping) {
        String profileKey = profileKey(profile)
        switch (grouping) {
            case 'PER_DOCUMENT':
                return "${profileKey}|${attempt.documentId}"
            case 'PER_PROFILE':
                return profileKey
            case 'DIGEST':
                return "${profileKey}|${attempt.transactionId}"
            case 'PER_TRANSACTION':
            default:
                return "${profileKey}|${attempt.transactionId}"
        }
    }

    protected String profileKey(Map profile) {
        return NotificationSupport.stringValue(profile.get('code')) ?:
                NotificationSupport.stringValue(profile.get('name')) ?: 'profile'
    }

    // ------------------------------------------------------------------
    // Recipients
    // ------------------------------------------------------------------

    protected List<String> resolveRecipients(Collection<String> values) {
        LinkedHashSet<String> result = new LinkedHashSet<>()
        if (!values)
            return new ArrayList<>()
        UserInfoRepository userInfoRepository = beanOrNull('userInfoRepository') as UserInfoRepository
        if (userInfoRepository == null)
            userInfoRepository = beanOrNull('gkoUserInfoRepository') as UserInfoRepository
        if (userInfoRepository == null)
            userInfoRepository = beanOrNull('slaUserInfoRepository') as UserInfoRepository
        for (String value : values) {
            if (!value)
                continue
            String trimmed = value.trim()
            if (!trimmed)
                continue
            if (trimmed.contains('@')) {
                result.add(trimmed)
                continue
            }
            String email = resolveEmail(userInfoRepository, trimmed)
            if (email)
                result.add(email)
        }
        return new ArrayList<>(result)
    }

    protected String resolveEmail(UserInfoRepository repository, String userCodeOrLogin) {
        if (repository == null)
            return null
        try {
            MapExt user = repository.getByEntityId(userCodeOrLogin)
            if (user == null)
                user = repository.find(com.mongodb.client.model.Filters.eq('login', userCodeOrLogin)).first()
            return repository.email(user)
        } catch (Throwable ignored) {
            return null
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    protected Object beanOrNull(String beanName) {
        try {
            return applicationContext?.containsBean(beanName) ? applicationContext.getBean(beanName) : null
        } catch (Throwable ignored) {
            return null
        }
    }

    protected static boolean isNotificationRepository(String repositoryName) {
        if (!repositoryName)
            return false
        String lower = repositoryName.toLowerCase()
        return lower.startsWith('notification') || lower.contains('notificationoutbox') || lower.contains('notificationprofile')
    }

    protected static boolean isNotificationUser(TransactionContext tctx) {
        try {
            String configured = System.getProperty('notification.collector.user') ?: 'system-notification'
            String current = tctx.currentUser
            return current != null && current.equalsIgnoreCase(configured)
        } catch (Throwable ignored) {
            return false
        }
    }

    protected static void addAll(List<String> target, Collection<String> values) {
        if (values == null)
            return
        for (String value : values) {
            if (value != null && !target.contains(value))
                target.add(value)
        }
    }

    protected static List<String> uniqueList(Collection<String> values) {
        return values == null ? [] : new ArrayList<>(new LinkedHashSet<>(values.findAll { it != null }))
    }

    protected static Map<String, Object> mergeMaps(Collection<Map<String, Object>> maps) {
        Map<String, Object> result = new LinkedHashMap<>()
        for (Map<String, Object> map : maps) {
            if (map != null)
                result.putAll(map)
        }
        return result
    }

    protected static String render(String template, Map<String, Object> placeholders) {
        if (template == null)
            return null
        String result = template
        for (Map.Entry<String, Object> entry : placeholders.entrySet()) {
            String value = entry.value == null ? '' : String.valueOf(entry.value)
            result = result.replace('${' + entry.key + '}', value)
        }
        return result.replaceAll('\\s+', ' ').trim()
    }

    protected static boolean truthy(Object value) {
        return truthyDefault(value, false)
    }

    protected static boolean truthyDefault(Object value, boolean defaultValue) {
        if (value == null)
            return defaultValue
        if (value instanceof Boolean)
            return (Boolean) value
        return Boolean.parseBoolean(String.valueOf(value))
    }

    protected static int numberValue(Object value) {
        if (value == null)
            return 0
        if (value instanceof Number)
            return ((Number) value).intValue()
        try {
            return Integer.parseInt(String.valueOf(value))
        } catch (Throwable ignored) {
            return 0
        }
    }

    // ------------------------------------------------------------------
    // State / attempt model
    // ------------------------------------------------------------------

    static class CollectorState implements AutoCloseable {

        final AbstractDocumentNotificationCollector owner
        final TransactionContext tctx
        final List<TransitionAttempt> attempts = new ArrayList<>()
        final Map<String, Object> fields = new LinkedHashMap<>()
        final Map<String, Object> changedFields = new LinkedHashMap<>()
        final Set<String> recipients = new LinkedHashSet<>()
        final Set<String> tags = new LinkedHashSet<>()
        final List<String> notes = new ArrayList<>()
        final Map<String, Object> attributes = new LinkedHashMap<>()
        boolean suppressed
        private long order

        CollectorState(AbstractDocumentNotificationCollector owner, TransactionContext tctx) {
            this.owner = owner
            this.tctx = tctx
        }

        long nextOrder() {
            return order++
        }

        @Override
        void close() {
            owner.flushState(this)
        }
    }

    static class TransitionAttempt {
        String transactionId
        String documentId
        String entityId
        String repository
        String classType
        String workflowId
        String parentWorkflowId
        String subWorkflowId
        String action
        String sourceState
        String targetState
        String outcome
        String errorCode
        String errorMessage
        String directProject
        String selfProject
        String capturedAt
        /** author of the change, null when there was no user */
        String user
        /** every project code the document belongs to */
        List<String> projectCodes = new ArrayList<>()
        Map<String, Object> projectValues = new LinkedHashMap<>()
        List<String> pathProjects = new ArrayList<>()
        List<Map<String, Object>> referencedProjects = new ArrayList<>()
        Map<String, Object> entitySnapshot = new LinkedHashMap<>()
        Map<String, Object> originalEntitySnapshot = new LinkedHashMap<>()
        Map<String, Object> collectedFields = new LinkedHashMap<>()
        Map<String, Object> changedFields = new LinkedHashMap<>()
        List<String> collectedRecipients = new ArrayList<>()
        List<String> tags = new ArrayList<>()
        List<String> notes = new ArrayList<>()
        long order
        boolean flushed

        /**
         * @return the plain event handed to the profile functions; copies, never live references
         */
        NotificationEvent toEvent() {
            NotificationEvent event = new NotificationEvent()
            event.documentId = documentId
            event.classType = classType
            event.workflowId = workflowId
            event.action = action
            event.sourceState = sourceState
            event.targetState = targetState
            event.outcome = outcome
            event.errorCode = errorCode
            event.user = user
            event.projectCodes = new ArrayList<String>(projectCodes)
            event.entity = entitySnapshot == null ? [:] : new LinkedHashMap<String, Object>(entitySnapshot)
            event.originalEntity = originalEntitySnapshot == null ? [:] : new LinkedHashMap<String, Object>(originalEntitySnapshot)
            event.changedFields = toChanges(changedFields)
            event.collectedFields = collectedFields == null ? [:] : new LinkedHashMap<String, Object>(collectedFields)
            event.tags = new ArrayList<String>(tags)
            return event
        }

        private static Map<String, Map<String, Object>> toChanges(Map<String, Object> changes) {
            Map<String, Map<String, Object>> result = new LinkedHashMap<>()
            if (changes == null) {
                return result
            }
            for (Map.Entry<String, Object> entry : changes.entrySet()) {
                Object value = entry.value
                if (value instanceof Map && ((Map) value).containsKey('new')) {
                    result.put(entry.key, new LinkedHashMap<String, Object>((Map) value))
                } else {
                    // a value added manually with addChangedField carries only the new value
                    result.put(entry.key, [new: value] as Map<String, Object>)
                }
            }
            return result
        }

        /**
         * @return transition code {@code <workflowId>-<sourceState>-<action>}, {@code null} when any part is unknown
         */
        String transitionCode() {
            if (workflowId == null || sourceState == null || action == null)
                return null
            return workflowId + '-' + sourceState + '-' + action
        }

        String dedupeKey() {
            return [
                    transactionId,
                    entityId,
                    workflowId,
                    subWorkflowId,
                    action,
                    sourceState,
                    targetState,
                    outcome
            ].collect { it == null ? '' : String.valueOf(it) }.join('|')
        }

        Map<String, Object> toPlainMap() {
            Map<String, Object> result = new LinkedHashMap<>()
            result.transactionId = transactionId
            result.documentId = documentId
            result.entityId = entityId
            result.repository = repository
            result.classType = classType
            result.workflowId = workflowId
            result.parentWorkflowId = parentWorkflowId
            result.subWorkflowId = subWorkflowId
            result.action = action
            result.sourceState = sourceState
            result.targetState = targetState
            result.outcome = outcome
            result.errorCode = errorCode
            result.errorMessage = errorMessage
            result.directProject = directProject
            result.pathProjects = new ArrayList<>(pathProjects)
            result.referencedProjects = NotificationSupport.sanitize(referencedProjects)
            result.capturedAt = capturedAt
            result.user = user
            result.projectCodes = new ArrayList<>(projectCodes)
            result.entity = NotificationSupport.sanitize(entitySnapshot)
            result.originalEntity = NotificationSupport.sanitize(originalEntitySnapshot)
            result.fields = NotificationSupport.sanitize(collectedFields)
            result.changedFields = NotificationSupport.sanitize(changedFields)
            result.recipients = new ArrayList<>(collectedRecipients)
            result.tags = new ArrayList<>(tags)
            result.notes = new ArrayList<>(notes)
            return result
        }
    }
}
