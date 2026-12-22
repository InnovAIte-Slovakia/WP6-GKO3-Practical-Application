// Generated/modified by AI Kilo Code 7.8.40, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import groovy.transform.CompileStatic

@CompileStatic
class Dictionary {

    private static Map<String, String> dictionary = null
    
    // Registry for custom entries - can be populated by main app
    private static Map<String, String> customEntries = [:]

    static Map<String, String> getDefaultDictionary() {
        return [
            // CancelProcessWorkflow
            'cancelProcessWorkflow.cancelRequested' : 'Cancel Requested',
            'cancelProcessWorkflow.cancelAccepted'  : 'Cancel Accepted',
            'cancelProcessWorkflow.cancelRejected'  : 'Cancel Rejected',

            // CreateCloseWorkflow
            'createCloseWorkflow.initial' : 'Initial',
            'createCloseWorkflow.closed'  : 'Closed',

            // EducationWorkflow
            'educationWorkflow.initial' : 'Initial',
            'educationWorkflow.closed'  : 'Closed',

            // EducationProgramWorkflow
            'educationProgramWorkflow.initial' : 'Initial',
            'educationProgramWorkflow.closed'  : 'Closed',

            // IssueWorkflow
            'issueWorkflow.initial'           : 'Initial',
            'issueWorkflow.registered'        : 'Registered',
            'issueWorkflow.inProgress'        : 'In Progress',
            'issueWorkflow.solutionInProgress': 'Solution In Progress',
            'issueWorkflow.delivered'         : 'Delivered',
            'issueWorkflow.serviceDelivered'  : 'Delivered',
            'issueWorkflow.accepted'          : 'Accepted',
            'issueWorkflow.serviceAccepted'   : 'Accepted',
            'issueWorkflow.cancelRequested'   : 'Cancel Requested',
            'issueWorkflow.freezeRequested'   : 'Freeze Requested',
            'issueWorkflow.frozen'            : 'Frozen',
            'issueWorkflow.unfreezeRequested' : 'Unfreeze Requested',
            'issueWorkflow.rejected'          : 'Rejected',
            'issueWorkflow.canceled'          : 'Canceled',

            // MilestoneWorkflow
            'milestoneWorkflow.inProgress' : 'In Progress',
            'milestoneWorkflow.canceled'   : 'Canceled',
            'milestoneWorkflow.completed'  : 'Completed',
            'milestoneWorkflow.waiting'    : 'Waiting',

            // ProjectWorkflow
            'projectWorkflow.inProgress' : 'In Progress',
            'projectWorkflow.supported'  : 'Supported',
            'projectWorkflow.closed'     : 'Closed',

            // TaskWorkflow
            'taskWorkflow.initial'    : 'Initial',
            'taskWorkflow.inProgress' : 'In Progress',
            'taskWorkflow.waiting'    : 'Waiting',
            'taskWorkflow.completed'  : 'Completed',
            'taskWorkflow.testing'    : 'Testing',
            'taskWorkflow.approved'   : 'Approved',
            'taskWorkflow.canceled'   : 'Canceled',

            // UpdateWorkflow
            'updateWorkflow.open'   : 'Open',
            'updateWorkflow.closed' : 'Closed',

            // SlaBugWorkflow
            'slaBugWorkflow.initial'            : 'Initial',
            'slaBugWorkflow.registered'         : 'Registered',
            'slaBugWorkflow.cancelRequested'    : 'Cancel Requested',
            'slaBugWorkflow.freezeRequested'    : 'Freeze Requested',
            'slaBugWorkflow.freezeRejected'     : 'Freeze Rejected',
            'slaBugWorkflow.frozen'             : 'Frozen',
            'slaBugWorkflow.unfreezeRequested'  : 'Unfreeze Requested',
            'slaBugWorkflow.rejected'           : 'Rejected',
            'slaBugWorkflow.solutionInProgress' : 'Solution In Progress',
            'slaBugWorkflow.cooperation'        : 'Cooperation',
            'slaBugWorkflow.solved'             : 'Solved',
            'slaBugWorkflow.inTesting'          : 'In Testing',
            'slaBugWorkflow.testingAccepted'    : 'Testing Accepted',
            'slaBugWorkflow.serviceDelivered'   : 'Service Delivered',
            'slaBugWorkflow.testingNotAccepted' : 'Testing Not Accepted',
            'slaBugWorkflow.serviceNotAccepted' : 'Service Not Accepted',
            'slaBugWorkflow.serviceAccepted'    : 'Service Accepted',
            'slaBugWorkflow.canceled'           : 'Canceled',

            // SlaChrWorkflow
            'slaChrWorkflow.initial'                 : 'Initial',
            'slaChrWorkflow.registered'              : 'Registered',
            'slaChrWorkflow.cancelRequested'         : 'Cancel Requested',
            'slaChrWorkflow.freezeRequested'         : 'Freeze Requested',
            'slaChrWorkflow.freezeRejected'          : 'Freeze Rejected',
            'slaChrWorkflow.frozen'                  : 'Frozen',
            'slaChrWorkflow.unfreezeRequested'       : 'Unfreeze Requested',
            'slaChrWorkflow.rejected'                : 'Rejected',
            'slaChrWorkflow.proposalInProgress'      : 'Proposal In Progress',
            'slaChrWorkflow.supplementation'         : 'Supplementation',
            'slaChrWorkflow.proposalFinished'        : 'Proposal Finished',
            'slaChrWorkflow.proposalSubmitted'       : 'Proposal Submitted',
            'slaChrWorkflow.proposalAccepted'        : 'Proposal Accepted',
            'slaChrWorkflow.proposalRejected'        : 'Proposal Rejected',
            'slaChrWorkflow.appraisalInProgress'     : 'Appraisal In Progress',
            'slaChrWorkflow.appraisalFinished'       : 'Appraisal Finished',
            'slaChrWorkflow.appraisalSubmitted'      : 'Appraisal Submitted',
            'slaChrWorkflow.appraisalAccepted'       : 'Appraisal Accepted',
            'slaChrWorkflow.appraisalRejected'       : 'Appraisal Rejected',
            'slaChrWorkflow.supplementationAppraisal': 'Supplementation Appraisal',
            'slaChrWorkflow.solutionInProgress'      : 'Solution In Progress',
            'slaChrWorkflow.cooperation'             : 'Cooperation',
            'slaChrWorkflow.solved'                  : 'Solved',
            'slaChrWorkflow.inTesting'               : 'In Testing',
            'slaChrWorkflow.testingAccepted'         : 'Testing Accepted',
            'slaChrWorkflow.serviceDelivered'        : 'Service Delivered',
            'slaChrWorkflow.testingNotAccepted'      : 'Testing Not Accepted',
            'slaChrWorkflow.serviceNotAccepted'      : 'Service Not Accepted',
            'slaChrWorkflow.serviceAccepted'         : 'Service Accepted',
            'slaChrWorkflow.canceled'                : 'Canceled',

            // SlaSupportWorkflow
            'slaSupportWorkflow.initial'            : 'Initial',
            'slaSupportWorkflow.registered'         : 'Registered',
            'slaSupportWorkflow.cancelRequested'    : 'Cancel Requested',
            'slaSupportWorkflow.freezeRequested'    : 'Freeze Requested',
            'slaSupportWorkflow.freezeRejected'     : 'Freeze Rejected',
            'slaSupportWorkflow.frozen'             : 'Frozen',
            'slaSupportWorkflow.unfreezeRequested'  : 'Unfreeze Requested',
            'slaSupportWorkflow.rejected'           : 'Rejected',
            'slaSupportWorkflow.proposalInProgress' : 'Proposal In Progress',
            'slaSupportWorkflow.supplementation'    : 'Supplementation',
            'slaSupportWorkflow.proposalFinished'   : 'Proposal Finished',
            'slaSupportWorkflow.proposalSubmitted'  : 'Proposal Submitted',
            'slaSupportWorkflow.proposalAccepted'   : 'Proposal Accepted',
            'slaSupportWorkflow.proposalRejected'   : 'Proposal Rejected',
            'slaSupportWorkflow.solutionInProgress' : 'Solution In Progress',
            'slaSupportWorkflow.cooperation'        : 'Cooperation',
            'slaSupportWorkflow.solved'             : 'Solved',
            'slaSupportWorkflow.inTesting'          : 'In Testing',
            'slaSupportWorkflow.testingAccepted'    : 'Testing Accepted',
            'slaSupportWorkflow.serviceDelivered'   : 'Service Delivered',
            'slaSupportWorkflow.testingNotAccepted' : 'Testing Not Accepted',
            'slaSupportWorkflow.serviceNotAccepted' : 'Service Not Accepted',
            'slaSupportWorkflow.serviceAccepted'    : 'Service Accepted',
            'slaSupportWorkflow.canceled'           : 'Canceled',

            // AbsenceWorkflow
            'absenceWorkflow.initial'  : 'Initial',
            'absenceWorkflow.approved' : 'Approved',
            'absenceWorkflow.rejected' : 'Rejected',
            'absenceWorkflow.canceled' : 'Canceled',

            // LeaveWorkflow
            'leaveWorkflow.initial'  : 'Initial',
            'leaveWorkflow.rejected' : 'Rejected',
            'leaveWorkflow.approved' : 'Approved',
            'leaveWorkflow.canceled' : 'Canceled',

            // LeaveSDWorkflow
            'leaveSDWorkflow.initial'        : 'Initial',
            'leaveSDWorkflow.rejected'       : 'Rejected',
            'leaveSDWorkflow.inProgress'     : 'In Progress',
            'leaveSDWorkflow.approvedByPMO'  : 'Approved By PMO',
            'leaveSDWorkflow.approved'       : 'Approved',
            'leaveSDWorkflow.canceled'       : 'Canceled',

            // BusinessTripWorkflow
            'businessTripWorkflow.initial'  : 'Initial',
            'businessTripWorkflow.approved' : 'Approved',
            'businessTripWorkflow.rejected' : 'Rejected',
            'businessTripWorkflow.realized' : 'Realized',
            'businessTripWorkflow.canceled' : 'Canceled',

            // PurchaseWorkflow
            'purchaseWorkflow.initial'    : 'Initial',
            'purchaseWorkflow.approved'   : 'Approved',
            'purchaseWorkflow.rejected'   : 'Rejected',
            'purchaseWorkflow.inProgress' : 'In Progress',
            'purchaseWorkflow.processed'  : 'Processed',
            'purchaseWorkflow.waiting'    : 'Waiting',
            'purchaseWorkflow.canceled'   : 'Canceled',

            // UserRightsWorkflow
            'userRightsWorkflow.initial'  : 'Initial',
            'userRightsWorkflow.approved' : 'Approved',
            'userRightsWorkflow.rejected' : 'Rejected',
            'userRightsWorkflow.inProgress' : 'In Progress',
            'userRightsWorkflow.processed' : 'Processed',

            // DataAccessWorkflow
            'dataAccessWorkflow.initial'  : 'Initial',
            'dataAccessWorkflow.approved' : 'Approved',
            'dataAccessWorkflow.canceled' : 'Canceled',
            'dataAccessWorkflow.sent'     : 'Sent',

            // EmploymentWorkflow
            'employmentWorkflow.initial'  : 'Initial',
            'employmentWorkflow.canceled' : 'Canceled',
            'employmentWorkflow.approved' : 'Approved',
            'employmentWorkflow.rejected' : 'Rejected',

            // EmploymentChangeWorkflow
            'employmentChangeWorkflow.initial'  : 'Initial',
            'employmentChangeWorkflow.canceled' : 'Canceled',
            'employmentChangeWorkflow.approved' : 'Approved',
            'employmentChangeWorkflow.rejected' : 'Rejected',

            // EmploymentTerminationWorkflow
            'employmentTerminationWorkflow.initial'   : 'Initial',
            'employmentTerminationWorkflow.canceled'  : 'Canceled',
            'employmentTerminationWorkflow.approved'  : 'Approved',

            // AuditWorkflow
            'auditWorkflow.initial'  : 'Initial',
            'auditWorkflow.approved' : 'Approved',
            'auditWorkflow.canceled' : 'Canceled',
            'auditWorkflow.closed'   : 'Closed',

            // ResultingActionWorkflow
            'resultingActionWorkflow.initial'             : 'Initial',
            'resultingActionWorkflow.approved'            : 'Approved',
            'resultingActionWorkflow.canceled'            : 'Canceled',
            'resultingActionWorkflow.inProgress'          : 'In Progress',
            'resultingActionWorkflow.effectivenessReview' : 'Effectiveness Review',
            'resultingActionWorkflow.closed'              : 'Closed',

            // SuspectedIncidentWorkflow
            'suspectedIncidentWorkflow.initial'   : 'Initial',
            'suspectedIncidentWorkflow.approved'  : 'Approved',
            'suspectedIncidentWorkflow.rejected'  : 'Rejected',

            // IncidentWorkflow
            'incidentWorkflow.initial'   : 'Initial',
            'incidentWorkflow.analysed'  : 'Analysed',
            'incidentWorkflow.closed'    : 'Closed',

            // OpportunityAnalysisWorkflow
            'opportunityAnalysisWorkflow.initial' : 'Initial',
            'opportunityAnalysisWorkflow.closed'  : 'Closed',

            // IsmDocumentWorkflow
            'ismDocumentWorkflow.initial'   : 'Initial',
            'ismDocumentWorkflow.approved'  : 'Approved',
            'ismDocumentWorkflow.editioned' : 'Editioned',
            'ismDocumentWorkflow.expired'   : 'Expired',

            // InactivateWorkflow
            'inactivateWorkflow.initial'  : 'Initial',
            'inactivateWorkflow.active'   : 'Active',
            'inactivateWorkflow.inactive' : 'Inactive',

            // RiskAnalysisWorkflow
            'riskAnalysisWorkflow.initial' : 'Initial',
            'riskAnalysisWorkflow.closed'  : 'Closed',

            // AppUserInfoWorkflow
            'appUserInfoWorkflow.active'   : 'Active',
            'appUserInfoWorkflow.disabled' : 'Disabled',

            // HttpReportRequestWorkflow (technical/infrastructure workflow from http-report lib)
            'httpReportRequestWorkflow.queued'     : 'Queued',
            'httpReportRequestWorkflow.inProgress' : 'In Progress',
            'httpReportRequestWorkflow.processed'  : 'Processed',
            'httpReportRequestWorkflow.failed'     : 'Failed',
        ]
    }
    
    // Call this from main app to register custom entries
    static void registerCustom(Map<String, String> entries) {
        customEntries.putAll(entries)
        // Reset dictionary to force reload with new values
        dictionary = null
    }

    static synchronized Map<String, String> loadDictionary() {
        if (dictionary == null) {
            dictionary = [:]
            
            // Load default (gko-common) dictionary first
            dictionary.putAll(getDefaultDictionary())
            
            // Merge custom (main app) entries - can override default values
            if (customEntries) {
                dictionary.putAll(customEntries)
            }
        }
        return dictionary
    }

    static String get(String code) {
        def dict = loadDictionary()
        return dict.get(code) ?: code
    }
}
