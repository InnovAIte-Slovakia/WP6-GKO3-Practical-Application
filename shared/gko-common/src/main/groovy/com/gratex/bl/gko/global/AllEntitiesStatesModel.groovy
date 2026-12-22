// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.global


import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslState
import com.gratex.bl.gko.Dictionary
import com.gratex.bl.gko.GkoColorEnumEntity
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.service.JsonSchemaWorkflowService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import java.util.Map as MapImpl

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class AllEntitiesStatesModel extends EntityModel {

    @Autowired
    GkoColorEnumEntity gkoColorEnumEntity

    @Autowired
    ApplicationContext applicationContext

    private List<Map> cache

    @Override
    def init() {
        DslObject result = from(gkoColorEnumEntity.model,
                object([
                        workflowId: string().required().calculated().resolve(),
                        state     : object([
                                code: string(),
                                name: string()
                        ]).required().calculated().resolve()
                                .name("Workflow state")
                                .description("Current workflow state"),
                        action    : string().persistent(false).internal()
                                .name("Workflow action")
                                .description("Workflow action resolving")
                ])
        ).json(false)

        result.path('colorPalette').asProperty().resolve()
        result.path('colorId').asProperty().resolve()

        return result
    }

    @Override
    synchronized List<? extends Map> data() {
        if (cache != null) {
            return cache
        }

        Map<String, Map<String, Object>> statesByCode = new LinkedHashMap<>()

        Map<String, JsonSchemaWorkflowService> services = applicationContext.getBeansOfType(JsonSchemaWorkflowService.class)

        for (Map.Entry<String, JsonSchemaWorkflowService> entry : services) {
            JsonSchemaWorkflowService service = entry.getValue()

            List<String> workflowModelBeans = service.workflowModelBeans
            if (workflowModelBeans == null || workflowModelBeans.isEmpty()) {
                continue
            }

            for (String workflowBeanName : workflowModelBeans) {
                WorkflowModel workflowModel = applicationContext.getBean(workflowBeanName, WorkflowModel.class)

                MapImpl<String, DslState> states = workflowModel.dslWorkflow?.states

                if (states == null) {
                    continue
                }

                for (Map.Entry<String, DslState> entryState : states.entrySet()) {
                    DslState state = entryState.getValue()
                    String stateCode = entryState.getKey()
                    String code = workflowBeanName + '-' + stateCode

                    if (statesByCode.containsKey(code)) {
                        continue
                    }

                    Map<String, Object> item = new LinkedHashMap<>()
                    Object stateName = state?.name ?: Dictionary.get(workflowBeanName + '.' + stateCode)
                    item.put('code', code)
                    item.put('name', stateName)
                    item.put('workflowId', workflowBeanName)
                    item.put('state', [code: stateCode, name: stateName])
                    item.put('colorPalette', state?.colorPalette)
                    item.put('colorId', state?.colorId)
                    statesByCode.put(code, item)
                }
            }
        }

        cache = new ArrayList<>(statesByCode.values())
        return cache
    }
}