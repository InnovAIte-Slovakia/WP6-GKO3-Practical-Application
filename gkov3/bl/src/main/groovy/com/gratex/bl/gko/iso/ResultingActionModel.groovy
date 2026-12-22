package com.gratex.bl.gko.iso

import com.gratex.bl.gko.ClassType
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.utils.GkoUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * ISO Resulting Action (RACT).
 *
 * Legacy notes:
 * - can be created from Finding, Incident, RiskAnalysis (must be linked), or standalone
 * - if standalone, source is chosen from code table
 */
@CompileStatic
@Component
class ResultingActionModel extends EntityModel implements ClassType, CommentField {

    @Lazy @Autowired
    IsoDocumentInterface isoDocumentInterface

    @Lazy @Autowired(required = false)
    UserInfoRepository userInfoRepository

    @Lazy @Autowired(required = false)
    EntityRepository sourceRepository

    @Lazy @Autowired(required = false)
    EntityRepository findingRepository

    @Lazy @Autowired(required = false)
    EntityRepository incidentRepository

    @Lazy @Autowired(required = false)
    EntityRepository resultingActionTypeRepository

    @Lazy @Autowired(required = false)
    EntityRepository riskAnalysisRepository

    @Lazy @Autowired(required = false)
    EntityRepository opportunityAnalysisRepository

    @Lazy @Autowired(required = false)
    EntityRepository riskMeasureRepository

    @Lazy @Autowired(required = false)
    EntityRepository riskManagementPlanRepository

    @Lazy @Autowired(required = false)
    EntityRepository opportunityRepository

    @Lazy @Autowired(required = false)
    EntityRepository opportunityManagementPlanRepository

    @Lazy @Autowired(required = false)
    EntityRepository riskRepository

    @Lazy @Autowired
    CommentModel commentModel

    @Override
    def init() {
        from(
                isoDocumentInterface.model,
                object([
                        finding              : string().ref(findingRepository),
                        incident             : string().ref(incidentRepository),

                        solutionNote         : commentField('solution', 'Solution'),

                        solver               : string().ref(userInfoRepository),
                        proposalCreator      : string().ref(userInfoRepository),

                        dueDate              : date(),

                        actionApprovedBy     : string().ref(userInfoRepository),
                        approvalDate         : date(),

                        solutionDate         : date(),
                        solutionCheckDate    : date(),
                        solutionCheckedBy    : string().ref(userInfoRepository),

                        source               : string().ref(sourceRepository),
                        type                 : string().ref(resultingActionTypeRepository),

                        risk                 : string().ref(riskRepository),
                        riskAnalysis         : string().ref(riskAnalysisRepository),
                        riskMeasure          : string().ref(riskMeasureRepository),

                        opportunity          : string().ref(opportunityRepository),
                        opportunityAnalysis  : string().ref(opportunityAnalysisRepository),
                ])
        ).json(false)
                .initRule('generateId', ctx -> {
                    Map map = (Map) ctx.entity
                    map.code = GkoUtils.generateEntityCode(ctx, getClassType())
                })
    }

    @Override
    String getClassType() { 'RACT' }
}
