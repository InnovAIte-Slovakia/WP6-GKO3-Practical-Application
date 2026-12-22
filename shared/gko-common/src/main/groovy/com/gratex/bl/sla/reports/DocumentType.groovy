package com.gratex.bl.sla.reports

enum DocumentType {

    serviceAcceptationProtocol('/templates/ACC_PROT.docx'),
    appraisal('/templates/Appraisal.docx'),
    projectProgressElaborate('/templates/Project_Progress_Elaborate.docx'),
    sdp('/templates/SDP.docx'),
    serviceAcceptationProtocolV2('/templates/ACC_PROT_V2.docx')

    final String template

    DocumentType(String template) {
        this.template = template
    }
}