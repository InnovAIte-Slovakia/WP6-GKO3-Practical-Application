// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: the sla bridge event uses the configurable retry policy (sla.bridge.retry.max/delay) instead of a hardcoded 5
// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.sla.bridge.SlaBridgeEventParams
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import java.time.Duration

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class TaskItemInterface extends EntityModel implements ProjectTagsField , CommunicationField    {

    @Autowired
    CommunicationModel communicationModel

    @Autowired
    ProjectEntityInterface projectEntityInterface

    /** total number of delivery attempts of the sla bridge event (1 attempt + retries) */
    @Value('${sla.bridge.retry.max:10}')
    int slaBridgeRetryMax

    /** pause between two attempts of the sla bridge event delivery in seconds */
    @Value('${sla.bridge.retry.delay:300}')
    long slaBridgeRetryDelaySeconds

    @Autowired
    EntityRepository projectRepository,
            projectEnvironmentRepository,
                     projectLobRepository,
                     projectTagRepository,
                     controllingCategoryRepository,
                     controllingProjectRepository

    @Override
    def init() {
        DslObject model = from(projectEntityInterface.model,
                object([

                        environment          : string().ref(reference(projectEnvironmentRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                            .description("""The related environment for this task (e.g. DEV, TEST, PROD), if it make sense. References the project environment code table. 
                                    For bug it can be reported environment, for support tasks it can be the target environment"""),

                        reopenCount          : int32().calculated()
                            .description("Number of times this task has been reopened after being closed. Calculated automatically by the system."),

                        projectTags : projectTagsField(),

                        lob                  : string().ref(reference(projectLobRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                            .description("Line of business this task is associated with. References the project line-of-business code table."),
                        //                      milestone : milestoneModel.model,

                        ranking              : int32()
                            .description("Secondary ordering value used to rank tasks within the same priority level. Lower values indicate higher importance."),

                        // customer Sla Id is used in task to external jira integration

                        solutionNote    : historyCommunicationField('solution', 'Solution'),
                        customerInternalSlaId            : string()//ID v Jira
                                .description("Internal SLA identifier used by the sla-bridge integration app. Only non empty Ids are synchronized."),

                        controllingItems     : array(object(
                                category: string().ref(controllingCategoryRepository)
                                    .description("Controlling category assigned to this cost allocation entry. References the controlling category code table."),
                                projectTag: string().ref(projectTagRepository)
                                    .description("Project tag associated with this controlling entry. References the project tag code table."),
                                project: string().ref(controllingProjectRepository)
                                    .description("Controlling project this entry is allocated to. References the controlling project code table."),
                                weight: int32()
                                    .description("Relative weight of this controlling entry used for cost distribution calculations.")
                        ))
                            .description("List of controlling (cost allocation) entries associated with this task, used for financial reporting."),


                ])
        )
                .saveRule("slaBridgeEvent", ctx -> createSlaBridgeEvent(ctx) )
        projectTagsRule(model)
                .json(false)
                .description("Shared interface model for all task-based entities in the project management module. Captures task assignment roles (solver, approver, tester, analyst), priority, type, category, progress, tags, environment, and controlling cost allocation entries.")


    }

    void createSlaBridgeEvent(RuleContext ctx) {
        String customerInternalSlaId = ctx.entityMap.string('customerInternalSlaId')
        if ( customerInternalSlaId == null )
            return

        MapExt project = projectRepository.getByEntityId(ctx.entityMap.parentProject)
        String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()

        if ( ((List<String>)project.get('applicationFeatures') )?.contains('esb-off'))
            return

        // the bridge replays the original customer calls from the changed (new) values, see SlaBridgeEventParams
        Map<String, Object> params = SlaBridgeEventParams.build(ctx, project, classType)
        if (params.get('diff') == null && params.get('action') == null && !((Boolean) params.get('created')))
            return

        //if project has the sla bridge feature, add the event
        if ( !ctx.transactionContext.eventScope)
            ctx.getRepository().addEvent(ctx.entityMap,
                    new Event (
                            beanName:  'slaBridgeEventHandler',
                            parameters : params,
                            maxRetryCount: slaBridgeRetryMax,
                            nextRetryDelay: Duration.ofSeconds(slaBridgeRetryDelaySeconds)
                    )
                    , ctx.transactionContext)

    }
}
