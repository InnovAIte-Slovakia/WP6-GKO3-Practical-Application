// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash: skip copyProjectItem sync for CMNT
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EventInterface
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.CloneUtils
import com.gratex.bl.util.FastUtils
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.time.Duration

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ProjectItemInterface extends EntityModel {

    @Autowired
    EntityModel coreEntity

    @Autowired
    EventInterface eventInterface

    @Autowired
    EntityRepository projectRoleRepository

    @Autowired
    @Lazy
    EntityRepository projectItemRepository

    @Autowired
    @Lazy
    EntityService projectItemService

    @Lazy @Autowired
    EntityRepository milestoneRepository

    @Lazy @Autowired
    EntityRepository projectRepository

    static EntityService getServiceByClassType(String classType) {
        switch ( classType) {
            case 'TSK' : return ApplicationEnvironment.applicationContext.getBean('taskService', EntityService )
            case 'PRJ' : return ApplicationEnvironment.applicationContext.getBean('projectService', EntityService )
            case 'MIL' : return ApplicationEnvironment.applicationContext.getBean('milestoneService', EntityService )
            case 'ISU' : return ApplicationEnvironment.applicationContext.getBean('issueService', EntityService)
            case 'SBUG' : return ApplicationEnvironment.applicationContext.getBean('slaBugService', EntityService )
            case 'SCHR' : return ApplicationEnvironment.applicationContext.getBean('slaChrService', EntityService)
            case 'SSUP' : return ApplicationEnvironment.applicationContext.getBean('slaSupportService', EntityService)
        }
        return null
    }

    static Collection<String> projectsFromPath(EntityContext ctx) {
        ListExt<MapExt> path = ctx.entityMap.list('path')
        return path == null ? [] : path.findResults( item -> item.string('classType') == 'PRJ' ? item.string('parentId'): null)
    }

    void calculateParentRefs(EntityContext ctx) {
        ListExt<MapExt> path = ctx.entityMap.list('path')
        if ( path == null)
            return
        List<MapExt> reversedPath = path.sort( (a,b) -> b.int32('level') <=> a.int32('level'))
        ctx.entityMap.parentProject = reversedPath.find(item->item.string('classType') == 'PRJ')?.string('parentId')
        ctx.entityMap.parentSlaRequest = reversedPath.find(item->item.string('classType') in ['SBUG','SCHR','SSUP'])?.string('parentId')


        String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
        if ( classType == 'MIL')
            ctx.entityMap.parentMilestone = reversedPath.find(item->item.string('classType') == 'MIL')?.string('parentId')

    }

    /**
     Recalculates the ancestor path array when the parentItem changes.
     Compares the new parent's path with the existing path to detect changes,
     then adjusts work hour aggregations on affected ancestors (subtracting from old parents, adding to new parents).
     Rebuilds the path list from the new parent's path plus the direct parent entry.
     */
    void calculatePath(EntityContext ctx) {

        String parentItem = ctx.entityMap.string('parentItem')
        if (parentItem != null) {
            ctx.entityMap.remove('parentItem')
            MapExt directParent = projectRepository.getByEntityId(parentItem) ?: projectItemRepository.getByEntityId(parentItem)
            if ( directParent == null ) {
                ctx.error('Referential integrity error, parentItem must be Id from project or project item')
                return //should never happen
            }

            List<String> parentClassTypes = ((ClassTypeHierarchy) ctx.repository.modelBean).getParentClassTypes()
            String directParentClassType = directParent.string('classType')?:'PRJ'

            if (parentClassTypes != null && !parentClassTypes.contains(directParentClassType))
                ctx.error("Direct parent classType $directParentClassType is not allowed. Expected one of $parentClassTypes")

            ListExt<MapExt> newPath = directParent.list('path')
            ListExt<MapExt> oldPath = ctx.entityMap.list('path')

            int i = 0

            if (oldPath != null && newPath != null) {
                for (; i < newPath.size(); i++) {
                    if (oldPath.size() == i)
                        break
                    MapExt oldParent = oldPath[i]
                    MapExt newParent = newPath[i]
                    if (!FastUtils.equal(newParent.string('code'), oldParent.string('code')))
                        break
                }

                //no change of parent
                if (i == newPath.size() && i == oldPath.size())
                    return

            }

            //update work hours for changed parents
            if (oldPath != null && oldPath.size() >= i + 1) {
                //unassign work items
                applyWork(ctx, oldPath.subList(i, oldPath.size()), -1)
            }

            if (newPath != null && newPath.size() >= i + 1) {
                applyWork(ctx, newPath.subList(i, newPath.size()), 1)
            }

            ListExt<MapExt> path = ctx.entityMap.makeList('path')
            path.clear()
            int level = 1
            if (newPath != null)
                for (item in newPath) {
                    path.addMap([
                            classType   : item.string('classType'),
                            parentId    : item.string('parentId'),
                            level       : level,
                            directParent: false
                    ])
                    level++
                }

            path.addMap([
                    classType   : directParentClassType,
                    parentId    : directParent.string('code'),
                    level       : level,
                    directParent: true
            ])

            //TODO: update paths for all children

        }
    }

    @Override
    def init() {
        from(coreEntity.model, eventInterface.model, object([

                name    : string().required().resolve(true)
                    .description("The display name of the project item (e.g. project, task, bug, milestone). Required for all item types."),

                parentItem: string().persistent(false).required()
                    .description("Reference to the parent project item in the hierarchy. Not persisted directly — used to compute the path. References the project item repository."),

                path      : array(object([
                        pathId   : int64().generated().itemId().required()
                            .description("System-generated unique identifier for this path entry row."),
                        code     : string().required().parentRef().ref(projectItemRepository)
                            .description("Code of the project item at this level of the hierarchy. References the project item repository."),
                        classType: string().required()
                            .description("Class type of the ancestor item at this path level (e.g. PRJ, TSK, BUG)."),
                        parentId : string().required()
                            .description("Entity code of the parent project item at this path level."),
                        level : int32(),
                        directParent : bool().required()
                            .description("Indicates whether this path entry represents the immediate (direct) parent of the current item.")
                            //Priklad :
                            // 1. Project, ktory ma parentProject. Tu je to jednoduche, parentProjekt je directParent projektu
                            // 2. Mam task, ktory ma odkaz na projekt a odkaz na milestone. directParent je milestone
                            // 3. Mam task, ktory ma odkaz na projekt a odkaz na milestone a relatedTask, directParent je relatedTask
                ]).json(false).sub(collection('project.item.path').global())
                ).calculated()
                    .description("Ordered list of ancestor project items forming the full hierarchy path from the root project down to the direct parent. Calculated automatically when parentItem changes."),

                work      : object([
                        totalWorkHours: duration().required()
                            .description("Total work duration allocated to this project item, aggregated across all role splits."),
                        split         : array(object([
                                itemId : int64().generated().itemId().required()
                                    .description("System-generated unique identifier for this work split entry."),
                                role     : string().ref(projectRoleRepository)
                                    .description("Project role this work split is allocated to. References the project role code table."),
                                code     : string().required().parentRef()
                                    .description("Code of the parent project item work record this split belongs to."),
                                workHours: duration().required()
                                    .description("Work duration allocated to this role within the work split."),
                        ]).json(false).sub(collection('project.item.split').global()))
                            .description("List of work hour allocations broken down by project role for this project item.")

                ]).calculated()
                    .description("Work summary for this project item, including total hours and per-role split. Calculated automatically and propagated to ancestor items in the hierarchy."),

                parentProject: string().calculated().ref(reference(projectRepository).checkConstraint(false)),
                parentMilestone: string().ref(reference(milestoneRepository)),
                parentSlaRequest: string().calculated().ref(reference(projectItemRepository).checkConstraint(false))

        ])).json(false)
                .createIndex(index(['name']).unaccent())
                .description("Shared interface model for all project hierarchy items (projects, tasks, bugs, milestones, etc.). Captures the item name, parent reference, full ancestor path, work hour allocations, and notes. Manages path recalculation and work hour propagation when the parent changes.")
                .initRule(function('generateId').description("""\
Generates a unique entity code for the project item on creation. \
Validates that non-project items (classType != 'PRJ') have a parentItem assigned. \
Sets the 'code' field using GkoUtils.generateEntityCode."""), ctx -> {
                    String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
                    if (classType != 'PRJ')
                        ctx.assertRequired('parentItem')

                    Map map = (Map) ctx.entity
                    if ( map.code == null)
                        map.code = GkoUtils.generateEntityCode(ctx, classType)
                    calculatePath(ctx)
                    calculateParentRefs(ctx)

                })
                .inputRule('updatePath', ctx -> {
                     calculatePath(ctx)
                     calculateParentRefs(ctx)
                    if ( ctx.entityMap.parentMilestone && ctx.isChanged('parentMilestone')){
                        MapExt milestone = milestoneRepository.getByEntityId(ctx.entityMap.parentMilestone )
                        if ( !FastUtils.equal(milestone.parentProject , ctx.entityMap.parentProject)) {
                            ctx.error('Milestone project does not match')
                        }
                    }
                })


                .initRule(function('copyProjectItem').description("""\
Synchronises the project item data to the shared project item service after each save. \
On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. \
On update, calls projectItemService.update with the changed name, text, dates, and workflow state."""), ctx -> {
                    MapExt map = ctx.entityMap

                    String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
                    if (!(classType in ['PRJ', 'CMNT']))
                        projectItemService.create ([
                                        "code" : map.code,
                                        "name"    : map.name,
                                        "path"     : CloneUtils.clone(map.list('path')),
                                        classType :  classType,
                                        parentProject : map.parentProject,
                                        parentMilestone : map.parentMilestone,
                                        parentSlaRequest : map.parentSlaRequest
                                ])
                })
        .saveRule(function('copyProjectItem').description("""\
Synchronises the project item data to the shared project item service after each save. \
On creation, calls projectItemService.create with the item's code, name, text, dates, classType, and workflow state. \
On update, calls projectItemService.update with the changed name, text, dates, and workflow state."""), ctx -> {
            MapExt map = ctx.entityMap
            String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
            MapExt wf = map.map('workflow')
            String workflowId = wf?.string('workflowId')
            String workflowState = wf?.string('state')
            Map<String, Object> workflowData = null
            if (workflowId != null && workflowState != null) {
                workflowData = new LinkedHashMap<String, Object>()
                workflowData.put('context', workflowId + '-' + workflowState)
                workflowData.put('workflowId', workflowId)
                workflowData.put('state', workflowState)
            }
            if (!(classType in ['PRJ', 'CMNT']))
                projectItemService.update ( map.code, [
                                "name"    : map.name,
                                "text"    : map.text,
                                "path"     : CloneUtils.clone(map.list('path')),
                                parentProject : map.parentProject,
                                parentMilestone : map.parentMilestone,
                                parentSlaRequest : map.parentSlaRequest,

                                startDate : map.startDate,
                                dueDate   : map.dueDate,
                                workflow  :  workflowData,
                                work : [
                                       totalWorkHours :  map.work ? map.duration('work.totalWorkHours') : null
                                                ]
                        ])
        })
    }

    void applyWork(EntityContext ctx, List<MapExt> path, int sign) {

        MapExt fromWork = ctx.entityMap.map('work')
        Duration fromTotalWorkHours = fromWork?.duration('totalWorkHours')
        if ( fromTotalWorkHours == null || fromTotalWorkHours.isZero() )
            return

        Duration totalWorkHoursFrom = sign < 0 ? fromTotalWorkHours.negated() : fromTotalWorkHours
        Iterable pathId = path.collect(item -> item.string('parentId'))

        List<MapExt> entities = projectItemRepository.getByEntityIds(pathId)
        for (entity in entities) {
            EntityService service = getServiceByClassType(entity.string('classType'))
            service.update(entity.code, (Map)null, ectx -> {

                MapExt toWork = ectx.entityMap.makeMap('work')
                Duration totalWorkHours = toWork.duration('totalWorkHours')
                if (totalWorkHours == null) {
                    toWork.totalWorkHours = totalWorkHoursFrom
                } else {
                    toWork.totalWorkHours = totalWorkHours.plus(totalWorkHoursFrom)
                }

                ListExt<MapExt> fromList = fromWork.list('split')
                if ( fromList != null) {
                    ListExt<MapExt> workSplit = toWork.makeList('split')
                    for (item in fromList) {
                        Duration itemWorkHours = item.duration('workHours')
                        if (itemWorkHours == null)
                            itemWorkHours = Duration.ZERO
                        workSplit.addMap([
                                role     : item.get('role'),
                                workHours: sign < 0 ? itemWorkHours.negated() : itemWorkHours,
                                code     : entity.code
                        ])
                    }
                }
            })
        }
    }
}
