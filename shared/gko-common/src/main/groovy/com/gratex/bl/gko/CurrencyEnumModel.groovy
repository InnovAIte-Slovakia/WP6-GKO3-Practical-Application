// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class CurrencyEnumModel extends EntityModel implements ClassType {
    enum CurrencySignPosition {
        BEFORE_AMOUNT,
        AFTER_AMOUNT,
        IN_DECIMAL;
    }

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository divisionRepository

    @Override
    def init() {
        from(gkoEnumEntity.model,
                object([
                        sign: string()
                                .name('Sign')
                                .description('Currency symbol displayed alongside monetary amounts (e.g. €, $, £)'),
                        signPosition: string() /*CurrencySignPosition*/
                                .name('Sign Position')
                                .description('Position of the currency sign relative to the amount: BEFORE_AMOUNT, AFTER_AMOUNT, or IN_DECIMAL'),
                        decimalPoint: string()
                                .name('Decimal Point')
                                .description('Character used as the decimal separator for amounts in this currency (e.g. , or .)'),
                        scale: int32()
                                .name('Scale')
                                .description('Number of decimal places used when displaying or storing monetary amounts in this currency'),
                        isDefault: bool()
                                .name('Is Default')
                                .description('Indicates whether this currency is the default currency used when none is explicitly specified')
                ]).name('Currency').description('Lookup table of currency codes used for SLA project pricing and billing')
        ).json(false)
    }

    @Override
    String getClassType() { 'CUR' }

    /*List<? extends Map> data() {
        [
                [
                        "code"        : "EUR",
                        "name"        : "Euro",
                        "sign"        : "€",
                        "signPosition": "AFTER_AMOUNT",
                        "decimalPoint": ",",
                        "scale"       : 2
                ], [

                        "code"        : "AUD",
                        "name"        : "Australian Dollar",
                        "sign"        : "\$",
                        "signPosition": "BEFORE_AMOUNT",
                        "decimalPoint": ".",
                        "scale"       : 2,
                        "isDefault"     : true
                ], [
                        "code"        : "USD",
                        "name"        : "United States Dollar",
                        "sign"        : "\$",
                        "signPosition": "BEFORE_AMOUNT",
                        "decimalPoint": ".",
                        "scale"       : 2
                ], [
                        "code"        : "CZK",
                        "name"        : "Czech Crown",
                        "sign"        : "CZK",
                        "signPosition": "AFTER_AMOUNT",
                        "decimalPoint": ".",
                        "scale"       : 2
                ], [
                        "code"        : "GBP",
                        "name"        : "Great Britain Pound" ,
                        "sign"        : "£",
                        "signPosition": "BEFORE_AMOUNT",
                        "decimalPoint": ".",
                        "scale"       : 2
                ]
        ]
    }*/
}
