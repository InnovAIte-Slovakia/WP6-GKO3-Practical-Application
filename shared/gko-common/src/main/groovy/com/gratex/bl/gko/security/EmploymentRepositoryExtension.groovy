package com.gratex.bl.gko.security

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.CoreEntityRepositoryExtension
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class EmploymentRepositoryExtension extends CoreEntityRepositoryExtension{

    @Autowired
    EntityRepository departmentRepository

    @Autowired
    EntityRepository divisionRepository

    @Override
    Bson securityFilter(TransactionContext tctx) {
        MapExt userInfo = tctx.currentUserInfo
        Object departmentCode = userInfo?.get('department')
        Object divisionCode = userInfo?.get('division')
        Object userCode = userInfo?.get('code')

        MapExt department = departmentCode != null ? departmentRepository.getByEntityId(departmentCode) : null
        if (divisionCode == null)
            divisionCode = department?.get('division')

        Set<String> approvers = new HashSet<String>()
        approvers.addAll((List<String>) (department?.get('approvers') ?: []))

        MapExt division = divisionCode != null ? divisionRepository.getByEntityId(divisionCode) : null
        approvers.addAll((List<String>) (division?.get('approvers') ?: []))

        if (userCode != null && approvers.contains(userCode))
            return null

        if (departmentCode == null)
            return Filters.expr('1 = 2')

        return Filters.or(Filters.eq('_revision.created.user', tctx.currentUser), Filters.eq('requester', tctx.currentUser))
    }
}
