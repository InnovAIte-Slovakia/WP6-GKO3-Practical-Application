// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: customerDeniedProps derived from editable properties not mentioned in customerAttrs.docx
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: domainExpert checkMemberRoleApprover validates the domainExpert value, not the approver property
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.security.UserProjectSecurity
import com.gratex.bl.gko.security.UserProjectSecurityCache
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*


@CompileStatic
@Component
class SlaChrModel extends EntityModel implements ClassTypeHierarchy, CommunicationField {

    @Autowired
    TaskItemInterface taskItemInterface

    @Autowired
    SlaItemInterface slaItemInterface

    @Autowired
    EntityRepository gkoUserInfoRepository

    @Autowired
    EntityRepository projectPartsRepository

    @Autowired
    CommunicationModel communicationModel

    @Autowired @Lazy
    UserProjectSecurityCache userProjectSecurityCache

    @Override
    def init() {
        DslObject base = from(
                taskItemInterface.model,
                slaItemInterface.model,
                object([
                        // serviceDescriptionNote: communicationField('serviceDescription', 'Service Description'), // originally serviceDescription , now description
                        // serviceNote           : communicationField('service', 'Service'), // originally service , now solution

                        //CHR, SUP:
                        proposalNote          : communicationField('proposal', 'Proposal'),   // GTI note, action submitProposal, transition prop
                        salesReturnNote    : communicationField('proposalReturn', 'Proposal Return'),    //TODO: !!!!! exclude from customer view in sla portal.
                        // GTI Sales note, action backToAppraisalInProgress| backToProposalInProgress, transition prop

                        proposalReturnNote    : communicationField('proposalReturn', 'Proposal Return'),    // Customer note, action rejectProposal, transition prop
                        supplementationNote   : communicationField('supplementation', 'Supplementation'),  // action requestSupplementation | provideSupplementation, transition prop
                        acceptationNote       : communicationField('acceptation', 'Acceptation'), // Customer note, not required prop

                        //CHR:
                        appraisalNote         : communicationField('appraisal', 'Appraisal'), // GTI note, action submitAppraisal, transition prop

                        domainExpert : string().ref(reference(gkoUserInfoRepository).predicate('checkMemberRoleApprover', ctx ->{
                            return userProjectSecurityCache.hasRole(ctx, ctx.getRefEntityId(), UserProjectSecurity.APPROVER) ||
                                    userProjectSecurityCache.hasRole(ctx, ctx.getRefEntityId(), UserProjectSecurity.ADMIN)
                        }))
                                .name('Domain Expert')
                                .description('User with domain expertise assigned to provide functional guidance and review for this change request. Responsible approver for SDP/Appraisal task'),
                        projectPart: string().ref(projectPartsRepository)
                ])
                        .name('SLA Change Request')
                        .description('Represents a customer-initiated change request under an SLA, progressing through appraisal, proposal, implementation, testing, and service acceptance phases')
                        .json(false)
        ).json(false)

        return GkoUtils.allUserInfoRef(base, '_revision.created.user', '_revision.modified.user')
    }

    @Override
    String getClassType() {
        return 'SCHR'
    }

    @Override
    List<String> getParentClassTypes() {
        return ['ISU', 'PRJ', 'SCHR', 'SBUG', 'SSUP']
    }
}
