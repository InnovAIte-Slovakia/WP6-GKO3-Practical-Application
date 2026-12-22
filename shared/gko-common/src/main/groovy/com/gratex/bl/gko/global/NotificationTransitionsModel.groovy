// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.global

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslState
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.ClassTypeHierarchy
import com.gratex.bl.gko.Dictionary
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.service.JsonSchemaWorkflowService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Read-only code table of every workflow transition, the source of the dropdown where an
 * administrator picks the transitions a notification profile reacts to.
 *
 * <p>The code of a row is {@code <workflowBean>-<sourceState>-<action>}; the start transition of a
 * workflow has the source state {@code start}. The same code is built by the notification
 * collector for a recorded transition, so a profile that stores this code matches it.</p>
 *
 * <p>The rows are derived from the workflow definitions of all workflow services, once, and kept.
 * Pattern: {@code EntitiesStatesModel}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationTransitionsModel extends EntityModel {

    /** Source state of the start transition of a workflow. */
    static final String START_STATE = 'start'

    @Autowired
    EnumEntity enumEntity

    @Autowired
    ApplicationContext applicationContext

    private List<Map> cache

    @Override
    def init() {
        from(enumEntity.model, object([
                workflowId  : string()
                        .name('Workflow').description('Workflow bean the transition belongs to.'),
                sourceState : string()
                        .name('Source state').description('State the transition starts in; "start" for the start transition.'),
                action      : string()
                        .name('Action').description('Name of the workflow action.'),
                targetState : string()
                        .name('Target state').description('State the transition ends in; empty when it depends on the data.'),
                classType   : string()
                        .name('Class type').description('Class type of the documents the workflow belongs to.'),
        ])).json(false)
    }

    /**
     * @return transition code as the notification collector builds it
     */
    static String code(String workflowId, String sourceState, String action) {
        return workflowId + '-' + sourceState + '-' + action
    }

    @Override
    synchronized List<? extends Map> data() {
        if (cache != null) {
            return cache
        }
        List<Map> rows = new ArrayList<>()
        Set<String> seen = new HashSet<>()

        Map<String, JsonSchemaWorkflowService> services = applicationContext.getBeansOfType(JsonSchemaWorkflowService)
        for (Map.Entry<String, JsonSchemaWorkflowService> entry : services.entrySet()) {
            JsonSchemaWorkflowService service = entry.value
            List<String> workflowBeans = service.workflowModelBeans
            if (workflowBeans == null || workflowBeans.isEmpty()) {
                continue
            }
            String classType = classTypeOf(entry.key, service)
            for (String workflowBean : workflowBeans) {
                WorkflowModel workflowModel = applicationContext.getBean(workflowBean, WorkflowModel)
                DslWorkflow workflow = workflowModel.dslWorkflow
                if (workflow == null) {
                    continue
                }
                add(rows, seen, workflowBean, START_STATE, 'start', workflow.start, classType)
                Map<String, DslState> states = workflow.states
                if (states == null) {
                    continue
                }
                for (Map.Entry<String, DslState> state : states.entrySet()) {
                    Map<String, DslAction> actions = state.value.actions
                    if (actions == null) {
                        continue
                    }
                    for (Map.Entry<String, DslAction> action : actions.entrySet()) {
                        add(rows, seen, workflowBean, state.key, action.key, action.value, classType)
                    }
                }
            }
        }
        cache = Collections.unmodifiableList(rows)
        return cache
    }

    private static void add(List<Map> rows, Set<String> seen, String workflowBean, String sourceState, String actionName,
                            DslAction action, String classType) {
        if (action == null) {
            return
        }
        String code = code(workflowBean, sourceState, actionName)
        if (!seen.add(code)) {
            return
        }
        Map<String, Object> row = new LinkedHashMap<>()
        row.put('code', code)
        row.put('name', Dictionary.get(workflowBean + '.' + sourceState) + ': ' + actionName)
        row.put('workflowId', workflowBean)
        row.put('sourceState', sourceState)
        row.put('action', actionName)
        row.put('targetState', action.state)
        row.put('classType', classType)
        rows.add(row)
    }

    private static String classTypeOf(String serviceBeanName, JsonSchemaWorkflowService service) {
        Object bean = service?.repository?.modelBean
        String classType = null
        if (bean instanceof ClassType) {
            classType = ((ClassType) bean).classType
        } else if (bean instanceof ClassTypeHierarchy) {
            classType = ((ClassTypeHierarchy) bean).classType
        }
        if (classType != null && !classType.isEmpty()) {
            return classType
        }
        return serviceBeanName.endsWith('Service') ? serviceBeanName.substring(0, serviceBeanName.length() - 'Service'.length()) : serviceBeanName
    }
}
