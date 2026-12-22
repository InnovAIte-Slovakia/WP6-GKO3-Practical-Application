// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.ai.notifications

import com.gratex.bl.gko.notification.NotificationEvent
import com.gratex.bl.gko.notification.NotificationProfileDefaults
import com.gratex.bl.gko.notification.NotificationProfileEvaluator
import com.gratex.bl.gko.notification.NotificationProfileType
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Consumer

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Contract of the developer written profile functions as the evaluator applies them: a function
 * that throws must never reach the caller (and so never break the transaction of the user), and a
 * rejected event must not call the functions that come after the rejecting one.
 */
@CompileStatic
class NotificationProfileFunctionsFailureTest {

    private final List<String> errors = []
    private final List<String> calls = []

    private NotificationProfileEvaluator evaluator() {
        return new NotificationProfileEvaluator({ String message -> errors.add(message) } as Consumer<String>)
    }

    private static NotificationEvent event() {
        NotificationEvent event = new NotificationEvent()
        event.documentId = 'TSK-1'
        event.classType = 'TSK'
        return event
    }

    private static final Map PROFILE = [code: 'NPR-TSK-1'] as Map

    /** A type whose functions are supplied as closures and which records every call. */
    private class ScriptedType implements NotificationProfileType, NotificationProfileDefaults {
        Closure<Boolean> verifyBody = { true }
        Closure<Boolean> conditionBody = { true }
        Closure<Collection<String>> recipientsBody = { Collection<String> staticRecipients -> staticRecipients }

        String getProfileKey() { return 'notificationProfileTask' }

        Set<String> getClassTypes() { return ['TSK'] as Set }

        @Override
        boolean verify(NotificationEvent event) {
            calls.add('verify')
            return verifyBody.call()
        }

        @Override
        boolean condition(NotificationEvent event, Map profile) {
            calls.add('condition')
            return conditionBody.call()
        }

        @Override
        Collection<String> recipients(NotificationEvent event, Map profile, Collection<String> staticRecipients) {
            calls.add('recipients')
            return recipientsBody.call(staticRecipients)
        }
    }

    // ---- the normal path -------------------------------------------

    @Test
    void acceptedEventReturnsTheRecipientsOfTheFunction() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> staticRecipients + ['anna'] }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertTrue(outcome.notify)
        assertEquals(['jano', 'anna'], outcome.recipients)
        assertNull(outcome.rejectedBy)
        assertEquals(['verify', 'condition', 'recipients'], calls)
        assertTrue(errors.isEmpty())
    }

    @Test
    void functionMayRemoveAStaticRecipient() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> staticRecipients.findAll { String r -> r != 'jano' } }

        assertEquals(['anna'], evaluator().evaluate(type, PROFILE, event(), ['jano', 'anna']).recipients)
    }

    @Test
    void functionMayReplaceTheRecipientsCompletely() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> ['peter'] }

        assertEquals(['peter'], evaluator().evaluate(type, PROFILE, event(), ['jano']).recipients)
    }

    @Test
    void emptyResultMeansNobodyIsNotified() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> [] }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertTrue(outcome.notify)
        assertTrue(outcome.recipients.isEmpty())
    }

    @Test
    void nullResultIsTreatedAsEmpty() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> null }

        assertTrue(evaluator().evaluate(type, PROFILE, event(), ['jano']).recipients.isEmpty())
    }

    @Test
    void functionCannotModifyTheStaticRecipientsOfTheProfile() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> staticRecipients.add('x'); staticRecipients }
        List<String> input = ['jano']

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), input)

        assertEquals(['jano'], input, 'the caller list must not be touched')
        assertEquals(['jano'], outcome.recipients, 'a function that fails on the read-only input falls back to it')
        assertEquals(1, errors.size())
    }

    // ---- rejection --------------------------------------------------

    @Test
    void verifyFalseRejectsAndSkipsTheOtherFunctions() {
        ScriptedType type = new ScriptedType()
        type.verifyBody = { false }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertFalse(outcome.notify)
        assertEquals('verify', outcome.rejectedBy)
        assertTrue(outcome.recipients.isEmpty())
        assertEquals(['verify'], calls)
    }

    @Test
    void conditionFalseRejectsAndSkipsRecipients() {
        ScriptedType type = new ScriptedType()
        type.conditionBody = { false }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertFalse(outcome.notify)
        assertEquals('condition', outcome.rejectedBy)
        assertEquals(['verify', 'condition'], calls, 'recipients must not be computed for a rejected event')
    }

    // ---- failures never reach the caller ---------------------------------

    @Test
    void exceptionInVerifyMeansDoNotNotify() {
        ScriptedType type = new ScriptedType()
        type.verifyBody = { throw new IllegalStateException('boom') }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertFalse(outcome.notify)
        assertEquals('verify', outcome.rejectedBy)
        assertEquals(1, errors.size())
        assertTrue(errors[0].contains('verify') && errors[0].contains('boom') && errors[0].contains('NPR-TSK-1'), errors[0])
    }

    @Test
    void exceptionInConditionMeansDoNotNotify() {
        ScriptedType type = new ScriptedType()
        type.conditionBody = { throw new NullPointerException('npe') }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertFalse(outcome.notify)
        assertEquals('condition', outcome.rejectedBy)
        assertEquals(1, errors.size())
    }

    @Test
    void exceptionInRecipientsFallsBackToTheStaticRecipients() {
        ScriptedType type = new ScriptedType()
        type.recipientsBody = { Collection<String> staticRecipients -> throw new RuntimeException('lookup failed') }

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano', 'anna'])

        assertTrue(outcome.notify, 'the event is still worth a notification')
        assertEquals(['jano', 'anna'], outcome.recipients)
        assertEquals(1, errors.size())
        assertTrue(errors[0].contains('recipients'), errors[0])
    }

    @Test
    void errorThrownByAFunctionIsContainedToo() {
        // the contract says nothing may reach the user's transaction, not even an Error
        ScriptedType type = new ScriptedType()
        type.conditionBody = { throw new StackOverflowError('deep') }

        assertFalse(evaluator().evaluate(type, PROFILE, event(), ['jano']).notify)
        assertEquals(1, errors.size())
    }

    // ---- no time limit ------------------------------------------------

    @Test
    void aSlowFunctionIsNotCutOff() {
        // there is deliberately no time limit: a slow function is the developer's problem
        ScriptedType type = new ScriptedType()
        type.conditionBody = { Thread.sleep(300); true }

        long started = System.nanoTime()
        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])
        long millis = ((System.nanoTime() - started) / 1_000_000L) as long

        assertTrue(outcome.notify)
        assertTrue(millis >= 300, "the function must have run to completion, took ${millis} ms")
        assertTrue(errors.isEmpty())
    }

    // ---- defaults -------------------------------------------------------

    @Test
    void defaultsAcceptEverythingAndKeepTheStaticRecipients() {
        NotificationProfileType type = new DefaultsOnlyType()

        NotificationProfileEvaluator.Outcome outcome = evaluator().evaluate(type, PROFILE, event(), ['jano'])

        assertTrue(outcome.notify)
        assertEquals(['jano'], outcome.recipients)
    }

    @Test
    void missingStaticRecipientsAreAnEmptyList() {
        NotificationProfileType type = new DefaultsOnlyType()

        assertTrue(evaluator().evaluate(type, PROFILE, event(), null).recipients.isEmpty())
    }

    private static class DefaultsOnlyType implements NotificationProfileType, NotificationProfileDefaults {
        String getProfileKey() { return 'notificationProfileTask' }

        Set<String> getClassTypes() { return ['TSK'] as Set }
    }
}
