package com.gratex.bl.security

import com.gratex.bl.model.UserRole
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string

@Component
class AppUserRole extends UserRole {

        @Override
        def init() {
                from(enumEntity.model, object([
                        activities : array( string())
                ]))
        }

        @Override
        List<? extends Map> data() {
                [
                        [
                                code      : 'CUSTOMER',
                                name      : 'Customer',
                                activities: [
                                        'slaCustomer'
                                ]
                        ]
                ]
       }
}