// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash
package com.gratex.bl.ai.scenario

import com.gratex.bl.common.TestBase
import com.gratex.bl.init.InitDump
import com.gratex.bl.test.TestContext
import com.gratex.bl.test.TestHttp
import com.gratex.bl.test.TestSnapshot
import groovy.json.JsonOutput
import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull

/**
 * Scenario test for the reported "null reference is not cleared by update" bug on ResultingAction.
 *
 * Reported curl (RACT-26-00000022): POST update sent null for finding, opportunityAnalysis,
 * opportunity, riskAnalysis, risk and riskMeasure, but the following GET still returned the old
 * references (even after a minute, so it is not an eventual-consistency/sync issue).
 *
 * 1. Create the referenced ISO entities and a resulting action that references all of them.
 * 2. Send the exact payload shape from the reported curl (six references = null, incident/source
 *    kept, name changed to "r1 op").
 * 3. GET the resulting action and verify that the update was applied (name changed) and that the
 *    nulled references were really removed.
 *
 * The test asserts the correct behaviour, so it fails while the bug is present.
 */
@CompileStatic
class ResultingActionNullReferencesTest {

    private static final Logger LOG = LoggerFactory.getLogger(ResultingActionNullReferencesTest)

    private static final TestBase BASE_TEST = new TestBase()

    private static final String APP_GKO = 'gko'
    private static final String ROLE_ISO_TEAM = 'ISO_TEAM'

    private static final String RACT_URL = '/iso/resulting-action/'
    private static final String FINDING_URL = '/iso/finding/'
    private static final String INCIDENT_URL = '/iso/incident/'
    private static final String RISK_ANALYSIS_URL = '/iso/risk-analysis/'
    private static final String OPPORTUNITY_ANALYSIS_URL = '/iso/opportunity-analysis/'
    private static final String RISK_URL = '/iso/risk/'
    private static final String RISK_MEASURE_URL = '/iso/risk-measure/'
    private static final String OPPORTUNITY_URL = '/iso/opportunity/'
    private static final String SOURCE_URL = '/iso/source/'

    /**
     * References that the reported curl sends as null. They must be gone from the entity after
     * the update.
     */
    private static final List<String> NULLED_REFERENCES = [
            'finding',
            'opportunityAnalysis',
            'opportunity',
            'riskAnalysis',
            'risk',
            'riskMeasure'
    ]

    @Test
    void updateWithNullReferencesClearsThem() {
        String user = isoUser()
        Map scenario = createScenario(user)
        Map created = scenario.get('entity') as Map
        Map refs = scenario.get('refs') as Map

        // ── Step 1: all references must be set before the update ──────────────────
        for (String property : NULLED_REFERENCES) {
            assertEquals(refs.get(property), refCode(created, property),
                    "Reference '${property}' must be set before the update - scenario cannot reproduce the bug otherwise")
        }
        assertEquals(refs.get('incident'), refCode(created, 'incident'),
                'Reference incident must be set before the update')
        assertEquals(refs.get('source'), refCode(created, 'source'),
                'Reference source must be set before the update')

        // ── Step 2: POST the reported curl payload with nulled references ────────
        applyCurlUpdate(scenario, user)

        // ── Step 3: GET and verify the update was applied and references cleared ─
        String code = scenario.get('code') as String
        Map updated = TestContext.withUserAndApp(user, APP_GKO, () -> {
            TestHttp.getEntityMap(RACT_URL + code)
        }) as Map

        assertEquals('r1 op', updated.get('name') as String,
                'The update must be applied - name must change to "r1 op"')
        assertNullReferences(updated, 'immediate GET')
        assertEquals(refs.get('incident'), refCode(updated, 'incident'),
                'Reference incident must stay set - the reported curl did not send it as null')
        assertEquals(refs.get('source'), refCode(updated, 'source'),
                'Reference source must stay set - the reported curl did not send it as null')
    }

