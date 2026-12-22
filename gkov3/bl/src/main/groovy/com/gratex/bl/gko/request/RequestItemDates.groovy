package com.gratex.bl.gko.request

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.object.MapExt

/**
 * Implemented by each concrete request model to resolve the date/time fields
 * that should be stored in the denormalized RequestItem summary record.
 * This keeps RequestItemInterface free of any entity-specific field knowledge.
 */
interface RequestItemDates {
    Map<String, Object> resolveRequestItemDates(MapExt map, TransactionContext tctx)
}
