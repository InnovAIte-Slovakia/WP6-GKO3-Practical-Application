// Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5
package com.gratex.bl.gko.global

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.ClassTypeHierarchy
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import com.gratex.bl.service.JsonSchemaWorkflowService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Read-only code table of the editable fields of every document type, the source of the dropdown
 * where an administrator picks the fields whose change a notification profile reacts to.
 *
 * <p>The code of a row is {@code <classType>.<field>}. Only editable properties are listed: the
 * calculated, internal and framework maintained ones cannot be changed by a user and so never
 * trigger a notification of their own.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.40, used model litellm/google/claude-sonnet-5-5</p>
 */
@CompileStatic
@Component
class NotificationFieldsModel extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Autowired
    ApplicationContext applicationContext

    private List<Map> cache

    @Override
    def init() {
        from(enumEntity.model, object([
                classType : string()
                        .name('Class type').description('Class type of the documents the field belongs to.'),
                field     : string()
                        .name('Field').description('Name of the editable field.'),
        ])).json(false)
    }

    /**
     * @return field code as stored in a notification profile
     */
    static String code(String classType, String field) {
        return classType + '.' + field
    }

    @Override
    synchronized List<? extends Map> data() {
        if (cache != null) {
            return cache
        }
        List<Map> rows = new ArrayList<>()
        Set<String> seen = new HashSet<>()

        Map<String, JsonSchemaWorkflowService> services = applicationContext.getBeansOfType(JsonSchemaWorkflowService)
        for (JsonSchemaWorkflowService service : services.values()) {
            Object bean = service?.repository?.modelBean
            String classType = null
            if (bean instanceof ClassType) {
                classType = ((ClassType) bean).classType
            } else if (bean instanceof ClassTypeHierarchy) {
                classType = ((ClassTypeHierarchy) bean).classType
            }
            if (classType == null || classType.isEmpty() || !(bean instanceof EntityModel)) {
                continue
            }
            DslObject model = ((EntityModel) bean).model
            for (String field : new TreeSet<String>(model.editableProperties)) {
                String code = code(classType, field)
                if (!seen.add(code)) {
                    continue
                }
                Map<String, Object> row = new LinkedHashMap<>()
                row.put('code', code)
                row.put('name', code)
                row.put('classType', classType)
                row.put('field', field)
                rows.add(row)
            }
        }
        cache = Collections.unmodifiableList(rows)
        return cache
    }
}
