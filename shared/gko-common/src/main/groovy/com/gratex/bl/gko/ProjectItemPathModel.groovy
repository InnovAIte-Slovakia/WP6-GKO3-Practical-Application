// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectItemPathModel extends EntityModel {

    @Override
    def init() {
        from (
                object([
                        pathId: int32().entityId()
                                .name('Path Id')
                                .description('System-generated unique identifier for this path entry'),
                        code : string()
                                .name('Code')
                                .description('Code of the project item at this hierarchy level'),
                        classType: string()
                                .name('Class Type')
                                .description('Class type of the ancestor project item (e.g. PRJ, TSK, MIL, BUG)'),
                        parentId: string()
                                .name('Parent Id')
                                .description('Entity code of the ancestor project item at this path level'),
                        level : int32(),
                        directParent: bool()
                                .name('Direct Parent')
                                .description('Indicates whether this entry is the immediate parent of the current item'),
                ]).name('Project Item Path').description('Represents a single ancestor entry in the hierarchical path from the root project down to a project item')
                        .createIndex(index([ 'code' ]).name('idx_path_code'))
                        .createIndex(index(['parentId', 'code' , 'directParent']).name('idx_path_parent_code'))
        ).json(false)
    }
}
