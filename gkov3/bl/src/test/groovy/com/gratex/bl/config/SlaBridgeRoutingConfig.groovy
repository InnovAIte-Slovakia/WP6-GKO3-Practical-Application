// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.config

import groovy.transform.CompileStatic

/**
 * Single definition of the customer routing data that sla-bridge depends on.
 *
 * sla-bridge ({@code SlaEventPlanner}, {@code SlaCaseRouter}) decides where an event goes from fixed legacy values:
 * the project code ({@code PROJ_A}, {@code SYSD_CUSTD}, ...), the project provider company ({@code GTI}) and the
 * project customer ({@code CUSTB}). When it creates an SLA item it also sends reference codes (lob, service type,
 * customer priority) which it prefixes with the project code ({@code SlaPayload.scoped}: {@code <project>-<code>}).
 *
 * The construction suite creates, for every entry of {@link #PROJECTS}: the project with exactly this code, its lines
 * of business ({@code <project>-<lob>}), its service types ({@code <project>-<serviceType>}) and its customer
 * priorities (the priority code is {@code <project>-<customerPriority>}). The integration tests
 * ({@code ai/integration}) read the same list, so both sides always agree.
 *
 * Companies and SLA users come from the application data files {@code data/local/0001.gti_company.json} and
 * {@code data/local/0003.sla.userInfo.json}, which the application loads at startup.
 *
 * Where the values come from (sla-bridge source, snowBridge journal 2025-02..2026-03):
 * <ul>
 *   <li>PROJ_A / PROJ_B: {@code IncidentManagementImpl.create}, {@code CustaJiraSla.createIssue}</li>
 *   <li>SYSD_CUSTD / SYSE_CUSTD: {@code JiraSlaController.createIssue}, {@code WebhooksController}</li>
 *   <li>CUSTB: {@code HttpSla.newcase}, {@code custb.PriorityList}</li>
 * </ul>
 */
@CompileStatic
class SlaBridgeRoutingConfig {

    static final String PROVIDER_GTI = 'GTI'
    static final String PROVIDER_PARTNER_E = 'PARTNER_E'
    static final String PROVIDER_PARTNER_F = 'PARTNER_F'
    static final String CUSTOMER_CUSTB = 'CUSTB'

    /** One project with a legacy routing code and the reference codes the bridge sends for it. */
    static final class RoutingProject {
        /** Project code, the key the bridge routes by. */
        final String code
        final String name
        /** Customer company code ({@code CUSTB} switches the bridge to the CUSTB rules). */
        final String customer
        /** Provider company code ({@code GTI} is the only value that reaches the Jira / ServiceNow handlers). */
        final String providerCompany
        /** Customer ticket system the project is integrated with (documentation, used by the integration test names). */
        final String system
        /** {@code customerProjectId} of the project; CUSTB NewCase finds the project by it (null = generated). */
        final String customerProjectId
        /** Unscoped lob codes the bridge sends; created as {@code <project>-<lob>}. */
        final List<String> lobs
        /** Unscoped service type codes; created as {@code <project>-<serviceType>}. */
        final List<String> serviceTypes
        /** Customer priorities; the project priority code is {@code <project>-<priority>}. */
        final List<String> priorities

        RoutingProject(String code, String name, String customer, String providerCompany, String system,
                       String customerProjectId, List<String> lobs, List<String> serviceTypes, List<String> priorities) {
            this.code = code
            this.name = name
            this.customer = customer
            this.providerCompany = providerCompany
            this.system = system
            this.customerProjectId = customerProjectId
            this.lobs = Collections.unmodifiableList(lobs)
            this.serviceTypes = Collections.unmodifiableList(serviceTypes)
            this.priorities = Collections.unmodifiableList(priorities)
        }

        String scopedLob(String lob) { "${code}-${lob}".toString() }

        String scopedServiceType(String serviceType) { "${code}-${serviceType}".toString() }

        String scopedPriority(String priority) { "${code}-${priority}".toString() }
    }

    /** Bug classes of the Custa support desk: D1..D4 -> BUGA..BUGD, plus the Jira variants. */
    private static final List<String> CUSTA_SERVICE_TYPES = ['BUG', 'BUGA', 'BUGB', 'BUGC', 'BUGD', 'CHR',
                                                               'CON', 'DTIA', 'DTIB', 'DTIC', 'INSYSI1', 'INSYSI2']

    private static final List<String> CUSTA_PRIORITIES = ['high', 'normal']

    private static final List<String> SYSD_SERVICE_TYPES = ['bugExt', 'chr_custd', 'MNT', 'consult_custd']

    private static final List<String> SYSD_PRIORITIES = ['SYSD_A', 'SYSD_B', 'SYSD_C']

    /** custb.PriorityList texts */
    private static final List<String> CUSTB_PRIORITIES = ['critical', 'carrierHigh', 'limiting', 'low',
                                                         'CUSTB_PROJY_Bezpecnostny', 'CUSTB_PROJY_Vada-A',
                                                         'CUSTB_PROJY_Vada-B', 'CUSTB_PROJY_Vada-C']

    static final List<RoutingProject> PROJECTS = Collections.unmodifiableList([
            new RoutingProject('PROJ_A', 'Project A', 'CUSTA_SP', PROVIDER_GTI, 'bridge-a-soap+jira', null,
                    ['sysA', 'uza', 'homeProduct', 'dms', 'awp', 'docEngine', 'uwTool', 'clientGeneral'],
                    CUSTA_SERVICE_TYPES, CUSTA_PRIORITIES),
            new RoutingProject('PROJ_B', 'Project B', 'CUSTA_SP', PROVIDER_GTI, 'bridge-a-soap', null,
                    ['lob_b1'], CUSTA_SERVICE_TYPES, CUSTA_PRIORITIES),
            // vendor / SYSD: Jira of the customer, SLA items and tasks
            new RoutingProject('SYSD_CUSTD', 'SYSD CUSTD', 'CUSTD', PROVIDER_GTI, 'sysd-jira', null,
                    ['SYSD_CUSTD'], SYSD_SERVICE_TYPES, SYSD_PRIORITIES),
            new RoutingProject('SYSE_CUSTD', 'SYSE CUSTD', 'CUSTD', PROVIDER_GTI, 'sysd-jira', null,
                    ['SYSE_CUSTD'], SYSD_SERVICE_TYPES, SYSD_PRIORITIES),
            // CUSTB: PartnerE SOAP (project found by customerProjectId = AffectedConfigurationItem of NewCase) and the
            // PartnerF REST/Jira project. The real code of the PartnerE project is not known: CUSTB_PROJX is a
            // placeholder, EXTERNAL_PROJ_X is the real AffectedConfigurationItem of the journal.
            new RoutingProject('CUSTB_PROJX', 'CUSTB PROJX', CUSTOMER_CUSTB, PROVIDER_PARTNER_E, 'custb-soap', 'EXTERNAL_PROJ_X',
                    ['custbu'], ['BUG'], CUSTB_PRIORITIES),
            new RoutingProject('CUSTB_PROJY', 'CUSTB PROJY', CUSTOMER_CUSTB, PROVIDER_PARTNER_F, 'partnerf', null,
                    ['custbu'], ['BUG'], CUSTB_PRIORITIES),
    ] as List<RoutingProject>)

    static RoutingProject project(String code) {
        RoutingProject p = PROJECTS.find { RoutingProject it -> it.code == code }
        if (p == null) {
            throw new IllegalArgumentException("Unknown routing project '${code}'")
        }
        return p
    }

    static List<String> projectCodes() {
        return PROJECTS.collect { RoutingProject it -> it.code }
    }
}
