// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: activities defined with DslActivities
package com.gratex.bl.security

import com.gratex.bl.model.ActivityModel
import com.gratex.bl.model.SecurityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class AppActivityModel extends ActivityModel {
        @Override
        def init() {
                activities(
                        activity('sysAdmin').tokens(SecurityModel.BuiltInTokens.ADMIN.toString()),
                        activity('sysMonitor').tokens(SecurityModel.BuiltInTokens.MONITOR.toString()),
                        activity('batchExecute').tokens(SecurityModel.BuiltInTokens.BATCH_EXECUTE.toString()),
                        activity('batchMonitor').tokens(SecurityModel.BuiltInTokens.BATCH_MONITOR.toString()),
                        activity('userWrite').tokens('user#read', 'user#write'),
                        activity('userRead').tokens('user#read'),
                        activity('enumsWrite').tokens('enums#read', 'enums#write'),
                        activity('enumsRead').tokens('enums#read'),
                        activity('requestWrite').tokens('request#write', 'request#read'),// generic request create for every one
                        activity('pmRead').tokens('pm#read'),//SS_PMO
                        activity('pmWrite').tokens('pm#write', 'pm#read'),//SS_PMO
                        activity('pmOffice').tokens('pm#read', 'pm#write', 'pm#office'),//SS_PMO
                        activity('pmControlling').tokens('pm#read', 'pm#controlling'),
                        activity('slaRead').tokens('sla#read'),
                        activity('slaWrite').tokens('sla#read', 'sla#write'),
                        activity('slaOffice').tokens('sla#read', 'sla#write', 'sla#office'),
                        activity('slaCustomer').tokens('sla#customer'),
                        activity('isoAdmin').tokens('iso#read', 'iso#write', 'iso#admin'),
                        activity('isoRead').tokens('iso#read'),
                        activity('isoWrite').tokens('iso#read', 'iso#write'),
                        activity('employmentWrite').tokens('employment#read', 'employment#write'),
                        activity('requestApprove').tokens('request#approve'),
                        activity('purchaseOffice').tokens('purchase#office'),
                        activity('leaveSkipDateValidation').roles('SS_PMO').tokens('bl#leave/skipDateValidation'),
                        activity('absenceSkipDateValidation').roles('SS_PMO').tokens('bl#absence/skipDateValidation')
                )
        }
}

/*
SLA OFFFICE: "SLA_Admin_Sk", "SLA_Office", "SLA_Admin", "SLA_Office_Sk", "SLA_Sk"
Zakaznik SK projektu: "SLA_Customer_Sk", "SLA_Customer", "SLA_Sk"
DEV: "SLA_Dev_Sk", "SLA_Dev", "SLA_Sk"
Sales: "SLA_Sales_Sk", "SLA_Dev_Sk", "SLA_Dev", "SLA_Sk", "SLA_Sales"
Reader(menej pouzivany): „SLA_Reader_Sk“     „SLA_Reader“
* */