    @Test
    void updateWithNullReferencesSurvivesCacheRelease() {
        String user = isoUser()
        Map scenario = createScenario(user)
        String code = scenario.get('code') as String

        applyCurlUpdate(scenario, user)

        // The reporter explicitly ruled out a synchronization/cache issue - release the cache
        // and verify the references are still gone.
        TestContext.withUserAndApp(user, APP_GKO, () -> {
            TestHttp.post('/cache/release', null, [:])
        })

        Map updated = TestContext.withUserAndApp(user, APP_GKO, () -> {
            TestHttp.getEntityMap(RACT_URL + code)
        }) as Map
        assertNullReferences(updated, 'GET after /cache/release')

        // Verify the persisted state directly, bypassing the entity read cache.
        List rows = TestContext.withUserAndApp(user, APP_GKO, () -> {
            TestHttp.getRql(RACT_URL, "eq(code,${code})")
        }) as List
        assertEquals(1, rows.size(), "Resulting action ${code} must be found by RQL")
        assertNullReferences(rows.first() as Map, 'RQL after /cache/release')
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Scenario helpers
    // ─────────────────────────────────────────────────────────────────────────────

    private static String isoUser() {
        return TestContext.getRandomUserInRole(ROLE_ISO_TEAM)
    }

    /**
     * Creates all referenced ISO entities and a resulting action that references them.
     *
     * @return map with keys: code (ResultingAction code), refs (reference codes), entity (created ResultingAction)
     */
    private static Map createScenario(String user) {
        Map<String, String> refs = TestContext.withUserAndApp(user, APP_GKO, () -> {
            Map<String, String> values = new LinkedHashMap<String, String>()
            values.put('risk', requireSeededCode(RISK_URL, 'risk'))
            values.put('riskMeasure', requireSeededCode(RISK_MEASURE_URL, 'riskMeasure'))
            values.put('opportunity', requireSeededCode(OPPORTUNITY_URL, 'opportunity'))
            values.put('source', requireSeededCode(SOURCE_URL, 'source'))
            values.put('finding', createEntityCode(FINDING_URL, findingBody()))
            values.put('incident', createEntityCode(INCIDENT_URL, incidentBody()))
            values.put('riskAnalysis', createEntityCode(RISK_ANALYSIS_URL, analysisBody('risk')))
            values.put('opportunityAnalysis', createEntityCode(OPPORTUNITY_ANALYSIS_URL, analysisBody('opportunity')))
            return values
        })

        Map created = TestContext.withUserAndApp(user, APP_GKO, () -> {
            Map<String, Object> body = new LinkedHashMap<String, Object>()
            body.put('name', "r1 op initial ${System.currentTimeMillis()}")
            for (Map.Entry<String, String> entry : refs.entrySet()) {
                body.put(entry.getKey(), entry.getValue())
            }

            Response response = TestHttp.createEntity(RACT_URL, body)
            String code = TestHttp.id(response)
            assertNotNull(code, 'ResultingAction creation failed - no id in Location header')

            Map entity = TestHttp.getEntityMap(RACT_URL + code)
            Map result = new LinkedHashMap()
            result.put('code', code)
            result.put('refs', refs)
            result.put('entity', entity)
            return result
        })

        return created
    }

    /**
     * Sends the update payload exactly as reported in the curl. Only _revision is taken from the
     * current entity (the client also sends a revision).
     */
    private static void applyCurlUpdate(Map scenario, String user) {
        String code = scenario.get('code') as String
        Map refs = scenario.get('refs') as Map

        TestContext.withUserAndApp(user, APP_GKO, () -> {
            Map current = TestHttp.getEntityMap(RACT_URL + code)
            Map revision = current.get('_revision') as Map

            Map<String, Object> incidentRef = new LinkedHashMap<String, Object>()
            incidentRef.put('code', refs.get('incident'))
            Map<String, Object> sourceRef = new LinkedHashMap<String, Object>()
            sourceRef.put('code', refs.get('source'))
            Map<String, Object> revisionRef = new LinkedHashMap<String, Object>()
            revisionRef.put('revisionId', revision.get('revisionId'))
            revisionRef.put('wsRevisionId', revision.get('wsRevisionId'))

            Map<String, Object> update = new LinkedHashMap<String, Object>()
            update.put('finding', null)
            update.put('opportunityAnalysis', null)
            update.put('incident', incidentRef)
            update.put('source', sourceRef)
            update.put('opportunity', null)
            update.put('name', 'r1 op')
            update.put('_revision', revisionRef)
            update.put('riskAnalysis', null)
            update.put('risk', null)
            update.put('riskMeasure', null)

            String json = JsonOutput.toJson(update)
            LOG.info('POST {} with the reported null-reference payload: {}', RACT_URL + code, json)
            TestHttp.post(RACT_URL + code, null, json, 201)
        })
    }

    private static Map<String, Object> findingBody() {
        Map<String, Object> body = new LinkedHashMap<String, Object>()
        body.put('name', "Scenario finding ${System.currentTimeMillis()}")
        return body
    }

    private static Map<String, Object> incidentBody() {
        Map<String, Object> body = new LinkedHashMap<String, Object>()
        body.put('name', "Scenario incident ${System.currentTimeMillis()}")
        body.put('dateOfIncident', LocalDateTime.now())
        body.put('place', 'Scenario place')
        body.put('reason', 'Scenario reason')
        return body
    }

    private static Map<String, Object> analysisBody(String kind) {
        Map<String, Object> body = new LinkedHashMap<String, Object>()
        body.put('name', "Scenario ${kind} analysis ${System.currentTimeMillis()}")
        body.put('validFrom', LocalDateTime.now())
        return body
    }

    private static String createEntityCode(String url, Map<String, Object> body) {
        Response response = TestHttp.createEntity(url, body)
        String code = TestHttp.id(response)
        assertNotNull(code, "Entity creation failed for ${url} - no id in Location header")
        return code
    }

    private static String requireSeededCode(String url, String label) {
        List<Map<String, Object>> rows = TestHttp.getRql(url, 'limit(1)')
        assert rows != null && !rows.isEmpty() : "No seeded ${label} found via ${url}"
        String code = rows.first().get('code') as String
        assertNotNull(code, "Seeded ${label} via ${url} has no code")
        return code
    }

    /**
     * Reference properties are returned as maps ({code, ...}) but may also be plain codes.
     * Return the code in both cases, or null when the reference is not present.
     */
    private static String refCode(Map entity, String property) {
        Object value = entity.get(property)
        if (value == null) {
            return null
        }
        if (value instanceof Map) {
            return ((Map) value).get('code') as String
        }
        return value as String
    }

    private static void assertNullReferences(Map entity, String phase) {
        for (String property : NULLED_REFERENCES) {
            assertNull(refCode(entity, property),
                    "Reference '${property}' was sent as null (${phase}) but is still present: ${entity.get(property)}")
        }
    }
}
