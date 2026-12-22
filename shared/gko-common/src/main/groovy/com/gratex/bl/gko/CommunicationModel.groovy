// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EventInterface
import com.gratex.bl.model.Entity
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
/**
 * Represents communication events attached to project items
 */
class CommunicationModel extends EntityModel implements ClassTypeHierarchy, CommunicationThread {

    @Autowired
    ProjectItemInterface projectItemInterface

    @Autowired
    EventInterface eventInterface

    @Autowired
    NoteInterface noteInterface

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    @Lazy
    EntityRepository projectItemRepository

    @Override
    def init() {
        from(projectItemInterface.model.exclude(['name', 'work']).override ( 'parentItem',
                prop -> prop.asProperty().calculated().ref(projectItemRepository,false)),
                eventInterface.model,
                object([
                        note    : noteInterface.model
                                .name('Note')
                                .description('The note content for this communication event'),
                        customerUser : string()
                                .name('Customer User')
                                .description('Identifier or name of the customer-side user involved in this communication event'),
                        entityClassType : string().calculated()
                                .name('Entity Class Type')
                                .description("Class type of the entity this communication belongs to (e.g. PRJ, TSK, BUG, SBUG, BRQ, AUD)"),
                        parentId : string().ref('workCommunicationItemRepository')
                                .name('Parent Feed Item')
                                .description('Code of the feed item (communication or work item) this entry replies to; used for threaded replies'),
                ]).name('Communication').description('Records a customer communication event associated with an SLA item or project')).json(false)
                .inputRule(function('validateParentId').description("""\
Validates that parentId references an existing communication or work item from the same entity. \
Rejects comments and feed items that belong to a different entity. \
On update it also rejects self-replies and cycles in the reply thread."""), ctx -> {
                    Object parentId = normalizeParentId(ctx.entityMap.get('parentId'))
                    String entityId = directParentCode(ctx.entityMap)
                    Object ownId = ctx.repository.entityId(ctx.entityMap)
                    validateParentCommunication(ctx, entityId, parentId, ownId != null ? ownId.toString() : null)
                })
    }

    @Override
    List<String> getParentClassTypes() {
        return ['TSK','MIL','PRJ','SBUG','SCHR','SSUP', 'ISU']
    }

    @Override
    String getClassType() { 'CMNT' }
}
