// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.RevisionModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class WorkCommunicationItemModel extends EntityModel {

    private static final Map<String, List<String>> ATTACHMENT_SOURCES = [
            CMT : ['commentService', 'common/comment'],
            CMNT: ['communicationService', 'pm/communication'],
            WIT : ['workItemService', 'pm/work-item']
    ]

    @Autowired
    NoteInterface noteInterface
    @Autowired
    RevisionModel revisionModel

    @Autowired
    EntityRepository gkoUserInfoRepository

    @Override
    def init() {
        def base = from(
                object([
                        code            : string().entityId()
                                .name('Code'),
                        classType       : string()
                                .name('Class Type'),
                        parentProject       : string()
                                .name('Parent Project'),
                        entityId         : string()
                                .name('Entity Id'),
                        entityClassType       : string()
                                .name('Entity Class Type'),
                        parentId        : string()
                                .name('Parent Feed Item')
                                .description('Code of the feed item this entry replies to; null for root comments, root communications and root work items'),
                        note             : noteInterface.model,
                        _revision: revisionModel.model,
                        workDate : date(),
                        user  : string().ref(gkoUserInfoRepository),
                        workHours: duration()
                                .description('Work duration logged in the underlying work item; null for comments and communications.')

                ])
        ).json(false).readRule('addDefaultValues', ctx -> {
            if ( !ctx.entityMap.workDate)
                ctx.entityMap.workDate = ctx.transactionContext.getLocalDate( ctx.entityMap.dateTime('_revision.created.date'))
            if ( !ctx.entityMap.user)
                ctx.entityMap.user = ctx.entityMap.string('_revision.created.user')
        })

        return GkoUtils.allUserInfoRef(base, '_revision.created.user', '_revision.modified.user')
    }
}