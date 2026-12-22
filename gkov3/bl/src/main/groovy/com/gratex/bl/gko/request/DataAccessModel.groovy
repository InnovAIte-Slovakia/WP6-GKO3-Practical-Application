// Generated/modified by AI Kilo Code 7.8.27, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.ClassType
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/*
DAR sluzi na zapis poziadavky o pristup do db v custa

Tz
Nietko z SYS_A teamu vytvori poziadavku na rozne prostredia v custa (aby tam mohol pracovat)
Dar sa vytvori a PMO ale moze to aj napr veduci timu tieto DARy schvali
Kazdy den o 14 sa vytvori automaticky report (excel), ktory tento report posle do poistovne
A poistovna podla toho naklika prava aby mohli nasi ludia u nich pracovat
*/

@CompileStatic
@Component
class DataAccessModel extends EntityModel implements ClassType, RequestItemDates {
    @Autowired
    RequestItemInterface requestItemInterface

    @Autowired EntityRepository dataAccessRequestTypeRepository
    @Autowired EntityRepository dataAccessTypeRepository
    @Autowired EntityRepository dataSystemRepository
    @Autowired EntityRepository projectRepository

    @Override
    def init() {
        from(
                requestItemInterface.model.override('requester', prop ->
                        prop.asProperty().calculated()),
                object([
                        dataAccessRequestOnBehalf : string().required()
                                .name('Data Access Request On Behalf')
                                .description('Username or identifier of the person on whose behalf the data access is being requested, if different from the requester'),
                        dataAccessRequestType : string().ref(dataAccessRequestTypeRepository).required()
                                .name('Data Access Request Type')
                                .description('Classification of the data access request purpose (e.g. UZA, DI, Data Check, Operation Support)'),
                        dataAccessType : string().ref(dataAccessTypeRepository).required()
                                .name('Data Access Type')
                                .description('Type of resource for which access is requested (e.g. Application, Database, System, Discoverer)'),
                        dataSystem : string().ref(dataSystemRepository).required()
                                .name('Data System')
                                .description('Target insurance-company data system to which access is being requested (e.g. SYS_A, SYS_B, SYS_C)'),
                        project : string().ref(projectRepository).required()
                                .name('Project')
                                .description('Project under which this data access request is raised; links the request to business context in the insurance company'),
                        timeFrom : dateTime().required()
                                .name('Time From')
                                .description('Start date and time from which the requested data access should be active'),
                        timeTo : dateTime().required()
                                .name('Time To')
                                .description('End date and time at which the requested data access should expire')
                ]).name('Data Access Request').description('''Request for temporary or permanent access to an insurance-company data system environment.
Created by SYS_A team members, approved by PMO, and compiled into a daily automated report sent to the insurer,
which then provisions the actual database access rights.''')
        ).initRule(function('currentRequester')
                .name('Current Requester')
                .description('Sets the requester to the currently logged-in user; the field is read-only and cannot be supplied by the client'), ctx -> {
                    Map map = (Map) ctx.entity
                    map.requester = ctx.transactionContext.currentUser
                })
        .defaultValues (ctx -> {
            //specific request for default project default
            MapExt defaultProject = projectRepository.getByEntityId('PROJ_A')
            ctx.entityMap.project = ( defaultProject != null ? 'PROJ_A' : null )
        })
                .json(false)
    }

    @Override
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx) {
        return [
            startDate: null,
            dueDate  : null,
            timeFrom: map.get('timeFrom'),
            timeTo  : map.get('timeTo')
        ]
    }

    @Override
    String getClassType() { 'DAR' }
}
