// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko


import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.Entity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class RelatedProjectItemModel extends EntityModel {
    @Autowired
    Entity entity

    @Autowired
    @Lazy
    EntityRepository projectItemRepository

    @Override
    def init() {
        from ( entity.model,
                object([
                    relatedItemId: int64().generated().entityId().required()
                                .name('Related Item Id')
                                .description('System-generated unique identifier for this relationship entry'),
                    name    : string().resolve(true)
                            .description("The display name of relation, can serve as a short comment."),
                    "projectItem1": string().ref(projectItemRepository).required()
                                .name('Task Item 1')
                                .description('The first project item in the relationship link'),
                    "projectItem2": string().ref(projectItemRepository).required()
                                .name('Task Item 2')
                                .description('The second project item in the relationship link'),
                ]).name('Related Task Item').description('Represents a many-to-many relationship between two project items, allowing tasks and other items to be linked as related work')
        ).json(false)
    }
}
