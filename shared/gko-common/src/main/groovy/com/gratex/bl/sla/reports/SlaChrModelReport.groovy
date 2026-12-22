package com.gratex.bl.sla.reports

import com.gratex.bl.docx.DocxEval
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.time.LocalDate
import java.time.LocalDateTime

@Component
public class SlaChrModelReport {

    @Autowired
    EntityService slaChrService

    @Autowired
    EntityRepository slaUserInfoRepository

    @Autowired
    EntityRepository gkoUserInfoRepository

    List<DocumentType> templates(){
        [DocumentType.serviceAcceptationProtocol,
         DocumentType.serviceAcceptationProtocolV2,
         DocumentType.projectProgressElaborate,
         DocumentType.sdp,
         DocumentType.appraisal]
    }

    Map data(MapExt e){
        def docDeliverService = null
        def firstSubmitProposal = null
        def docSubmitProposal = null
        def docAcceptProposal = null

        if(e.transitionLogs){
            for(def x in e.transitionLogs){
                if(x.newState == 'solved' && x.created ){
                    if(docDeliverService){
                        if(x.created.toString() > docDeliverService.toString() ) {
                            docDeliverService = x.created
                        }
                    }else {
                        docDeliverService = x.created
                    }
                }
                if(x.newState == 'proposalAccepted' && x.created ){
                    if(docAcceptProposal){
                        if(x.created.toString() > docAcceptProposal.toString() ) {
                            docAcceptProposal = x.created
                        }
                    }else {
                        docAcceptProposal = x.created
                    }
                }
                if(x.newState == 'proposalSubmitted' && x.created ){

                    if(firstSubmitProposal){
                        if(x.created.toString() < firstSubmitProposal.toString() ) {
                            firstSubmitProposal = x.created
                        }
                    }else {
                        firstSubmitProposal = x.created
                    }

                    if(docSubmitProposal){
                        if(x.created.toString() > docSubmitProposal.toString() ) {
                            docSubmitProposal = x.created
                        }
                    }else {
                        docSubmitProposal = x.created
                    }

                }
            }
        }

        // projectExpertLevel_name workTimeHours
        def effort = []

        return [
            slaId : e.code ?: '' ,
            name : e.name ?: '',
            customerSlaId : e.customerSlaId ?: '' ,
            serviceType_name : e.serviceType?.name ?: '' ,
            priority_name : e.customerPriority?.name ?: '' ,
            buildNumberForDelivery : e.buildNumberForDelivery ?: '' ,
            docDeliverService : docDeliverService ?: '' ,
            solver_name: e.solver?.name ?: '',
            timeDemand: e.timeDemand ?: '',
            limit_name: e.limit?.name ?: '',
            docCreate: e.revision?.created?.date ?: '',
            effort: effort,
            firstSubmitProposal: firstSubmitProposal,
            lob_name: e.lob?.name,
            docSubmitProposal: docSubmitProposal,
            deliverServicePlus2: plus2(e.servicePlannedDate) ?: '',
            docAcceptProposal: docAcceptProposal,
            servicePlannedDate: e.servicePlannedDate ?: '',
            domainExpert_name: e.domainExpert?.name ?: '' ,
            supervisor_name: e.supervisor?.name ?: '' ,
            additionalProperties : [
                environment: e.environmentDeployment?.name ?: '',
                costCenter: e.costCenter?.name ?: ''
            ]
        ]
    }

    def plus2(Object x){
        if(x instanceof LocalDate){
            return x.plusDays(2)
        }
        if(x instanceof LocalDateTime){
            return x.plusDays(2)
        }
        return x
    }

    void generate(String id, OutputStream os, DocumentType type){
        def ent = slaChrService.getByEntityId(id)

        def d = data(ent)
        this.getClass().getResourceAsStream(type.template).withCloseable { is ->
            new DocxEval().call(is, d, os)
        }
    }

}
