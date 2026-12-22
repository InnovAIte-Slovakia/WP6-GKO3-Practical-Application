// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model gti-litellm/deepseek-v4-flash
package com.gratex.bl.gko

import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.math.RoundingMode
import java.time.Duration
import java.time.LocalDateTime

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class SlaLimitInterface extends EntityModel {

    private static final BigDecimal MINUTES_PER_WORKDAY = BigDecimal.valueOf(8L * 60L)

    @Autowired
    EntityRepository projectRepository,
                     limitRepository

    @Override
    def init() {
        object([
                limit     : string().ref(reference(limitRepository).predicate('checkProjectMatch', ctx -> {
                    return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                }))
                    .description("Reference to the SLA limit applicable to this item. References the limit code table."),
                limitItems: array(object(
                        slaItemId       : string().parentRef().parentIdName('code')
                            .description("Code of the SLA item to which this limit consumption entry belongs."),
                        id              : objectId().generated().itemId().required()
                            .description("System-generated unique identifier of the limit consumption entry."),
                        limit           : string().ref(reference(limitRepository).predicate('checkProjectMatch', ctx -> {
                            return ctx.getRefEntity().string('project') in ProjectItemInterface.projectsFromPath(ctx)
                        }))
                            .description("Reference to the SLA contractual limit definition against which consumption is being tracked. References the limit code table."),
                        proposalAccepted: dateTime()
                            .description("Timestamp when the proposal associated with this limit consumption entry was accepted."),
                        timeDemand      : duration()
                            .description("The time or quantity demanded for this limit item, representing the amount consumed against the contracted SLA limit."),
                        ).json(false).sub(collection('global.slaRequest.limitItem').global()))
                    .description("List of limit tracking entries for this SLA item, recording consumption against the applicable SLA limits."),
        ]).description("Shared interface model for SLA limit tracking. Defines the applicable SLA limit and the per-item limit consumption entries, and calculates SLA item pricing from the limit price.")
                .saveRule(function('calculatePrices')
                        .name('Calculate Prices')
                        .description("""\
Calculates the SLA item price from the applicable limit price or, when the limit has no price, from the project price. \
The price is derived from timeDemand at a rate of 8 working hours per day and rounded to two decimals. \
priceIncludingVat is calculated using the VAT rate configured on the parent project. \
An explicitly supplied priceExcludingVat is respected and only the VAT part is recalculated. \
Migrated legacy behaviour from the slaRequestSk event script."""), ctx -> {
                    if (!isPricedSlaClass(ctx))
                        return
                    if (!ctx.isChanged('timeDemand', 'limit', 'parentProject', 'priceExcludingVat'))
                        return

                    MapExt item = ctx.entityMap
                    String projectCode = item.string('parentProject')
                    if (projectCode == null)
                        return

                    MapExt project = projectRepository.getByEntityId(projectCode)
                    if (project == null)
                        return

                    Integer vatTax = project.int32('vatTax')
                    if (vatTax == null)
                        return

                    BigDecimal priceExcludingVat
                    if (ctx.isChanged('timeDemand', 'limit', 'parentProject')) {
                        Duration timeDemand = item.duration('timeDemand')
                        if (timeDemand == null)
                            return

                        BigDecimal unitPrice
                        String limitCode = item.string('limit')
                        if (limitCode != null) {
                            MapExt limit = limitRepository.getByEntityId(limitCode)
                            unitPrice = limit == null ? null : limit.decimal('priceExcludingVat')
                        }
                        if (unitPrice == null)
                            unitPrice = project.decimal('priceExcludingVat')
                        if (unitPrice == null)
                            return

                        priceExcludingVat = unitPrice
                                .multiply(BigDecimal.valueOf(timeDemand.toMinutes()))
                                .divide(MINUTES_PER_WORKDAY, 2, RoundingMode.HALF_UP)
                        item.put('priceExcludingVat', priceExcludingVat)
                    } else {
                        priceExcludingVat = item.decimal('priceExcludingVat')
                    }

                    if (priceExcludingVat == null)
                        return

                    item.put('priceIncludingVat', priceExcludingVat
                            .multiply(BigDecimal.valueOf(100L + vatTax))
                            .divide(BigDecimal.valueOf(100L), 2, RoundingMode.HALF_UP))
                })
                .saveRule(function('addFirstLimitItem')
                        .name('Add First Limit Item')
                        .description("""\
Creates the initial limit consumption entry when the SLA item has a limit and a time demand but no limit items yet. \
The proposalAccepted date is taken from the transition where the item entered proposalAccepted or serviceAccepted \
(the legacy stateDates map no longer exists). Migrated legacy behaviour from SlaRequestSk.beforeSave."""), ctx -> {
                    if (!isPricedSlaClass(ctx))
                        return

                    MapExt item = ctx.entityMap
                    ListExt<MapExt> limitItems = item.list('limitItems')
                    if (limitItems != null && !limitItems.isEmpty())
                        return

                    String limitCode = item.string('limit')
                    Duration timeDemand = item.duration('timeDemand')
                    if (limitCode == null || timeDemand == null)
                        return

                    LocalDateTime acceptedAt = resolveAcceptanceDate(ctx, item)
                    if (acceptedAt == null)
                        return

                    ListExt<MapExt> items = item.makeList('limitItems')
                    items.addMap([
                            limit           : limitCode,
                            timeDemand      : timeDemand,
                            proposalAccepted: acceptedAt
                    ])
                })
    }

    private static boolean isPricedSlaClass(RuleContext ctx) {
        String classType = ((ClassTypeHierarchy) ctx.repository.modelBean).getClassType()
        return classType == 'SCHR' || classType == 'SBUG' || classType == 'SSUP'
    }

    private static LocalDateTime resolveAcceptanceDate(RuleContext ctx, MapExt item) {
        String targetState = ctx.workflow == null ? null : ctx.workflow.transitionDef?.state
        if (targetState == 'proposalAccepted' || targetState == 'serviceAccepted')
            return ctx.transactionContext.transactionTime

        ListExt<MapExt> logs = item.list('transitionLogs')
        if (logs == null)
            return null

        MapExt proposalLog = logs.find { MapExt log -> log.string('newState') == 'proposalAccepted' }
        if (proposalLog != null)
            return proposalLog.dateTime('created')

        MapExt serviceLog = logs.find { MapExt log -> log.string('newState') == 'serviceAccepted' }
        return serviceLog == null ? null : serviceLog.dateTime('created')
    }
}
