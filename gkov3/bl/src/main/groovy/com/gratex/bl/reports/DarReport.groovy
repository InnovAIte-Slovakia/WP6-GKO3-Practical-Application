package com.gratex.bl.reports

import com.gratex.bl.interfaces.mail.MailService
import com.gratex.bl.interfaces.mail.SendMail
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.RegistryService
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.mongo.MongoEntityRepository
import com.gratex.bl.utils.BeanCronJob
import com.gratex.bl.xlsx.StreamXlsx
import com.mongodb.client.model.Filters
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

@Component
class DarReport extends BeanCronJob{

    @Override
    String cron() { "0 0 14 * * ?" }

    @Lazy @Autowired
    MongoEntityRepository dataAccessRepository

    @Lazy @Autowired
    RegistryService registryService

    @Lazy @Autowired
    MailService mailService

    @Lazy @Autowired
    FileStorageService fileStorageService

    @Lazy @Autowired
    UserInfoRepository userInfoRepository

    @Lazy @Autowired
    EntityRepository dataAccessTypeRepository

    @Lazy @Autowired
    EntityRepository dataSystemRepository

    @Lazy @Autowired
    EntityRepository dataAccessRequestTypeRepository

    @Override
    void process() {
        def from = registryService.getDate( getClass().getName() )
        def now = dataAccessRepository.tctx().getTransactionDate()

        if(from != null) {
            try (def is = getClass().getResourceAsStream("/reports/DAR_darReport.xlsx");
                 def sx = new StreamXlsx(is)) {
                def s = sx.sheet(0, [:])

                dataAccessRepository.find( Filters.and(
                        Filters.eq('workflow.state', 'approved'),
                        Filters.gte('timeFrom', from),
                        Filters.lt('timeFrom', now)
                    ) ).forEach{d -> s.add('item', [
                        docId : d.code,
                        requesterName : userInfoRepository.getByEntityId(d.requester).name,
                        timeFrom : d.timeFrom,
                        timeTo : d.timeTo,
                        stateName : d.workflow.state,
                        created : d._revision.created.date,
                        dataAccessType : dataAccessTypeRepository.getByEntityId(d.dataAccessType).name,
                        dataSystemName : dataSystemRepository.getByEntityId(d.dataSystem).name,
                        dataAccessRequestType : dataAccessRequestTypeRepository.getByEntityId(d.dataAccessRequestType).name,
                        dataAccessRequestOnBehalf : d.dataAccessRequestOnBehalf,
                        reportComments : ''
                    ])
                }

                def fi = fileStorageService.write('dar.xlsx'){ out ->
                    sx.write(out)
                }

                SendMail msg = mailService.newMail()
                msg.attachment(fi.fileId())

                msg.subject("dar")
                msg.text('...')

                mailService.send(msg)

            }
        }

        registryService.putDate(getClass().getName(), now)

    }

}
