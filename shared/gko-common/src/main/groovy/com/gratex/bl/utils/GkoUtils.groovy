package com.gratex.bl.utils

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty

class GkoUtils {

    static final String ALL_USER_INFO_REPOSITORY = 'allUserInfoRepository'

    static String generateEntityCode(ctx, prefix) {
        def y = ctx.transactionContext.transactionDate.year % 100
        ctx.repository.getNextSequence("${prefix}-%02d-%08d", y)
    }

    static DslObject allUserInfoRef(DslObject model, String... properties) {
        DslObject result = model
        for (String property : properties) {
            result = result.override(property, { prop -> ((DslProperty) prop).ref(ALL_USER_INFO_REPOSITORY) })
        }
        return result
    }
}