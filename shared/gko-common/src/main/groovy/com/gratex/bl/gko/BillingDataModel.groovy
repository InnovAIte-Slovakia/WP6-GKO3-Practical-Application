// Generated/modified by AI Kilo, used model litellm/google/claude-sonnet-4-6
package com.gratex.bl.gko

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class BillingDataModel extends EntityModel {

    @Override
    def init() {
        object([
                installmentPercent: int32()
                        .name('Installment Percent')
                        .description('Percentage of the total invoice amount covered by this billing installment'),
                date: date()
                        .name('Billing Date')
                        .description('Date on which this billing record is issued or the installment is due'),
                // v starom je to Currency; v novom DSL zatiaľ nemáme špeciálny money typ,
                // preto ako string (rovnako ako priceIncludingVat/priceExcludingVat v SlaRequestSk migrácii)
                priceIncludingVat: currency()
                        .name('Price Including VAT')
                        .description('Total billed amount for this installment including value-added tax, stored as a decimal monetary value')
        ]).name('Billing Data')
                .description('Billing record associated with an SLA item, capturing invoice details, amounts, and billing period information')
    }
}
