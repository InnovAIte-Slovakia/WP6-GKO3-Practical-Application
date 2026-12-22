// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.gko


import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EventInterface
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.time.Duration

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
/**
 * Represents smaller amount of work attached to task items when more developers are working on the same task
 */
class WorkItemModel extends EntityModel implements ClassTypeHierarchy, CommunicationThread {

    @Autowired
    EventInterface eventInterface

    @Autowired
    ProjectItemInterface projectItemInterface

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    @Lazy
    EntityRepository projectItemRepository

    @Autowired
    EntityRepository projectMemberRepository

    @Autowired
    EntityRepository gkoUserInfoRepository

    @Autowired
    NoteInterface noteInterface

    @Override
    String getClassType() {
        return 'WIT'
    }

    @Override
    List<String> getParentClassTypes() {
        return ['TSK','MIL','PRJ','SBUG','SCHR','SSUP']
    }

    @Override
    def init() {
        from(projectItemInterface.model.exclude(['name']).override ( 'parentItem',
                prop -> prop.asProperty().calculated().ref('projectItemRepository',false)),
                eventInterface.model,
                object([
                    note             : noteInterface.model
                            .name('Note')
                            .description('The note content for this work item'),
                    workDate  : date(),
                    user  : string().ref(gkoUserInfoRepository,false),
                    workHours  : duration().defaultValue(Duration.ZERO)
                    .description("Work duration logged in this work item. Defaults to zero if not specified."),
                    parentId : string().ref('workCommunicationItemRepository')
                            .name('Parent Feed Item')
                            .description('Code of the feed item (communication or work item) this work item replies to')

        ])).initRule(function('calculateWork').description("""\
Initialises the workHours field to zero if not provided. \
Looks up the user's project role by traversing the parent item's path to find the associated project. \
Validates that the user is a registered project member; raises an error if not. \
Propagates the logged work hours to the work summary of all ancestor project items, \
adding to the total and updating the per-role split accordingly."""), ctx -> {
            if ( !ctx.entityMap.containsKey('workHours'))
                ctx.entityMap.workHours = Duration.ZERO
            if ( !ctx.entityMap.containsKey('workDate'))
                ctx.entityMap.workDate = ctx.transactionContext.transactionDate
            if ( !ctx.entityMap.containsKey('user'))
                ctx.entityMap.user = ctx.transactionContext.currentUser

            String user = ctx.entityMap.string('user')

            //find dev role for the user
            Map parent = ctx.entityMap.list('path').find(item->item.bool('directParent'))
            String parentItem = parent.string('parentId')

            if (parentItem != null) {
                EntityService service = ProjectItemInterface.getServiceByClassType(parent.string('classType'))
                MapExt directParent = service.repository.getByEntityId(parentItem) //loads from cache actually
                if (directParent == null)
                    return //should never happen

                ListExt<MapExt> parentPath = directParent.list('path')
                if (parentPath == null)
                    return //should never happen

                Collection<String> projectIds = parentPath.findResults(item ->
                        'PRJ'.equals(item.string('classType')) ? item.string('parentId') : null)


                MapExt projectMember = projectMemberRepository.find(Filters.and(
                        Filters.in('project', projectIds),
                        Filters.eq('user', user)
                )).first()

                //assert member is not defined
                if (projectMember == null) {
                    ctx.error("User $user not defined in project roles")
                    return
                }

                String role = projectMember.string('role')

                Duration workHours = ctx.entityMap.duration('workHours')
                if (workHours == null || workHours.isZero())
                    return

                addWork( directParent, role, workHours )

                projectItemInterface.applyWork(ctx, ctx.entityMap.list('path'), 1)
                Collection<String> parentIds = parentPath.collect(item -> item.string('parentId'))
                parentIds.add(directParent.string('code'))


                for ( pathItem in ctx.entityMap.list('path')) {
                    if ( pathItem.bool('directParent'))
                        continue
                    service = ProjectItemInterface.getServiceByClassType(pathItem.string('classType'))
                    service.update(pathItem.parentId, (Map)null, ectx -> {
                        addWork( ectx.entityMap, role, workHours)
                    })
                }

            }
        }).json(false)
                .description("Entity model for a work item (classType WIT). Represents a discrete unit of work logged by a developer against a task-based project item. Captures the user, hours worked, and date, and automatically propagates the work hours to the work summary of all ancestor project items in the hierarchy.")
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


    void addWork(MapExt entity , String role, Duration workHours) {
        MapExt work = entity.makeMap('work')
        Duration totalWorkHours = work.duration('totalWorkHours')
        if (totalWorkHours == null) {
            totalWorkHours = Duration.ZERO
        }

        work.totalWorkHours = totalWorkHours.plus(workHours)
        if ( role == null)
            return

        ListExt<MapExt> split = work.makeList('split')
        MapExt roleSplit = split.find(item -> role.equals(item.string('role')))
        if (roleSplit == null)
            split.addMap([
                    role     : role,
                    workHours: workHours,
                    code     : entity.code
            ])
        else {
            Duration roleWorkHours = roleSplit.duration('workHours')
            roleSplit.workHours = roleWorkHours == null ? workHours : roleWorkHours.plus(workHours)
        }
    }
}
