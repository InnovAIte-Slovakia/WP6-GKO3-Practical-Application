// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

/**
 * Applies narrow field corrections to existing transition log entries.
 *
 * A correction is identified by id.
 * Only nextStepDate, overstep and overstepTime can be changed. A correction whose
 * key does not match any existing log is rejected, so corrections can never add or
 * delete log entries.
 */
@CompileStatic
class TransitionLogCorrections {

    enum Result {
        APPLIED,
        MISSING_KEY,
        NOT_FOUND
    }

    static Result apply(MapExt root, Map correction) {
        if (root == null || correction == null)
            return Result.MISSING_KEY

        Object logId = correction.get('id')
        if (logId == null)
            return Result.MISSING_KEY

        ListExt<MapExt> logs = root.list('transitionLogs')
        MapExt target = logs == null ? null :
                logs.find { MapExt log -> String.valueOf(log.get('id')) == String.valueOf(logId) }

        if (target == null)
            return Result.NOT_FOUND

        if (correction.containsKey('nextStepDate'))
            target.put('nextStepDate', correction.get('nextStepDate'))
        if (correction.containsKey('overstep'))
            target.put('overstep', correction.get('overstep'))
        if (correction.containsKey('overstepTime'))
            target.put('overstepTime', correction.get('overstepTime'))

        return Result.APPLIED
    }
}
