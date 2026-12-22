// Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.global


import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.ClassTypeHierarchy
import com.gratex.bl.gko.Dictionary
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.service.JsonSchemaWorkflowService
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import java.util.Map as MapImpl

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class EntitiesStatesModel extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Autowired
    ApplicationContext applicationContext

    private final Map<String, Pair<String,List<String>>> classTypeCache = new HashMap<>()

    @Override
    def init() {
        from(enumEntity.model, object([
                entities : array(string())
        ])).json(false)
    }

    @Override
    synchronized List<? extends Map> data() {
        synchronized (classTypeCache) {
            if (!classTypeCache.isEmpty()) {
                return buildResult()
            }

            Map<String, JsonSchemaWorkflowService> services = applicationContext.getBeansOfType(JsonSchemaWorkflowService.class)

            for (Map.Entry<String, JsonSchemaWorkflowService> entry : services) {
                String serviceBeanName = entry.getKey()
                JsonSchemaWorkflowService service = entry.getValue()

                List<String> workflowModelBeans = service.workflowModelBeans
                if (workflowModelBeans == null || workflowModelBeans.isEmpty()) {
                    continue
                }

                String entityName = serviceBeanName
                if (entityName.endsWith('Service')) {
                    entityName = entityName.substring(0, entityName.length() - 'Service'.length())
                }

                String classType = resolveClassType(entityName, service)

                for (String workflowBeanName : workflowModelBeans) {
                    WorkflowModel workflowModel = applicationContext.getBean(workflowBeanName, WorkflowModel.class)

                    MapImpl<String, ?> states = workflowModel.dslWorkflow?.states

                    if (states == null) {
                        continue
                    }

                    for (entryState in states) {
                        String stateCode = entryState.key
                        Pair<String,List<String>> pair = classTypeCache.get(stateCode)

                        if (pair == null) {

                            pair = new Pair<>(Dictionary.get( workflowBeanName + '.' + stateCode), [])
                            classTypeCache.put(stateCode, pair)
                        }

                        pair.right().add(classType)
                    }
                }
            }
        }

        return buildResult()
    }

    private List<Map> buildResult() {
        List<Map> result = new ArrayList<>()

        for ( entry in classTypeCache.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>()
            item.put('code', entry.getKey())
            item.put('name', entry.value.left())
            List<String> uniqueEntities = new ArrayList<>()
            Set<String> seen = new HashSet<>()

            for (e in entry.getValue().right() ) {
                if (seen.add(e)) {
                    uniqueEntities.add(e)
                }
            }

            item.put('entities', uniqueEntities)
            result.add(item)
        }

        return result
    }

    private String resolveClassType(String entityName, JsonSchemaWorkflowService service) {
        if (service != null && service.repository != null && service.repository.modelBean != null) {
            String ct = getClassTypeFromBean(service.repository.modelBean)
            if (ct != null) {
                return ct
            }
        }

        return entityName
    }

    private String getClassTypeFromBean(Object bean) {
        if (bean == null) {
            return null
        }
        String ct = null
        if (bean instanceof ClassType) {
            ct = ((ClassType) bean).getClassType()
        } else if (bean instanceof ClassTypeHierarchy) {
            ct = ((ClassTypeHierarchy) bean).getClassType()
        }
        if (ct != null && !ct.isEmpty()) {
            return ct
        }
        return null
    }
}