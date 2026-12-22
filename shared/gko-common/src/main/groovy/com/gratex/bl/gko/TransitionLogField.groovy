// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Virtual, non-persistent field that lets the UI correct a narrow subset of fields
 * on existing transition log entries.
 *
 * The real transitionLogs array stays server-managed (calculated): clients cannot add,
 * delete or replace entries through it. This field accepts an array of corrections; each
 * correction identifies an existing log by id and may change only the
 * fields the SLA team is allowed to correct (nextStepDate, overstep, overstepTime).
 * The corrections are applied to the stored logs by the input rule.
 *
 * This mirrors the legacy TransitionLogDto behaviour: equalByKey(id), no add,
 * no delete, only nextStepDate/overstep/overstepTime are writable.
 */
@CompileStatic
trait TransitionLogField {

    abstract TransitionLogModel getTransitionLog()

    DslArray transitionLogField() {
        TransitionLogField self = this
        DslObject correction = object([
                id          : objectId().required()
                        .name('Log Id')
                        .description('Identifier of the existing transition log entry to correct'),
                nextStepDate: dateTime()
                        .name('Next Step Date')
                        .description('Corrected next step date that was valid before the transition'),
                overstep  : bool()
                        .name('Is Overstep')
                        .description('Corrected flag indicating whether the SLA deadline was already exceeded'),
                overstepTime: string()
                        .name('Overstep Time')
                        .description('Corrected business duration by which the SLA deadline was exceeded or missed by'),
        ])
                .persistent(false)
                .inputRule(function('applyTransitionLogCorrection')
                        .name('Apply Transition Log Correction')
                        .description('Applies the correction to the matching existing transition log entry and rejects unknown ids'), ctx -> {
                    self.applyTransitionLogCorrection(ctx)
                })

        DslArray field = array(correction).persistent(false)
        field.schemaType = JsonSchemaGenerator.SchemaType.update
        return field
    }

    void applyTransitionLogCorrection(RuleContext ctx) {
        MapExt correction = ctx.valueMap
        if (correction == null)
            return

        TransitionLogCorrections.Result result = TransitionLogCorrections.apply(ctx.entityMap, correction)

        switch (result) {
            case TransitionLogCorrections.Result.MISSING_KEY:
                ctx.error('Transition log correction requires id')
                break
            case TransitionLogCorrections.Result.NOT_FOUND:
                ctx.error("Transition log ${correction.get('id')} was not found; transition logs cannot be added or deleted")
                break
        }
    }
}
