// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.notification

import com.gratex.bl.interfaces.cron.CronService
import com.gratex.bl.interfaces.mail.MailService
import com.gratex.bl.interfaces.mail.SendMail
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import com.gratex.bl.scope.ExecutionScopeContextHolder
import com.gratex.bl.scope.ExecutionScopeRunnable
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.ApplicationContext
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

import java.time.Instant
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Asynchronous dispatcher of notification outbox records. It never runs in the request thread:
 * records are written as PENDING by the collector and this component delivers them by e-mail in
 * a background daemon thread or from the configured cron task.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.32, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@CompileStatic
@Component
class NotificationOutboxDispatcher {

    private static final Logger log = LoggerFactory.getLogger(NotificationOutboxDispatcher)

    private static final int DEFAULT_BATCH = 50

    @Autowired
    ApplicationContext applicationContext

    @Autowired(required = false)
    CronService cronService

    @Autowired(required = false)
    MailService mailService

    @Value('${notification.mail.from:noreply@example.com}')
    String mailFrom

    @Value('${notification.outbox.cron:0/30 * * * * ?}')
    String dispatchCron

    @Value('${notification.outbox.batch:50}')
    int batchSize

    private final NotificationBeanResolver beanResolver = new NotificationBeanResolver()

    private final AtomicBoolean running = new AtomicBoolean(false)

    private final ExecutorService executor = Executors.newSingleThreadExecutor({ Runnable runnable ->
        Thread thread = new Thread(runnable, 'notification-outbox-dispatcher')
        thread.daemon = true
        return thread
    } as java.util.concurrent.ThreadFactory)

    @EventListener(ApplicationReadyEvent.class)
    void registerCron() {
        if (cronService != null) {
            try {
                cronService.add('notification-outbox-dispatch', dispatchCron, {
                    dispatchPending()
                } as Runnable)
            } catch (Throwable error) {
                log.warn('Unable to register notification outbox cron task', error)
            }
        }
    }

    /**
     * Triggers an asynchronous delivery attempt. Safe to call from the request thread. The mail
     * service is deliberately not required here: in debug mode the dispatcher stores the record in
     * the debug table without sending, so it must run even when no mail service is configured.
     */
    void kick() {
        executor.submit({
            new ExecutionScopeRunnable({
                dispatchPending()
            } as Runnable).run()
        } as Runnable)
    }

    /**
     * Delivers pending outbox records. Must run inside an execution scope.
     */
    void dispatchPending() {
        if (!running.compareAndSet(false, true))
            return
        boolean scopeActive = ExecutionScopeContextHolder.init()
        try {
            EntityService service = beanResolver.required(applicationContext, NotificationBeans.OUTBOX_SERVICE) as EntityService
            EntityRepository repository = service?.repository
            if (repository == null) {
                log.debug('Notification outbox service is unavailable, nothing to dispatch')
                return
            }
            List<MapExt> pending = repository.find(Filters.eq('status', 'PENDING')).toArray()
            int limit = batchSize > 0 ? batchSize : DEFAULT_BATCH
            int processed = 0
            String deliveryMode = deliveryMode()
            for (MapExt record : pending) {
                if (processed++ >= limit)
                    break
                dispatchRecord(service, record, deliveryMode)
            }
        } catch (Throwable error) {
            log.error('Notification outbox dispatch failed', error)
        } finally {
            if (scopeActive)
                ExecutionScopeContextHolder.destroy()
            running.set(false)
        }
    }

    protected void dispatchRecord(EntityService service, MapExt record, String deliveryMode) {
        if (NotificationSettingsModel.DELIVERY_MODE_DEBUG == deliveryMode) {
            dispatchDebugRecord(service, record)
        } else {
            dispatchEmailRecord(service, record)
        }
    }

