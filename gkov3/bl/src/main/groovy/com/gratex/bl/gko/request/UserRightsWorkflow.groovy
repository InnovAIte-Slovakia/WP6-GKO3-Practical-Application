// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.WorkflowModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import com.gratex.bl.gko.Dictionary
import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class UserRightsWorkflow extends WorkflowModel {

    @Autowired
    UserRightsModel userRightsModel

    @Autowired
    EntityRepository informationStoreTypeRepository

    DslObject solver() {
        return from(userRightsModel.model.include(['solver', '_revision']).override('solver',  prop ->
                (prop as DslProperty).required()
        ), object(['solver' : string().required()]))
                .json(false).schemaType(JsonSchemaGenerator.SchemaType.create)
    }

    @Override
    def init() {
        DslObject solverModel = solver()

        return workflow()
                .name('User Rights Request')
                .description('Manages the lifecycle of a user rights request from initial submission through approval and provisioning')
                .start(action()
                        .name('Start')
                        .description('Entry point of the user rights request workflow; routes the request to the initial state')
                        .state('initial')
                        .denyWriteAll(['solver'])
                        .rule(function('approvers')
                                .name('Resolve Approvers')
                                .description('Looks up the approver configured on the selected information store type and assigns it to the approvers field.'), ctx -> {
                            ctx.valueMap.approvers = resolveApprovers(ctx)
                        })                )
                .model(userRightsModel.model)
                .states([
                initial: state()
                        .name(Dictionary.get('userRightsWorkflow.initial'))
                        .description('Request has been submitted and is awaiting approval; it can be updated, approved, or rejected from this state')
                        .color('state', 'yellow-700')
                        .actions([
                        update: action().internal().model(userRightsModel.model).allow(['@requester', '@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows editing of the user rights request details while in the initial state'),
                        approve: action().state('approved').allow(['@approver'])
                                .name('Approve')
                                .description('Approves the user rights request and advances it to the approved state'),
                        reject: action().state('rejected').allow(['@approver', 'pm#office'])
                                .name('Reject')
                                .description('Rejects the user rights request'),
                        cancel: action().state('canceled').allow(['@requester', 'pm#office'])
                                .name('Cancel')
                                .description('Cancels the rights request and moves it to the canceled state, by requester')
                ]),
                approved: state()
                        .name(Dictionary.get('userRightsWorkflow.approved'))
                        .description('Request has been approved; it can be updated, sent for supplementation, started for processing, or rejected')
                        .color('state', 'green-600')
                        .actions([
                        update: action().internal().model(userRightsModel.model).allow(['@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows editing of the approved user rights request'),
                        startWork: action().state('inProgress').model(solverModel).allow(['@administrator'])
                                .required(['solver'])
                                .name('Start Work')
                                .description('Starts processing the approved user rights request'),
                        supplementation: action().state('initial').allow(['@administrator', '@approver'])
                                .name('Supplementation')
                                .description('Requests additional information from the requester, returning to initial state'),
                        reject: action().state('rejected').allow(['@administrator', '@approver'])
                                .name('Reject')
                                .description('Rejects the approved user rights request')
                ]),
                rejected: state()
                        .name(Dictionary.get('userRightsWorkflow.rejected'))
                        .description('The user rights request has been rejected; updates are allowed for record-keeping')
                        .color('state', 'red-400')
                        .actions([
                        update: action().internal().model(userRightsModel.model).allow(['@approver', 'pm#office'])
                                .name('Update')
                                .description('Allows minor edits to the rejected user rights request')
                ]),
                inProgress: state()
                        .name(Dictionary.get('userRightsWorkflow.inProgress'))
                        .description('The request is being processed; the solver is working on provisioning the user rights')
                        .color('state', 'orange-700')
                        .actions([
                        update: action().internal().model(userRightsModel.model).allow(['@administrator'])
                                .name('Update')
                                .description('Allows editing of the in-progress user rights request'),
                        supplementation: action().state('initial').allow(['@administrator'])
                                .name('Supplementation')
                                .description('Requests additional information from the requester'),
                        reject: action().state('rejected').allow(['@administrator'])
                                .name('Reject')
                                .description('Rejects the user rights request during processing'),
                        process: action().state('processed').allow(['@administrator'])
                                .name('Process')
                                .description('Marks the user rights as processed and provisioned')
                ]),
                processed: state()
                        .name(Dictionary.get('userRightsWorkflow.processed'))
                        .description('The user rights have been provisioned; the request is complete')
                        .color('state', 'light-blue-400'),
                canceled: state()
                        .name(Dictionary.get('userRightsWorkflow.canceled'))
                        .color('state', 'gray-600')
                        .actions([
                                update: action().internal().model(userRightsModel.model).allow(['pm#office']),
                        ])

                ])

    }

    private List<String> resolveApprovers(EntityContext ctx) {
        Object storeTypeCode = ctx.valueMap.storeType
        if (!storeTypeCode) {
            return Collections.<String>emptyList()
        }

        def storeType = informationStoreTypeRepository.getByEntityId(storeTypeCode)

        List<String> approvers = (storeType?.get('approvers') ?: [])
                .collect { it.toString() }

        return approvers
    }
}