    /**
     * In debug mode no e-mail is sent: the record is mirrored into the debug table and the outbox
     * is marked DEBUG. A failure leaves the record PENDING so the next cycle retries it.
     */
    protected void dispatchDebugRecord(EntityService service, MapExt record) {
        Object id = record.get('code')
        try {
            storeDebugRecord(record)
            updateStatus(service, id, NotificationSettingsModel.DELIVERY_MODE_DEBUG, null)
        } catch (Throwable error) {
            log.warn('Unable to store notification debug record {}; it stays PENDING for retry', id, error)
        }
    }

    protected void dispatchEmailRecord(EntityService service, MapExt record) {
        Object id = record.get('code')
        List<String> recipients = NotificationSupport.stringList(record.get('recipients'))
        if (mailService == null || recipients.isEmpty()) {
            updateStatus(service, id, 'SKIPPED', null)
            return
        }
        try {
            SendMail mail = mailService.newMail()
            if (mailFrom)
                mail.from(mailFrom)
            for (String recipient : recipients)
                mail.to(recipient)
            mail.subject(NotificationSupport.stringValue(record.get('subject')) ?: 'Notification')
            String text = NotificationSupport.stringValue(record.get('text'))
            if (text)
                mail.text(text)
            mailService.send(mail)
            updateStatus(service, id, 'SENT', null)
        } catch (Throwable error) {
            log.warn('Unable to send notification outbox record {}', id, error)
            updateStatus(service, id, 'FAILED', NotificationSupport.errorMessage(error))
        }
    }

    /**
     * Writes the outbox record into the debug table unless it is already there (idempotent).
     */
    protected void storeDebugRecord(MapExt record) {
        EntityService debugService = debugService()
        if (debugService == null)
            throw new IllegalStateException('Notification debug service is unavailable')
        String outboxCode = NotificationSupport.stringValue(record.get('code'))
        if (debugRecordExists(debugService, outboxCode))
            return
        debugService.create(NotificationDebugRecord.build(record, mailFrom))
    }

    protected boolean debugRecordExists(EntityService debugService, String outboxCode) {
        EntityRepository repository = debugService?.repository
        if (repository == null || outboxCode == null)
            return false
        return repository.find(Filters.eq('outboxCode', outboxCode)).securityFilter(false).first() != null
    }

    /**
     * Reads the global delivery mode once per dispatch batch. A missing or unreadable settings row
     * falls back to EMAIL so notifications are never silently dropped.
     */
    protected String deliveryMode() {
        EntityRepository repository = settingsRepository()
        if (repository == null)
            return NotificationSettingsModel.DELIVERY_MODE_EMAIL
        try {
            MapExt settings = repository.find(Filters.eq('code', NotificationSettingsModel.SETTINGS_CODE))
                    .securityFilter(false)
                    .first()
            String mode = settings == null ? null : NotificationSupport.stringValue(settings.get('deliveryMode'))
            return mode == null || mode.isEmpty() ? NotificationSettingsModel.DELIVERY_MODE_EMAIL : mode
        } catch (Throwable error) {
            log.warn('Unable to read notification settings, defaulting to EMAIL', error)
            return NotificationSettingsModel.DELIVERY_MODE_EMAIL
        }
    }

    protected EntityRepository settingsRepository() {
        return (EntityRepository) beanResolver.optional(applicationContext, NotificationBeans.SETTINGS_REPOSITORY)
    }

    protected EntityService debugService() {
        return (EntityService) beanResolver.optional(applicationContext, NotificationBeans.DEBUG_SERVICE)
    }

    protected void updateStatus(EntityService service, Object id, String status, String error) {
        if (id == null)
            return
        Map<String, Object> patch = new LinkedHashMap<>()
        patch.put('status', status)
        if (status == 'SENT')
            patch.put('sent', Instant.now().toString())
        if (error)
            patch.put('deliveryError', error)
        try {
            service.update(id, patch)
        } catch (Throwable updateError) {
            log.error('Unable to update notification outbox record {}', id, updateError)
        }
    }

    protected Object beanOrNull(String beanName) {
        try {
            return applicationContext?.containsBean(beanName) ? applicationContext.getBean(beanName) : null
        } catch (Throwable ignored) {
            return null
        }
    }
}
